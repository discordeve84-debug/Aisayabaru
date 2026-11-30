package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        val notifTitle = context.getString(R.string.notification_title_active)
        assertEquals("kafka", appName)
        assertEquals("kafka aktif", notifTitle)
    }

    @Test
    fun `termux initial uri targets com termux documents provider`() {
        val uri = com.example.data.files.HermesFileRepository.buildTermuxInitialUri(
            com.example.data.files.HermesFileRepository.TERMUX_HERMES_PATH,
        )
        assertEquals("content", uri.scheme)
        assertEquals("com.termux.documents", uri.authority)
        assertEquals(
            com.example.data.files.HermesFileRepository.TERMUX_HERMES_PATH,
            android.provider.DocumentsContract.getDocumentId(uri),
        )
    }

    @Test
    fun `parse chat completion extracts JSON and SSE usage and falls back to estimate`() {
        val jsonWithUsage = """
            {
              "choices": [{"message": {"role": "assistant", "content": "Halo dunia"}}],
              "usage": {"prompt_tokens": 120, "completion_tokens": 45, "total_tokens": 165}
            }
        """.trimIndent()
        val parsed = com.example.data.network.NineRouterApiClient.parseChatCompletionWithUsage(
            jsonWithUsage,
            "application/json",
            40,
        )
        assertEquals("Halo dunia", parsed.text)
        assertEquals(120, parsed.usage.promptTokens)
        assertEquals(45, parsed.usage.completionTokens)
        assertEquals(165, parsed.usage.totalTokens)
        assertEquals(false, parsed.usage.isEstimated)

        val sseWithFinalUsage = """
            data: {"choices":[{"delta":{"content":"Selamat "}}]}
            data: {"choices":[{"delta":{"content":"pagi"}}]}
            data: {"choices":[],"usage":{"prompt_tokens":80,"completion_tokens":20,"total_tokens":100}}
            data: [DONE]
        """.trimIndent()
        val sseParsed = com.example.data.network.NineRouterApiClient.parseChatCompletionWithUsage(
            sseWithFinalUsage,
            "text/event-stream",
            12,
        )
        assertEquals("Selamat pagi", sseParsed.text)
        assertEquals(80, sseParsed.usage.promptTokens)
        assertEquals(20, sseParsed.usage.completionTokens)
        assertEquals(100, sseParsed.usage.totalTokens)
        assertEquals(false, sseParsed.usage.isEstimated)

        val jsonWithoutUsage = """
            {
              "choices": [{"message": {"role": "assistant", "content": "12345678"}}]
            }
        """.trimIndent()
        val estParsed = com.example.data.network.NineRouterApiClient.parseChatCompletionWithUsage(
            jsonWithoutUsage,
            "application/json",
            16,
        )
        assertEquals("12345678", estParsed.text)
        assertEquals(4, estParsed.usage.promptTokens)
        assertEquals(2, estParsed.usage.completionTokens)
        assertEquals(6, estParsed.usage.totalTokens)
        assertEquals(true, estParsed.usage.isEstimated)
    }
}
