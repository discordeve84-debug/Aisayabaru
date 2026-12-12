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
    const val MODE_WEDDING = "wedding"
    const val MODE_YUKATA = "yukata"

    internal const val LEGACY_PREFS_NAME = "ai_saya_theme_prefs"
    internal const val LEGACY_KEY_THEME = "app_theme_mode"

    fun normalizeMode(raw: String?): String = when (raw?.trim()?.lowercase()) {
        MODE_BIKINI -> MODE_BIKINI
        MODE_WITCH, "penyihir" -> MODE_WITCH
        MODE_CHRISTMAS, "natal" -> MODE_CHRISTMAS
        MODE_DRAGON, "naga" -> MODE_DRAGON
        MODE_COW, "sapi" -> MODE_COW
        MODE_WEDDING, "nikah" -> MODE_WEDDING
        MODE_YUKATA -> MODE_YUKATA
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
        AppThemeMode.WEDDING -> com.example.R.drawable.latar_wedding
        AppThemeMode.YUKATA -> com.example.R.drawable.latar_yukata
        AppThemeMode.NORMAL -> defaultRes
    }

    fun themedWallpaperOrNull(mode: AppThemeMode): Int? = when (mode) {
        AppThemeMode.BIKINI -> com.example.R.drawable.latar_bikini
        AppThemeMode.WITCH -> com.example.R.drawable.latar_witch
        AppThemeMode.CHRISTMAS -> com.example.R.drawable.latar_christmas
        AppThemeMode.DRAGON -> com.example.R.drawable.latar_dragon
        AppThemeMode.COW -> com.example.R.drawable.latar_cow
        AppThemeMode.WEDDING -> com.example.R.drawable.latar_wedding
        AppThemeMode.YUKATA -> com.example.R.drawable.latar_yukata
        AppThemeMode.NORMAL -> null
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
