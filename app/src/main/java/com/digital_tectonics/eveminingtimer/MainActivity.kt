/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.content.Intent
import android.content.SharedPreferences
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import android.os.CountDownTimer
import android.preference.PreferenceManager
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProviders
import androidx.navigation.Navigation.findNavController
import com.applovin.adview.AppLovinAdView
import com.applovin.adview.AppLovinAdViewDisplayErrorCode
import com.applovin.adview.AppLovinAdViewEventListener
import com.applovin.sdk.AppLovinAd
import com.applovin.sdk.AppLovinAdDisplayListener
import com.applovin.sdk.AppLovinAdLoadListener
import com.digital_tectonics.about.ui.AboutFragment
import com.digital_tectonics.eveminingtimer.dialog.DialogUtil
import com.digital_tectonics.eveminingtimer.manager.AdMobManager
import com.digital_tectonics.eveminingtimer.manager.CompanyDataManager
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.remote_config.FirebaseKey
import com.digital_tectonics.eveminingtimer.ui.DockFragment
import com.digital_tectonics.eveminingtimer.ui.SupportFragment
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.gms.ads.AdRequest
import com.google.android.material.navigation.NavigationView
import kotlinx.android.synthetic.main.activity_main.*

/**
 * MainActivity
 *
 * @author Daniel Randall on 6/17/18.
 */
class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener,
        SupportFragment.OnFragmentInteractionListener {
    companion object {
        private val TAG: String = MainActivity::class.java.simpleName
    }

    private lateinit var sharedViewModel: SharedViewModel
    private var isShowingAds: Boolean = true
    private var timerAdCount: Long = AppConstants.AD_INTERVAL
    private lateinit var adRequest: AdRequest
    private lateinit var timerAdChange: CountDownTimer
    private lateinit var preferences: SharedPreferences

    private lateinit var timerCountDown: CountDownTimer
    private var isTimerRunning: Boolean = false
    private lateinit var ringTone: Ringtone
    private var highlightOnStartMenuIndex: Int = 1
    private var currentlySelectedMenuItemId: Int = 0
//    private lateinit var mainAdView: AppLovinAdView

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById(R.id.toolbar))
        sharedViewModel = ViewModelProviders.of(this).get(SharedViewModel::class.java)
        val isDockShown = RemoteConfigManager.getInstance().getBoolean(FirebaseKey.HOME_SHOWN)
//        nav_view.menu.findItem(R.id.nav_dock).isVisible = isDockShown
//        if (isDockShown) {
//            highlightOnStartMenuIndex = 0
//        }
        val isDonationShown = RemoteConfigManager.getInstance().getBoolean(FirebaseKey.DONATION_SHOWN)
        if (isDonationShown) {
            nav_view.menu.findItem(R.id.nav_donation).isVisible = true
        }
        nav_view.setNavigationItemSelectedListener(this@MainActivity)
        // TODO: Remove Index control for dynamic control
        currentlySelectedMenuItemId = nav_view.menu.getItem(highlightOnStartMenuIndex).itemId
        nav_view.menu.getItem(highlightOnStartMenuIndex).isChecked = true
        nav_view.getHeaderView(0).setOnClickListener { v ->
            CompanyDataManager.emailCompany(this@MainActivity)
        }

        leftNavBtn.setOnClickListener {
            drawer_layout.openDrawer(GravityCompat.START)
        }

