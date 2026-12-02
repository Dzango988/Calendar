package com.calendar.importantdates.ui.theme

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.calendar.importantdates.R
import kotlin.random.Random

/** Only appearance preferences; event data is never changed. */
object ThemePrefs {
    private const val PREFS = "appearance"
    private const val NIGHT = "night"
    private const val PALETTE = "palette"
    private val themeIds = intArrayOf(
        R.style.Theme_ImportantDates_Lavender,
        R.style.Theme_ImportantDates_Ice,
        R.style.Theme_ImportantDates_Teal,
        R.style.Theme_ImportantDates_Graphite
    )

    fun nightMode(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(NIGHT, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

    fun saveNightMode(context: Context, mode: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(NIGHT, mode).apply()
    }

    fun paletteIndex(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(PALETTE, 0).coerceIn(0, themeIds.lastIndex)

    fun savePalette(context: Context, index: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(PALETTE, index.coerceIn(0, themeIds.lastIndex)).apply()
    }

    fun randomizePalette(context: Context) {
        val current = paletteIndex(context)
        val next = (current + 1 + Random.nextInt(themeIds.size - 1)) % themeIds.size
        savePalette(context, next)
    }

    fun themeRes(context: Context): Int = themeIds[paletteIndex(context)]
}
