package com.example.data.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

object ThemeStorage {
    const val PREFS_NAME = "aisaya"
    const val KEY_THEME = "aisaya_theme"
    const val MODE_NORMAL = "normal"
    const val MODE_BIKINI = "bikini"
    const val MODE_WITCH = "witch"
    const val MODE_CHRISTMAS = "christmas"
    const val MODE_DRAGON = "dragon"
    const val MODE_COW = "cow"
    const val MODE_YUKATA = "yukata"
    const val MODE_WEDDING = "wedding"
    const val MODE_WEDDING_2 = "2"
    const val MODE_APHRODITE = "aphrodite"
    const val MODE_MANAJER = "manajer"
    const val MODE_NUN = "nun"
    const val MODE_POLISI = "polisi"
    const val MODE_QIPAO = "qipao"
    const val MODE_SUSTER = "suster"
    const val MODE_TOMBOY = "tomboy"
    const val MODE_AKADEMI = "akademi"
    const val MODE_ACHERON = "acheron"
    const val MODE_CYBERSOLDIER = "cybersoldier"
    const val MODE_HACHISAKU = "hachisaku"
    const val MODE_IMPERIAL = "imperial"
    const val MODE_KAFKA = "kafka"
    const val MODE_MAID = "maid"
    const val MODE_MEDEA = "medea"
    const val MODE_RAIDEN = "raiden"
    const val MODE_RAMIELLE = "ramielle"

    internal const val LEGACY_PREFS_NAME = "ai_saya_theme_prefs"
    internal const val LEGACY_KEY_THEME = "app_theme_mode"

    fun normalizeMode(raw: String?): String = when (raw?.trim()?.lowercase()) {
        MODE_BIKINI -> MODE_BIKINI
        MODE_WITCH, "penyihir" -> MODE_WITCH
        MODE_CHRISTMAS, "natal" -> MODE_CHRISTMAS
        MODE_DRAGON, "naga" -> MODE_DRAGON
        MODE_COW, "sapi" -> MODE_COW
        MODE_YUKATA -> MODE_YUKATA
        MODE_WEDDING, "nikah", "nikah 1", "nikah1" -> MODE_WEDDING
        MODE_WEDDING_2, "nikah 2", "nikah2", "wedding2", "wedding_2" -> MODE_WEDDING_2
        MODE_APHRODITE -> MODE_APHRODITE
        MODE_MANAJER -> MODE_MANAJER
        MODE_NUN -> MODE_NUN
        MODE_POLISI -> MODE_POLISI
        MODE_QIPAO -> MODE_QIPAO
        MODE_SUSTER -> MODE_SUSTER
        MODE_TOMBOY -> MODE_TOMBOY
        MODE_AKADEMI -> MODE_AKADEMI
        MODE_ACHERON -> MODE_ACHERON
        MODE_CYBERSOLDIER, "cyber soldier", "cyber_soldier" -> MODE_CYBERSOLDIER
        MODE_HACHISAKU -> MODE_HACHISAKU
        MODE_IMPERIAL, "imperial elegance", "imperial_elegance" -> MODE_IMPERIAL
        MODE_KAFKA -> MODE_KAFKA
        MODE_MAID -> MODE_MAID
        MODE_MEDEA -> MODE_MEDEA
        MODE_RAIDEN, "raiden shogun", "raiden_shogun" -> MODE_RAIDEN
        MODE_RAMIELLE -> MODE_RAMIELLE
        else -> MODE_NORMAL
    }

    fun readStoredRaw(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val primary = prefs.getString(KEY_THEME, null)
        if (!primary.isNullOrBlank()) {
            return normalizeMode(primary)
        }
        val legacy = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
            .getString(LEGACY_KEY_THEME, null)
        if (!legacy.isNullOrBlank()) {
            val clean = normalizeMode(legacy)
            prefs.edit().putString(KEY_THEME, clean).commit()
            return clean
        }
        return null
    }

    fun getTheme(context: Context): String =
        normalizeMode(readStoredRaw(context))

    fun getThemeMode(context: Context): AppThemeMode =
        AppThemeMode.fromId(getTheme(context))

