/*
 * Copyright (C) 2022 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.adcontrol.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.digital_tectonics.adcontrol.AnalyticsEvent
import com.digital_tectonics.adcontrol.REWARD_AD
import com.digital_tectonics.adcontrol.util.AdConsentManager
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * RewardAdControllerViewModel
 *
 * @author Daniel Randall on 2022-01-09.
 */
class RewardAdControllerViewModel : ViewModel() {
    private val _isAdLoaded: MutableLiveData<Boolean> = MutableLiveData(false)
    val isAdLoaded: LiveData<Boolean> get() = _isAdLoaded

    private var rewardedAd: RewardedAd? = null
    private var isLoading = false

    // Optional Analytic
    private var analyticsEvent: AnalyticsEvent? = null

    /**
     * Request to load a Reward Ad
     * @see [RewardAd Docs](https://developers.google.com/admob/android/rewarded)
     *
     * @param adId [String]
     * @param isDebugBuild true to use Google's test ad in place of [adId]
     * @param onFailed is given the ad error code
     */
    fun requestRewardAd(
        activity: Activity,
        adId: String,
        analyticsCallback: AnalyticsEvent? = null,
        isDebugBuild: Boolean = false,
        onFailed: (Int) -> Unit = {},
    ) {
        Log.d(TAG, "requestRewardAd()")
        if (isLoading || rewardedAd != null || !AdConsentManager.canRequestAds(activity)) return
        analyticsEvent = analyticsCallback
        isLoading = true
        sendEvent(REWARD_AD, "New Reward Request")
        RewardedAd.load(
            activity.applicationContext,
            if (isDebugBuild) TEST_AD_UNIT_ID else adId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    isLoading = false
                    rewardedAd = ad
                    _isAdLoaded.value = true
                    sendEvent(REWARD_AD, "Ad Loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Failed to load: ${error.code} ${error.message}")
                    isLoading = false
                    _isAdLoaded.value = false
                    onFailed(error.code)
                }
            },
        )
    }

    /**
     * Show the loaded ad, each ad can only be shown once
     *
     * @param onClosed is called when the ad is gone, whether or not the reward was earned
     */
    fun showRewardAd(activity: Activity, onRewarded: (RewardItem) -> Unit, onClosed: () -> Unit) {
        val ad = rewardedAd ?: return
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() = sendEvent(REWARD_AD, "VideoAdOpened")

            override fun onAdDismissedFullScreenContent() {
                sendEvent(REWARD_AD, "onRewardedVideoAdClosed")
                clearAd()
                onClosed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Log.w(TAG, "Failed to show: ${error.code} ${error.message}")
                clearAd()
                onClosed()
            }
        }
        ad.show(activity) { onRewarded(it) }
    }

    override fun onCleared() {
        clearAd()
        super.onCleared()
    }

    private fun clearAd() {
        rewardedAd?.fullScreenContentCallback = null
        rewardedAd = null
        _isAdLoaded.value = false
    }

    private fun sendEvent(attrName: String = "", attrData: String = "") {
        analyticsEvent?.invoke(REWARD_AD, attrName, attrData)
    }

    companion object {
        private val TAG: String = RewardAdControllerViewModel::class.java.simpleName
        private const val TEST_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    }
}