//        adRequest = AdMobManager.getInstance().requestAd()
//        AdMobManager.getInstance().loadAdToView(mainAdView)
        // request RewardAd
        AdMobManager.getInstance().requestRewardAd(this@MainActivity)
        // AppLovin
        val adLoadListener = object : AppLovinAdLoadListener {
            override fun adReceived(ad: AppLovinAd?) {
                AnalyticsUtil.sendAnswersEvent("AdView", "AppLovinAd", "adReceived")
                appLovinMainAdView.visibility = View.VISIBLE
            }

            override fun failedToReceiveAd(errorCode: Int) {
                AnalyticsUtil.sendAnswersEvent("AdView", "AppLovinAd", "Failed To Receive: $errorCode")
                appLovinMainAdView.visibility = View.GONE
            }

        }

        val adDisplayListener = object : AppLovinAdDisplayListener {
            override fun adHidden(ad: AppLovinAd?) {
                AnalyticsUtil.sendAnswersEvent("AdView", "AppLovinAd", "adHidden")
            }

            override fun adDisplayed(ad: AppLovinAd?) {
                AnalyticsUtil.sendAnswersEvent("AdView", "AppLovinAd", "adDisplayed")
            }
        }

        val adEventListiner = object : AppLovinAdViewEventListener {
            override fun adFailedToDisplay(ad: AppLovinAd?, adView: AppLovinAdView?, code: AppLovinAdViewDisplayErrorCode?) {
                AnalyticsUtil.sendAnswersEvent("AdView", "AppLovinAd", "Failed: $code")
                Log.d(TAG, "Failed: $code")
            }

            override fun adClosedFullscreen(ad: AppLovinAd?, adView: AppLovinAdView?) {
                AnalyticsUtil.sendAnswersEvent("AdView", "AppLovinAd", "ClosedFullscreen")
            }

            override fun adOpenedFullscreen(ad: AppLovinAd?, adView: AppLovinAdView?) {
                AnalyticsUtil.sendAnswersEvent("AdView", "AppLovinAd", "OpenedFullscreen")
            }

            /**
             * User Clicked on a Banner ad
             */
            override fun adLeftApplication(ad: AppLovinAd?, adView: AppLovinAdView?) {
                AnalyticsUtil.sendAnswersEvent("AdView", "AppLovinAd", "UserLeftApplication")
            }
        }
        appLovinMainAdView.setAdLoadListener(adLoadListener)
        appLovinMainAdView.setAdDisplayListener(adDisplayListener)
        appLovinMainAdView.setAdViewEventListener(adEventListiner)
        appLovinMainAdView.loadNextAd()

        // RingtoneManager.TYPE_NOTIFICATION
        ringTone = RingtoneManager.getRingtone(this@MainActivity, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))

        preferences = PreferenceManager.getDefaultSharedPreferences(this@MainActivity)

        val storedShipData = this.let { PrefUtil.getShipData(it) }
        if (storedShipData == null) {
            findNavController(this, R.id.navHostFragment).navigate(R.id.mining_setup_fragment)
            currentlySelectedMenuItemId = nav_view.menu.findItem(R.id.nav_timer_setup).itemId
            nav_view.menu.findItem(R.id.nav_timer_setup).isChecked = true
        } else {
            sharedViewModel.setShipData(storedShipData)
            onAdTimerFinished()
        }

        // For users that open the app second time
        if (PrefUtil.getUserAppUses(this@MainActivity) >= 2 && !PrefUtil.didPromptUserForRatingToday(this@MainActivity)) {
            DialogUtil.showAppRatingDialog(this@MainActivity)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        AnalyticsUtil.sendAnswersEvent("LeftNav", "Clicked", "Opened")
        var hasSwitchFrag = false
        if (supportFragmentManager.fragments.last() is AboutFragment) {
            supportFragmentManager.popBackStackImmediate();
        }
        if (item.itemId != currentlySelectedMenuItemId) {
            hasSwitchFrag = true

            when (item.itemId) {
                R.id.nav_dock -> {
                    handleMainAdView(true)
                    try {
                        findNavController(this, R.id.navHostFragment).navigate(R.id.dock_fragment)
                    } catch (error : UninitializedPropertyAccessException) {

                    }
                    setNavBarTitle(DockFragment.TITLE)
                }
                R.id.nav_timer -> {
                    handleMainAdView(false)
                    findNavController(this, R.id.navHostFragment).navigate(R.id.mining_timing_fragment)
                }
                R.id.nav_timer_setup -> {
                    handleMainAdView(true)
                    findNavController(this, R.id.navHostFragment).navigate(R.id.mining_setup_fragment)
                }
                R.id.nav_efficiency_score -> {
                    handleMainAdView(false)
                    findNavController(this, R.id.navHostFragment).navigate(R.id.mining_efficiency_fragment)
                }
                R.id.nav_settings -> {
                    handleMainAdView(true)
                    findNavController(this, R.id.navHostFragment).navigate(R.id.settings_fragment)
                }
                R.id.nav_support -> {
                    handleMainAdView(true)
                    findNavController(this, R.id.navHostFragment).navigate(R.id.support_fragment)
                }
                R.id.nav_rate_app -> {
                    drawer_layout.closeDrawers()
                    handleMainAdView(true)
                    DialogUtil.showAppRatingDialog(this)
                }
                R.id.nav_view_twitch -> {
                    val intent = Intent(this, WebActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    intent.putExtra(AppConstants.TWITCH, true)
                    drawer_layout.closeDrawers()
                    startActivity(intent)
                }
                R.id.nav_feedback -> {
                    CompanyDataManager.emailCompany(this@MainActivity)
                }
                R.id.nav_share -> {

                }
                R.id.nav_send -> {

                }
                R.id.nav_join_discord -> {
                    val intent = Intent(this, WebActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    intent.putExtra(AppConstants.DISCORD, true)
                    drawer_layout.closeDrawers()
                    startActivity(intent)
                }
                R.id.nav_donation -> {
                    handleMainAdView(true)
                    findNavController(this, R.id.navHostFragment).navigate(R.id.donation_fragment)
                }
                R.id.nav_about -> {
                    // TODO: Move this to a Nav graph system
                    handleMainAdView(true)
                    val target = AboutFragment.newInstance(getDrawable(R.mipmap.ic_launcher_round), getString(R.string.company_name),
                            getString(R.string.company_website), applicationContext?.let { PrefUtil.getVersionName(it) },
                            AppConstants.APP_STORE_URL, Intent(applicationContext, WebActivity::class.java),
                            CompanyDataManager.emailCompanyIntent(applicationContext), AnalyticsUtil.getAnswerInstance()
                            )
                    setNavBarTitle(R.string.action_about)
                    val ftLeftNav = supportFragmentManager.beginTransaction() // Begin the transaction
                    ftLeftNav.add(R.id.navHostFragment, target, AboutFragment.TAG).addToBackStack(AboutFragment.TAG)
                    ftLeftNav.commit()
                }
            }
        }
        AnalyticsUtil.sendAnswersEvent("LeftNav", "Destination", item.title.toString())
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
        isShowingAds = System.currentTimeMillis() >= preferences.getLong(AppConstants.AD_PAUSE, 0)
        handleMainAdView(!isShowingAds)
        Log.d(TAG, "Ad Visibility: " + mainAdView.visibility.toString())
    }

    override fun onSupportNavigateUp() =
            findNavController(this, R.id.navHostFragment).navigateUp()


    override fun onPause() {
        super.onPause()
        if (System.currentTimeMillis() < preferences.getLong(AppConstants.AD_PAUSE, 0)) {
            val editor = PreferenceManager.getDefaultSharedPreferences(this).edit()
            editor.putBoolean(AppConstants.ADS_SHOWN, isShowingAds)
            editor.apply()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
        val editor = PreferenceManager.getDefaultSharedPreferences(this).edit()
        editor.putBoolean(AppConstants.ADS_SHOWN, true)
        editor.apply()
    }

    /**
     * Used to set the Left Hand Nav to the right value
     */
    fun setFragment(leftNavId : Int) {
        if (leftNavId != 0) {
            nav_view.setCheckedItem(leftNavId)
            currentlySelectedMenuItemId = leftNavId
            // This maybe need to convert to a switch statement as the app grows
            if (leftNavId == R.id.nav_timer) {
                handleMainAdView(false)
            } else {
                handleMainAdView(true)
            }
//            nav_view.menu.findItem(leftNavId).isChecked = true
        }
    }

    fun setNavBarTitle(titleId: Int?) {
        val titleString = titleId?.let { getString(it) }?: ""
        setNavBarTitle(titleString)
    }

    fun setNavBarTitle(titleText: String) {
        tvTitle.text = titleText
    }

    fun setWindowFlags(isOn : Boolean) {
        Log.d(TAG, "Window Locked On: $isOn")
        if(isOn) {
            Log.d(TAG, "Window: FLAG_KEEP_SCREEN_ON")
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.addFlags(WindowManager.LayoutParams.FIRST_APPLICATION_WINDOW)
        }
    }

    fun getRingtone(): Ringtone {
        return if (::ringTone.isInitialized) {
            ringTone
        } else {
            RingtoneManager.getRingtone(this@MainActivity, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
        }
    }

    private fun startAdTimer() {
        timerCountDown = object : CountDownTimer(AppConstants.AD_INTERVAL, AppConstants.TIME_INTERVAL) {
            override fun onFinish() = onAdTimerFinished()

            override fun onTick(millisUntilFinished: Long) {
                if (isTimerRunning) {
                    timerAdCount - AppConstants.TIME_INTERVAL
                } else {
                    this.cancel()
                }
            }
        }.start()
        isTimerRunning = true
    }

    private fun onAdTimerFinished() {
        Log.d(TAG, "Ad Switched out")
        timerAdCount = AppConstants.AD_INTERVAL
        // TODO: Make RC'ed
//        mainAdView.loadAd(adRequest)
        appLovinMainAdView.loadNextAd()
        startAdTimer()
    }

    fun checkAdDisplayed(fragment : Fragment, isAdVisibile : Boolean) {

    }

    fun handleMainAdView(willHide : Boolean) {
        Log.d(TAG, "isShowingAds: $isShowingAds")
        if (isShowingAds) {
            if (willHide) {
                mainAdView.visibility = View.GONE
            } else {
                mainAdView.visibility = View.VISIBLE
            }
            AdMobManager.getInstance().toggleShowingAds(!willHide)
        } else {
            AdMobManager.getInstance().toggleShowingAds(false)
            mainAdView.visibility = View.GONE
        }
    }

    override fun onFragmentInteraction(rewardType: String?) {
        Log.d(TAG, "Reward: $rewardType")
        isShowingAds = false
        val timeCount = System.currentTimeMillis() + 1000 * 3600
        val editor = PreferenceManager.getDefaultSharedPreferences(this).edit()
        editor.putLong(AppConstants.AD_PAUSE, timeCount)
        editor.apply()
        handleMainAdView(true)
        Log.d(TAG, "Visibility: " + mainAdView.visibility.toString())
    }

    override fun onBackPressed() {
//        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
//        val currentFragment = navHostFragment?.childFragmentManager?.fragments?.get(0) as? OnBackPressedHandler
//        if (currentFragment == null || !currentFragment.onBackPressed()) {
//            // onBackPressed wasn't handled yet
//            super.onBackPressed()
//        }
        Log.d(TAG, "BackStack Count: " + supportFragmentManager.backStackEntryCount)
        if (supportFragmentManager.fragments.last() is MiningTimerFragment) {
            super.onBackPressed()
        } else if (supportFragmentManager.fragments.last() is AboutFragment) {
            supportFragmentManager.popBackStack();
        } else {
            handleMainAdView(false)
            findNavController(this, R.id.navHostFragment).navigate(R.id.mining_timing_fragment)
            val menuItem = nav_view.menu.findItem(R.id.nav_timer)
            menuItem.isChecked = true
            currentlySelectedMenuItemId = menuItem.itemId
        }
    }
}