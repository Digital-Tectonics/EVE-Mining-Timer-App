/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.manager

import android.annotation.SuppressLint
import android.app.Activity
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import com.digital_tectonics.eveminingtimer.constant.AD_INTERVAL
import com.digital_tectonics.eveminingtimer.constant.TIME_INTERVAL
import com.digital_tectonics.eveminingtimer.manager.AdErrorCodeType.Companion.from
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil.Companion.sendEvent
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView

/**
 * AdDisplayManager
 *
 * @author Daniel Randall on 3/14/2020
 */
@SuppressLint("StaticFieldLeak")
object AdDisplayManager {
    val TAG: String = AdDisplayManager::class.java.simpleName
    const val AD_VIEW = "AdView"
    const val ADMOB_AD = "AdMobAd"
    const val APPLOVIN_AD = "AppLovinAd"
    const val BANNER_HEIGHT_PHONE = 50
    const val BANNER_HEIGHT_TABLET = 90

    private lateinit var timerCountDown: CountDownTimer
    private var isTimerRunning: Boolean = false

    private lateinit var mainAdView: View
    private lateinit var bannerAdMobAdView: AdView
//    private lateinit var bannerAppLovinAdView: AppLovinAdView
    private lateinit var adRequest: AdRequest
//    private lateinit var rewardedVideoAd: AppLovinIncentivizedInterstitial

    // Is there an Ad to be shown to the user
    private var hasAdToShow: Boolean = false
    // Does the view want Ads to be shown
    private var isViewRequestAdsShown = false

    /**
     *
     * Note: Set this first
     * @param adView [View]
     * @return [Boolean] true if the view was not null
     */
    fun setMainBannerAdView(adView: View?): Boolean {
        return if (adView != null) {
            mainAdView = adView
            true
        } else {
            false
        }
    }

    /**
     * Find each AdView and setup them up
     * @param adView [View]
     * @param willLoadAd [Boolean] default true
     */
    fun setAdViews(adView: View?, willLoadAd: Boolean = true) {
        when (adView) {
            is AdView -> {
                bannerAdMobAdView = adView
                requestAd()?.let {
                    adRequest = it
                }
                setAdMobAdListener()

                if (willLoadAd) {
                    loadAd()
                }
            }
//            is AppLovinAdView -> {
//                // AppLovin doesn't have a testing only setup
//                if (!BuildConfig.DEBUG) {
//                    val baseHeight: Int = if (AppLovinSdkUtils.isTablet(adView.context)) {
//                        BANNER_HEIGHT_TABLET
//                    } else BANNER_HEIGHT_PHONE
//                    val heightInPx = AppLovinSdkUtils.dpToPx(adView.context, baseHeight)
//                    mainAdView.layoutParams = ConstraintLayout.LayoutParams(
//                            ViewGroup.LayoutParams.MATCH_PARENT,
//                            heightInPx
//                    )
//                    setAppLovinAdListeners()
//                    if (willLoadAd) {
//                        adView.loadNextAd()
//                    }
//                }
//            }
        }
    }

    /**
     * Handles the display (visibility) of the main ad view
     * @param willHide [Boolean]
     * @param isShowingAds [Boolean]
     */
    fun handleMainBannerAdView(willHide : Boolean, isShowingAds: Boolean) {
        Log.d(TAG, "isShowingAds: $isShowingAds")
        if (::mainAdView.isInitialized && ::bannerAdMobAdView.isInitialized) {
//                (::bannerAdMobAdView.isInitialized || ::bannerAppLovinAdView.isInitialized)) {
            if (isShowingAds) {
                isViewRequestAdsShown = !willHide
//                if (isViewRequestAdsShown && hasAdToShow) {
                if (isViewRequestAdsShown) {
                    mainAdView.visibility = View.VISIBLE
                    if (!isTimerRunning) {
                        loadAd()
                    }
                } else {
                    mainAdView.visibility = View.GONE
                    cancelAdLoadTimer()
                }
                Log.d(TAG, "Ads to be Shown: $isViewRequestAdsShown")
//                AdMobManager.getInstance().toggleShowingAds(isViewRequestAdsShown)
            } else {
                isViewRequestAdsShown = isShowingAds
//                AdMobManager.getInstance().toggleShowingAds(false)
                mainAdView.visibility = View.GONE
                cancelAdLoadTimer()
            }
        } else {
            Log.d(TAG, "mainAdView not set")
        }
    }

    /**
     * Load an Ad
     * TODO: allow for either network with an ad available to be displayed
     * TODO: RC the order preference
     */
    fun loadAd() {
        Log.d(TAG, "loadAd()")
        if (::adRequest.isInitialized) {
            bannerAdMobAdView.loadAd(adRequest)
//        appLovinMainAdView.loadNextAd()
            startAdTimer()
        } else {
            Log.d(TAG, "PROBLEM")
            bannerAdMobAdView.loadAd(requestAd())
        }
    }

    /**
     * Toggle if the another Ad should be loaded
     * @param willLoadNewAd [Boolean] default false
     */
    fun toggleLoadingAds(willLoadNewAd: Boolean = false) {

    }

