package com.example.data.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import com.example.data.network.NineRouterApiClient
import com.example.data.network.UnauthProbeResult
import com.example.data.settings.ApiKeyStorageAudit
import com.example.data.settings.LocationMode
import com.example.data.settings.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.net.URI

class SecurityScanner(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val apiClient: NineRouterApiClient,
) {
    suspend fun runFullScan(
        configuredServerUrl: String,
        onStepStarted: (SecurityCheckId, Int) -> Unit,
        onStepCompleted: (SecurityCheckId, SecurityCheckResult, Int) -> Unit,
    ): SecurityScanRecord = withContext(Dispatchers.IO) {
        val results = mutableListOf<SecurityCheckResult>()
        val checks = SecurityCheckId.entries

        checks.forEachIndexed { index, checkId ->
            currentCoroutineContext().ensureActive()
            val startPercent = (index * 100) / checks.size
            onStepStarted(checkId, startPercent)

            val result = when (checkId) {
                SecurityCheckId.ROUTER -> checkRouterSecurity(configuredServerUrl)
                SecurityCheckId.API_KEY -> checkApiKeyStorage()
                SecurityCheckId.PERMISSIONS -> checkAppPermissions()
                SecurityCheckId.HERMES_FOLDER -> checkHermesFolderPermissions()
                SecurityCheckId.APP_CODE -> checkAppCodeFlags()
            }
            currentCoroutineContext().ensureActive()
            results += result

            val donePercent = ((index + 1) * 100) / checks.size
            onStepCompleted(checkId, result, donePercent)
        }

        summarizeScan(
            timestampMs = System.currentTimeMillis(),
            items = results,
        )
    }

    private suspend fun checkRouterSecurity(serverUrl: String): SecurityCheckResult {
        val urlAssessment = evaluateServerUrl(serverUrl)

        // 1. Probe phone's own local non-loopback IPv4 interfaces on ports 20128 & 4096
        val localIps = findLocalNonLoopbackIpv4Addresses()
        val exposedPorts = mutableListOf<String>()
        var localNetworkChecked = false
        if (localIps.isNotEmpty()) {
            localNetworkChecked = true
            for (ip in localIps) {
                for (port in listOf(20128, 4096)) {
                    currentCoroutineContext().ensureActive()
                    if (isTcpPortReachable(ip, port, timeoutMs = 1000)) {
                        exposedPorts += "$ip:$port"
                    }
                }
            }
        }

        // 2. If local server is active, test GET /models WITHOUT Authorization header
        currentCoroutineContext().ensureActive()
        val localProbeTarget = if (urlAssessment.isLocalHost) {
            serverUrl
        } else {
            "http://127.0.0.1:20128/v1"
        }
        val unauthProbe = apiClient.probeUnauthenticatedModels(localProbeTarget, timeoutMs = 2000)

        val detailLines = mutableListOf<String>()
        detailLines += urlAssessment.detailLine

        if (!localNetworkChecked) {
            detailLines += "Port jaringan lokal (20128 & 4096): tidak diperiksa karena tidak ada alamat IP jaringan lokal aktif di HP ini."
        } else if (exposedPorts.isNotEmpty()) {
            detailLines += "Port jaringan lokal: TERBUKA di ${exposedPorts.joinToString(", ")} — layanan bisa diakses dari perangkat lain di jaringan."
        } else {
            detailLines += "Port jaringan lokal (${localIps.joinToString(", ")}): port 20128 dan 4096 tidak menerima koneksi dari IP jaringan."
        }

        val unauthSeverity: SecuritySeverity = when (unauthProbe) {
            is UnauthProbeResult.Accessible -> {
                detailLines += "Akses tanpa API key: aplikasi lain di HP ini bisa memakai 9Router tanpa API key (GET /models berhasil tanpa header Authorization)."
                SecuritySeverity.WASPADA
            }
            is UnauthProbeResult.Protected -> {
                detailLines += "Akses tanpa API key: server menolak permintaan tanpa Authorization (HTTP ${unauthProbe.httpCode})."
                SecuritySeverity.AMAN
            }
            is UnauthProbeResult.ServerUnreachable -> {
                detailLines += "Akses tanpa API key: Tidak bisa diperiksa karena server lokal mati atau tidak merespons (${unauthProbe.reason})."
                SecuritySeverity.TIDAK_BISA_DIPERIKSA
            }
        }

        val portSeverity = when {
            exposedPorts.isNotEmpty() -> SecuritySeverity.BAHAYA
            !localNetworkChecked -> SecuritySeverity.TIDAK_BISA_DIPERIKSA
            else -> SecuritySeverity.AMAN
        }

        val combinedSeverity = worstSeverity(
            listOf(urlAssessment.severity, portSeverity, unauthSeverity),
        )

        val subtitle = when {
            exposedPorts.isNotEmpty() -> "Layanan bisa diakses dari jaringan"
            urlAssessment.severity == SecuritySeverity.BAHAYA -> "HTTP tidak terenkripsi ke luar HP"
            unauthSeverity == SecuritySeverity.WASPADA -> "Lokal aktif tanpa kewajiban API key"
            urlAssessment.severity == SecuritySeverity.WASPADA -> "HTTPS ke alamat eksternal"
            combinedSeverity == SecuritySeverity.TIDAK_BISA_DIPERIKSA -> "Sebagian pemeriksaan gagal"
            else -> "Hanya lokal (${urlAssessment.host.ifBlank { "127.0.0.1" }})"
        }

        val (problem, fix) = when (combinedSeverity) {
            SecuritySeverity.BAHAYA -> {
                val prob = buildString {
                    if (exposedPorts.isNotEmpty()) {
                        append("Port layanan (${exposedPorts.joinToString(", ")}) merespons di IP jaringan lokal HP ini. ")
                    }
                    if (urlAssessment.severity == SecuritySeverity.BAHAYA) {
                        append("Alamat 9Router memakai HTTP tanpa enkripsi ke server luar (${urlAssessment.host}).")
                    }
                }.trim()
                val advice = buildString {
                    if (exposedPorts.isNotEmpty()) {
                        append("Pastikan 9Router dan OpenCode hanya mendengarkan di 127.0.0.1 (localhost), bukan 0.0.0.0.")
                    }
                    if (urlAssessment.severity == SecuritySeverity.BAHAYA) {
                        if (isNotEmpty()) append(" ")
                        append("Ganti alamat server di Pengaturan ke http://127.0.0.1:20128/v1 atau gunakan HTTPS.")
                    }
                }.trim()
                prob to advice
            }
            SecuritySeverity.WASPADA -> {
                val prob = if (unauthSeverity == SecuritySeverity.WASPADA) {
                    "Server 9Router lokal menerima permintaan GET /models tanpa API key."
                } else {
                    "Alamat 9Router mengarah ke server eksternal (${urlAssessment.host}) via HTTPS."
                }
                val advice = if (unauthSeverity == SecuritySeverity.WASPADA) {
                    "Aktifkan API key wajib di pengaturan 9Router agar aplikasi lain di HP tidak bisa memakai kuota Anda tanpa izin."
                } else {
                    "Pastikan server HTTPS eksternal tersebut memang milik Anda dan tepercaya."
                }
                prob to advice
            }
            SecuritySeverity.TIDAK_BISA_DIPERIKSA -> {
                "Sebagian pemeriksaan koneksi tidak bisa dijalankan karena server lokal mati atau tidak ada jaringan lokal aktif." to
                    "Nyalakan 9Router di Termux lalu jalankan Pindai ulang untuk memastikan server lokal memeriksa API key."
            }
            SecuritySeverity.AMAN -> null to null
        }

        return SecurityCheckResult(
            checkId = SecurityCheckId.ROUTER,
            severity = combinedSeverity,
            statusBadge = combinedSeverity.label,
            cardSubtitle = subtitle,
            detailExplanation = detailLines.joinToString("\n• ", prefix = "• "),
            adviceProblem = problem,
            adviceFix = fix,
        )
    }

    private suspend fun checkApiKeyStorage(): SecurityCheckResult {
        val audit = settingsRepository.inspectRawApiKeyStorageState()
        return when (audit) {
            ApiKeyStorageAudit.EMPTY -> SecurityCheckResult(
                checkId = SecurityCheckId.API_KEY,
                severity = SecuritySeverity.AMAN,
                statusBadge = SecuritySeverity.AMAN.label,
                cardSubtitle = "Belum ada key",
                detailExplanation = "Belum ada API key yang tersimpan di penyimpanan aplikasi.",
                adviceProblem = null,
                adviceFix = null,
            )
            ApiKeyStorageAudit.ENCRYPTED_V1 -> SecurityCheckResult(
                checkId = SecurityCheckId.API_KEY,
                severity = SecuritySeverity.AMAN,
                statusBadge = SecuritySeverity.AMAN.label,
                cardSubtitle = "Terenkripsi (Android Keystore)",
                detailExplanation = "API key tersimpan terenkripsi menggunakan Android Keystore (awalan v1:).",
                adviceProblem = null,
                adviceFix = null,
            )
            ApiKeyStorageAudit.PLAINTEXT -> SecurityCheckResult(
                checkId = SecurityCheckId.API_KEY,
                severity = SecuritySeverity.BAHAYA,
                statusBadge = SecuritySeverity.BAHAYA.label,
                cardSubtitle = "Tersimpan tanpa enkripsi",
                detailExplanation = "API key di DataStore tersimpan sebagai teks biasa tanpa awalan enkripsi Keystore (v1:).",
                adviceProblem = "API key tersimpan tanpa enkripsi di DataStore.",
                adviceFix = "Buka menu Pengaturan, masukkan ulang API key Anda, lalu tekan \"Simpan & tes koneksi\" agar disimpan ulang dengan enkripsi Android Keystore.",
            )
        }
    }

    private suspend fun checkAppPermissions(): SecurityCheckResult {
        val locationMode = try {
            settingsRepository.settingsFlow.first().locationMode
        } catch (_: Throwable) {
            LocationMode.OFF
        }
        val locationStatusLine = formatLocationPermissionStatusLine(locationMode)
        val packageName = context.packageName
        val requested = try {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            }
            pkgInfo.requestedPermissions?.toList().orEmpty()
        } catch (t: Throwable) {
            return SecurityCheckResult(
                checkId = SecurityCheckId.PERMISSIONS,
                severity = SecuritySeverity.TIDAK_BISA_DIPERIKSA,
                statusBadge = SecuritySeverity.TIDAK_BISA_DIPERIKSA.label,
                cardSubtitle = "Gagal membaca daftar izin",
                detailExplanation = "Tidak bisa membaca daftar izin dari PackageManager (${t.localizedMessage ?: "error"}).\n\n$locationStatusLine",
                adviceProblem = "Daftar izin aplikasi gagal diperiksa.",
                adviceFix = "Coba jalankan Pindai ulang.",
            )
        }

        val audit = evaluatePermissionsList(packageName = packageName, requestedPermissions = requested)
        val runCommandNote = "Catatan: com.termux.permission.RUN_COMMAND adalah izin kuat karena bisa menjalankan perintah langsung di dalam Termux."

        return if (audit.unexpectedPermissions.isEmpty()) {
            SecurityCheckResult(
                checkId = SecurityCheckId.PERMISSIONS,
                severity = SecuritySeverity.AMAN,
                statusBadge = SecuritySeverity.AMAN.label,
                cardSubtitle = "Sesuai daftar izin aplikasi",
                detailExplanation = "Semua izin yang diminta sesuai daftar yang diharapkan (${audit.filteredPermissions.size} izin).\n\n$locationStatusLine\n\n$runCommandNote",
                adviceProblem = null,
                adviceFix = null,
            )
        } else {
            val listText = audit.unexpectedPermissions.joinToString(", ")
            SecurityCheckResult(
                checkId = SecurityCheckId.PERMISSIONS,
                severity = SecuritySeverity.WASPADA,
                statusBadge = SecuritySeverity.WASPADA.label,
                cardSubtitle = "Ada ${audit.unexpectedPermissions.size} izin di luar daftar",
                detailExplanation = "Ditemukan izin di luar daftar yang diharapkan: $listText.\n\n$locationStatusLine\n\n$runCommandNote",
                adviceProblem = "Aplikasi meminta izin tambahan di luar daftar standar: $listText.",
                adviceFix = "Periksa di Info Aplikasi Android izin apa saja yang aktif, dan cabut izin yang tidak diperlukan.",
            )
        }
    }

    private fun checkHermesFolderPermissions(): SecurityCheckResult {
        val persisted = try {
            context.contentResolver.persistedUriPermissions
        } catch (t: Throwable) {
            return SecurityCheckResult(
                checkId = SecurityCheckId.HERMES_FOLDER,
                severity = SecuritySeverity.TIDAK_BISA_DIPERIKSA,
                statusBadge = SecuritySeverity.TIDAK_BISA_DIPERIKSA.label,
                cardSubtitle = "Gagal memeriksa izin folder",
                detailExplanation = "Tidak bisa membaca daftar URI folder tersimpan (${t.localizedMessage ?: "error"}).",
                adviceProblem = "Izin Folder Hermes gagal diperiksa.",
                adviceFix = "Coba jalankan Pindai ulang.",
            )
        }

        val sharedStorageWarning =
            "Pengingat: File di penyimpanan bersama dapat dibaca oleh aplikasi lain yang memiliki izin penyimpanan, jadi jangan simpan password atau API key di folder tersebut."

        if (persisted.isEmpty()) {
            return SecurityCheckResult(
                checkId = SecurityCheckId.HERMES_FOLDER,
                severity = SecuritySeverity.AMAN,
                statusBadge = SecuritySeverity.AMAN.label,
                cardSubtitle = "Belum pilih folder",
                detailExplanation = "Belum ada folder Hermes dengan akses permanen yang dipilih.\n\n$sharedStorageWarning",
                adviceProblem = null,
                adviceFix = null,
            )
        }

        val rootAccessUris = persisted.filter { isStorageRootUri(it.uri) }
        return when {
            rootAccessUris.isNotEmpty() -> SecurityCheckResult(
                checkId = SecurityCheckId.HERMES_FOLDER,
                severity = SecuritySeverity.WASPADA,
                statusBadge = SecuritySeverity.WASPADA.label,
                cardSubtitle = "Akses ke akar penyimpanan",
                detailExplanation = "Aplikasi memiliki akses ke akar penyimpanan (${persisted.size} izin tersimpan). Sebaiknya batasi hanya ke satu subfolder khusus.\n\n$sharedStorageWarning",
                adviceProblem = "Izin akses folder mencakup akar penyimpanan, bukan subfolder khusus.",
                adviceFix = "Buka Pengaturan → Folder Hermes → Ganti, lalu pilih satu subfolder khusus saja (misalnya folder hermes) dan cabut akses folder lain jika perlu.",
            )
            persisted.size > 1 -> SecurityCheckResult(
                checkId = SecurityCheckId.HERMES_FOLDER,
                severity = SecuritySeverity.WASPADA,
                statusBadge = SecuritySeverity.WASPADA.label,
                cardSubtitle = "Lebih dari 1 folder (${persisted.size})",
                detailExplanation = "Terdapat ${persisted.size} izin folder permanen yang tersimpan. Sebaiknya hanya berikan akses ke satu folder pilihan.\n\n$sharedStorageWarning",
                adviceProblem = "Ada lebih dari satu izin folder permanen yang aktif (${persisted.size} folder).",
                adviceFix = "Hapus data/izin folder lama atau pilih ulang satu folder Hermes saja di Pengaturan agar akses file lebih terbatas.",
            )
            else -> SecurityCheckResult(
                checkId = SecurityCheckId.HERMES_FOLDER,
                severity = SecuritySeverity.AMAN,
                statusBadge = SecuritySeverity.AMAN.label,
                cardSubtitle = "Akses terbatas (1 folder)",
                detailExplanation = "Akses file terbatas hanya ke satu folder pilihan Anda.\n\n$sharedStorageWarning",
                adviceProblem = null,
                adviceFix = null,
            )
        }
    }

    private fun checkAppCodeFlags(): SecurityCheckResult {
        val flags = context.applicationInfo.flags
        val isDebuggable = (flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val isAllowBackup = (flags and ApplicationInfo.FLAG_ALLOW_BACKUP) != 0
        return evaluateCodeFlags(isDebuggable = isDebuggable, isAllowBackup = isAllowBackup)
    }

    private fun findLocalNonLoopbackIpv4Addresses(): List<String> {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return emptyList()
            buildList {
                while (interfaces.hasMoreElements()) {
                    val nif = interfaces.nextElement()
                    if (!nif.isUp || nif.isLoopback) continue
                    val addrs = nif.inetAddresses
                    while (addrs.hasMoreElements()) {
                        val addr = addrs.nextElement()
                        if (addr is Inet4Address && !addr.isLoopbackAddress && !addr.isLinkLocalAddress) {
                            addr.hostAddress?.let { add(it) }
                        }
                    }
                }
            }.distinct()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun isTcpPortReachable(host: String, port: Int, timeoutMs: Int): Boolean {
        val socket = Socket()
        return try {
            socket.connect(InetSocketAddress(host, port), timeoutMs)
            true
        } catch (_: Throwable) {
            false
        } finally {
            try {
                socket.close()
            } catch (_: Throwable) {
                // ignore close error
            }
        }
    }

    data class UrlAssessment(
        val severity: SecuritySeverity,
        val isLocalHost: Boolean,
        val host: String,
        val detailLine: String,
    )

    data class PermissionAudit(
        val filteredPermissions: List<String>,
        val unexpectedPermissions: List<String>,
    )

    companion object {
        val EXPECTED_PERMISSIONS: Set<String> = setOf(
            "android.permission.INTERNET",
            "com.termux.permission.RUN_COMMAND",
            "android.permission.FOREGROUND_SERVICE",
            "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
            "android.permission.POST_NOTIFICATIONS",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.ACCESS_FINE_LOCATION",
        )

        fun formatLocationPermissionStatusLine(mode: LocationMode): String =
            "Lokasi: ${mode.label}"

        fun evaluateServerUrl(rawUrl: String): UrlAssessment {
            val trimmed = rawUrl.trim()
            val parsed = try {
                URI(trimmed)
            } catch (_: Throwable) {
                null
            }
            val scheme = parsed?.scheme?.lowercase().orEmpty()
            val host = parsed?.host?.lowercase()
                ?.removePrefix("[")
                ?.removeSuffix("]")
                .orEmpty()
            val isLocal = host == "127.0.0.1" || host == "localhost" || host == "::1"

            return when {
                isLocal -> UrlAssessment(
                    severity = SecuritySeverity.AMAN,
                    isLocalHost = true,
                    host = host,
                    detailLine = "Alamat Pengaturan ($trimmed): lokal di perangkat ($host) — Aman.",
                )
                scheme == "https" && host.isNotBlank() -> UrlAssessment(
                    severity = SecuritySeverity.WASPADA,
                    isLocalHost = false,
                    host = host,
                    detailLine = "Alamat Pengaturan ($trimmed): memakai HTTPS ke server lain ($host) — Waspada.",
                )
                else -> UrlAssessment(
                    severity = SecuritySeverity.BAHAYA,
                    isLocalHost = false,
                    host = host.ifBlank { trimmed },
                    detailLine = "Alamat Pengaturan ($trimmed): HTTP tidak terenkripsi ke alamat non-lokal — Bahaya.",
                )
            }
        }

        fun evaluatePermissionsList(
            packageName: String,
            requestedPermissions: List<String>,
        ): PermissionAudit {
            val internalPrefix = "$packageName."
            val filtered = requestedPermissions
                .filter { it.isNotBlank() && !it.startsWith(internalPrefix) }
                .distinct()
            val unexpected = filtered.filter { it !in EXPECTED_PERMISSIONS }
            return PermissionAudit(
                filteredPermissions = filtered,
                unexpectedPermissions = unexpected,
            )
        }

        fun isStorageRootUri(uri: Uri): Boolean {
            val docId = try {
                DocumentsContract.getTreeDocumentId(uri)
            } catch (_: Throwable) {
                uri.lastPathSegment
            }.orEmpty().trim()

            if (docId.isEmpty() || docId == "/") return true
            if (docId == "/storage/emulated/0" || docId == "/sdcard") return true
            // SAF external storage root looks like "primary:" or "1234-5678:" or "primary:/"
            if (docId.endsWith(":") && docId.count { it == ':' } == 1) return true
            if (docId.endsWith(":/") && docId.count { it == ':' } == 1) return true
            return false
        }

        fun evaluateCodeFlags(
            isDebuggable: Boolean,
            isAllowBackup: Boolean,
        ): SecurityCheckResult {
            val findings = buildList {
                if (isDebuggable) add("Mode debug (FLAG_DEBUGGABLE) aktif")
                if (isAllowBackup) add("Cadangan data (FLAG_ALLOW_BACKUP) aktif")
            }
            if (findings.isEmpty()) {
                return SecurityCheckResult(
                    checkId = SecurityCheckId.APP_CODE,
                    severity = SecuritySeverity.AMAN,
                    statusBadge = SecuritySeverity.AMAN.label,
                    cardSubtitle = "Debug dan backup nonaktif",
                    detailExplanation = "Aplikasi berjalan tanpa flag debuggable dan allowBackup sudah dimatikan.",
                    adviceProblem = null,
                    adviceFix = null,
                )
            }

            val subtitle = when {
                isDebuggable && isAllowBackup -> "Mode debug & backup aktif"
                isDebuggable -> "Mode debug aktif"
                else -> "Cadangan data aktif"
            }
            val detail = findings.joinToString("; ") +
                ". Mode debug memang muncul pada build APK debug agar pembaruan otomatis GitHub Actions tetap berjalan."
            val problem = findings.joinToString(" dan ") + "."
            val fix = buildString {
                if (isAllowBackup) {
                    append("Pastikan android:allowBackup=\"false\" di AndroidManifest.xml. ")
                }
                if (isDebuggable) {
                    append("Untuk penggunaan harian yang lebih aman tanpa debugging USB, bangun APK versi release yang ditandatangani (bukan build debug).")
                }
            }.trim()

            return SecurityCheckResult(
                checkId = SecurityCheckId.APP_CODE,
                severity = SecuritySeverity.WASPADA,
                statusBadge = SecuritySeverity.WASPADA.label,
                cardSubtitle = subtitle,
                detailExplanation = detail,
                adviceProblem = problem,
                adviceFix = fix,
            )
        }

        fun worstSeverity(severities: List<SecuritySeverity>): SecuritySeverity {
            return when {
                SecuritySeverity.BAHAYA in severities -> SecuritySeverity.BAHAYA
                SecuritySeverity.WASPADA in severities -> SecuritySeverity.WASPADA
                SecuritySeverity.TIDAK_BISA_DIPERIKSA in severities -> SecuritySeverity.TIDAK_BISA_DIPERIKSA
                else -> SecuritySeverity.AMAN
            }
        }

        fun summarizeScan(
            timestampMs: Long,
            items: List<SecurityCheckResult>,
        ): SecurityScanRecord {
            val dangerCount = items.count { it.severity == SecuritySeverity.BAHAYA }
            val warningCount = items.count { it.severity == SecuritySeverity.WASPADA }
            val uncheckableCount = items.count { it.severity == SecuritySeverity.TIDAK_BISA_DIPERIKSA }
            val safeCount = items.count { it.severity == SecuritySeverity.AMAN }

            val overallSeverity = worstSeverity(items.map { it.severity })
            // Never label overall title "Aman" if any item failed/was uncheckable!
            val overallTitle = when (overallSeverity) {
                SecuritySeverity.BAHAYA -> "Risiko terdeteksi"
                SecuritySeverity.WASPADA -> "Perlu perhatian"
                SecuritySeverity.TIDAK_BISA_DIPERIKSA -> "Pemeriksaan belum lengkap"
                SecuritySeverity.AMAN -> "Aman"
            }

            val parts = buildList {
                if (dangerCount > 0) add("$dangerCount bahaya")
                if (warningCount > 0) add("$warningCount waspada")
                if (uncheckableCount > 0) add("$uncheckableCount tidak bisa diperiksa")
                if (safeCount > 0) add("$safeCount aman")
            }
            val summaryLine = parts.joinToString(", ").ifEmpty { "Belum ada hasil" }

            return SecurityScanRecord(
                timestampMs = timestampMs,
                overallSeverity = overallSeverity,
                overallTitle = overallTitle,
                summaryLine = summaryLine,
                items = items,
            )
        }
    }
}
