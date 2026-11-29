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
}
