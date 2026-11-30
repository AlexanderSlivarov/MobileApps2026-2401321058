package com.equilibra.app.ui.profile

import android.app.Dialog
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.equilibra.app.BuildConfig
import com.equilibra.app.R
import com.equilibra.app.data.repository.ThemeMode
import com.equilibra.app.databinding.FragmentProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

/**
 * Profile: the signed-in account (a circle with its first letter and the email), the settings
 * (language and theme), the app version, and "Sign out".
 */
@AndroidEntryPoint
class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    private var dialog: Dialog? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val email = viewModel.email
        binding.textInitial.text = email.firstOrNull()?.uppercase() ?: "?"
        binding.textEmail.text = email
        binding.textVersion.text = getString(R.string.app_version_format, BuildConfig.VERSION_NAME)

        // Check the chips of the current settings first, then follow the taps.
        binding.chipGroupLanguage.check(if (currentLanguage() == BULGARIAN) R.id.chip_bulgarian else R.id.chip_english)
        binding.chipGroupLanguage.setOnCheckedStateChangeListener { _, ids ->
            val language = if (ids.firstOrNull() == R.id.chip_bulgarian) BULGARIAN else ENGLISH
            // Only this app changes language; AndroidX saves the choice. MainActivity then
            // sets the texts again in place (see its onConfigurationChanged).
            if (language != currentLanguage()) AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language))
        }

        // Before a theme is chosen the app follows the phone, so the chip of what is shown now is checked.
        val shownTheme = viewModel.themeMode ?: if (isNightNow()) ThemeMode.DARK else ThemeMode.LIGHT
        binding.chipGroupTheme.check(if (shownTheme == ThemeMode.DARK) R.id.chip_theme_dark else R.id.chip_theme_light)
        binding.chipGroupTheme.setOnCheckedStateChangeListener { _, ids ->
            val mode = if (ids.firstOrNull() == R.id.chip_theme_dark) ThemeMode.DARK else ThemeMode.LIGHT
            viewModel.saveTheme(mode)
            // Android redraws the screens in the new theme; this screen stays open.
            AppCompatDelegate.setDefaultNightMode(mode.nightMode)
        }

        binding.buttonSignOut.setOnClickListener { confirmSignOut(email) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // An open dialog holds the activity, so close it together with the view.
        dialog?.dismiss()
        dialog = null
        _binding = null
    }

    /** The app's language: the one chosen here, or the phone's if none was chosen yet. */
    private fun currentLanguage(): String? =
        AppCompatDelegate.getApplicationLocales()[0]?.language
            ?: ConfigurationCompat.getLocales(resources.configuration)[0]?.language

    /** True when the screens are drawn in the dark theme right now. */
    private fun isNightNow(): Boolean =
        resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    /** Asks first, then signs out and goes back to the sign-in screen. My data stays on the phone. */
    private fun confirmSignOut(email: String) {
        dialog =
            MaterialAlertDialogBuilder(requireContext())
                .setMessage(getString(R.string.sign_out_confirm, email))
                .setPositiveButton(R.string.sign_out) { _, _ ->
                    viewModel.signOut()
                    findNavController().navigate(R.id.action_global_login)
                }.setNegativeButton(R.string.action_cancel, null)
                .show()
    }

    private companion object {
        const val ENGLISH = "en"
        const val BULGARIAN = "bg"
    }
}
