package com.example.data.security

enum class SecuritySeverity(val label: String) {
    AMAN("Aman"),
    WASPADA("Waspada"),
    BAHAYA("Bahaya"),
    TIDAK_BISA_DIPERIKSA("Tidak bisa diperiksa"),
}

enum class ScanCardStatus(val label: String) {
    WAITING("Menunggu"),
    CHECKING("Memeriksa"),
    DONE("Selesai"),
}

enum class SecurityScreenPhase {
    READY,
    SCANNING,
    RESULT,
}

enum class SecurityCheckId(
    val id: String,
    val title: String,
    val defaultSubtitle: String,
) {
    ROUTER("router", "Koneksi 9Router", "Alamat dan enkripsi"),
    API_KEY("apikey", "API key", "Cara penyimpanan"),
    PERMISSIONS("permissions", "Izin aplikasi", "Akses yang diminta"),
    HERMES_FOLDER("hermes", "Folder Hermes", "Akses file"),
    APP_CODE("code", "Kode aplikasi", "Mode debug dan cadangan data"),
}

data class SecurityCheckResult(
    val checkId: SecurityCheckId,
    val severity: SecuritySeverity,
    val statusBadge: String,
    val cardSubtitle: String,
    val detailExplanation: String,
    val adviceProblem: String?,
    val adviceFix: String?,
)

data class SecurityScanRecord(
    val timestampMs: Long,
    val overallSeverity: SecuritySeverity,
    val overallTitle: String,
    val summaryLine: String,
    val items: List<SecurityCheckResult>,
) {
    fun buildPlainTextReport(formattedDate: String): String = buildString {
        appendLine("=== Laporan Keamanan kafka ===")
        appendLine("Waktu pindai : $formattedDate")
        appendLine("Status akhir : $overallTitle ($summaryLine)")
        appendLine()
        items.forEachIndexed { idx, item ->
            appendLine("${idx + 1}. ${item.checkId.title} — ${item.statusBadge}")
            appendLine("   Ringkasan : ${item.cardSubtitle}")
            appendLine("   Detail    : ${item.detailExplanation}")
            if (!item.adviceFix.isNullOrBlank()) {
                appendLine("   Saran     : ${item.adviceFix}")
            }
            appendLine()
        }
        append(SECURITY_REPORT_DISCLAIMER)
    }

    companion object {
        const val SECURITY_REPORT_DISCLAIMER =
            "Pemeriksaan ini hanya mencakup 5 hal di atas, bukan jaminan aplikasi bebas celah."
    }
}

data class SecurityUiState(
    val phase: SecurityScreenPhase = SecurityScreenPhase.READY,
    val progressPercent: Int = 0,
    val currentStepLabel: String = "",
    val cardStates: Map<SecurityCheckId, ScanCardStatus> = SecurityCheckId.entries.associateWith {
        ScanCardStatus.WAITING
    },
    val latestResult: SecurityScanRecord? = null,
    val history: List<SecurityScanRecord> = emptyList(),
)
