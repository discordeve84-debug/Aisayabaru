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

data class TokenUsageCount(
    val promptTokens: Int,
    val completionTokens: Int,
    val totalTokens: Int,
    val isEstimated: Boolean,
)

data class ChatCompletionResult(
    val text: String,
    val usage: TokenUsageCount,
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
    ): Result<ChatCompletionResult> = withContext(Dispatchers.IO) {
        val endpoint = "${normalizeBaseUrl(baseUrl)}/chat/completions"
        try {
            val payload = buildChatPayload(model, messages)
            val promptCharCount = countPromptCharacters(messages)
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
                    val parsed = parseChatCompletionWithUsage(
                        rawBody = rawBody,
                        contentType = contentType,
                        promptCharCount = promptCharCount,
                    )
                    if (parsed.text.isBlank()) {
                        return@withContext Result.failure(Exception("Respons server kosong"))
                    }
                    Result.success(parsed)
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

        fun countPromptCharacters(messages: List<OutgoingChatMessage>): Int {
            return messages.sumOf { msg ->
                val textAttachments = msg.attachments.filterIsInstance<PreparedAttachment.TextAttachment>()
                val imageAttachments = msg.attachments.filterIsInstance<PreparedAttachment.ImageUrlsAttachment>()
                var chars = msg.text.trim().length
                textAttachments.forEach { att ->
                    chars += att.item.name.length + att.textContent.length
                }
                imageAttachments.filter { it.isPdf }.forEach { pdf ->
                    chars += pdf.item.name.length
                }
                chars
            }
        }

        fun estimateUsageFromChars(promptChars: Int, completionChars: Int): TokenUsageCount {
            val safePromptChars = promptChars.coerceAtLeast(0)
            val safeCompletionChars = completionChars.coerceAtLeast(0)
            val promptTokens = safePromptChars / 4
            val completionTokens = safeCompletionChars / 4
            val combinedTotal = (promptTokens + completionTokens).let { sum ->
                if (sum == 0 && (safePromptChars + safeCompletionChars) > 0) {
                    ((safePromptChars + safeCompletionChars) / 4).coerceAtLeast(1)
                } else {
                    sum
                }
            }
            return TokenUsageCount(
                promptTokens = promptTokens,
                completionTokens = completionTokens,
                totalTokens = combinedTotal,
                isEstimated = true,
            )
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
            return parseChatCompletionWithUsage(
                rawBody = rawBody,
                contentType = contentType,
                promptCharCount = 0,
            ).text
        }

        fun parseChatCompletionWithUsage(
            rawBody: String,
            contentType: String = "",
            promptCharCount: Int = 0,
        ): ChatCompletionResult {
            val trimmed = rawBody.trim()
            if (trimmed.isEmpty()) {
                return ChatCompletionResult(
                    text = "",
                    usage = estimateUsageFromChars(promptCharCount, 0),
                )
            }

            val looksLikeSse = contentType.contains("text/event-stream", ignoreCase = true) ||
                trimmed.lineSequence().any { it.trimStart().startsWith("data:") }

            if (looksLikeSse && !trimmed.startsWith("{")) {
                return parseSseStreamWithUsage(trimmed, promptCharCount)
            }

            return try {
                val root = JSONObject(trimmed)
                val choices = root.optJSONArray("choices")
                val first = choices?.optJSONObject(0)
                val text = if (first != null) {
                    val message = first.optJSONObject("message")
                    if (message != null) {
                        extractMessageContent(message.opt("content"))
                    } else {
                        val delta = first.optJSONObject("delta")
                        extractMessageContent(delta?.opt("content"))
                    }
                } else {
                    ""
                }
                val parsedUsage = extractUsageObject(root.optJSONObject("usage"))
                val finalUsage = parsedUsage ?: estimateUsageFromChars(promptCharCount, text.length)
                ChatCompletionResult(text = text, usage = finalUsage)
            } catch (_: Throwable) {
                if (looksLikeSse) {
                    parseSseStreamWithUsage(trimmed, promptCharCount)
                } else {
                    ChatCompletionResult(
                        text = "",
                        usage = estimateUsageFromChars(promptCharCount, 0),
                    )
                }
            }
        }

        fun parseSseStream(rawSse: String): String {
            return parseSseStreamWithUsage(rawSse, 0).text
        }

        fun parseSseStreamWithUsage(rawSse: String, promptCharCount: Int = 0): ChatCompletionResult {
            val sb = StringBuilder()
            var lastUsage: TokenUsageCount? = null

            rawSse.lineSequence().forEach { line ->
                val trimmedLine = line.trim()
                if (!trimmedLine.startsWith("data:")) return@forEach
                val jsonPart = trimmedLine.removePrefix("data:").trim()
                if (jsonPart.isEmpty() || jsonPart == "[DONE]") return@forEach
                try {
                    val chunk = JSONObject(jsonPart)
                    extractUsageObject(chunk.optJSONObject("usage"))?.let { usage ->
                        lastUsage = usage
                    }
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
            val fullText = sb.toString()
            val finalUsage = lastUsage ?: estimateUsageFromChars(promptCharCount, fullText.length)
            return ChatCompletionResult(text = fullText, usage = finalUsage)
        }

        private fun extractUsageObject(usageObj: JSONObject?): TokenUsageCount? {
            if (usageObj == null) return null
            val hasPrompt = usageObj.has("prompt_tokens") && !usageObj.isNull("prompt_tokens")
            val hasCompletion = usageObj.has("completion_tokens") && !usageObj.isNull("completion_tokens")
            val hasTotal = usageObj.has("total_tokens") && !usageObj.isNull("total_tokens")
            if (!hasPrompt && !hasCompletion && !hasTotal) return null

            val prompt = usageObj.optInt("prompt_tokens", 0).coerceAtLeast(0)
            val completion = usageObj.optInt("completion_tokens", 0).coerceAtLeast(0)
            val rawTotal = usageObj.optInt("total_tokens", 0).coerceAtLeast(0)
            val total = if (rawTotal > 0) rawTotal else (prompt + completion)
            if (prompt == 0 && completion == 0 && total == 0) return null

            return TokenUsageCount(
                promptTokens = prompt,
                completionTokens = completion,
                totalTokens = total,
                isEstimated = false,
            )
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
