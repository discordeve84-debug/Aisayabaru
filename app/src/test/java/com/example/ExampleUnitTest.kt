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
}
