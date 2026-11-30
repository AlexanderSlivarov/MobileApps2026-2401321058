package com.equilibra.app.ui.profile

import androidx.appcompat.app.AppCompatDelegate
import com.equilibra.app.data.repository.ThemeMode

/** The AppCompat night mode for a theme choice; no choice yet = follow the phone. */
val ThemeMode?.nightMode: Int
    get() =
        when (this) {
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
            null -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
