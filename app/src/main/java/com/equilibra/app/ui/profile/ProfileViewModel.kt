package com.equilibra.app.ui.profile

import androidx.lifecycle.ViewModel
import com.equilibra.app.data.repository.AuthRepository
import com.equilibra.app.data.repository.SettingsRepository
import com.equilibra.app.data.repository.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** The Profile screen: who is signed in, the theme setting, and signing out. */
@HiltViewModel
class ProfileViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
        private val settingsRepository: SettingsRepository,
    ) : ViewModel() {
        /** The email of the signed-in account. */
        val email: String get() = authRepository.email.orEmpty()

        /** The chosen theme, or null while none was chosen. */
        val themeMode: ThemeMode? get() = settingsRepository.themeMode

        /** Saves the choice; the fragment then applies it to the screens. */
        fun saveTheme(mode: ThemeMode) {
            settingsRepository.themeMode = mode
        }

        fun signOut() = authRepository.signOut()
    }
