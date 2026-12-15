package com.example.data.settings

import android.content.Context
import java.io.File
import java.io.FileOutputStream

object LoadingStorage {
    const val PREFS_NAME = "loading_prefs"
    const val KEY_ID = "id"
    const val KEY_NAME = "nama"

    const val ID_APHRODITE = "1"
    const val ID_NORMAL = "2"
    const val DEFAULT_ID = ID_NORMAL
    const val DEFAULT_NAME = "Normal"
    const val MAX_NAME_LENGTH = 40
    const val MAX_HTML_BYTES = 3 * 1024 * 1024

    const val ASSET_APHRODITE = "loading/aphrodite.html"
    const val ASSET_NORMAL = "loading/normal.html"

    private const val DIR_NAME = "loading"
    private const val FILE_CURRENT = "current.html"
    private const val FILE_TMP = "current.html.tmp"

    internal val writeLock = Any()

    fun normalizeIdOrNull(rawId: String?): String? = when (rawId) {
        ID_APHRODITE -> ID_APHRODITE
        ID_NORMAL -> ID_NORMAL
        else -> null
    }

    fun defaultNameForId(id: String): String = when (id) {
        ID_APHRODITE -> "Aphrodite"
        else -> DEFAULT_NAME
    }

    fun normalizeName(id: String, rawName: String?): String {
        val trimmed = rawName?.trim().orEmpty()
        val chosen = if (trimmed.isEmpty()) defaultNameForId(id) else trimmed
        return chosen.take(MAX_NAME_LENGTH)
    }

    fun isValidHtml(html: String?): Boolean {
        if (html.isNullOrBlank()) return false
        val byteLen = html.toByteArray(Charsets.UTF_8).size
        if (byteLen <= 0 || byteLen > MAX_HTML_BYTES) return false
        return html.contains("<html", ignoreCase = true) &&
            html.contains("</html>", ignoreCase = true)
    }

    fun assetPathForId(rawId: String?): String = when (normalizeIdOrNull(rawId)) {
        ID_APHRODITE -> ASSET_APHRODITE
        else -> ASSET_NORMAL
    }

    fun loadingDir(context: Context): File = File(context.filesDir, DIR_NAME)

    fun currentHtmlFile(context: Context): File = File(loadingDir(context), FILE_CURRENT)

    fun getLoadingId(context: Context): String {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ID, null)
        return normalizeIdOrNull(raw) ?: DEFAULT_ID
    }

    fun getLoadingName(context: Context): String {
        val id = getLoadingId(context)
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_NAME, null)
        return normalizeName(id, raw)
    }

    fun saveLoadingSelection(context: Context, id: String?, nama: String?): Boolean {
        val validId = normalizeIdOrNull(id) ?: return false
        val cleanName = normalizeName(validId, nama)
        synchronized(writeLock) {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ID, validId)
                .putString(KEY_NAME, cleanName)
                .commit()
        }
    }

    fun saveLoadingHtml(
        context: Context,
        id: String?,
        nama: String?,
        html: String?,
    ): Boolean {
        val validId = normalizeIdOrNull(id) ?: return false
        normalizeName(validId, nama)
        if (!isValidHtml(html)) return false
        return writeHtmlAtomicallyToDir(loadingDir(context), html!!)
    }

    internal fun writeHtmlAtomicallyToDir(loadingDir: File, html: String): Boolean {
        if (!isValidHtml(html)) return false
        val bytes = html.toByteArray(Charsets.UTF_8)
        synchronized(writeLock) {
            return runCatching {
                if (!loadingDir.exists() && !loadingDir.mkdirs()) {
                    return@runCatching false
                }
                val tmpFile = File(loadingDir, FILE_TMP)
                val targetFile = File(loadingDir, FILE_CURRENT)
                FileOutputStream(tmpFile).use { fos ->
                    fos.write(bytes)
                    fos.flush()
                    fos.fd.sync()
                }
                if (!tmpFile.renameTo(targetFile)) {
                    if (targetFile.exists()) {
                        targetFile.delete()
                    }
                    if (!tmpFile.renameTo(targetFile)) {
                        tmpFile.delete()
                        return@runCatching false
                    }
                }
                true
            }.getOrDefault(false)
        }
    }

    fun loadLoadingHtml(context: Context): String {
        val activeId = getLoadingId(context)
        return readHtmlWithFallbackFromDir(loadingDir(context)) {
            val assetPath = assetPathForId(activeId)
            runCatching {
                context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }.getOrElse {
                context.assets.open(ASSET_NORMAL).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }
    }

    internal fun readHtmlWithFallbackFromDir(
        loadingDir: File,
        fallbackProvider: () -> String,
    ): String {
        synchronized(writeLock) {
            val targetFile = File(loadingDir, FILE_CURRENT)
            if (targetFile.exists() && targetFile.isFile) {
                val len = targetFile.length()
                if (len in 1L..MAX_HTML_BYTES.toLong()) {
                    val text = runCatching { targetFile.readText(Charsets.UTF_8) }.getOrNull()
                    if (isValidHtml(text)) {
                        return text!!
                    }
                }
            }
        }
        return fallbackProvider()
    }
}
