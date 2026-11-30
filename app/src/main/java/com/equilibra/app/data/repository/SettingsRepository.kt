package com.equilibra.app.data.repository

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** The theme chosen on Profile. */
enum class ThemeMode { LIGHT, DARK }

/**
 * Small app settings, kept in SharedPreferences (a key-value file on the phone), so they
 * stay after a restart. Only the theme is stored here; the language is saved by AndroidX
 * (AppCompatDelegate.setApplicationLocales) itself.
 */
@Singleton
class SettingsRepository
    @Inject
    constructor(
        @param:ApplicationContext context: Context,
    ) {
        private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

        /** The chosen theme, or null while none was chosen (then the app follows the phone). */
        var themeMode: ThemeMode?
            get() = ThemeMode.entries.firstOrNull { it.name == prefs.getString(KEY_THEME, null) }
            set(value) = prefs.edit { putString(KEY_THEME, value?.name) }

        private companion object {
            const val FILE = "settings"
            const val KEY_THEME = "theme"
        }
    }
