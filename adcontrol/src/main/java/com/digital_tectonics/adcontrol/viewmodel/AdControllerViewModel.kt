/*
 * Copyright (C) 2022 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.adcontrol.viewmodel

import android.os.CountDownTimer
import android.util.Log
import android.view.View
import androidx.core.view.isVisible
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.digital_tectonics.adcontrol.*
import com.digital_tectonics.adcontrol.util.AdConsentManager
import com.digital_tectonics.adcontrol.util.AdErrorCodeType
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * AdControllerViewModel
 *
 * @author Daniel Randall on 2022-01-05.
 */
class AdControllerViewModel : ViewModel() {

    // Is there an Ad to be shown to the user
    private val _hasAdToShow: MutableLiveData<Boolean> = MutableLiveData()
    val hasAdToShow: LiveData<Boolean> get() = _hasAdToShow

    // Is the AdView being requested to displayed
    private val _isShowingAds: MutableLiveData<Boolean> = MutableLiveData(true)
    val isShowingAds: LiveData<Boolean> get() = _isShowingAds

    private lateinit var timerCountDown: CountDownTimer
    private var isTimerRunning: Boolean = false
    private lateinit var adRequest: AdRequest

    private var adRotationInterval = AD_INTERVAL_DEFAULT

    // TODO: Add more ways to trouble shoot

    // Does the view want Ads to be shown
    private var hasViewRequestAdsShown = false

    // Optional Analytic
    private var analyticsEvent: AnalyticsEvent? = null

    fun setAdsShowingStatus(willShow: Boolean) {
        _isShowingAds.value = willShow
    }

    fun getWillAdsShown(): Boolean {
        return isShowingAds.value ?: true
    }

    /**
     * Find each AdView and setup them up
     * @param adView [View]
     * @param willLoadAd [Boolean] default true
     */
    fun setAdViews(
        adView: View?,
        analyticsCallback: AnalyticsEvent? = null,
        willLoadAd: Boolean = getWillAdsShown(),
        adInterval: Long = adRotationInterval,
    ) {
        adView ?: return
        if (adView is AdView) {
            requestAd()?.run {
                adRequest = this
//                if (adRequest.isTestDevice(adView.context)) {
//                    Log.d(TAG, "This is a test device")
//                }
                setAdMobAdListener(adView)

                if (willLoadAd) {
                    loadAd(adView, adInterval)
                }

                if (analyticsCallback != null) {
                    analyticsEvent = analyticsCallback
                }
            } ?: loadAd(adView, adInterval)
        }
    }

    /**
     * Load an Ad
     * TODO: allow for either network with an ad available to be displayed
     * TODO: RC the order preference
     */
    fun loadAd(adView: AdView, adInterval: Long = adRotationInterval) {
        Log.d(TAG, "loadAd()")
        // Ads must not be requested until the user's consent is known
        if (!AdConsentManager.canRequestAds(adView.context)) return
        if (::adRequest.isInitialized) {
            adView.loadAd(adRequest)
//        appLovinMainAdView.loadNextAd()
            startAdTimer(adView, adInterval)
        } else {
            Log.d(TAG, "PROBLEM")
            requestAd()?.let { adView.loadAd(it) }
        }
    }

    /**
     *
     * @param adView [AdView]
     * @param adInterval [Long]
     */
    fun startAdTimer(adView: AdView, adInterval: Long = adRotationInterval) {
        if (adRotationInterval != adInterval) {
            adRotationInterval = adInterval
        }
        // Never leave a second timer running, it would request extra ads
        cancelAdLoadTimer()
        timerCountDown = object : CountDownTimer(adInterval, TIME_INTERVAL) {
            override fun onFinish() = onAdTimerFinished(adView)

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

    fun toggleShowingAds(willShowAds: Boolean) {
        _isShowingAds.value = willShowAds
        if (!willShowAds) {
            cancelAdLoadTimer()
        }
        // TODO: Review if restarting ads here is the right thing
    }

    /**
     * Request AdMob Ad
     */
    private fun requestAd(): AdRequest? {
        adRequest = AdRequest.Builder().build()
//        sendEvent(AD_VIEW, ADMOB_AD, "Request Ad")
        return adRequest
    }

    /**
     * Creates Ad Listeners for AdMob Ads and attaches it if view is Initialized
     */
    private fun setAdMobAdListener(adView: AdView) {
        val listenerAdMob = object : AdListener() {
            override fun onAdLoaded() {
                if (hasViewRequestAdsShown) {
                    _hasAdToShow.value = true
                    sendEvent("Ad Loaded")
                    Log.d(TAG, "Ad to be shown")
                    displayAdMobAdToView(adView)
                }
            }

            override fun onAdFailedToLoad(error: LoadAdError) { // Code to be executed when an ad request fails.
                val errorCode = error.code
                val reasonString = AdErrorCodeType.from(errorCode).displayText
                Log.e(TAG, "onAdFailedToLoad Error: $reasonString type: $errorCode")
                sendEvent(ADMOB_AD, "FailedToLoad: $reasonString")
                _hasAdToShow.value = false
                adView.isVisible = false
                requestAd()
            }

            override fun onAdOpened() { // Code to be executed when an ad opens an overlay that covers the screen.
            }


            override fun onAdClosed() { // Code to be executed when when the user is about to return
                // to the app after tapping on an ad.
            }
        }

        adView.adListener = listenerAdMob
    }

    private fun displayAdMobAdToView(adView: AdView) {
        if (_hasAdToShow.value == true) {
            adView.isVisible = true
        } else {
            requestAd()
        }
    }

    private fun onAdTimerFinished(adView: AdView) {
        timerCountDown.cancel()
        Log.d(TAG, "Ad Switched out")
        loadAd(adView)
        startAdTimer(adView)
    }

    private fun sendEvent(attrName: String = "", attrData: String = "") {
        if (analyticsEvent != null) {
            analyticsEvent?.invoke(AD_VIEW, attrName, attrData)
        }
    }

    companion object {
        val TAG: String = AdControllerViewModel::class.java.simpleName
    }
}
