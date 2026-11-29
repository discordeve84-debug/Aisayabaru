package com.example.data.network

import com.example.data.files.PreparedAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class OutgoingChatMessage(
    val role: String,
    val text: String,
    val attachments: List<PreparedAttachment> = emptyList(),
)

class NineRouterApiClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    @Volatile
    private var activeChatCall: Call? = null

    fun cancelActiveChat() {
        activeChatCall?.cancel()
        activeChatCall = null
    }

    suspend fun fetchModels(baseUrl: String, apiKey: String): Result<List<String>> =
        withContext(Dispatchers.IO) {
            val endpoint = "${normalizeBaseUrl(baseUrl)}/models"
            try {
                val requestBuilder = Request.Builder()
                    .url(endpoint)
                    .get()
                    .header("Accept", "application/json")
                if (apiKey.isNotBlank()) {
                    requestBuilder.header("Authorization", "Bearer $apiKey")
                }

                client.newCall(requestBuilder.build()).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val serverError = extractErrorMessage(rawBody, response.code, response.message)
                        return@withContext Result.failure(Exception(serverError))
                    }
                    val models = parseModelsResponse(rawBody)
                    Result.success(models)
                }
            } catch (t: Throwable) {
                Result.failure(Exception(t.localizedMessage ?: "Gagal terhubung ke $endpoint", t))
            }
        }

    suspend fun sendChatCompletion(
        baseUrl: String,
        apiKey: String,
        model: String,
        messages: List<OutgoingChatMessage>,
    ): Result<String> = withContext(Dispatchers.IO) {
        val endpoint = "${normalizeBaseUrl(baseUrl)}/chat/completions"
        try {
            val payload = buildChatPayload(model, messages)
            val requestBuilder = Request.Builder()
                .url(endpoint)
                .post(payload.toRequestBody(jsonMediaType))
                .header("Content-Type", "application/json")
            if (apiKey.isNotBlank()) {
                requestBuilder.header("Authorization", "Bearer $apiKey")
            }

            val call = client.newCall(requestBuilder.build())
            activeChatCall = call
            try {
                call.execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val serverError = extractErrorMessage(rawBody, response.code, response.message)
                        return@withContext Result.failure(Exception(serverError))
                    }
                    val contentType = response.header("Content-Type").orEmpty()
                    val text = parseChatCompletionBody(rawBody, contentType)
                    if (text.isBlank()) {
                        return@withContext Result.failure(Exception("Respons server kosong"))
                    }
                    Result.success(text)
                }
            } finally {
                if (activeChatCall === call) {
                    activeChatCall = null
                }
            }
        } catch (e: IOException) {
            if (e.message?.contains("Canceled", ignoreCase = true) == true) {
                Result.failure(CancellationSignalException())
            } else {
                Result.failure(Exception(e.localizedMessage ?: "Koneksi terputus", e))
            }
        } catch (t: Throwable) {
            Result.failure(Exception(t.localizedMessage ?: "Terjadi kesalahan saat mengirim pesan", t))
        }
    }

    class CancellationSignalException : Exception("Permintaan dibatalkan")

    companion object {
        fun normalizeBaseUrl(rawUrl: String): String {
            return rawUrl.trim().trimEnd('/')
        }

        fun buildChatPayload(model: String, messages: List<OutgoingChatMessage>): String {
            val root = JSONObject()
            root.put("model", model)
            root.put("stream", false)

            val msgArray = JSONArray()
            messages.forEach { msg ->
                val obj = JSONObject()
                obj.put("role", msg.role)

                val textAttachments = msg.attachments.filterIsInstance<PreparedAttachment.TextAttachment>()
                val imageAttachments = msg.attachments.filterIsInstance<PreparedAttachment.ImageUrlsAttachment>()

                val combinedText = buildString {
                    if (msg.text.isNotBlank()) {
                        append(msg.text.trim())
                    }
                    textAttachments.forEach { att ->
                        if (isNotEmpty()) append("\n\n")
                        append("[File: ${att.item.name}]\n")
                        append(att.textContent)
                        append("\n[/File: ${att.item.name}]")
                    }
                    imageAttachments.filter { it.isPdf }.forEach { pdf ->
                        if (isNotEmpty()) append("\n\n")
                        append("[Lampiran PDF: ${pdf.item.name} (${pdf.dataUrls.size} halaman)]")
                    }
                }

                val allImageUrls = imageAttachments.flatMap { it.dataUrls }
                if (allImageUrls.isEmpty()) {
                    obj.put("content", combinedText)
                } else {
                    val parts = JSONArray()
                    val promptText = combinedText.ifBlank { "Tolong periksa file terlampir." }
                    parts.put(
                        JSONObject().apply {
                            put("type", "text")
                            put("text", promptText)
                        },
                    )
                    allImageUrls.forEach { url ->
                        parts.put(
                            JSONObject().apply {
                                put("type", "image_url")
                                put(
                                    "image_url",
                                    JSONObject().apply { put("url", url) },
                                )
                            },
                        )
                    }
                    obj.put("content", parts)
                }

                msgArray.put(obj)
            }
            root.put("messages", msgArray)
            return root.toString()
        }

        fun parseModelsResponse(rawBody: String): List<String> {
            val trimmed = rawBody.trim()
            if (trimmed.isEmpty()) return emptyList()
            return try {
                if (trimmed.startsWith("[")) {
                    val arr = JSONArray(trimmed)
                    extractModelIds(arr)
                } else {
                    val obj = JSONObject(trimmed)
                    val data = obj.optJSONArray("data") ?: obj.optJSONArray("models")
                    if (data != null) extractModelIds(data) else emptyList()
                }
            } catch (_: Throwable) {
                emptyList()
            }
        }

        private fun extractModelIds(arr: JSONArray): List<String> {
            return buildList {
                for (i in 0 until arr.length()) {
                    when (val entry = arr.opt(i)) {
                        is String -> if (entry.isNotBlank()) add(entry)
                        is JSONObject -> {
                            val id = entry.optString("id").ifBlank { entry.optString("name") }
                            if (id.isNotBlank()) add(id)
                        }
                    }
                }
            }.distinct()
        }

        fun parseChatCompletionBody(rawBody: String, contentType: String = ""): String {
            val trimmed = rawBody.trim()
            if (trimmed.isEmpty()) return ""

            val looksLikeSse = contentType.contains("text/event-stream", ignoreCase = true) ||
                trimmed.lineSequence().any { it.trimStart().startsWith("data:") }

            if (looksLikeSse && !trimmed.startsWith("{")) {
                return parseSseStream(trimmed)
            }

            return try {
                val root = JSONObject(trimmed)
                val choices = root.optJSONArray("choices") ?: return ""
                val first = choices.optJSONObject(0) ?: return ""
                val message = first.optJSONObject("message")
                if (message != null) {
                    extractMessageContent(message.opt("content"))
                } else {
                    val delta = first.optJSONObject("delta")
                    extractMessageContent(delta?.opt("content"))
                }
            } catch (_: Throwable) {
                if (looksLikeSse) parseSseStream(trimmed) else ""
            }
        }

        fun parseSseStream(rawSse: String): String {
            val sb = StringBuilder()
            rawSse.lineSequence().forEach { line ->
                val trimmedLine = line.trim()
                if (!trimmedLine.startsWith("data:")) return@forEach
                val jsonPart = trimmedLine.removePrefix("data:").trim()
                if (jsonPart.isEmpty() || jsonPart == "[DONE]") return@forEach
                try {
                    val chunk = JSONObject(jsonPart)
                    val choices = chunk.optJSONArray("choices") ?: return@forEach
                    val first = choices.optJSONObject(0) ?: return@forEach
                    val delta = first.optJSONObject("delta")
                    val deltaText = extractMessageContent(delta?.opt("content"))
                    if (deltaText.isNotEmpty()) {
                        sb.append(deltaText)
                    } else {
                        val msg = first.optJSONObject("message")
                        val msgText = extractMessageContent(msg?.opt("content"))
                        if (msgText.isNotEmpty()) sb.append(msgText)
                    }
                } catch (_: Throwable) {
                    // Ignore malformed SSE chunk
                }
            }
            return sb.toString()
        }

        private fun extractMessageContent(rawContent: Any?): String {
            return when (rawContent) {
                is String -> rawContent
                is JSONArray -> buildString {
                    for (i in 0 until rawContent.length()) {
                        val item = rawContent.opt(i)
                        if (item is JSONObject && item.optString("type") == "text") {
                            append(item.optString("text"))
                        } else if (item is String) {
                            append(item)
                        }
                    }
                }
                else -> ""
            }
        }

        fun extractErrorMessage(rawBody: String, httpCode: Int, httpMessage: String): String {
            val trimmed = rawBody.trim()
            if (trimmed.isNotEmpty()) {
                try {
                    val obj = JSONObject(trimmed)
                    val err = obj.opt("error")
                    when (err) {
                        is JSONObject -> {
                            val msg = err.optString("message")
                            if (msg.isNotBlank()) return "HTTP $httpCode: $msg"
                        }
                        is String -> if (err.isNotBlank()) return "HTTP $httpCode: $err"
                    }
                    val detail = obj.optString("message").ifBlank { obj.optString("detail") }
                    if (detail.isNotBlank()) return "HTTP $httpCode: $detail"
                } catch (_: Throwable) {
                    return "HTTP $httpCode: $trimmed"
                }
                return "HTTP $httpCode: $trimmed"
            }
            return "HTTP $httpCode ${httpMessage.ifBlank { "Error" }}".trim()
        }
    }
}
