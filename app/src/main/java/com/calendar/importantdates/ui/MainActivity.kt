package com.calendar.importantdates.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.FrameLayout
import com.yandex.mobile.ads.banner.BannerAdSize
import com.yandex.mobile.ads.banner.BannerAdView
import com.yandex.mobile.ads.banner.BannerAdEventListener
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import kotlin.math.roundToInt
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.calendar.importantdates.ui.theme.ThemePrefs
import com.calendar.importantdates.ui.theme.GlassBackdropDrawable
import com.calendar.importantdates.ui.theme.LiquidGlassDrawable
import com.calendar.importantdates.ui.theme.LightGlassStyle
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.calendar.importantdates.R
import com.calendar.importantdates.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private var bannerAd: BannerAdView? = null
    private var bannerLoaded = false
    private var bannerRequested = false

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handle if needed */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(ThemePrefs.themeRes(this))
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyPaletteBackground()
        val darkTheme = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val palette = ThemePrefs.paletteIndex(this)
        val density = resources.displayMetrics.density
        binding.bottomNavigation.background = LiquidGlassDrawable(darkTheme, palette, density, 33f)
        binding.btnAppearance.background = LiquidGlassDrawable(darkTheme, palette, density, 22f)
        binding.btnToday.background = LiquidGlassDrawable(darkTheme, palette, density, 22f)
        binding.tvPreviewBadge.background = LiquidGlassDrawable(darkTheme, palette, density, 16f)
        if (!darkTheme) {
            binding.btnAppearance.elevation = 2.5f * density
            binding.btnToday.elevation = 2.5f * density
            binding.bottomNavigation.elevation = 4f * density
            LightGlassStyle.pressFeedback(binding.btnAppearance)
            LightGlassStyle.pressFeedback(binding.btnToday)
        }

        val isDebug = (applicationInfo.flags and
            android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        binding.tvPreviewBadge.visibility = if (isDebug) View.VISIBLE else View.GONE
        binding.btnAppearance.setOnClickListener { showAppearanceChooser() }
        binding.btnHeaderBack.setOnClickListener { navController.navigateUp() }

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)
        binding.btnToday.setOnClickListener {
            if (navController.currentDestination?.id == R.id.calendarFragment) {
                navHostFragment.childFragmentManager.setFragmentResult("glass_go_today", Bundle())
            } else {
                navController.popBackStack(R.id.calendarFragment, false)
                navHostFragment.childFragmentManager.setFragmentResult("glass_go_today", Bundle())
            }
        }
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isCalendar = destination.id == R.id.calendarFragment
            val topLevel = isCalendar || destination.id == R.id.eventsListFragment
            binding.tvHeaderTitle.text = when (destination.id) {
                R.id.calendarFragment -> "Календарь"
                R.id.eventsListFragment -> "События"
                else -> "Добавить событие"
            }
            binding.btnHeaderBack.visibility = if (topLevel) View.GONE else View.VISIBLE
            binding.btnToday.visibility = if (isCalendar) View.VISIBLE else View.GONE
            if (isCalendar) {
                if (!bannerRequested) loadCalendarBanner()
                binding.calendarBannerContainer.visibility =
                    if (bannerLoaded) View.VISIBLE else View.GONE
            } else {
                binding.calendarBannerContainer.visibility = View.GONE
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun applyPaletteBackground() {
        val dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        binding.root.background = GlassBackdropDrawable(dark, ThemePrefs.paletteIndex(this))
    }

    private fun showAppearanceChooser() {
        val options = arrayOf(
            "☀ Светлая тема",
            "☾ Тёмная тема",
            "◐ Как в системе",
            "🎲 Случайная палитра",
            "Выбрать цвет"
        )
        MaterialAlertDialogBuilder(this)
            .setTitle("Оформление")
            .setItems(options) { _, choice ->
                when (choice) {
                    0, 1, 2 -> {
                        val mode = when (choice) {
                            0 -> AppCompatDelegate.MODE_NIGHT_NO
                            1 -> AppCompatDelegate.MODE_NIGHT_YES
                            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                        }
                        ThemePrefs.saveNightMode(this, mode)
                        AppCompatDelegate.setDefaultNightMode(mode)
                        recreate()
                    }
                    3 -> {
                        ThemePrefs.randomizePalette(this)
                        recreate()
                    }
                    4 -> showPaletteChooser()
                }
            }
            .show()
    }

    private fun showPaletteChooser() {
        val options = arrayOf("Лавандовая", "Ледяная голубая", "Бирюзовая", "Графитовая")
        MaterialAlertDialogBuilder(this)
            .setTitle("Цветовая палитра")
            .setSingleChoiceItems(options, ThemePrefs.paletteIndex(this)) { dialog, selected ->
                ThemePrefs.savePalette(this, selected)
                dialog.dismiss()
                recreate()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun loadCalendarBanner() {
        bannerRequested = true
        val container = binding.calendarBannerContainer
        container.post {
            if (isDestroyed || isFinishing) return@post
            val widthPixels = if (container.width > 0) container.width else resources.displayMetrics.widthPixels
            val widthDp = (widthPixels / resources.displayMetrics.density).roundToInt()
            val ad = BannerAdView(this)
            bannerAd = ad
            container.addView(ad, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
            ))
            ad.setAdSize(BannerAdSize.sticky(this, widthDp))
            ad.setBannerAdEventListener(object : BannerAdEventListener {
                override fun onAdLoaded() {
                    if (isDestroyed || isFinishing) return
                    bannerLoaded = true
                    if (navController.currentDestination?.id == R.id.calendarFragment) {
                        container.visibility = View.VISIBLE
                    }
                }
                override fun onAdFailedToLoad(adRequestError: AdRequestError) {
                    bannerLoaded = false
                    container.visibility = View.GONE
                }
                override fun onAdClicked() = Unit
                override fun onImpression(impressionData: ImpressionData?) = Unit
            })
            ad.loadAd(AdRequest.Builder("R-M-20479975-1").build())
        }
    }

    override fun onDestroy() {
        bannerAd?.destroy()
        bannerAd = null
        super.onDestroy()
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
