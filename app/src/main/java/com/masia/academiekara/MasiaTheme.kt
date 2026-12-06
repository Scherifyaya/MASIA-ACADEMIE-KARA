package com.masia.academiekara

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.view.View

object MasiaTheme {
    const val DARK = "dark"
    const val LIGHT = "light"
    const val SYSTEM = "system"

    private const val PREFS_NAME = "masia_preferences"
    private const val THEME_KEY = "app_theme"

    data class Palette(
        val background: Int,
        val surface: Int,
        val card: Int,
        val text: Int,
        val muted: Int,
        val accent: Int,
        val accentText: Int,
        val border: Int,
        val error: Int,
        val navigation: Int
    )

    private val darkPalette = Palette(
        background = Color.rgb(13, 14, 17),
        surface = Color.rgb(21, 23, 28),
        card = Color.rgb(29, 31, 36),
        text = Color.WHITE,
        muted = Color.rgb(175, 179, 188),
        accent = Color.rgb(255, 214, 0),
        accentText = Color.rgb(13, 14, 17),
        border = Color.rgb(61, 63, 69),
        error = Color.rgb(255, 120, 100),
        navigation = Color.rgb(25, 27, 32)
    )

    private val lightPalette = Palette(
        background = Color.rgb(247, 247, 244),
        surface = Color.WHITE,
        card = Color.WHITE,
        text = Color.rgb(24, 25, 28),
        muted = Color.rgb(105, 108, 115),
        accent = Color.rgb(220, 175, 0),
        accentText = Color.rgb(20, 20, 20),
        border = Color.rgb(225, 225, 220),
        error = Color.rgb(190, 55, 45),
        navigation = Color.WHITE
    )

    fun getMode(context: Context): String {
        val saved = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(THEME_KEY, DARK)

        return when (saved) {
            DARK, LIGHT, SYSTEM -> saved
            else -> DARK
        }
    }

    fun setMode(context: Context, mode: String) {
        require(mode == DARK || mode == LIGHT || mode == SYSTEM) {
            "Mode de thème invalide"
        }

        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(THEME_KEY, mode)
            .apply()
    }

    fun isNight(context: Context): Boolean {
        return when (getMode(context)) {
            DARK -> true
            LIGHT -> false
            else -> {
                val nightMask = context.resources.configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK
                nightMask == Configuration.UI_MODE_NIGHT_YES
            }
        }
    }

    fun colors(context: Context): Palette {
        return if (isNight(context)) darkPalette else lightPalette
    }

    fun applySystemBars(activity: Activity) {
        val palette = colors(activity)
        val light = !isNight(activity)

        activity.window.statusBarColor = palette.background
        activity.window.navigationBarColor = palette.background

        var flags = activity.window.decorView.systemUiVisibility
        flags = if (light) {
            flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        } else {
            flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        }

        if (Build.VERSION.SDK_INT >= 26) {
            flags = if (light) {
                flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            } else {
                flags and View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
            }
        }

        activity.window.decorView.systemUiVisibility = flags
    }

    fun modeLabel(context: Context): String {
        return when (getMode(context)) {
            DARK -> "Sombre MASIA"
            LIGHT -> "Clair"
            else -> "Automatique"
        }
    }
}
