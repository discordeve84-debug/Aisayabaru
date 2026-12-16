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
        return readHtmlWithFallbackFromDir(
            loadingDir = loadingDir(context),
            expectedId = activeId,
        ) {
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
        expectedId: String? = null,
        fallbackProvider: () -> String,
    ): String {
        val normalizedExpectedId = expectedId?.let(::normalizeIdOrNull)
        synchronized(writeLock) {
            val targetFile = File(loadingDir, FILE_CURRENT)
            if (targetFile.exists() && targetFile.isFile) {
                val len = targetFile.length()
                if (len in 1L..MAX_HTML_BYTES.toLong()) {
                    val text = runCatching { targetFile.readText(Charsets.UTF_8) }.getOrNull()
                    if (isValidHtml(text)) {
                        val content = text!!
                        if (normalizedExpectedId == null ||
                            detectLoadingIdFromHtml(content, defaultId = normalizedExpectedId) == normalizedExpectedId
                        ) {
                            return content
                        }
                    }
                }
            }
        }
        return fallbackProvider()
    }

    private val VIDEO_TAG_REGEX = Regex("(?is)<video\\b([^>]*)>")
    private val MUTED_ATTR_REGEX = Regex("(?i)\\s+muted(?:\\s*=\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s>]+))?")
    private val SRC_ATTR_REGEX = Regex("(?is)\\s+src\\s*=\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s>]+)")

    fun detectLoadingIdFromHtml(rawHtml: String, defaultId: String = DEFAULT_ID): String {
        val byDataNama = Regex("(?i)data-nama\\s*=\\s*[\"']([^\"']+)[\"']").find(rawHtml)?.groupValues?.getOrNull(1)
        if (byDataNama.equals("Aphrodite", ignoreCase = true) ||
            rawHtml.contains("Loading Aphrodite", ignoreCase = true) ||
            rawHtml.contains("nama:'Aphrodite'", ignoreCase = true)
        ) {
            return ID_APHRODITE
        }
        if (byDataNama.equals("Normal", ignoreCase = true) ||
            rawHtml.contains("nama:'Normal'", ignoreCase = true)
        ) {
            return ID_NORMAL
        }
        return normalizeIdOrNull(defaultId) ?: DEFAULT_ID
    }

    fun preparePlayableHtml(rawId: String?, rawHtml: String): String {
        val effectiveId = normalizeIdOrNull(rawId) ?: detectLoadingIdFromHtml(rawHtml)
        val streamUrl = LoadingMediaAssetResponder.streamUrlForId(effectiveId)

        var updated = VIDEO_TAG_REGEX.replace(rawHtml) { match ->
            val attrsWithoutMutedOrSrc = match.groupValues[1]
                .replace(MUTED_ATTR_REGEX, "")
                .replace(SRC_ATTR_REGEX, "")
                .trim()
            val prefix = if (attrsWithoutMutedOrSrc.isEmpty()) "" else " $attrsWithoutMutedOrSrc"
            "<video$prefix src=\"$streamUrl\">"
        }.replace("viewBox=\"40 40 1000 232\"", "viewBox=\"16 40 960 232\"")
            .replace("Android.onLoadingDone()", "(window.__aisayaDone?window.__aisayaDone():Android.onLoadingDone())")

        val audioUnlockScript = buildString {
            append("<script>(function(){")
            append("var v=document.getElementById('vid');")
            append("var playStartedAt=0;var doneTimer=null;var firedDone=false;")
            append("var canFinishNow=function(){")
            append("if(!v||v.error)return true;")
            append("var elapsed=playStartedAt>0?(performance.now()-playStartedAt):0;")
            append("var hasDur=v.duration&&isFinite(v.duration)&&v.duration>=9.5;")
            append("if(v.ended&&(elapsed>=9800||hasDur))return true;")
            append("if(hasDur&&v.currentTime>=v.duration-0.08&&elapsed>=9800)return true;")
            append("return false;};")
            append("window.__aisayaDone=function(){")
            append("if(firedDone)return;")
            append("var callNative=function(){try{if(window.Android&&Android.onLoadingDone)Android.onLoadingDone();}catch(e){}};")
            append("if(canFinishNow()){firedDone=true;callNative();return;}")
            append("var waitDone=function(){if(firedDone)return;if(canFinishNow()||performance.now()-(playStartedAt||performance.now())>=12500){firedDone=true;callNative();}else{doneTimer=setTimeout(waitDone,250);}};")
            append("if(v){v.addEventListener('ended',function(){if(!firedDone){setTimeout(function(){if(!firedDone){firedDone=true;callNative();}},300);}},{once:true});}")
            append("if(!doneTimer)doneTimer=setTimeout(waitDone,250);};")
            append("if(!v)return;")
            append("v.muted=false;v.defaultMuted=false;v.volume=1;v.loop=false;")
            append("var origPlay=v.play.bind(v);")
            append("v.addEventListener('playing',function(){if(!playStartedAt)playStartedAt=performance.now();});")
            append("v.play=function(){")
            append("v.muted=false;v.defaultMuted=false;v.volume=1;v.loop=false;")
            append("if(doneTimer){clearTimeout(doneTimer);doneTimer=null;}")
            append("if(v.currentTime<0.1){playStartedAt=0;firedDone=false;}")
            append("var p=origPlay();")
            append("if(p&&typeof p.catch==='function'){return p.catch(function(){")
            append("v.muted=true;")
            append("try{if(window.Android&&Android.onNeedAudioFallback)Android.onNeedAudioFallback(\"")
            append(effectiveId)
            append("\",Number(v.currentTime)||0);}catch(e){}")
            append("return origPlay();")
            append("});}return p;};")
            append("v.addEventListener('ended',function(){try{if(window.Android&&Android.onVideoAudioEnded)Android.onVideoAudioEnded();}catch(e){}});")
            append("})();</script>")
        }

        updated = when {
            updated.contains("</video>", ignoreCase = true) -> {
                updated.replaceFirst(Regex("(?i)</video>"), "</video>$audioUnlockScript")
            }
            updated.contains("</body>", ignoreCase = true) -> {
                updated.replaceFirst(Regex("(?i)</body>"), "$audioUnlockScript</body>")
            }
            else -> updated + audioUnlockScript
        }
        return updated
    }
}
