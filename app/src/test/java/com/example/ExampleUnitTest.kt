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
}
