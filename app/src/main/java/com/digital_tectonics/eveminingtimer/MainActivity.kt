/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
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
import com.digital_tectonics.adcontrol.util.OnFragmentInteractionListener
import com.digital_tectonics.adcontrol.viewmodel.AdControllerViewModel
import com.digital_tectonics.eveminingtimer.constant.*
import com.digital_tectonics.eveminingtimer.dialog.DialogUtil
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.remote_config.FirebaseKey
import com.digital_tectonics.eveminingtimer.ui.MiningTimerFragment
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.gms.ads.AdView
import com.google.android.material.navigation.NavigationView
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.firebase.dynamiclinks.ktx.dynamicLinks
import com.google.firebase.ktx.Firebase
import kotlinx.android.synthetic.main.activity_main.*
import java.util.*

/**
 * MainActivity
 *
 * @author Daniel Randall on 6/17/18.
 */
class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener,
    OnFragmentInteractionListener {

    private lateinit var sharedViewModel: SharedViewModel
    private val adsViewModel by viewModels<AdControllerViewModel>()
    private lateinit var navController: NavController
    private lateinit var adMobAdView: AdView

    private lateinit var ringTone: Ringtone
    private var highlightOnStartMenuIndex: Int = 1
    private var currentlySelectedMenuItemId: Int = 0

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
        setContentView(R.layout.activity_main)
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
        if (storedShipData == null) {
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
        } else {
            sharedViewModel.setShipData(shipData = storedShipData)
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

        adMobAdView = findViewById(R.id.adMobAdView)

        sharedViewModel.fragmentId.observe(this, { fragmentId ->
            setFragmentForLeftHandNav(fragmentId)
        })

        adsViewModel.isShowingAds.observe(this, {
            adMobAdView.isVisible = it
        })

        getFirebaseDynamicLink(intent)
        val languageCode = PrefUtil.getLanguageSelection(this)
        if (languageCode != null) {
            setDisplayLocal(languageCode)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        getFirebaseDynamicLink(intent)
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
    }

    override fun onBackPressed() {
        Log.d(TAG, "BackStack Count: " + supportFragmentManager.backStackEntryCount)
        if (supportFragmentManager.fragments.last() is MiningTimerFragment) {
            super.onBackPressed()
        } else {
            Log.d(TAG, "Currently: ${navController.currentDestination}")
            if (navController.currentDestination?.id != R.id.mining_timing_fragment) {
                handleMainBannerAdViewDisplay(
                    navController.currentDestination?.id ?: 0
                )
                findNavController(this, R.id.navHostFragment).navigate(R.id.mining_timing_fragment)
                val menuItem = nav_view.menu.findItem(R.id.nav_timer)
                menuItem.isChecked = true
                currentlySelectedMenuItemId = menuItem.itemId
            } else {
                Log.d(TAG, "Already on the Timer Screen")
            }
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
     * As there isn't a good way to Clear the DynamicLink
     * This needs to be in the onCreate and onNewIntent
     */
    private fun getFirebaseDynamicLink(intent: Intent?) {
        intent?.let {
            Firebase.dynamicLinks
                .getDynamicLink(it)
                .addOnSuccessListener(this) { pendingDynamicLinkData ->
                    // Get deep link from result (may be null if no link is found)
                    // Only assign pendingDynamicLinkData.link if NOT NULL
                    if (pendingDynamicLinkData != null) {
                        val deepLink: Uri? = pendingDynamicLinkData.link
//                        when
                        Log.d(TAG, "Deep Link: $deepLink")
                        if (deepLink?.lastPathSegment?.equals(FEEDBACK) == true) {
                            navController.navigate(R.id.feedback_fragment)
                        }
                    }
                }
                .addOnFailureListener(this) { e -> Log.w(TAG, "getDynamicLink:onFailure", e) }
        }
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
                    adMobAdView.isVisible = true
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
    }
}
