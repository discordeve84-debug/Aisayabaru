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
    fun `drawer asset exists and version matches 3_7_6`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(29, BuildConfig.VERSION_CODE)
        assertEquals("3.7.6-debug", BuildConfig.VERSION_NAME)

        val appDrawables = listOf(
            R.drawable.header_1,
            R.drawable.header_2,
            R.drawable.gambar_samping_1,
            R.drawable.gambar_samping_2,
            R.drawable.latar_halaman,
        )
        appDrawables.forEach { resId ->
            assertEquals(true, context.resources.getDrawable(resId, null) != null)
        }

        val menuAssets = context.assets.list("menu")?.toSet().orEmpty()
        assertEquals(true, menuAssets.contains("navigation_drawer.html"))
        val drawerHtml = context.assets.open("menu/navigation_drawer.html").bufferedReader().use { it.readText() }
        assertEquals(true, drawerHtml.contains("AI Saya 3.7.3 - Navigation Drawer"))
        assertEquals(true, drawerHtml.contains("touch-action:none"))
        assertEquals(true, drawerHtml.contains(".scroll{flex:1 1 0;min-height:0;overflow:hidden"))
        assertEquals(true, drawerHtml.contains("top:-7vh"))
        assertEquals(true, drawerHtml.contains("data:image/webp;base64"))
        assertEquals(true, drawerHtml.contains("Android.onMenuSelected"))
        assertEquals(true, drawerHtml.contains("Android.closeDrawer"))
        assertEquals(true, drawerHtml.contains("Drawer.setToken") || drawerHtml.contains("setToken:function"))
        assertEquals(true, drawerHtml.contains("setActiveMenu"))
        assertEquals(true, drawerHtml.contains("setSafeInsets"))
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

    @Test
    fun `drawer webview cache clears once on version change and persists new version`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val webView = android.webkit.WebView(context)
        context.getSharedPreferences("drawer_webview_cache_prefs", Context.MODE_PRIVATE).edit().clear().commit()

        val firstClear = com.example.ui.components.DrawerWebViewCacheManager.clearCacheIfVersionChanged(
            context = context,
            webView = webView,
            currentVersionName = "3.7.1-debug",
        )
        assertEquals(true, firstClear)
        assertEquals("3.7.1-debug", com.example.ui.components.DrawerWebViewCacheManager.getLastCachedVersion(context))

        val sameVersionClear = com.example.ui.components.DrawerWebViewCacheManager.clearCacheIfVersionChanged(
            context = context,
            webView = webView,
            currentVersionName = "3.7.1-debug",
        )
        assertEquals(false, sameVersionClear)

        val upgradeClear = com.example.ui.components.DrawerWebViewCacheManager.clearCacheIfVersionChanged(
            context = context,
            webView = webView,
            currentVersionName = BuildConfig.VERSION_NAME,
        )
        assertEquals(true, upgradeClear)
        assertEquals("3.7.6-debug", com.example.ui.components.DrawerWebViewCacheManager.getLastCachedVersion(context))

        val postUpgradeClear = com.example.ui.components.DrawerWebViewCacheManager.clearCacheIfVersionChanged(
            context = context,
            webView = webView,
            currentVersionName = BuildConfig.VERSION_NAME,
        )
        assertEquals(false, postUpgradeClear)
        webView.destroy()
    }

    @Test
    fun `v371 assets, stream payload, outcome json, and crash reporter work cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // HTML assets exist in assets/menu/
        val assetFiles = context.assets.list("menu")?.toSet().orEmpty()
        assertEquals(true, assetFiles.contains("navigation_drawer.html"))
        assertEquals(true, assetFiles.contains("security.html"))
        assertEquals(true, assetFiles.contains("statistik_token.html"))

        // Streaming chat payload requests stream_options.include_usage = true
        val convo = listOf(com.example.data.network.OutgoingChatMessage(role = "user", text = "Hai"))
        val streamJson = org.json.JSONObject(
            com.example.data.network.NineRouterApiClient.buildChatPayload("m1", convo, stream = true),
        )
        assertEquals(true, streamJson.getBoolean("stream"))
        assertEquals(true, streamJson.getJSONObject("stream_options").getBoolean("include_usage"))

        // SecurityCategoryOutcome omits saran when status == "aman"
        val amanOutcome = com.example.data.security.SecurityCategoryOutcome(
            key = com.example.data.security.SecurityCategoryKey.KUNCI,
            status = "aman",
            temuan = listOf("Terenkripsi"),
            saran = "Seharusnya dikosongkan",
        ).toJsonObject()
        assertEquals("aman", amanOutcome.getString("status"))
        assertEquals("", amanOutcome.getString("saran"))

        // AppCrashReporter stores masked crash message and retrieves recent 24h entries
        com.example.util.AppCrashReporter.clear(context)
        val nowMs = System.currentTimeMillis()
        com.example.util.AppCrashReporter.recordExceptionSync(
            context = context,
            throwable = IllegalStateException("Gagal memakai sk-testsecret987654wxyz"),
            threadName = "main",
            nowMs = nowMs,
        )
        val crashes = com.example.util.AppCrashReporter.getRecentCrashes24h(context, nowMs)
        assertEquals(1, crashes.size)
        assertEquals(false, crashes[0].message.contains("testsecret987654"))
        assertEquals(true, crashes[0].message.contains("sk-…wxyz"))
        com.example.util.AppCrashReporter.clear(context)
    }

    @Test
    fun `roleplay modes, prompts, drawer wiring, and repository persistence work cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Three modes match spec and drawables exist
        assertEquals(3, com.example.data.roleplay.RoleplayMode.entries.size)
        com.example.data.roleplay.RoleplayMode.entries.forEach { mode ->
            assertEquals(3, mode.tags.size)
            assertEquals(true, mode.description.isNotBlank())
            assertEquals(true, mode.openingMessage.isNotBlank())
            assertEquals(true, context.resources.getDrawable(mode.artworkRes, null) != null)
            mode.chatAvatarRes?.let { resId ->
                assertEquals(true, context.resources.getDrawable(resId, null) != null)
            }
            mode.chatBackgroundRes?.let { resId ->
                assertEquals(true, context.resources.getDrawable(resId, null) != null)
            }
        }
        assertEquals(true, com.example.data.roleplay.RoleplayMode.AKADEMI.chatAvatarRes != null)
        assertEquals(true, com.example.data.roleplay.RoleplayMode.AKADEMI.chatBackgroundRes != null)
        assertEquals(true, com.example.data.roleplay.RoleplayMode.SUCCUBUS.chatAvatarRes != null)
        assertEquals(true, com.example.data.roleplay.RoleplayMode.SUCCUBUS.chatBackgroundRes != null)
        assertEquals(true, com.example.data.roleplay.RoleplayMode.PUTRI_KERAJAAN.chatAvatarRes != null)
        assertEquals(true, com.example.data.roleplay.RoleplayMode.PUTRI_KERAJAAN.chatBackgroundRes != null)
        assertEquals("Akademi", com.example.data.roleplay.RoleplayMode.AKADEMI.title)
        assertEquals("Succubus", com.example.data.roleplay.RoleplayMode.SUCCUBUS.title)
        assertEquals("Putri Kerajaan", com.example.data.roleplay.RoleplayMode.PUTRI_KERAJAAN.title)

        // System prompt placed at index 0 with mode context
        val convo = listOf(
            com.example.data.network.OutgoingChatMessage(role = "user", text = "Halo Putri"),
        )
        val built = com.example.data.roleplay.RoleplayPromptBuilder.applyToMessages(
            mode = com.example.data.roleplay.RoleplayMode.PUTRI_KERAJAAN,
            history = convo,
        )
        assertEquals(2, built.size)
        assertEquals("system", built[0].role)
        assertEquals(true, built[0].text.contains("Putri Kerajaan"))
        assertEquals(true, built[0].text.contains("Kafka"))
        assertEquals("user", built[1].role)

        // Drawer & navigation wiring
        assertEquals(
            com.example.ui.components.DrawerDestination.ROLEPLAY,
            com.example.ui.components.DrawerDestination.fromMenuId("roleplay"),
        )
        assertEquals(
            "roleplay",
            com.example.ui.components.DrawerDestination.activeMenuIdForRoute(Routes.ROLEPLAY),
        )
        assertEquals(
            Routes.ROLEPLAY,
            com.example.ui.components.DrawerLayoutConfig.routeForDestination(
                com.example.ui.components.DrawerDestination.ROLEPLAY,
            ),
        )
        assertEquals(
            com.example.data.settings.LastUsedMenu.ROLEPLAY,
            com.example.data.settings.LastUsedMenu.fromId("roleplay"),
        )
        val drawerHtml = context.assets.open("menu/navigation_drawer.html").bufferedReader().use { it.readText() }
        assertEquals(true, drawerHtml.contains("id:'roleplay'"))
        assertEquals(true, drawerHtml.contains("label:'Roleplay'"))

        // Room persistence + reset per mode
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.local.AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        try {
            val repo = com.example.data.local.RoleplayRepository(db.roleplayDao())
            kotlinx.coroutines.runBlocking {
                repo.ensureInitialized(com.example.data.roleplay.RoleplayMode.AKADEMI)
                val initial = repo.getMessages(com.example.data.roleplay.RoleplayMode.AKADEMI)
                assertEquals(1, initial.size)
                assertEquals("assistant", initial[0].role)

                repo.addMessage(com.example.data.roleplay.RoleplayMode.AKADEMI, "user", "Aku di sini.")
                val afterAdd = repo.getMessages(com.example.data.roleplay.RoleplayMode.AKADEMI)
                assertEquals(2, afterAdd.size)

                repo.resetMode(com.example.data.roleplay.RoleplayMode.AKADEMI)
                val afterReset = repo.getMessages(com.example.data.roleplay.RoleplayMode.AKADEMI)
                assertEquals(1, afterReset.size)
                assertEquals(
                    com.example.data.roleplay.RoleplayMode.AKADEMI.openingMessage,
                    afterReset[0].content,
                )
            }
        } finally {
            db.close()
        }
    }
}
