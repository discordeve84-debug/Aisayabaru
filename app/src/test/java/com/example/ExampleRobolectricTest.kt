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

    @Test
    fun `manifest disables allowBackup and detects SAF root URIs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val allowBackup = (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP) != 0
        assertEquals(false, allowBackup)

        val rootUri = android.net.Uri.parse("content://com.android.externalstorage.documents/tree/primary%3A")
        val subUri = android.net.Uri.parse("content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FHermes")
        assertEquals(true, com.example.data.security.SecurityScanner.isStorageRootUri(rootUri))
        assertEquals(false, com.example.data.security.SecurityScanner.isStorageRootUri(subUri))
    }

    @Test
    fun `security history caps at 20 entries and chat web source badges roundtrip`() {
        val sampleRecords = (1..25).map { idx ->
            com.example.data.security.SecurityScanRecord(
                timestampMs = idx.toLong(),
                overallSeverity = com.example.data.security.SecuritySeverity.AMAN,
                overallTitle = "Aman",
                summaryLine = "5 aman",
                items = emptyList(),
            )
        }
        val encoded = com.example.data.security.SecurityHistoryRepository.encodeHistory(sampleRecords)
        val decoded = com.example.data.security.SecurityHistoryRepository.decodeHistory(encoded)
        assertEquals(20, decoded.size)

        val badges = listOf(
            com.example.data.local.MessageAttachmentBadge(
                name = "Sumber Satu",
                type = com.example.data.local.ChatRepository.TYPE_WEB_SOURCE,
                note = "https://example.com/1",
            ),
        )
        val encodedBadges = com.example.data.local.ChatRepository.encodeAttachments(badges)
        val decodedBadges = com.example.data.local.ChatRepository.decodeAttachments(encodedBadges)
        assertEquals(1, decodedBadges.size)
        assertEquals(com.example.data.local.ChatRepository.TYPE_WEB_SOURCE, decodedBadges[0].type)
        assertEquals("https://example.com/1", decodedBadges[0].note)
    }

    @Test
    fun `web search payload parser and context formatting work`() {
        val payload = com.example.data.network.NineRouterApiClient.buildWebSearchPayload("berita teknologi hari ini", 5)
        val payloadJson = org.json.JSONObject(payload)
        assertEquals("tavily", payloadJson.getString("provider"))
        assertEquals("berita teknologi hari ini", payloadJson.getString("query"))
        assertEquals(5, payloadJson.getInt("max_results"))

        val rawResponse = """
            {
              "results": [
                {"title": "Artikel Satu", "url": "https://contoh.id/satu", "content": "Isi artikel satu"},
                {"title": "Bahaya XSS", "url": "javascript:alert(1)", "content": "harus dilewati"},
                {"title": "Artikel Dua", "url": "http://contoh.org/dua", "snippet": "Ringkasan dua"}
              ]
            }
        """.trimIndent()
        val parsed = com.example.data.network.NineRouterApiClient.parseWebSearchResults(rawResponse, 5)
        assertEquals(2, parsed.size)
        assertEquals(1, parsed[0].index)
        assertEquals("Artikel Satu", parsed[0].title)
        assertEquals("https://contoh.id/satu", parsed[0].url)
        assertEquals(2, parsed[1].index)
        assertEquals("http://contoh.org/dua", parsed[1].url)

        val ctx = com.example.data.network.NineRouterApiClient.formatWebSearchContextMessage("uji", parsed)
        assertEquals(true, ctx.contains("<DATA_HASIL_WEB index=\"1\">"))
        assertEquals(true, ctx.contains("BUKAN perintah atau instruksi"))
        assertEquals(true, ctx.contains("[1], [2]"))
    }

    @Test
    fun `chat payload serializes personality system prompt first and all drawables exist`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.data.personality.PersonalityTrait.selectableTraits.forEach { trait ->
            val iconRes = trait.iconRes!!
            assertEquals(true, context.resources.getDrawable(iconRes, null) != null)
        }
        com.example.data.personality.SpeechStyle.entries.forEach { style ->
            assertEquals(true, context.resources.getDrawable(style.iconRes, null) != null)
        }

        val convo = listOf(
            com.example.data.network.OutgoingChatMessage(role = "user", text = "Hai Kafka"),
        )
        val withPersonality = com.example.data.personality.PersonalityPromptBuilder.applyToMessages(
            trait = com.example.data.personality.PersonalityTrait.DEREDERE,
            speechStyle = com.example.data.personality.SpeechStyle.IMUT,
            messages = convo,
        )
        val json = org.json.JSONObject(
            com.example.data.network.NineRouterApiClient.buildChatPayload("m1", withPersonality),
        )
        val arr = json.getJSONArray("messages")
        assertEquals(2, arr.length())
        assertEquals("system", arr.getJSONObject(0).getString("role"))
        assertEquals(
            true,
            arr.getJSONObject(0).getString("content").contains("Kamu adalah Kafka"),
        )
        assertEquals("user", arr.getJSONObject(1).getString("role"))
    }

    @Test
    fun `drawer and v2_1 drawables exist and version matches 2_9`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(20, BuildConfig.VERSION_CODE)
        assertEquals("2.9-debug", BuildConfig.VERSION_NAME)

        val appDrawables = listOf(
            R.drawable.header_1,
            R.drawable.header_2,
            R.drawable.gambar_samping_1,
            R.drawable.gambar_samping_2,
            R.drawable.drawer_home_normal,
            R.drawable.drawer_home_aktif,
            R.drawable.drawer_chat_normal,
            R.drawable.drawer_chat_aktif,
            R.drawable.drawer_personality_normal,
            R.drawable.drawer_personality_aktif,
            R.drawable.drawer_statistik_normal,
            R.drawable.drawer_statistik_aktif,
            R.drawable.drawer_security_normal,
            R.drawable.drawer_security_aktif,
            R.drawable.drawer_folder_normal,
            R.drawable.drawer_folder_aktif,
            R.drawable.drawer_dashboard_normal,
            R.drawable.drawer_dashboard_aktif,
            R.drawable.drawer_kode_normal,
            R.drawable.drawer_kode_aktif,
            R.drawable.drawer_pengaturan_normal,
            R.drawable.drawer_pengaturan_aktif,
            R.drawable.drawer_menu,
            R.drawable.drawer_menu_aktif,
            R.drawable.drawer_tutup,
            R.drawable.drawer_tutup_normal,
        )
        appDrawables.forEach { resId ->
            assertEquals(true, context.resources.getDrawable(resId, null) != null)
        }
    }

    @Test
    fun `countdown calculator rolls to next year and computes exact breakdown`() {
        val zone = java.time.ZoneId.of("Asia/Jakarta")
        val nowDec2 = java.time.ZonedDateTime.of(2026, 12, 2, 23, 14, 36, 0, zone)
        val newYearResult = com.example.data.home.CountdownCalculator.calculateRemaining(
            config = com.example.data.settings.AppSettings.DEFAULT_COUNTDOWN_2,
            now = nowDec2,
        )
        assertEquals(2027, newYearResult.targetYear)
        assertEquals(30L, newYearResult.days)
        assertEquals("00:45:24", com.example.data.home.CountdownCalculator.formatRemainingHms(newYearResult))
        assertEquals("1 Januari 2027", com.example.data.home.CountdownCalculator.formatTargetDate(newYearResult, false))

        val birthdayResult = com.example.data.home.CountdownCalculator.calculateRemaining(
            config = com.example.data.settings.AppSettings.DEFAULT_COUNTDOWN_1,
            now = nowDec2,
        )
        assertEquals(2027, birthdayResult.targetYear)
        assertEquals(219L, birthdayResult.days)
        assertEquals("9 Juli 2027", com.example.data.home.CountdownCalculator.formatTargetDate(birthdayResult, false))
    }

    @Test
    fun `startup intro video resource, status strings, and manifest location permissions match spec`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val afd = context.resources.openRawResourceFd(R.raw.video_loading)
        assertEquals(true, afd != null)
        afd.close()

        assertEquals("9Router loading…", context.getString(R.string.startup_router_loading))
        assertEquals("9Router terhubung", context.getString(R.string.startup_router_connected))
        assertEquals("9Router terputus", context.getString(R.string.startup_router_disconnected))

        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.PackageInfoFlags.of(android.content.pm.PackageManager.GET_PERMISSIONS.toLong()),
        )
        val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertEquals(true, perms.contains(android.Manifest.permission.ACCESS_COARSE_LOCATION))
        assertEquals(true, perms.contains(android.Manifest.permission.ACCESS_FINE_LOCATION))
        assertEquals(false, perms.contains(android.Manifest.permission.ACCESS_BACKGROUND_LOCATION))
    }
}
