/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.Navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import com.digital_tectonics.about.data.AboutData
import com.digital_tectonics.about.utils.AboutDataManager
import com.digital_tectonics.about.utils.createEmailCompanyIntent
import com.digital_tectonics.about.utils.getVersionName
import com.digital_tectonics.about.utils.launchEmailActivity
import com.digital_tectonics.adcontrol.util.AdConsentManager
import com.digital_tectonics.adcontrol.util.OnFragmentInteractionListener
import com.digital_tectonics.adcontrol.viewmodel.AdControllerViewModel
import com.digital_tectonics.eveminingtimer.constant.*
import com.digital_tectonics.eveminingtimer.databinding.ActivityMainBinding
import com.digital_tectonics.eveminingtimer.dialog.DialogUtil
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.manager.SystemAlarmManager
import com.digital_tectonics.eveminingtimer.remote_config.FirebaseKey
import com.digital_tectonics.eveminingtimer.ui.MiningTimerFragment
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.material.navigation.NavigationView
import com.google.android.play.core.review.ReviewManagerFactory
import java.util.*

/**
 * MainActivity
 *
 * @author Daniel Randall on 6/17/18.
 */
class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener,
    OnFragmentInteractionListener {

    private lateinit var binding: ActivityMainBinding
    private val drawer_layout get() = binding.drawerLayout
    private val nav_view get() = binding.navView
    private val mainAdView get() = binding.mainAdView
    private val tvTitle get() = binding.tvTitle

    private lateinit var sharedViewModel: SharedViewModel
    private val adsViewModel by viewModels<AdControllerViewModel>()
    private lateinit var navController: NavController
    private lateinit var adMobAdView: AdView

    private lateinit var ringTone: Ringtone
    private var highlightOnStartMenuIndex: Int = 1
    private var currentlySelectedMenuItemId: Int = 0

    private var isExactAlarmNeeded = false
    private val notificationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            AnalyticsUtil.sendEvent("NotificationPermission", "Granted", isGranted.toString())
            if (isExactAlarmNeeded) promptForExactAlarms()
        }

    /* TODO: Refactor this out */
    private val viewAdsState = mapOf<Int, Boolean>(
        R.id.nav_dock to true,
        R.id.nav_timer to true,
        R.id.nav_timer_setup to true,
        R.id.nav_efficiency_score to false,
        R.id.nav_ice_timer to true,
        R.id.nav_settings to false,
        R.id.nav_feedback to true,
        R.id.nav_support to false,
        R.id.nav_donation to true,
        R.id.nav_about to true,
        R.id.nav_donation to false,
        0 to false,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        RemoteConfigManager.fetchRemoteConfigData(this@MainActivity)
        super.onCreate(savedInstanceState)
        // Light system bar icons over the dark background art, on every Android version
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarInsets()
        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener {
            drawer_layout.openDrawer(GravityCompat.START)
        }
        sharedViewModel = ViewModelProvider(this).get(SharedViewModel::class.java)
//        For Ad Mediation Testing - Enable the implementation too
//        MediationTestSuite.launch(this)
        nav_view.setNavigationItemSelectedListener(this@MainActivity)
        // TODO: Remove Index control for dynamic control
        currentlySelectedMenuItemId = nav_view.menu.getItem(highlightOnStartMenuIndex).itemId
        nav_view.menu.getItem(highlightOnStartMenuIndex).isChecked = true
        nav_view.getHeaderView(0).setOnClickListener { _ ->
            launchEmailActivity(
                getString(R.string.company_email),
                getString(R.string.about_email_intent),
            )
            AnalyticsUtil.sendEvent("Email", "Nav Header", "Tapped")
        }

        // RingtoneManager.TYPE_NOTIFICATION
        ringTone = RingtoneManager.getRingtone(
            this@MainActivity,
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        )

        getNavController()

        val storedShipData = this.let { PrefUtil.getShipData(it) }
        if (storedShipData != null) {
            sharedViewModel.setShipData(shipData = storedShipData)
        } else if (savedInstanceState == null) {
            // Only on a fresh start: when recreated (e.g. rotated on a tablet) the nav host has
            // already restored the screen the user was on
            val isDockShown = RemoteConfigManager.getBoolean(FirebaseKey.DOCK_SHOWN)
            // TODO: Handle Deeplink navigation as this currently will override it
            if (isDockShown) {
                navController.navigate(R.id.dock_fragment)
                currentlySelectedMenuItemId = nav_view.menu.findItem(R.id.nav_dock).itemId
                nav_view.menu.findItem(R.id.nav_dock).isChecked = true
            } else {
                navController.navigate(R.id.mining_setup_fragment)
                currentlySelectedMenuItemId = nav_view.menu.findItem(R.id.nav_timer_setup).itemId
                nav_view.menu.findItem(R.id.nav_timer_setup).isChecked = true
            }
        }

        // For users that open the app second time
        if (PrefUtil.getUserAppUses(this@MainActivity) >= 2) {
            if (!PrefUtil.didPromptUserForRatingToday(this@MainActivity)) {
                val manager = ReviewManagerFactory.create(this)
                DialogUtil.showAppRatingDialog(this@MainActivity, manager)
            } else if (PrefUtil.didPromptUserWithWhatsNew(this@MainActivity)) {
                // TODO: Prompt What's New Dialog
                DialogUtil.showWhatsNewDialog(this@MainActivity)
            }
        }

        setupBannerAd()

        sharedViewModel.fragmentId.observe(this, { fragmentId ->
            setFragmentForLeftHandNav(fragmentId)
        })

        adsViewModel.isShowingAds.observe(this, {
            adMobAdView.isVisible = it && AdConsentManager.canRequestAds(this)
        })

        if (savedInstanceState == null) {
            handleDeepLink(intent)
        }
        onBackPressedDispatcher.addCallback(this) { handleBack() }
        gatherAdConsent()

        val languageCode = PrefUtil.getLanguageSelection(this)
        if (languageCode != null) {
            setDisplayLocal(languageCode)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLink(intent)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        AnalyticsUtil.sendEvent("LeftNavOpened")
        if (!::navController.isInitialized) {
            getNavController()
        }
        var hasSwitchFrag = false
        if (item.itemId != currentlySelectedMenuItemId) {
            hasSwitchFrag = true

            handleMainBannerAdViewDisplay(item.itemId)
            when (item.itemId) {
                R.id.nav_dock -> {
                    try {
                        findNavController(this, R.id.navHostFragment).navigate(R.id.dock_fragment)
                    } catch (error: UninitializedPropertyAccessException) {
                        AnalyticsUtil.sendEvent("Error", "Dock", error.message ?: "Error")
                    }
                }
                R.id.nav_timer -> {
                    navController.navigate(R.id.mining_timing_fragment)
                }
                R.id.nav_timer_setup -> {
                    navController.navigate(R.id.mining_setup_fragment)
                }
                R.id.nav_efficiency_score -> {
                    navController.navigate(R.id.mining_efficiency_fragment)
                }
                R.id.nav_ice_timer -> {
                    navController.navigate(R.id.ice_belt_timer_fragment)
                }
                R.id.nav_settings -> {
                    navController.navigate(R.id.settings_fragment)
                }
                R.id.nav_feedback -> {
                    navController.navigate(R.id.feedback_fragment)
                }
                R.id.nav_support -> {
                    navController.navigate(R.id.support_fragment)
                }
                R.id.nav_rate_app -> {
                    drawer_layout.closeDrawers()
                    val manager = ReviewManagerFactory.create(this)
                    DialogUtil.showAppRatingDialog(this, manager)
                    hasSwitchFrag = false
                }
                R.id.nav_view_twitch -> {
                    val intent = Intent(this, WebActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    intent.putExtra(WebActivity.DESTINATION_KEY, WebActivity.TWITCH)
                    drawer_layout.closeDrawers()
                    startActivity(intent)
                }
                R.id.nav_share -> {

                }
                R.id.nav_send -> {

                }
                R.id.nav_join_discord -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DISCORD_INVITE_URL))
                    startActivity(intent)
                    hasSwitchFrag = false
                }
                R.id.nav_donation -> {
                    navController.navigate(R.id.donation_fragment)
                }
                R.id.nav_ad_privacy -> {
                    drawer_layout.closeDrawers()
                    AdConsentManager.showPrivacyOptions(this)
                    hasSwitchFrag = false
                }
                R.id.nav_whats_new -> {
                    drawer_layout.closeDrawers()
                    DialogUtil.showWhatsNewDialog(this@MainActivity)
                    hasSwitchFrag = false
                }
                R.id.nav_about -> {
                    if (!AboutDataManager.isPopulated) {
                        AboutDataManager.setAboutData(
                            AboutData(
                                getDrawable(R.mipmap.ic_launcher_round),
                                getString(R.string.company_name),
                                getString(R.string.company_website),
                                this.getVersionName(),
                                APP_STORE_URL,
                                YOUTUBE_URL,
                                GITHUB_URL,
                            ),
                            Intent(applicationContext, WebActivity::class.java),
                            createEmailCompanyIntent(
                                getString(R.string.company_email),
                                getString(R.string.about_email_intent)
                            ),
                            AnalyticsUtil.getAnalyticsInstance(),
                        )
                    }
                    setNavBarTitle(R.string.action_about)
                    navController.navigate(R.id.about_fragment)
                }
            }
        }
        AnalyticsUtil.sendEvent(
            AnalyticsUtil.LEFT_NAV,
            AnalyticsUtil.DESTINATION,
            item.title.toString()
        )
        if (hasSwitchFrag) {
            currentlySelectedMenuItemId = item.itemId
            drawer_layout.closeDrawers()
            return true
        }
        return false
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
        // Remote Config navigation
        val isDonationShown = RemoteConfigManager.getBoolean(FirebaseKey.DONATION_SHOWN)
        Log.d(TAG, "isDonationShown: $isDonationShown")
        nav_view.menu.findItem(R.id.nav_donation).isVisible = isDonationShown

        // Ads
        adsViewModel.setAdsShowingStatus(
            if (System.currentTimeMillis() < PrefUtil.getAdDisplayPauseDateTime(this)) {
                false
            } else {
                PrefUtil.setAdDisplayState(this, true)
                true
            }
        )
        handleMainBannerAdViewDisplay(currentlySelectedMenuItemId)
        Log.d(
            TAG,
            "Ad Visibility: ${getVisibilityState(mainAdView)}, isShowingAds: ${adsViewModel.getWillAdsShown()}"
        )
    }

    override fun onSupportNavigateUp() =
        findNavController(this, R.id.navHostFragment).navigateUp()

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
        if (System.currentTimeMillis() < PrefUtil.getAdDisplayPauseDateTime(this)) {
            PrefUtil.setAdDisplayState(this, adsViewModel.getWillAdsShown())
        }
        adsViewModel.cancelAdLoadTimer()
        adsViewModel.setAdsShowingStatus(false)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
        PrefUtil.setAdDisplayState(this, true)
        adsViewModel.cancelAdLoadTimer()
        if (::adMobAdView.isInitialized) {
            adMobAdView.destroy()
        }
    }

    override fun onFragmentInteraction(rewardType: String?) {
        Log.d(TAG, "Reward: $rewardType")
        adsViewModel.setAdsShowingStatus(false)
        val timeCount = if (BuildConfig.DEBUG) {
            System.currentTimeMillis() + ONE_MINUTES
        } else {
            System.currentTimeMillis() + ONE_HOUR
        }
        PrefUtil.setAdDisplayPauseDateTime(this, timeCount)
        PrefUtil.setAdDisplayState(this, adsViewModel.getWillAdsShown())

        Log.d(TAG, "Visibility: " + getVisibilityState(mainAdView))
    }

    /**
     * Used to set the Left Hand Nav to the right value
     * @param leftHandNavId [Int]
     */
    fun setFragmentForLeftHandNav(leftHandNavId: Int) {
        if (leftHandNavId != 0) {
            nav_view.setCheckedItem(leftHandNavId)
            currentlySelectedMenuItemId = leftHandNavId
            handleMainBannerAdViewDisplay(leftHandNavId)
        }
    }

    /**
     * Set the Nav Bar Title with a string resource Id
     * @param titleId [Int] optional
     */
    fun setNavBarTitle(titleId: Int?) {
        setNavBarTitle(titleId?.let { getString(it) } ?: "")
    }

    private fun setNavBarTitle(titleText: String) {
//        toolbar.title = titleText
        tvTitle.text = titleText
    }

    /**
     * Update the Language to the selected Value
     * @param languageCode [String]
     */
    fun setDisplayLocal(languageCode: String) {
        when (languageCode) {
            Resources.getSystem().configuration.locale.language -> {
                // System based Language selection
                if (languageCode != resources.configuration.locale.language) {
                    updateDisplayedLanguage(languageCode)
                } else {
//                    PrefUtil.setLanguageSelection(this, -1)
                }
            }
            resources.configuration.locale.language -> {
                Unit
            }
            else -> {
                updateDisplayedLanguage(languageCode)
            }
        }
    }

    /**
     * Set Window Flags
     * @param isOn [Boolean]
     */
    fun setWindowFlags(isOn: Boolean) {
        Log.d(TAG, "Window Locked On: $isOn")
        if (isOn) {
            Log.d(TAG, "Window: FLAG_KEEP_SCREEN_ON")
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.addFlags(WindowManager.LayoutParams.FIRST_APPLICATION_WINDOW)
        }
    }

    /**
     * Get user's Ringtone for sounds
     * @return [Ringtone]
     */
    fun getRingtone(): Ringtone {
        return if (::ringTone.isInitialized) {
            ringTone
        } else {
            RingtoneManager.getRingtone(
                this@MainActivity,
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            )
        }
    }

    private fun getNavController() {
        // @see Google Defect tracker https://issuetracker.google.com/issues/142847973
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHostFragment.navController
    }

    /**
     * The reward link is handled by the nav_graph
     */
    private fun handleDeepLink(intent: Intent) {
        Log.d(TAG, "Deep Link: ${intent.data}")
        if (intent.data?.lastPathSegment == FEEDBACK) {
            navController.navigate(R.id.feedback_fragment)
        }
    }

    /**
     * Back closes the menu, then returns to the Timer, and then leaves the app
     */
    private fun handleBack() {
        when {
            drawer_layout.isDrawerOpen(GravityCompat.START) -> drawer_layout.closeDrawers()
            navController.currentDestination?.id == R.id.mining_timing_fragment -> moveTaskToBack(true)
            else -> {
                navController.navigate(R.id.mining_timing_fragment)
                nav_view.menu.findItem(R.id.nav_timer).isChecked = true
                currentlySelectedMenuItemId = R.id.nav_timer
                handleMainBannerAdViewDisplay(currentlySelectedMenuItemId)
            }
        }
    }

    /**
     * The background art is drawn behind the status and navigation bars, while the ad, toolbar,
     * screens and drawer header are kept clear of them (and of any display cutout).
     */
    private fun applySystemBarInsets() {
        val navHeader = nav_view.getHeaderView(0)
        val headerPaddingTop = navHeader.paddingTop
        val headerHeight = navHeader.layoutParams.height
        ViewCompat.setOnApplyWindowInsetsListener(binding.mainContent) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            mainAdView.updatePadding(left = bars.left, top = bars.top, right = bars.right)
            binding.toolbar.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                leftMargin = bars.left
                rightMargin = bars.right
            }
            binding.navHostFragment.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                leftMargin = bars.left
                rightMargin = bars.right
                bottomMargin = bars.bottom
            }
            navHeader.updatePadding(top = headerPaddingTop + bars.top)
            if (headerHeight > 0) {
                navHeader.updateLayoutParams { height = headerHeight + bars.top }
            }
            // Left unconsumed so the navigation drawer still receives them
            insets
        }
    }

    private fun setupBannerAd() {
        adMobAdView = AdView(this).apply {
            isVisible = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            adUnitId = if (BuildConfig.DEBUG) BANNER_AD_UNIT_ID_TEST else BANNER_AD_UNIT_ID
            setAdSize(
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                    this@MainActivity,
                    resources.configuration.screenWidthDp,
                )
            )
        }
        mainAdView.addView(
            adMobAdView,
            ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_PARENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT,
            ),
        )
    }

    private fun gatherAdConsent() {
        AdConsentManager.gatherConsent(
            activity = this,
            onAdsAllowed = { handleMainBannerAdViewDisplay(currentlySelectedMenuItemId) },
            onFinished = { updateAdPrivacyMenuItem() },
        )
        updateAdPrivacyMenuItem()
    }

    private fun updateAdPrivacyMenuItem() {
        nav_view.menu.findItem(R.id.nav_ad_privacy).isVisible =
            AdConsentManager.isPrivacyOptionsRequired(this)
    }

    /**
     * Ask for what is needed to tell the user that the timer is done while the app is closed
     */
    fun requestTimerPermissions() {
        isExactAlarmNeeded = true
        if (!requestNotificationPermission()) {
            promptForExactAlarms()
        }
    }

    /**
     * @return true if the user is being asked
     */
    fun requestNotificationPermission(): Boolean {
        val isNeeded = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (isNeeded) {
            notificationPermissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        return isNeeded
    }

    private fun promptForExactAlarms() {
        isExactAlarmNeeded = false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            SystemAlarmManager.canScheduleExactAlarms(this) ||
            PrefUtil.didPromptForExactAlarms(this)
        ) return

        PrefUtil.setPromptedForExactAlarms(this)
        AlertDialog.Builder(this)
            .setTitle(R.string.exact_alarm_title)
            .setMessage(R.string.exact_alarm_message)
            .setNegativeButton(R.string.not_now, null)
            .setPositiveButton(R.string.action_settings) { _, _ ->
                startActivity(
                    Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.fromParts("package", packageName, null),
                    )
                )
            }
            .show()
    }

    private fun updateDisplayedLanguage(languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration()
        config.locale = locale
        baseContext.resources.updateConfiguration(
            config,
            baseContext.resources.displayMetrics
        )
        // TODO: Determine how to use the following
//        baseContext.createConfigurationContext(config)
        this.recreate()
    }

    private fun handleMainBannerAdViewDisplay(locationId: Int) {
        if (viewAdsState.containsKey(locationId)) {
            when {
                viewAdsState[locationId] == false -> {
                    adMobAdView.isVisible = false
                    adsViewModel.cancelAdLoadTimer()
                }
                adsViewModel.getWillAdsShown() -> {
                    if (adsViewModel.hasAdToShow.value == true) {
                        adsViewModel.startAdTimer(adMobAdView)
                    } else {
                        val adRotationLength = RemoteConfigManager.getInt(
                            FirebaseKey.AD_ROTATIONAL_LENGTH,
                            30
                        ) * ONE_SECOND
                        adsViewModel.setAdViews(
                            adView = adMobAdView,
                            analyticsCallback = AnalyticsUtil::sendEvent,
                            adInterval = adRotationLength,
                        )
                    }
                    adMobAdView.isVisible = AdConsentManager.canRequestAds(this)
                }
                else -> {
                    adMobAdView.isVisible = false
                    adsViewModel.cancelAdLoadTimer()
                }
            }
        }
    }

    private fun getVisibilityState(view: View): String =
        if (view.visibility == 0) { "VISIBLE" } else "GONE"

    companion object {
        private val TAG: String = MainActivity::class.java.simpleName

        const val FEEDBACK = "Feedback"
        private const val BANNER_AD_UNIT_ID = "ca-app-pub-2172108039355131/5284256123"
        private const val BANNER_AD_UNIT_ID_TEST = "ca-app-pub-3940256099942544/9214589741"
    }
}
