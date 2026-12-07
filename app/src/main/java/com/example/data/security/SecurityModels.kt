package com.example.data.security

import org.json.JSONArray
import org.json.JSONObject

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

enum class SecurityCategoryKey(
    val key: String,
    val title: String,
) {
    KONFIGURASI("konfigurasi", "Konfigurasi 9Router"),
    KONEKSI("koneksi", "Koneksi 9Router"),
    HERMES("hermes", "Folder Hermes"),
    LAYANAN("layanan", "Layanan OpenCode & Termux"),
    IZIN("izin", "Izin aplikasi"),
    KUNCI("kunci", "Kunci & penyimpanan"),
    INTEGRITAS("integritas", "Integritas & debug"),
    LOG("log", "Log & crash"),
}

data class SecurityCategoryOutcome(
    val key: SecurityCategoryKey,
    val status: String,
    val temuan: List<String>,
    val saran: String = "",
) {
    fun toJsonObject(): JSONObject {
        val cleanStatus = when (status) {
            "aman", "waspada", "bahaya" -> status
            else -> "waspada"
        }
        return JSONObject().apply {
            put("status", cleanStatus)
            put("temuan", JSONArray(temuan))
            put("saran", if (cleanStatus == "aman") "" else saran)
        }
    }
}

object MenuWebViewConfig {
    const val ALLOWED_PREFIX = "file:///android_asset/menu/"
    const val DRAWER_BASE_URL = "file:///android_asset/menu/navigation_drawer.html"
    const val SECURITY_URL = "file:///android_asset/menu/security.html?embed=1&transparan=1"
    const val STATS_URL = "file:///android_asset/menu/statistik_token.html?embed=1&transparan=1"
    const val ROLEPLAY_STATS_URL =
        "file:///android_asset/menu/statistik_token_roleplay.html?embed=1&transparan=1"
    const val GITHUB_URL = "file:///android_asset/menu/github.html"
    const val HOME_BANNER_SLIDE_URL = "file:///android_asset/menu/home_banner_slide.html"
    const val HOME_SIDE_SLIDE_URL = "file:///android_asset/menu/home_side_slide.html"
    const val JAVA_SCRIPT_ENABLED = true

    fun drawerUrl(versionName: String): String = "$DRAWER_BASE_URL?v=$versionName"
    const val ALLOW_FILE_ACCESS = true
    const val DOM_STORAGE_ENABLED = true
    const val ALLOW_UNIVERSAL_ACCESS_FROM_FILE_URLS = false
    const val ALLOW_FILE_ACCESS_FROM_FILE_URLS = false
    const val SUPPORT_ZOOM = false
    const val BUILT_IN_ZOOM_CONTROLS = false
    const val USE_WIDE_VIEW_PORT = true
    const val LOAD_WITH_OVERVIEW_MODE = false
    const val TEXT_ZOOM = 100
    const val INITIAL_SCALE = 0

    fun isAllowedBridgeUrl(url: String?): Boolean =
        !url.isNullOrBlank() && url.startsWith(ALLOWED_PREFIX)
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
