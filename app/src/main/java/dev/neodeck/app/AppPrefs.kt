package dev.neodeck.app

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AppPrefs {

    private const val FILE = "neodeck"
    private lateinit var prefs: SharedPreferences

    var themeMode by mutableStateOf(0)
        private set

    fun init(context: Context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        themeMode = prefs.getInt("theme_mode", 0)
    }

    fun updateThemeMode(mode: Int) {
        themeMode = mode
        prefs.edit().putInt("theme_mode", mode).apply()
    }
}
