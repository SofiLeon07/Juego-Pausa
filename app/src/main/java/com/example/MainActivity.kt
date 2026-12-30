package com.example

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.model.AppDestination
import com.example.model.ThemeMode
import com.example.ui.PausaViewModel
import com.example.ui.fragments.BreatheFragment
import com.example.ui.fragments.FocusFragment
import com.example.ui.fragments.HomeFragment
import com.example.ui.fragments.SettingsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigationrail.NavigationRailView
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: PausaViewModel by viewModels()

    private var bottomNavigation: BottomNavigationView? = null
    private var navigationRail: NavigationRailView? = null
    private var isUpdatingSelection = false

    private val backPressedCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            viewModel.navigateTo(AppDestination.HOME)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val fragmentContainer = findViewById<FragmentContainerView>(R.id.fragment_container)
        bottomNavigation = findViewById(R.id.bottom_navigation)
        navigationRail = findViewById(R.id.navigation_rail)

        applyEdgeToEdgeInsets(fragmentContainer)
        setupNavigationListeners()
        onBackPressedDispatcher.addCallback(this, backPressedCallback)

        if (savedInstanceState == null) {
            showDestinationFragment(AppDestination.HOME)
        }

        observeNavigationAndTheme()
    }

    private fun applyEdgeToEdgeInsets(fragmentContainer: FragmentContainerView) {
        val bottomNav = bottomNavigation
        val rail = navigationRail

        ViewCompat.setOnApplyWindowInsetsListener(fragmentContainer) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.updatePadding(
                top = bars.top,
                left = if (rail != null) 0 else bars.left,
                right = bars.right,
                bottom = if (bottomNav != null) 0 else bars.bottom,
            )
            insets
        }

        bottomNav?.let { nav ->
            ViewCompat.setOnApplyWindowInsetsListener(nav) { view, insets ->
                val navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
                view.updatePadding(bottom = navBars.bottom)
                insets
            }
        }

        rail?.let { railView ->
            ViewCompat.setOnApplyWindowInsetsListener(railView) { view, insets ->
                val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
                view.updatePadding(
                    top = bars.top,
                    left = bars.left,
                    bottom = bars.bottom,
                )
                insets
            }
        }
    }

    private fun setupNavigationListeners() {
        val onItemSelected: (Int) -> Boolean = { itemId ->
            if (!isUpdatingSelection) {
                destinationForMenuId(itemId)?.let { destination ->
                    viewModel.navigateTo(destination)
                }
            }
            true
        }

        bottomNavigation?.setOnItemSelectedListener { item -> onItemSelected(item.itemId) }
        navigationRail?.setOnItemSelectedListener { item -> onItemSelected(item.itemId) }
    }

    private fun observeNavigationAndTheme() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState
                        .map { it.currentDestination }
                        .distinctUntilChanged()
                        .collect { destination ->
                            showDestinationFragment(destination)
                            syncSelectedNavItem(destination)
                            backPressedCallback.isEnabled = destination != AppDestination.HOME
                        }
                }

                launch {
                    viewModel.uiState
                        .map { it.preferences.themeMode }
                        .distinctUntilChanged()
                        .collect { mode ->
                            val nightMode = when (mode) {
                                ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                                ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                                ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                            }
                            if (AppCompatDelegate.getDefaultNightMode() != nightMode) {
                                AppCompatDelegate.setDefaultNightMode(nightMode)
                            }
                        }
                }
            }
        }
    }

    private fun showDestinationFragment(destination: AppDestination) {
        val targetTag = tagForDestination(destination)
        val transaction = supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)

        // Hide all existing Pausa fragments except target
        AppDestination.entries.forEach { entry ->
            val tag = tagForDestination(entry)
            val existing = supportFragmentManager.findFragmentByTag(tag)
            if (existing != null && tag != targetTag) {
                transaction.hide(existing)
            }
        }

        val targetFragment = supportFragmentManager.findFragmentByTag(targetTag)
        if (targetFragment == null) {
            transaction.add(R.id.fragment_container, createFragment(destination), targetTag)
        } else {
            transaction.show(targetFragment)
        }

        transaction.commit()
    }

    private fun syncSelectedNavItem(destination: AppDestination) {
        val menuId = menuIdForDestination(destination)
        isUpdatingSelection = true
        if (bottomNavigation?.selectedItemId != menuId) {
            bottomNavigation?.selectedItemId = menuId
        }
        if (navigationRail?.selectedItemId != menuId) {
            navigationRail?.selectedItemId = menuId
        }
        isUpdatingSelection = false
    }

    private fun createFragment(destination: AppDestination): Fragment =
        when (destination) {
            AppDestination.HOME -> HomeFragment.newInstance()
            AppDestination.FOCUS -> FocusFragment.newInstance()
            AppDestination.BREATHE -> BreatheFragment.newInstance()
            AppDestination.SETTINGS -> SettingsFragment.newInstance()
        }

    private fun tagForDestination(destination: AppDestination): String =
        when (destination) {
            AppDestination.HOME -> HomeFragment.TAG
            AppDestination.FOCUS -> FocusFragment.TAG
            AppDestination.BREATHE -> BreatheFragment.TAG
            AppDestination.SETTINGS -> SettingsFragment.TAG
        }

    private fun menuIdForDestination(destination: AppDestination): Int =
        when (destination) {
            AppDestination.HOME -> R.id.nav_home
            AppDestination.FOCUS -> R.id.nav_focus
            AppDestination.BREATHE -> R.id.nav_breathe
            AppDestination.SETTINGS -> R.id.nav_settings
        }

    private fun destinationForMenuId(menuId: Int): AppDestination? =
        when (menuId) {
            R.id.nav_home -> AppDestination.HOME
            R.id.nav_focus -> AppDestination.FOCUS
            R.id.nav_breathe -> AppDestination.BREATHE
            R.id.nav_settings -> AppDestination.SETTINGS
            else -> null
        }
}
