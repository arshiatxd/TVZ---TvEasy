package com.tveasy.app.ui

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.tveasy.app.BuildConfig
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.databinding.ActivityMainBinding
import com.tveasy.app.ui.cartoons.CartoonsFragment
import com.tveasy.app.ui.custom.CustomChannelsFragment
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
    private var useSideRail = false
    private var baseBottomMargin = 0
    private var isTvDevice = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val isNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isNight
            isAppearanceLightNavigationBars = !isNight
        }

        val app = application as TvEasyApp
        lifecycleScope.launch {
            app.repository.ensureStarterSeeded()
        }
        if (savedInstanceState == null) {
            lifecycleScope.launch {
                val res = app.updater.checkForUpdate(BuildConfig.VERSION_NAME, BuildConfig.IS_TV_FLAVOR)
                res.onSuccess { info ->
                    if (info != null && info.tagName != app.prefs.dismissedUpdateTag && !isFinishing) {
                        UpdateDialogController.showUpdateAvailable(this@MainActivity, lifecycleScope, app, info)
                    }
                }
            }
        }

        isTvDevice = DeviceUtils.isTv(this)
        baseBottomMargin = (binding.phoneBottomNav.layoutParams as? android.view.ViewGroup.MarginLayoutParams)?.bottomMargin ?: 0
        useSideRail = isTvDevice || resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        binding.tvNavRail.visibility = if (useSideRail) View.VISIBLE else View.GONE
        binding.phoneBottomNav.visibility = if (useSideRail) View.GONE else View.VISIBLE

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootContainer) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            if (!useSideRail) {
                binding.rootContainer.setPadding(bars.left, 0, bars.right, 0)
                binding.fragmentContainer.setPadding(0, bars.top, 0, 0)
                (binding.phoneBottomNav.layoutParams as? android.view.ViewGroup.MarginLayoutParams)?.let { lp ->
                    lp.bottomMargin = baseBottomMargin + bars.bottom
                    binding.phoneBottomNav.layoutParams = lp
                }
            } else {
                binding.rootContainer.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                binding.fragmentContainer.setPadding(0, 0, 0, 0)
            }
            insets
        }
        ViewCompat.requestApplyInsets(binding.rootContainer)

        binding.phoneNavTabsRow.addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            if ((right - left) != (oldRight - oldLeft) && !useSideRail) {
                repositionPhoneNavDot(animate = false)
            }
        }

        bindNavClicks()

        val initialTab = savedInstanceState?.getInt(STATE_TAB, TAB_TV) ?: TAB_TV
        selectTab(initialTab, forceReplace = savedInstanceState == null)

        if (isTvDevice) {
            binding.railTv.post { binding.railTv.requestFocus() }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val nextSideRail = isTvDevice || newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (nextSideRail != useSideRail) {
            useSideRail = nextSideRail
            binding.tvNavRail.visibility = if (useSideRail) View.VISIBLE else View.GONE
            binding.phoneBottomNav.visibility = if (useSideRail) View.GONE else View.VISIBLE
            ViewCompat.requestApplyInsets(binding.rootContainer)
            selectTab(currentTab, forceReplace = true)
            if (!useSideRail) {
                repositionPhoneNavDot(animate = false)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_TAB, currentTab)
    }

    private fun bindNavClicks() {
        binding.railTv.setOnClickListener { selectTab(TAB_TV) }
        binding.railSports.setOnClickListener { selectTab(TAB_SPORTS) }
        binding.railCartoons.setOnClickListener { selectTab(TAB_CARTOONS) }
        binding.railMovies.setOnClickListener { selectTab(TAB_MOVIES) }
        binding.railCustom.setOnClickListener { selectTab(TAB_CUSTOM) }
        binding.railSettings.setOnClickListener { selectTab(TAB_SETTINGS) }

        binding.bottomTv.setOnClickListener { selectTab(TAB_TV) }
        binding.bottomSports.setOnClickListener { selectTab(TAB_SPORTS) }
        binding.bottomCartoons.setOnClickListener { selectTab(TAB_CARTOONS) }
        binding.bottomMovies.setOnClickListener { selectTab(TAB_MOVIES) }
        binding.bottomCustom.setOnClickListener { selectTab(TAB_CUSTOM) }
        binding.bottomSettings.setOnClickListener { selectTab(TAB_SETTINGS) }
    }

    private fun selectTab(tab: Int, forceReplace: Boolean = false) {
        if (tab == currentTab && !forceReplace) return
        currentTab = tab

        val fragment: Fragment = when (tab) {
            TAB_SPORTS -> SportsFragment()
            TAB_CARTOONS -> CartoonsFragment()
            TAB_MOVIES -> MoviesFragment()
            TAB_CUSTOM -> CustomChannelsFragment()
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
        binding.railCartoons.isSelected = currentTab == TAB_CARTOONS
        binding.railMovies.isSelected = currentTab == TAB_MOVIES
        binding.railCustom.isSelected = currentTab == TAB_CUSTOM
        binding.railSettings.isSelected = currentTab == TAB_SETTINGS

        val navItems = listOf(
            TAB_TV to binding.bottomTv,
            TAB_SPORTS to binding.bottomSports,
            TAB_CARTOONS to binding.bottomCartoons,
            TAB_MOVIES to binding.bottomMovies,
            TAB_CUSTOM to binding.bottomCustom,
            TAB_SETTINGS to binding.bottomSettings
        )
        navItems.forEach { (tab, view) ->
            val selected = currentTab == tab
            view.isSelected = selected
            val targetScale = if (selected) 1.10f else 0.94f
            view.animate().scaleX(targetScale).scaleY(targetScale).setDuration(180).start()
        }

        repositionPhoneNavDot(animate = true)
    }

    private fun repositionPhoneNavDot(animate: Boolean) {
        val navItems = listOf(
            TAB_TV to binding.bottomTv,
            TAB_SPORTS to binding.bottomSports,
            TAB_CARTOONS to binding.bottomCartoons,
            TAB_MOVIES to binding.bottomMovies,
            TAB_CUSTOM to binding.bottomCustom,
            TAB_SETTINGS to binding.bottomSettings
        )
        val activeView = navItems.firstOrNull { it.first == currentTab }?.second ?: binding.bottomTv
        val dot = binding.phoneNavActiveDot
        binding.phoneNavTabsRow.post {
            val dotW = if (dot.width > 0) dot.width else (5 * resources.displayMetrics.density).toInt()
            val targetX = (binding.phoneNavTabsRow.left + activeView.left + (activeView.width - dotW) / 2f) - dot.left
            if (!animate || dot.tag != true) {
                dot.translationX = targetX
                dot.tag = true
            } else {
                dot.animate()
                    .translationX(targetX)
                    .setDuration(220)
                    .setInterpolator(android.view.animation.DecelerateInterpolator())
                    .start()
            }
        }
    }

    companion object {
        private const val STATE_TAB = "current_tab"
        private const val TAB_TV = 0
        private const val TAB_SPORTS = 1
        private const val TAB_CARTOONS = 2
        private const val TAB_MOVIES = 3
        private const val TAB_CUSTOM = 4
        private const val TAB_SETTINGS = 5
    }
}
