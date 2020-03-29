/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.manager

import android.app.Activity
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.applovin.adview.AppLovinAdView
import com.applovin.adview.AppLovinAdViewDisplayErrorCode
import com.applovin.adview.AppLovinAdViewEventListener
import com.applovin.sdk.AppLovinAd
import com.applovin.sdk.AppLovinAdDisplayListener
import com.applovin.sdk.AppLovinAdLoadListener
import com.applovin.sdk.AppLovinSdkUtils
import com.digital_tectonics.eveminingtimer.BuildConfig
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil

/**
 * AdDisplayManager
 *
 * @author Daniel Randall on 3/14/2020
 */
object AdDisplayManager {
    val TAG: String = AdDisplayManager::class.java.simpleName
    const val AD_VIEW = "AdView"
    const val ADMOB_AD = "AdMobAd"
    const val APPLOVIN_AD = "AppLovinAd"
    const val BANNER_HEIGHT_PHONE = 50
    const val BANNER_HEIGHT_TABLET = 90

    private lateinit var mainAdView: View
    private lateinit var bannerAppLovinAdView: AppLovinAdView
//    private lateinit var rewardedVideoAd: AppLovinIncentivizedInterstitial
    // Is there an Ad to be shown to the user
    private var hasAdToShow: Boolean = false
    // Does the view want Ads to be shown
    private var isViewRequestAdsShown = false

    /**
     * Set this first
     * @param adView [View]
     */
    fun setMainBannerAdView(adView: View?, willLoadAd: Boolean = true) {
        when (adView is AppLovinAdView) {
            true -> {
                mainAdView = adView
                // AppLovin doesn't have a testing only setup
                if (!BuildConfig.DEBUG) {
                    val baseHeight: Int = if (AppLovinSdkUtils.isTablet(adView.context)) { BANNER_HEIGHT_TABLET } else BANNER_HEIGHT_PHONE
                    val heightInPx = AppLovinSdkUtils.dpToPx(adView.context, baseHeight)
                    mainAdView.layoutParams = ConstraintLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heightInPx)
                    setAppLovinAdListeners()
                    if (willLoadAd) {
                        (mainAdView as AppLovinAdView).loadNextAd()
                    }
                }
            }
            false -> {
                // TODO: For AdMob
            }
        }
    }

    /**
     * Handles the display (visibility) of the main ad view
     */
    fun handleMainBannerAdView(willHide : Boolean, isShowingAds: Boolean) {
        Log.d(TAG, "isShowingAds: $isShowingAds")
        if (::mainAdView.isInitialized) {
            if (isShowingAds) {
                isViewRequestAdsShown = !willHide
                if (!willHide && hasAdToShow) {
                    mainAdView.visibility = View.VISIBLE
                } else {
                    mainAdView.visibility = View.GONE
                }
                AdMobManager.getInstance().toggleShowingAds(!willHide)
            } else {
                isViewRequestAdsShown = isShowingAds
                AdMobManager.getInstance().toggleShowingAds(false)
                mainAdView.visibility = View.GONE
            }
        } else {
            Log.d(TAG, "mainAdView not set")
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

    private fun setAppLovinAdListeners() {
        val adLoadListener = object : AppLovinAdLoadListener {
            override fun adReceived(ad: AppLovinAd?) {
                AnalyticsUtil.sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "adReceived")
                hasAdToShow = true
                if (isViewRequestAdsShown) {
                    mainAdView.visibility = View.VISIBLE
                }
            }

            override fun failedToReceiveAd(errorCode: Int) {
                AnalyticsUtil.sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "Failed To Receive: $errorCode")
                hasAdToShow = false
                mainAdView.visibility = View.GONE
            }
        }

        val adDisplayListener = object : AppLovinAdDisplayListener {
            override fun adHidden(ad: AppLovinAd?) {
                AnalyticsUtil.sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "adHidden")
            }

            override fun adDisplayed(ad: AppLovinAd?) {
                AnalyticsUtil.sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "adDisplayed")
            }
        }

        val adEventListener = object : AppLovinAdViewEventListener {
            override fun adFailedToDisplay(ad: AppLovinAd?, adView: AppLovinAdView?, code: AppLovinAdViewDisplayErrorCode?) {
                AnalyticsUtil.sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "Failed: $code")
                Log.d(TAG, "Failed: $code")
            }

            override fun adClosedFullscreen(ad: AppLovinAd?, adView: AppLovinAdView?) {
                AnalyticsUtil.sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "ClosedFullscreen")
            }

            override fun adOpenedFullscreen(ad: AppLovinAd?, adView: AppLovinAdView?) {
                AnalyticsUtil.sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "OpenedFullscreen")
            }

            /**
             * User Clicked on a Banner ad
             */
            override fun adLeftApplication(ad: AppLovinAd?, adView: AppLovinAdView?) {
                AnalyticsUtil.sendAnswersEvent(AD_VIEW, APPLOVIN_AD, "UserLeftApplication")
            }
        }

        if (::mainAdView.isInitialized) {
            (mainAdView as AppLovinAdView).setAdLoadListener(adLoadListener)
            (mainAdView as AppLovinAdView).setAdDisplayListener(adDisplayListener)
            (mainAdView as AppLovinAdView).setAdViewEventListener(adEventListener)
        }
    }
}