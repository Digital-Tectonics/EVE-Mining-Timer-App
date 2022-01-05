/*
 * Copyright (C) 2022 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.viewmodels

import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.constant.AD_INTERVAL
import com.digital_tectonics.eveminingtimer.constant.TIME_INTERVAL
import com.digital_tectonics.eveminingtimer.manager.AdDisplayManager
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.google.android.gms.ads.AdRequest

/**
 * AdsViewModel
 *
 * @author Daniel Randall on 2022-01-05.
 */
class AdsViewModel : ViewModel() {

    private val _isShowingAds: MutableLiveData<Boolean> = MutableLiveData(true)
    val isShowingAds: LiveData<Boolean> get() = _isShowingAds

    private lateinit var timerCountDown: CountDownTimer
    private var isTimerRunning: Boolean = false
    private lateinit var adRequest: AdRequest

    fun setAdsShowingStatus(willShow: Boolean) {
        _isShowingAds.value = willShow
    }

    fun getWillAdsShown() : Boolean {
        return isShowingAds.value ?: true
    }

    fun handleMainBannerAdViewDisplay(locationId: Int) {
        if (viewAdsState.containsKey(locationId)) {
            AdDisplayManager.handleMainBannerAdView(
                viewAdsState[locationId] ?: true,
                isShowingAds.value ?: true
            )
        }
    }

    /**
     * Load an Ad
     * TODO: RC the order preference
     */
    fun loadAd() {
        Log.d(TAG, "loadAd()")
//        if (::adRequest.isInitialized) {
//            bannerAdMobAdView.loadAd(adRequest)
////        appLovinMainAdView.loadNextAd()
//            startAdTimer()
//        } else {
//            Log.d(TAG, "PROBLEM")
//            bannerAdMobAdView.loadAd(requestAd())
//        }
    }

    /**
     * TODO: Review switching to a more Kotlin timer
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
     * Request AdMob Ad
     */
    private fun requestAd(): AdRequest? {
        adRequest = AdRequest.Builder().build()
        AnalyticsUtil.sendEvent(AdDisplayManager.AD_VIEW, AdDisplayManager.ADMOB_AD, "Request Ad")
        return adRequest
    }

    private fun onAdTimerFinished() {
       timerCountDown.cancel()
        Log.d(AdDisplayManager.TAG, "Ad Switched out")
        // TODO: Make RC'ed
        loadAd()
        startAdTimer()
    }

    /* TODO: Refactor this out */
    private val viewAdsState = mapOf<Int, Boolean>(
        R.id.nav_dock to true,
        R.id.nav_timer to false,
        R.id.nav_timer_setup to true,
        R.id.nav_efficiency_score to false,
        R.id.nav_ice_timer to false,
        R.id.nav_settings to true,
        R.id.nav_feedback to true,
        R.id.nav_support to true,
        R.id.nav_donation to true,
        R.id.nav_about to true,
        0 to false,
        )

    companion object {
        val TAG: String = AdsViewModel::class.java.simpleName
    }
}
