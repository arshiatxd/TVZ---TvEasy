package com.tveasy.app.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.tveasy.app.BuildConfig
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.databinding.ActivityMainBinding
import com.tveasy.app.ui.movies.MoviesFragment
import com.tveasy.app.ui.settings.SettingsFragment
import com.tveasy.app.ui.sports.SportsFragment
import com.tveasy.app.ui.tv.LiveTvFragment
import com.tveasy.app.update.UpdateDialogController
import com.tveasy.app.util.DeviceUtils
import kotlinx.coroutines.launch

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentTab = TAB_TV

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val app = application as TvEasyApp
        lifecycleScope.launch {
            app.repository.ensureStarterSeeded()
        }
        if (savedInstanceState == null && app.updater.shouldRunSilentStartupCheck()) {
            lifecycleScope.launch {
                val res = app.updater.checkForUpdate(BuildConfig.VERSION_NAME, BuildConfig.IS_TV_FLAVOR)
                res.onSuccess { info ->
                    if (info != null && info.tagName != app.prefs.dismissedUpdateTag && !isFinishing) {
                        UpdateDialogController.showUpdateAvailable(this@MainActivity, lifecycleScope, app, info)
                    }
                }
            }
        }

        val isTv = DeviceUtils.isTv(this)

        binding.tvNavRail.visibility = if (isTv) View.VISIBLE else View.GONE
        binding.phoneBottomNav.visibility = if (isTv) View.GONE else View.VISIBLE

        bindNavClicks()

        val initialTab = savedInstanceState?.getInt(STATE_TAB, TAB_TV) ?: TAB_TV
        selectTab(initialTab, forceReplace = savedInstanceState == null)

        if (isTv) {
            binding.railTv.post { binding.railTv.requestFocus() }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_TAB, currentTab)
    }

    private fun bindNavClicks() {
        binding.railTv.setOnClickListener { selectTab(TAB_TV) }
        binding.railSports.setOnClickListener { selectTab(TAB_SPORTS) }
        binding.railMovies.setOnClickListener { selectTab(TAB_MOVIES) }
        binding.railSettings.setOnClickListener { selectTab(TAB_SETTINGS) }

        binding.bottomTv.setOnClickListener { selectTab(TAB_TV) }
        binding.bottomSports.setOnClickListener { selectTab(TAB_SPORTS) }
        binding.bottomMovies.setOnClickListener { selectTab(TAB_MOVIES) }
        binding.bottomSettings.setOnClickListener { selectTab(TAB_SETTINGS) }
    }

    private fun selectTab(tab: Int, forceReplace: Boolean = false) {
        if (tab == currentTab && !forceReplace) return
        currentTab = tab

        val fragment: Fragment = when (tab) {
            TAB_SPORTS -> SportsFragment()
            TAB_MOVIES -> MoviesFragment()
            TAB_SETTINGS -> SettingsFragment()
            else -> LiveTvFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()

        updateNavSelection()
    }

    private fun updateNavSelection() {
        binding.railTv.isSelected = currentTab == TAB_TV
        binding.railSports.isSelected = currentTab == TAB_SPORTS
        binding.railMovies.isSelected = currentTab == TAB_MOVIES
        binding.railSettings.isSelected = currentTab == TAB_SETTINGS

        binding.bottomTv.isSelected = currentTab == TAB_TV
        binding.bottomSports.isSelected = currentTab == TAB_SPORTS
        binding.bottomMovies.isSelected = currentTab == TAB_MOVIES
        binding.bottomSettings.isSelected = currentTab == TAB_SETTINGS
    }

    companion object {
        private const val STATE_TAB = "current_tab"
        private const val TAB_TV = 0
        private const val TAB_SPORTS = 1
        private const val TAB_MOVIES = 2
        private const val TAB_SETTINGS = 3
    }
}
