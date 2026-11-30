package com.equilibra.app

import android.content.res.Configuration
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import androidx.core.view.MenuProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.equilibra.app.data.repository.AuthRepository
import com.equilibra.app.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * The only activity (single-activity architecture). It hosts the toolbar, the bottom
 * navigation and a NavHostFragment; each section of the app is a fragment inside it.
 * It opens on the sign-in screen when nobody is signed in.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var navHostFragment: NavHostFragment
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    /** Hilt puts the one AuthRepository of the app here before onCreate runs. */
    @Inject lateinit var authRepository: AuthRepository

    /** The bottom bar is hidden while the keyboard is open and on the sign-in screen. */
    private var keyboardOpen = false
    private var onLoginScreen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep content out from under the status bar. While the keyboard is open, hide the
        // bottom bar and end the screen right above the keyboard, so the form has room.
        // When the keyboard is closed, the bottom bar handles the navigation-bar inset itself.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            keyboardOpen = insets.isVisible(WindowInsetsCompat.Type.ime())
            updateBottomBar()
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, if (keyboardOpen) keyboard.bottom else 0)
            insets
        }

        setSupportActionBar(binding.toolbar)

        navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // The start screen depends on the account: Me when signed in, otherwise sign-in.
        // Firebase remembers the signed-in user, so after a restart the app opens on Me.
        // After a rotation, setGraph also brings back the screens that were open.
        val graph = navController.navInflater.inflate(R.navigation.nav_graph)
        graph.setStartDestination(if (authRepository.isSignedIn) R.id.selfAssessmentFragment else R.id.loginFragment)
        navController.setGraph(graph, null)

        // The five bottom-bar sections and the sign-in screen are top-level: no back arrow on them.
        appBarConfiguration = AppBarConfiguration(TAB_TITLES.keys + R.id.loginFragment)
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNav.setupWithNavController(navController)

        // On the sign-in screen: no bottom bar, no Profile button, but the БГ / EN button.
        navController.addOnDestinationChangedListener { _, destination, _ ->
            onLoginScreen = destination.id == R.id.loginFragment
            updateBottomBar()
            invalidateMenu()
        }

        // Toolbar buttons: Profile, and БГ / EN on the sign-in screen. Passing `this` ties them to the activity lifecycle.
        addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(
                    menu: Menu,
                    menuInflater: MenuInflater,
                ) {
                    menuInflater.inflate(R.menu.main_toolbar_menu, menu)
                }

                override fun onPrepareMenu(menu: Menu) {
                    menu.findItem(R.id.action_profile)?.isVisible = !onLoginScreen
                    menu.findItem(R.id.action_switch_language)?.isVisible = onLoginScreen
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean =
                    when (menuItem.itemId) {
                        R.id.action_switch_language -> {
                            switchLanguage()
                            true
                        }

                        R.id.action_profile -> {
                            if (navController.currentDestination?.id != R.id.profileFragment) {
                                navController.navigate(R.id.profileFragment)
                            }
                            true
                        }

                        else -> {
                            false
                        }
                    }
            },
            this,
        )
    }

    private fun updateBottomBar() {
        binding.bottomNav.isVisible = !keyboardOpen && !onLoginScreen
    }

    /**
     * On the sign-in screen: switches only this app between English and Bulgarian, whatever the phone's language is.
     * AndroidX saves the choice. Because the manifest says this activity handles "locale"
     * changes, Android doesn't rebuild the screen; it calls onConfigurationChanged instead.
     */
    private fun switchLanguage() {
        // The language chosen with this button, or the phone's language if none was chosen yet.
        val current =
            AppCompatDelegate.getApplicationLocales()[0]?.language
                ?: ConfigurationCompat.getLocales(resources.configuration)[0]?.language
        val next = if (current == BULGARIAN) ENGLISH else BULGARIAN
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(next))
    }

    /**
     * Called instead of rebuilding the activity when the language changes. The resources
     * already return the new language here, so every text on screen is set again.
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateTexts()
    }

    private fun updateTexts() {
        // Bottom bar tabs.
        TAB_TITLES.forEach { (id, title) ->
            binding.bottomNav.menu
                .findItem(id)
                ?.title = getString(title)
        }

        // The toolbar shows the destination's label, which was read once from nav_graph.xml.
        DESTINATION_TITLES.forEach { (id, title) -> navController.graph.findNode(id)?.label = getString(title) }
        supportActionBar?.title = navController.currentDestination?.label

        // The БГ / EN button: Android creates the toolbar menu again.
        invalidateMenu()

        // The screen that is open: rebuild only its view, so its layout is inflated again with
        // the new texts. The fragment and its ViewModel stay, so loaded data is kept.
        // Screens further back get the new texts when the user returns to them.
        // The open screen is the fragment shown in the NavHostFragment's container (the same id).
        val fragmentManager = navHostFragment.childFragmentManager
        val current = fragmentManager.findFragmentById(R.id.nav_host_fragment) ?: return
        fragmentManager.beginTransaction().detach(current).commitNow()
        fragmentManager.beginTransaction().attach(current).commitNow()
    }

    override fun onSupportNavigateUp(): Boolean = navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()

    private companion object {
        const val ENGLISH = "en"
        const val BULGARIAN = "bg"

        /** The five bottom-bar sections and their titles. */
        val TAB_TITLES =
            mapOf(
                R.id.selfAssessmentFragment to R.string.nav_self_assessment,
                R.id.habitsFragment to R.string.nav_habits,
                R.id.prioritiesFragment to R.string.nav_priorities,
                R.id.decisionsFragment to R.string.nav_decisions,
                R.id.mySystemFragment to R.string.nav_my_system,
            )

        /** Every screen and its toolbar title, the same as android:label in nav_graph.xml. */
        val DESTINATION_TITLES =
            TAB_TITLES +
                mapOf(
                    R.id.wheelEditFragment to R.string.wheel_edit_title,
                    R.id.selfEditFragment to R.string.section_self_assessment,
                    R.id.findingEditFragment to R.string.finding_edit_title,
                    R.id.decisionEditFragment to R.string.decision_edit_title,
                    R.id.loginFragment to R.string.login_title,
                    R.id.profileFragment to R.string.profile_title,
                )
    }
}
