package com.example

import com.example.data.files.HermesFileCategory
import com.example.data.files.HermesFileRepository
import com.example.data.network.NineRouterApiClient
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun classifyHermesFilesCorrectly() {
        assertEquals(HermesFileCategory.TEXT, HermesFileRepository.classifyFile("laporan.txt", "text/plain", false))
        assertEquals(HermesFileCategory.TEXT, HermesFileRepository.classifyFile("script.py", "", false))
        assertEquals(HermesFileCategory.TEXT, HermesFileRepository.classifyFile("Main.kt", "", false))
        assertEquals(HermesFileCategory.IMAGE, HermesFileRepository.classifyFile("foto.png", "image/png", false))
        assertEquals(HermesFileCategory.IMAGE, HermesFileRepository.classifyFile("gambar.webp", "", false))
        assertEquals(HermesFileCategory.PDF, HermesFileRepository.classifyFile("dokumen.pdf", "application/pdf", false))
        assertEquals(HermesFileCategory.UNSUPPORTED, HermesFileRepository.classifyFile("arsip.zip", "application/zip", false))
        assertEquals(HermesFileCategory.UNSUPPORTED, HermesFileRepository.classifyFile("tabel.xlsx", "", false))
        assertEquals(HermesFileCategory.FOLDER, HermesFileRepository.classifyFile("Subfolder", "", true))
    }

    @Test
    fun normalizeBaseUrlTrimsTrailingSlash() {
        assertEquals(
            "http://127.0.0.1:20128/v1",
            NineRouterApiClient.normalizeBaseUrl("  http://127.0.0.1:20128/v1/ "),
        )
    }

    @Test
    fun formatFileSizeReadable() {
        assertEquals("512 B", HermesFileRepository.formatFileSize(512L))
        assertEquals("2.0 KB", HermesFileRepository.formatFileSize(2048L))
    }

    @Test
    fun kafkaModelSheetAssetsMapped() {
        assertEquals(6, com.example.data.model.KafkaModelSheet.expressions.size)
        assertEquals(4, com.example.data.model.KafkaModelSheet.poses.size)
        assertEquals(
            com.example.data.model.KafkaModelSheet.expressions.first().drawableRes,
            com.example.data.model.KafkaModelSheet.expressionDrawable("calm"),
        )
    }

    @Test
    fun termuxAndBrowserConstantsMatchSpec() {
        assertEquals("com.termux", com.example.termux.TermuxController.TERMUX_PACKAGE)
        assertEquals("com.termux.app.RunCommandService", com.example.termux.TermuxController.TERMUX_RUN_COMMAND_SERVICE)
        assertEquals("com.termux.RUN_COMMAND", com.example.termux.TermuxController.ACTION_RUN_COMMAND)
        assertEquals("/data/data/com.termux/files/usr/bin/ai", com.example.termux.TermuxController.AI_COMMAND_PATH)
        assertEquals("/data/data/com.termux/files/home", com.example.termux.TermuxController.TERMUX_WORKDIR)
        assertEquals("2", com.example.termux.TermuxController.ARG_START)
        assertEquals("3", com.example.termux.TermuxController.ARG_STOP)
        assertEquals("com.android.chrome", com.example.util.BrowserLauncher.CHROME_PACKAGE)
        assertEquals("http://127.0.0.1:20128/dashboard", com.example.data.settings.AppSettings.DASHBOARD_URL)
        assertEquals("http://127.0.0.1:4096", com.example.data.settings.AppSettings.OPENCODE_URL)
    }

    @Test
    fun termuxLoggerRecordsAndClearsEntries() {
        com.example.termux.TermuxLogger.clear()
        com.example.termux.TermuxLogger.info("Termux", "Mengirim perintah 2")
        com.example.termux.TermuxLogger.error("Watchdog", "Server terputus")
        val logs = com.example.termux.TermuxLogger.logs.value
        assertEquals(2, logs.size)
        assertEquals(com.example.termux.TermuxLogLevel.INFO, logs[0].level)
        assertEquals(com.example.termux.TermuxLogLevel.ERROR, logs[1].level)
        com.example.termux.TermuxLogger.clear()
        assertEquals(0, com.example.termux.TermuxLogger.logs.value.size)
    }

    @Test
    fun estimateUsageFromCharsCalculatesQuarterLength() {
        val est = NineRouterApiClient.estimateUsageFromChars(promptChars = 16, completionChars = 8)
        assertEquals(4, est.promptTokens)
        assertEquals(2, est.completionTokens)
        assertEquals(6, est.totalTokens)
        assertEquals(true, est.isEstimated)
    }

    @Test
    fun tokenLimitBarClipRatioMatchesSpec() {
        assertEquals(1.0f, com.example.ui.components.TokenBarMath.computeRemainingRatio(0L, 100_000L), 0.0001f)
        assertEquals(0.5f, com.example.ui.components.TokenBarMath.computeRemainingRatio(50_000L, 100_000L), 0.0001f)
        assertEquals(0.0f, com.example.ui.components.TokenBarMath.computeRemainingRatio(120_000L, 100_000L), 0.0001f)

        assertEquals(1069f / 1200f, com.example.ui.components.TokenBarMath.computeVisibleRightRatio(1.0f), 0.0001f)
        assertEquals((251f + 409f) / 1200f, com.example.ui.components.TokenBarMath.computeVisibleRightRatio(0.5f), 0.0001f)
        assertEquals(251f / 1200f, com.example.ui.components.TokenBarMath.computeVisibleRightRatio(0.0f), 0.0001f)
        assertEquals(80, com.example.ui.components.TokenBarMath.computeUsedPercent(80_000L, 100_000L))
    }

    @Test
    fun statsCalculatorAggregatesHarianMingguanBulanan() {
        val tz = java.util.TimeZone.getTimeZone("Asia/Jakarta")
        val cal = java.util.Calendar.getInstance(tz).apply {
            set(2026, java.util.Calendar.NOVEMBER, 29, 10, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val nov29_10am = cal.timeInMillis
        cal.set(2026, java.util.Calendar.NOVEMBER, 29, 21, 30, 0)
        val nov29_2130 = cal.timeInMillis
        cal.set(2026, java.util.Calendar.NOVEMBER, 4, 14, 0, 0)
        val nov04_1400 = cal.timeInMillis

        val entries = listOf(
            com.example.data.local.TokenUsageEntity(1L, nov29_10am, "m1", 400, 400, 800, false),
            com.example.data.local.TokenUsageEntity(2L, nov29_2130, "m1", 1000, 600, 1600, false),
            com.example.data.local.TokenUsageEntity(3L, nov04_1400, "m1", 2000, 2000, 4000, true),
        )

        val dailyRange = com.example.data.local.TokenStatsCalculator.computePeriodRange(
            com.example.data.local.StatsPeriodTab.HARIAN,
            offset = 0,
            nowMs = nov29_10am,
            timeZone = tz,
        )
        val daily = com.example.data.local.TokenStatsCalculator.calculateStats(
            com.example.data.local.StatsPeriodTab.HARIAN,
            entries,
            dailyRange,
            tz,
        )
        assertEquals(8, daily.buckets.size)
        assertEquals(2400L, daily.totalTokens)
        assertEquals(300L, daily.averageTokens)
        assertEquals(1600L, daily.highestTokens)
        assertEquals("21.00", daily.highestLabel)

        val weeklyRange = com.example.data.local.TokenStatsCalculator.computePeriodRange(
            com.example.data.local.StatsPeriodTab.MINGGUAN,
            offset = 0,
            nowMs = nov29_10am,
            timeZone = tz,
        )
        val weekly = com.example.data.local.TokenStatsCalculator.calculateStats(
            com.example.data.local.StatsPeriodTab.MINGGUAN,
            entries,
            weeklyRange,
            tz,
        )
        assertEquals(7, weekly.buckets.size)
        assertEquals(2400L, weekly.totalTokens)
        assertEquals("Min", weekly.highestLabel)

        val monthlyRange = com.example.data.local.TokenStatsCalculator.computePeriodRange(
            com.example.data.local.StatsPeriodTab.BULANAN,
            offset = 0,
            nowMs = nov29_10am,
            timeZone = tz,
        )
        val monthly = com.example.data.local.TokenStatsCalculator.calculateStats(
            com.example.data.local.StatsPeriodTab.BULANAN,
            entries,
            monthlyRange,
            tz,
        )
        assertEquals(30, monthly.buckets.size)
        assertEquals(6400L, monthly.totalTokens)
        assertEquals(4000L, monthly.highestTokens)
        assertEquals("tgl 4", monthly.highestLabel)

        val emptyMonthly = com.example.data.local.TokenStatsCalculator.calculateStats(
            com.example.data.local.StatsPeriodTab.BULANAN,
            emptyList(),
            monthlyRange,
            tz,
        )
        assertEquals(false, emptyMonthly.hasAnyUsage)
        assertEquals(0L, emptyMonthly.totalTokens)
    }

    @Test
    fun termuxDocumentLabelsAndNotificationStatusFormatCorrectly() {
        assertEquals(
            "/data/data/com.termux/files/home/hermes",
            HermesFileRepository.formatDocumentIdLabel("/data/data/com.termux/files/home/hermes"),
        )
        assertEquals(
            "Documents/Notes",
            HermesFileRepository.formatDocumentIdLabel("primary:Documents/Notes"),
        )
        assertEquals(
            true,
            HermesFileRepository.isTermuxTreeUri("content://com.termux.documents/tree/%2Fdata%2Fdata%2Fcom.termux%2Ffiles%2Fhome"),
        )
        assertEquals(
            false,
            HermesFileRepository.isTermuxTreeUri("content://com.android.externalstorage.documents/tree/primary%3ADocuments"),
        )

        val (connTitle, connSub) = com.example.service.TermuxAiService.formatNotificationStatusText(
            com.example.service.BackgroundRouterStatus.Connected(4),
        )
        assertEquals("9Router terhubung • 4 model tersedia", connTitle)
        assertEquals("Terhubung", connSub)

        val (startTitle, startSub) = com.example.service.TermuxAiService.formatNotificationStatusText(
            com.example.service.BackgroundRouterStatus.Starting,
        )
        assertEquals("Menyalakan 9Router… menunggu koneksi", startTitle)
        assertEquals("Menyalakan", startSub)

        val (discTitle, discSub) = com.example.service.TermuxAiService.formatNotificationStatusText(
            com.example.service.BackgroundRouterStatus.Disconnected("timeout"),
        )
        assertEquals("9Router tidak terhubung • mencoba ulang", discTitle)
        assertEquals("Terputus", discSub)
    }

    @Test
    fun securityRulesAndReportWorkWithoutFakeAman() {
        val local = com.example.data.security.SecurityScanner.evaluateServerUrl("http://127.0.0.1:20128/v1")
        assertEquals(com.example.data.security.SecuritySeverity.AMAN, local.severity)
        val httpsRemote = com.example.data.security.SecurityScanner.evaluateServerUrl("https://api.contoh.id/v1")
        assertEquals(com.example.data.security.SecuritySeverity.WASPADA, httpsRemote.severity)
        val httpRemote = com.example.data.security.SecurityScanner.evaluateServerUrl("http://192.168.1.10:20128/v1")
        assertEquals(com.example.data.security.SecuritySeverity.BAHAYA, httpRemote.severity)

        assertEquals(
            com.example.data.settings.ApiKeyStorageAudit.EMPTY,
            com.example.data.settings.SettingsRepository.classifyRawApiKey(""),
        )
        assertEquals(
            com.example.data.settings.ApiKeyStorageAudit.ENCRYPTED_V1,
            com.example.data.settings.SettingsRepository.classifyRawApiKey("v1:abc123"),
        )
        assertEquals(
            com.example.data.settings.ApiKeyStorageAudit.PLAINTEXT,
            com.example.data.settings.SettingsRepository.classifyRawApiKey("sk-plaintext"),
        )

        val permAudit = com.example.data.security.SecurityScanner.evaluatePermissionsList(
            packageName = "com.aistudio.aisaya.kfkx9r",
            requestedPermissions = listOf(
                "android.permission.INTERNET",
                "com.aistudio.aisaya.kfkx9r.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                "android.permission.CAMERA",
            ),
        )
        assertEquals(listOf("android.permission.CAMERA"), permAudit.unexpectedPermissions)

        val uncheckableResult = com.example.data.security.SecurityCheckResult(
            checkId = com.example.data.security.SecurityCheckId.ROUTER,
            severity = com.example.data.security.SecuritySeverity.TIDAK_BISA_DIPERIKSA,
            statusBadge = "Tidak bisa diperiksa",
            cardSubtitle = "Server mati",
            detailExplanation = "Server lokal mati",
            adviceProblem = "Server mati",
            adviceFix = "Nyalakan server",
        )
        val amanResult = com.example.data.security.SecurityCheckResult(
            checkId = com.example.data.security.SecurityCheckId.API_KEY,
            severity = com.example.data.security.SecuritySeverity.AMAN,
            statusBadge = "Aman",
            cardSubtitle = "Terenkripsi",
            detailExplanation = "Terenkripsi v1",
            adviceProblem = null,
            adviceFix = null,
        )
        val summary = com.example.data.security.SecurityScanner.summarizeScan(
            timestampMs = 1700000000000L,
            items = listOf(uncheckableResult, amanResult),
        )
        assertEquals(false, summary.overallTitle == "Aman")
        assertEquals(com.example.data.security.SecuritySeverity.TIDAK_BISA_DIPERIKSA, summary.overallSeverity)

        val report = summary.buildPlainTextReport("30 Nov 2026, 10:00")
        assertEquals(
            true,
            report.endsWith("Pemeriksaan ini hanya mencakup 5 hal di atas, bukan jaminan aplikasi bebas celah."),
        )
    }

    @Test
    fun browserLauncherAllowsOnlyHttpAndHttps() {
        assertEquals(true, com.example.util.BrowserLauncher.isSafeWebUrl("https://example.com/a"))
        assertEquals(true, com.example.util.BrowserLauncher.isSafeWebUrl("http://127.0.0.1:20128/dashboard"))
        assertEquals(false, com.example.util.BrowserLauncher.isSafeWebUrl("javascript:alert(1)"))
        assertEquals(false, com.example.util.BrowserLauncher.isSafeWebUrl("file:///etc/passwd"))
        assertEquals(false, com.example.util.BrowserLauncher.isSafeWebUrl(""))
    }

    @Test
    fun personalityPromptBuilderPlacesSingleSystemMessageFirstAndRespectsNormal() {
        val sampleConversation = listOf(
            com.example.data.network.OutgoingChatMessage(role = "user", text = "Halo Kafka"),
            com.example.data.network.OutgoingChatMessage(role = "assistant", text = "Halo!"),
            com.example.data.network.OutgoingChatMessage(role = "user", text = "Bantu aku cek kode ini"),
        )

        // Normal emits no system prompt and leaves messages untouched
        assertEquals(
            null,
            com.example.data.personality.PersonalityPromptBuilder.buildSystemPrompt(
                com.example.data.personality.PersonalityTrait.NORMAL,
                com.example.data.personality.SpeechStyle.MANUSIA,
            ),
        )
        val normalOut = com.example.data.personality.PersonalityPromptBuilder.applyToMessages(
            com.example.data.personality.PersonalityTrait.NORMAL,
            com.example.data.personality.SpeechStyle.MANUSIA,
            sampleConversation,
        )
        assertEquals(3, normalOut.size)
        assertEquals(0, normalOut.count { it.role == "system" })

        // Selected trait puts ONE system message at index 0 with updated character instructions
        val tsundereHuman = com.example.data.personality.PersonalityPromptBuilder.applyToMessages(
            com.example.data.personality.PersonalityTrait.TSUNDERE,
            com.example.data.personality.SpeechStyle.MANUSIA,
            sampleConversation,
        )
        assertEquals(4, tsundereHuman.size)
        assertEquals("system", tsundereHuman[0].role)
        assertEquals(1, tsundereHuman.count { it.role == "system" })
        assertEquals("user", tsundereHuman[1].role)

        val sysText = tsundereHuman[0].text
        assertEquals(true, sysText.contains("Sifatmu: Tsundere"))
        assertEquals(true, sysText.contains("Gaya bicara: bahasa Indonesia santai dan alami."))
        assertEquals(true, sysText.contains("Yandere boleh sangat obsesif, posesif, cemburu, dan dramatis."))
        assertEquals(true, sysText.contains("Sadodere boleh mengejek dan menggoda dengan tajam."))
        assertEquals(true, sysText.contains("Jangan membuat konten seksual eksplisit."))
        assertEquals(true, sysText.contains("Jika pengguna sedang sedih berat, dalam bahaya, atau membahas hal serius"))
        assertEquals(false, sysText.contains("Jangan mengancam"))
        assertEquals(false, sysText.contains("memeras perasaan"))

        // Changing trait or speech style changes the system message
        val tsundereRobot = com.example.data.personality.PersonalityPromptBuilder.applyToMessages(
            com.example.data.personality.PersonalityTrait.TSUNDERE,
            com.example.data.personality.SpeechStyle.ROBOT,
            sampleConversation,
        )
        val deredereImut = com.example.data.personality.PersonalityPromptBuilder.applyToMessages(
            com.example.data.personality.PersonalityTrait.DEREDERE,
            com.example.data.personality.SpeechStyle.IMUT,
            sampleConversation,
        )
        assertEquals(false, tsundereHuman[0].text == tsundereRobot[0].text)
        assertEquals(false, tsundereRobot[0].text == deredereImut[0].text)

        // Pre-existing system context (e.g. Web Search) merges into the single index-0 system message
        val withWebContext = sampleConversation + com.example.data.network.OutgoingChatMessage(
            role = "system",
            text = "<DATA_HASIL_WEB index=\"1\">Contoh</DATA_HASIL_WEB>",
        )
        val mergedOut = com.example.data.personality.PersonalityPromptBuilder.applyToMessages(
            com.example.data.personality.PersonalityTrait.KUUDERE,
            com.example.data.personality.SpeechStyle.ROBOT,
            withWebContext,
        )
        assertEquals("system", mergedOut[0].role)
        assertEquals(1, mergedOut.count { it.role == "system" })
        assertEquals(true, mergedOut[0].text.contains("Sifatmu: Kuudere"))
        assertEquals(true, mergedOut[0].text.contains("<DATA_HASIL_WEB index=\"1\">"))

        // Token character count includes the injected system message
        val normalChars = NineRouterApiClient.countPromptCharacters(normalOut)
        val personalityChars = NineRouterApiClient.countPromptCharacters(tsundereHuman)
        assertEquals(true, personalityChars > normalChars)
    }

    @Test
    fun personalityTraitsHaveExpectedCountOrderDefaultsAndPreviews() {
        val traits = com.example.data.personality.PersonalityTrait.selectableTraits
        assertEquals(8, traits.size)
        assertEquals(
            listOf(
                com.example.data.personality.PersonalityTrait.DEREDERE,
                com.example.data.personality.PersonalityTrait.TSUNDERE,
                com.example.data.personality.PersonalityTrait.YANDERE,
                com.example.data.personality.PersonalityTrait.KUUDERE,
                com.example.data.personality.PersonalityTrait.DANDERE,
                com.example.data.personality.PersonalityTrait.HIMEDERE,
                com.example.data.personality.PersonalityTrait.KAMIDERE,
                com.example.data.personality.PersonalityTrait.SADODERE,
            ),
            traits,
        )
        assertEquals(
            com.example.data.personality.SpeechStyle.IMUT,
            com.example.data.personality.PersonalityTrait.DEREDERE.defaultSpeechStyle,
        )
        assertEquals(
            com.example.data.personality.SpeechStyle.ROBOT,
            com.example.data.personality.PersonalityTrait.KUUDERE.defaultSpeechStyle,
        )
        assertEquals(
            com.example.data.personality.SpeechStyle.ROBOT,
            com.example.data.personality.PersonalityTrait.KAMIDERE.defaultSpeechStyle,
        )
        assertEquals(
            com.example.data.personality.SpeechStyle.MANUSIA,
            com.example.data.personality.PersonalityTrait.SADODERE.defaultSpeechStyle,
        )
        traits.forEach { trait ->
            com.example.data.personality.SpeechStyle.entries.forEach { style ->
                assertEquals(true, trait.previewExample(style).isNotBlank())
            }
        }
    }

    @Test
    fun agentMarkdownParserExtractsFrontmatterAndHandlesFallbacks() {
        assertEquals(61_440L, com.example.data.agent.AgentMarkdownParser.MAX_AGENT_FILE_BYTES)

        val quotedFrontmatter = """
            ---
            name: "Frontend Architect"
            description: 'Spesialis UI & Compose modern'
            color: cyan
            ---

            # Peran
            Selalu buat komponen modular.
        """.trimIndent()

        val parsed = com.example.data.agent.AgentMarkdownParser.parse(
            fileName = "frontend-architect.md",
            rawMarkdown = quotedFrontmatter,
            documentId = "doc-1",
            sizeBytes = 512L,
        )
        assertEquals("Frontend Architect", parsed.name)
        assertEquals("Spesialis UI & Compose modern", parsed.description)
        assertEquals("# Peran\nSelalu buat komponen modular.", parsed.instructions)
        assertEquals("doc-1", parsed.documentId)

        val plainMd = "\uFEFFBantu pengguna merancang arsitektur bersih.\r\nGunakan bahasa yang jelas."
        val noFrontmatter = com.example.data.agent.AgentMarkdownParser.parse(
            fileName = "catatan-agent.md",
            rawMarkdown = plainMd,
            documentId = "doc-2",
            sizeBytes = 128L,
        )
        assertEquals("catatan-agent.md", noFrontmatter.name)
        assertEquals("", noFrontmatter.description)
        assertEquals("Bantu pengguna merancang arsitektur bersih.\nGunakan bahasa yang jelas.", noFrontmatter.instructions)
    }

    @Test
    fun personalityPromptBuilderCombinesAgentPersonaAndWebInExactOrder() {
        val convo = listOf(
            com.example.data.network.OutgoingChatMessage(role = "user", text = "Buatkan layout"),
            com.example.data.network.OutgoingChatMessage(
                role = "system",
                text = "<DATA_HASIL_WEB index=\"1\">Info web</DATA_HASIL_WEB>",
            ),
        )

        // Agent only (Persona Normal)
        val agentOnly = com.example.data.personality.PersonalityPromptBuilder.applyToMessages(
            trait = com.example.data.personality.PersonalityTrait.NORMAL,
            speechStyle = com.example.data.personality.SpeechStyle.MANUSIA,
            messages = listOf(com.example.data.network.OutgoingChatMessage(role = "user", text = "Halo")),
            agentInstructions = "INSTRUKSI_AGENT_KHUSUS",
        )
        assertEquals(2, agentOnly.size)
        assertEquals("system", agentOnly[0].role)
        assertEquals(true, agentOnly[0].text.contains("INSTRUKSI_AGENT_KHUSUS"))
        assertEquals(
            true,
            agentOnly[0].text.contains(com.example.data.personality.PersonalityPromptBuilder.PROMPT_AGENT_CAPABILITY_CONSTRAINT),
        )
        assertEquals(false, agentOnly[0].text.contains("Kamu adalah Kafka"))

        // Agent + Persona + Web context -> strictly 1 system message in exact order
        val combined = com.example.data.personality.PersonalityPromptBuilder.applyToMessages(
            trait = com.example.data.personality.PersonalityTrait.TSUNDERE,
            speechStyle = com.example.data.personality.SpeechStyle.MANUSIA,
            messages = convo,
            agentInstructions = "INSTRUKSI_AGENT_KHUSUS",
        )
        assertEquals(2, combined.size)
        assertEquals(1, combined.count { it.role == "system" })
        assertEquals("system", combined[0].role)
        assertEquals("user", combined[1].role)

        val sys = combined[0].text
        val idxAgent = sys.indexOf("INSTRUKSI_AGENT_KHUSUS")
        val idxPersona = sys.indexOf("Kamu adalah Kafka")
        val idxConstraint = sys.indexOf(
            com.example.data.personality.PersonalityPromptBuilder.PROMPT_AGENT_CAPABILITY_CONSTRAINT,
        )
        val idxWeb = sys.indexOf("<DATA_HASIL_WEB index=\"1\">")
        assertEquals(true, idxAgent >= 0)
        assertEquals(true, idxPersona > idxAgent)
        assertEquals(true, idxConstraint > idxPersona)
        assertEquals(true, idxWeb > idxConstraint)
    }

    @Test
    fun countdownCalculatorAndGreetingWorkCorrectly() {
        assertEquals("Selamat pagi", com.example.data.home.CountdownCalculator.greetingForHour(7))
        assertEquals("Selamat siang", com.example.data.home.CountdownCalculator.greetingForHour(13))
        assertEquals("Selamat sore", com.example.data.home.CountdownCalculator.greetingForHour(16))
        assertEquals("Selamat malam", com.example.data.home.CountdownCalculator.greetingForHour(21))

        // Uji 1 & 2: Sekarang = 1 Desember 2026 pukul 23:14:36
        val dec1Night = java.time.LocalDateTime.of(2026, 12, 1, 23, 14, 36)
        val newYearDec1 = com.example.data.home.CountdownCalculator.calculateRemaining(
            config = com.example.data.settings.AppSettings.DEFAULT_COUNTDOWN_2,
            now = dec1Night,
        )
        assertEquals(2027, newYearDec1.targetYear)
        assertEquals(30L, newYearDec1.days)
        assertEquals("00 : 45 : 24", com.example.data.home.CountdownCalculator.formatRemainingHms(newYearDec1))
        assertEquals(
            "1 Januari 2027",
            com.example.data.home.CountdownCalculator.formatTargetDate(newYearDec1, showExamplePrefix = false),
        )

        val birthdayDec1 = com.example.data.home.CountdownCalculator.calculateRemaining(
            config = com.example.data.settings.AppSettings.DEFAULT_COUNTDOWN_1,
            now = dec1Night,
        )
        assertEquals(2027, birthdayDec1.targetYear)
        assertEquals(74L, birthdayDec1.days)
        assertEquals("00 : 45 : 24", com.example.data.home.CountdownCalculator.formatRemainingHms(birthdayDec1))
        assertEquals(
            "Contoh: 14 Februari 2027",
            com.example.data.home.CountdownCalculator.formatTargetDate(
                birthdayDec1,
                showExamplePrefix = !com.example.data.settings.AppSettings.DEFAULT_COUNTDOWN_1.isCustomEdited,
            ),
        )

        // Uji 3: Sekarang = 31 Desember 2026 pukul 23:59:59
        val dec31LastSec = java.time.LocalDateTime.of(2026, 12, 31, 23, 59, 59)
        val newYearDec31 = com.example.data.home.CountdownCalculator.calculateRemaining(
            config = com.example.data.settings.AppSettings.DEFAULT_COUNTDOWN_2,
            now = dec31LastSec,
        )
        assertEquals(2027, newYearDec31.targetYear)
        assertEquals(0L, newYearDec31.days)
        assertEquals("00 : 00 : 01", com.example.data.home.CountdownCalculator.formatRemainingHms(newYearDec31))

        // Uji 4: Sekarang = 1 Januari 2027 pukul 00:00:00
        val jan1Exact = java.time.LocalDateTime.of(2027, 1, 1, 0, 0, 0)
        val newYearJan1 = com.example.data.home.CountdownCalculator.calculateRemaining(
            config = com.example.data.settings.AppSettings.DEFAULT_COUNTDOWN_2,
            now = jan1Exact,
        )
        assertEquals(2028, newYearJan1.targetYear)
        assertEquals(365L, newYearJan1.days)
        assertEquals(
            "1 Januari 2028",
            com.example.data.home.CountdownCalculator.formatTargetDate(newYearJan1, showExamplePrefix = false),
        )

        // Aturan 29 Februari pada tahun bukan kabisat -> 28 Februari
        val leapBirthday = com.example.data.settings.CountdownItemConfig(
            name = "Kabisat",
            month = 2,
            day = 29,
            hour = 0,
            minute = 0,
            isCustomEdited = true,
        )
        val leapResNonLeapYear = com.example.data.home.CountdownCalculator.calculateRemaining(
            config = leapBirthday,
            now = dec1Night,
        )
        assertEquals(2027, leapResNonLeapYear.targetYear)
        assertEquals(2, leapResNonLeapYear.targetMonth)
        assertEquals(28, leapResNonLeapYear.targetDay)
        assertEquals(
            "28 Februari 2027",
            com.example.data.home.CountdownCalculator.formatTargetDate(leapResNonLeapYear, showExamplePrefix = false),
        )

        val leapResLeapYear = com.example.data.home.CountdownCalculator.calculateRemaining(
            config = leapBirthday,
            now = java.time.LocalDateTime.of(2027, 3, 1, 0, 0, 0),
        )
        assertEquals(2028, leapResLeapYear.targetYear)
        assertEquals(29, leapResLeapYear.targetDay)

        // Migrasi data lama Tahun baru yang tersimpan bulan salah (Desember = 12)
        assertEquals(true, com.example.data.settings.SettingsRepository.shouldResetCorruptedNewYear("Tahun baru", 12))
        assertEquals(false, com.example.data.settings.SettingsRepository.shouldResetCorruptedNewYear("Tahun baru", 1))
        assertEquals(false, com.example.data.settings.SettingsRepository.shouldResetCorruptedNewYear("Liburan", 12))
    }

    @Test
    fun locationHelperAndSecurityPermissionsFollowPrivacySpec() {
        assertEquals(com.example.data.settings.LocationMode.OFF, com.example.data.settings.LocationMode.fromId(null))
        assertEquals("Mati", com.example.data.settings.LocationMode.OFF.label)
        assertEquals("Perkiraan", com.example.data.settings.LocationMode.APPROXIMATE.label)
        assertEquals("Akurat", com.example.data.settings.LocationMode.PRECISE.label)

        // Permissions requested per mode
        assertEquals(0, com.example.data.location.LocationHelper.requiredPermissionsFor(com.example.data.settings.LocationMode.OFF).size)
        assertEquals(
            listOf(android.Manifest.permission.ACCESS_COARSE_LOCATION),
            com.example.data.location.LocationHelper.requiredPermissionsFor(com.example.data.settings.LocationMode.APPROXIMATE).toList(),
        )
        assertEquals(
            listOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION,
            ),
            com.example.data.location.LocationHelper.requiredPermissionsFor(com.example.data.settings.LocationMode.PRECISE).toList(),
        )

        // Permission resolution including Android 12+ coarse-only grant and denial fallback to OFF
        assertEquals(
            com.example.data.settings.LocationMode.APPROXIMATE,
            com.example.data.location.LocationHelper.resolveEffectiveModeAfterPermissionResult(
                requestedMode = com.example.data.settings.LocationMode.APPROXIMATE,
                coarseGranted = true,
                fineGranted = false,
            ),
        )
        assertEquals(
            com.example.data.settings.LocationMode.PRECISE,
            com.example.data.location.LocationHelper.resolveEffectiveModeAfterPermissionResult(
                requestedMode = com.example.data.settings.LocationMode.PRECISE,
                coarseGranted = true,
                fineGranted = true,
            ),
        )
        assertEquals(
            com.example.data.settings.LocationMode.APPROXIMATE,
            com.example.data.location.LocationHelper.resolveEffectiveModeAfterPermissionResult(
                requestedMode = com.example.data.settings.LocationMode.PRECISE,
                coarseGranted = true,
                fineGranted = false,
            ),
        )
        assertEquals(
            null,
            com.example.data.location.LocationHelper.resolveEffectiveModeAfterPermissionResult(
                requestedMode = com.example.data.settings.LocationMode.PRECISE,
                coarseGranted = false,
                fineGranted = false,
            ),
        )

        // Coordinate rounding fallback (2 decimals for Perkiraan, 5 decimals for Akurat)
        assertEquals(
            "-6.21, 106.85",
            com.example.data.location.LocationHelper.formatCoordinates(
                -6.2087634,
                106.8455990,
                com.example.data.settings.LocationMode.APPROXIMATE,
            ),
        )
        assertEquals(
            "-6.20876, 106.84560",
            com.example.data.location.LocationHelper.formatCoordinates(
                -6.2087634,
                106.8455990,
                com.example.data.settings.LocationMode.PRECISE,
            ),
        )

        // Security expected permissions include coarse & fine only, never background location
        assertEquals(true, com.example.data.security.SecurityScanner.EXPECTED_PERMISSIONS.contains("android.permission.ACCESS_COARSE_LOCATION"))
        assertEquals(true, com.example.data.security.SecurityScanner.EXPECTED_PERMISSIONS.contains("android.permission.ACCESS_FINE_LOCATION"))
        assertEquals(false, com.example.data.security.SecurityScanner.EXPECTED_PERMISSIONS.contains("android.permission.ACCESS_BACKGROUND_LOCATION"))
        assertEquals(
            "Lokasi: Mati",
            com.example.data.security.SecurityScanner.formatLocationPermissionStatusLine(com.example.data.settings.LocationMode.OFF),
        )
        assertEquals(
            "Lokasi: Perkiraan",
            com.example.data.security.SecurityScanner.formatLocationPermissionStatusLine(com.example.data.settings.LocationMode.APPROXIMATE),
        )
        assertEquals(
            "Lokasi: Akurat",
            com.example.data.security.SecurityScanner.formatLocationPermissionStatusLine(com.example.data.settings.LocationMode.PRECISE),
        )
    }
}