    /**
     *
     */
    fun startAdTimer() {
        timerCountDown = object : CountDownTimer(AD_INTERVAL, TIME_INTERVAL) {
            override fun onFinish() = onAdTimerFinished()

            override fun onTick(millisUntilFinished: Long) {
                if (!isTimerRunning) {
                    this.cancel()
                    Log.d(TAG, "Cancelled")
                }
            }
        }.start()
        isTimerRunning = true
    }

    /**
     * Cancel the Timer for Ad Loading
     */
    fun cancelAdLoadTimer() {
        if (::timerCountDown.isInitialized) {
            timerCountDown.cancel()
        }
    }

    /**
     * Setup a RewardVideo Ad from AppLovin
     * TODO: Make this more generic
     */
    fun setupRewardedVideoAd(activity: Activity) {
//        rewardedVideoAd = AppLovinIncentivizedInterstitial.create(activity)
//        rewardedVideoAd.preload(null)
    }

    /**
     * Displays a RewardVideo Ad from AppLovin
     * TODO: Make this more generic
     */
    fun showRewardedVideoAd() {

    }

    /**
     * Creates Ad Listeners for AdMob Ads and attaches it if view is Initialized
     */
    private fun setAdMobAdListener() {
        val listenerAdMob = object : AdListener() {
            override fun onAdLoaded() {
                if (::bannerAdMobAdView.isInitialized && isViewRequestAdsShown) {
                    hasAdToShow = true
                    sendEvent(AD_VIEW, ADMOB_AD, "Ad Loaded")
                    Log.d(TAG, "Ad to be shown")
                    displayAdMobAdToView()
                }
            }

            override fun onAdFailedToLoad(errorCode: Int) { // Code to be executed when an ad request fails.
                val reasonString = from(errorCode).displayText
                Log.e(TAG, "onAdFailedToLoad Error: $reasonString type: $errorCode")
                sendEvent(AD_VIEW, ADMOB_AD, "FailedToLoad: $reasonString")
                bannerAdMobAdView.visibility = View.GONE
                requestAd()
            }

            override fun onAdOpened() { // Code to be executed when an ad opens an overlay that covers the screen.
            }

            override fun onAdLeftApplication() { // Code to be executed when the user has left the app.
            }

            override fun onAdClosed() { // Code to be executed when when the user is about to return
                // to the app after tapping on an ad.
            }
        }

        if (::bannerAdMobAdView.isInitialized) {
            bannerAdMobAdView.adListener = listenerAdMob
        }
    }

    /**
     * Creates Ad Listeners for AppLovin Ads and attaches it if view is Initialized
     */
    private fun setAppLovinAdListeners() {
//        val adLoadListener = object : AppLovinAdLoadListener {
//            override fun adReceived(ad: AppLovinAd?) {
//                sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "adReceived")
//                hasAdToShow = true
//                if (isViewRequestAdsShown) {
//                    bannerAppLovinAdView.visibility = View.VISIBLE
//                }
//            }
//
//            override fun failedToReceiveAd(errorCode: Int) {
//                sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "Failed To Receive: $errorCode")
//                hasAdToShow = false
//                bannerAppLovinAdView.visibility = View.GONE
//            }
//        }
//
//        val adDisplayListener = object : AppLovinAdDisplayListener {
//            override fun adHidden(ad: AppLovinAd?) {
//                sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "adHidden")
//            }
//
//            override fun adDisplayed(ad: AppLovinAd?) {
//                sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "adDisplayed")
//            }
//        }
//
//        val adEventListener = object : AppLovinAdViewEventListener {
//            override fun adFailedToDisplay(ad: AppLovinAd?, adView: AppLovinAdView?, code: AppLovinAdViewDisplayErrorCode?) {
//                sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "Failed: $code")
//                Log.d(TAG, "Failed: $code")
//            }
//
//            override fun adClosedFullscreen(ad: AppLovinAd?, adView: AppLovinAdView?) {
//                sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "ClosedFullscreen")
//            }
//
//            override fun adOpenedFullscreen(ad: AppLovinAd?, adView: AppLovinAdView?) {
//                sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "OpenedFullscreen")
//            }
//
//            /**
//             * User Clicked on a Banner ad
//             */
//            override fun adLeftApplication(ad: AppLovinAd?, adView: AppLovinAdView?) {
//                sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "UserLeftApplication")
//            }
//        }
//
//        if (::bannerAppLovinAdView.isInitialized) {
//            bannerAppLovinAdView.setAdLoadListener(adLoadListener)
//            bannerAppLovinAdView.setAdDisplayListener(adDisplayListener)
//            bannerAppLovinAdView.setAdViewEventListener(adEventListener)
//        }
    }

    /**
     * Request AdMob Ad
     */
    private fun requestAd(): AdRequest? {
        adRequest = AdRequest.Builder().build()
        sendEvent(AD_VIEW, ADMOB_AD, "Request Ad")
        return adRequest
    }

    private fun displayAdMobAdToView() {
        if (::bannerAdMobAdView.isInitialized) {
            if (hasAdToShow) {
                bannerAdMobAdView.visibility = View.VISIBLE
            } else {
                requestAd()
            }
        }
    }

    private fun onAdTimerFinished() {
        timerCountDown.cancel()
        Log.d(TAG, "Ad Switched out")
        // TODO: Make RC'ed
        loadAd()
        startAdTimer()
    }
}
