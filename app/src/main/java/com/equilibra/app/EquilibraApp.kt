package com.equilibra.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.equilibra.app.data.repository.SettingsRepository
import com.equilibra.app.ui.profile.nightMode
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application class. @HiltAndroidApp makes Hilt generate the app-wide
 * dependency container, which lives as long as the app process.
 */
@HiltAndroidApp
class EquilibraApp : Application() {
    @Inject lateinit var settingsRepository: SettingsRepository

    override fun onCreate() {
        super.onCreate()
        // The theme chosen on Profile (light / dark), before any screen opens; none chosen = like the phone.
        AppCompatDelegate.setDefaultNightMode(settingsRepository.themeMode.nightMode)
    }
}