    fun setThemeCommit(context: Context, rawMode: String?): String {
        val clean = normalizeMode(rawMode)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, clean)
            .commit()
        context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(LEGACY_KEY_THEME, clean)
            .commit()
        return clean
    }
    fun wallpaperOrDefault(mode: AppThemeMode, @androidx.annotation.DrawableRes defaultRes: Int): Int = when (mode) {
        AppThemeMode.BIKINI -> com.example.R.drawable.latar_bikini
        AppThemeMode.WITCH -> com.example.R.drawable.latar_witch
        AppThemeMode.CHRISTMAS -> com.example.R.drawable.latar_christmas
        AppThemeMode.DRAGON -> com.example.R.drawable.latar_dragon
        AppThemeMode.COW -> com.example.R.drawable.latar_cow
        AppThemeMode.YUKATA -> com.example.R.drawable.latar_yukata
        AppThemeMode.WEDDING -> com.example.R.drawable.latar_wedding
        AppThemeMode.WEDDING_2 -> com.example.R.drawable.latar_wedding_2
        AppThemeMode.APHRODITE -> com.example.R.drawable.latar_aphrodite
        AppThemeMode.MANAJER -> com.example.R.drawable.latar_manajer
        AppThemeMode.NUN -> com.example.R.drawable.latar_nun
        AppThemeMode.POLISI -> com.example.R.drawable.latar_polisi
        AppThemeMode.QIPAO -> com.example.R.drawable.latar_qipao
        AppThemeMode.SUSTER -> com.example.R.drawable.latar_suster
        AppThemeMode.TOMBOY -> com.example.R.drawable.latar_tomboy
        AppThemeMode.AKADEMI -> com.example.R.drawable.latar_akademi
        AppThemeMode.ACHERON -> com.example.R.drawable.latar_acheron
        AppThemeMode.CYBERSOLDIER -> com.example.R.drawable.latar_cybersoldier
        AppThemeMode.HACHISAKU -> com.example.R.drawable.latar_hachisaku
        AppThemeMode.IMPERIAL -> com.example.R.drawable.latar_imperial
        AppThemeMode.KAFKA -> com.example.R.drawable.latar_kafka
        AppThemeMode.MAID -> com.example.R.drawable.latar_maid
        AppThemeMode.MEDEA -> com.example.R.drawable.latar_medea
        AppThemeMode.RAIDEN -> com.example.R.drawable.latar_raiden
        AppThemeMode.RAMIELLE -> com.example.R.drawable.latar_ramielle
        AppThemeMode.NORMAL -> defaultRes
    }

    fun themedWallpaperOrNull(mode: AppThemeMode): Int? = when (mode) {
        AppThemeMode.BIKINI -> com.example.R.drawable.latar_bikini
        AppThemeMode.WITCH -> com.example.R.drawable.latar_witch
        AppThemeMode.CHRISTMAS -> com.example.R.drawable.latar_christmas
        AppThemeMode.DRAGON -> com.example.R.drawable.latar_dragon
        AppThemeMode.COW -> com.example.R.drawable.latar_cow
        AppThemeMode.YUKATA -> com.example.R.drawable.latar_yukata
        AppThemeMode.WEDDING -> com.example.R.drawable.latar_wedding
        AppThemeMode.WEDDING_2 -> com.example.R.drawable.latar_wedding_2
        AppThemeMode.APHRODITE -> com.example.R.drawable.latar_aphrodite
        AppThemeMode.MANAJER -> com.example.R.drawable.latar_manajer
        AppThemeMode.NUN -> com.example.R.drawable.latar_nun
        AppThemeMode.POLISI -> com.example.R.drawable.latar_polisi
        AppThemeMode.QIPAO -> com.example.R.drawable.latar_qipao
        AppThemeMode.SUSTER -> com.example.R.drawable.latar_suster
        AppThemeMode.TOMBOY -> com.example.R.drawable.latar_tomboy
        AppThemeMode.AKADEMI -> com.example.R.drawable.latar_akademi
        AppThemeMode.ACHERON -> com.example.R.drawable.latar_acheron
        AppThemeMode.CYBERSOLDIER -> com.example.R.drawable.latar_cybersoldier
        AppThemeMode.HACHISAKU -> com.example.R.drawable.latar_hachisaku
        AppThemeMode.IMPERIAL -> com.example.R.drawable.latar_imperial
        AppThemeMode.KAFKA -> com.example.R.drawable.latar_kafka
        AppThemeMode.MAID -> com.example.R.drawable.latar_maid
        AppThemeMode.MEDEA -> com.example.R.drawable.latar_medea
        AppThemeMode.RAIDEN -> com.example.R.drawable.latar_raiden
        AppThemeMode.RAMIELLE -> com.example.R.drawable.latar_ramielle
        AppThemeMode.NORMAL -> null
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

object AppExitHelper {
    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val isExiting = java.util.concurrent.atomic.AtomicBoolean(false)

    fun closeAppCleanly(
        context: Context,
        activity: Activity? = null,
        onBeforeExit: () -> Unit = {},
    ) {
        if (!isExiting.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        val runClose = Runnable {
            runCatching { onBeforeExit() }
            val targetActivity = activity ?: context.findActivity()
            synchronized(LoadingStorage.writeLock) {
                if (targetActivity != null && !targetActivity.isFinishing && !targetActivity.isDestroyed) {
                    runCatching { targetActivity.finishAndRemoveTask() }
                }
            }
            mainHandler.postDelayed({
                runCatching {
                    com.example.service.TermuxAiService.stopServiceForAppExit(appContext)
                }
            }, 180L)
            mainHandler.postDelayed({
                synchronized(LoadingStorage.writeLock) {
                    android.os.Process.killProcess(android.os.Process.myPid())
                }
            }, 280L)
        }
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            runClose.run()
        } else {
            mainHandler.post(runClose)
        }
    }
}
