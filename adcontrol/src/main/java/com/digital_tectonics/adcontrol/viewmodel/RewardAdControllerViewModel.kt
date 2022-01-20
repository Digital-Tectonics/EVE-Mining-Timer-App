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
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.reward.RewardedVideoAd
import com.google.android.gms.ads.reward.RewardedVideoAdListener

/**
 * RewardAdControllerViewModel
 *
 * @author Daniel Randall on 2022-01-09.
 */
class RewardAdControllerViewModel : ViewModel() {

    private val _isAdLoaded: MutableLiveData<Boolean> = MutableLiveData(false)
    val isAdLoaded: LiveData<Boolean> get() = _isAdLoaded

    private lateinit var rewardedVideoAd: RewardedVideoAd
    private lateinit var rewardedVideoAdListener: RewardedVideoAdListener

    // TODO: Review handling Request reloads here

    // Optional Analytic
    private var analyticsEvent: AnalyticsEvent? = null

    // TEST AD
    private val TEST_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    /**
     * Request to load a Reward Ad
     * @see [RewardAd Docs](https://developers.google.com/admob/android/rewarded)
     *
     * @param adId [String] default (DEBUG = "ca-app-pub-3940256099942544/5224354917")
     */
    fun requestRewardAd(
        activity: Activity?,
        rewardedVideoAdListener: RewardedVideoAdListener,
        adId: String = "ca-app-pub-2172108039355131/6105256159",
        analyticsCallback: AnalyticsEvent? = null,
        isDebugBuild: Boolean = false,
    ) {
        Log.d(AdControllerViewModel.TAG, "requestRewardAd()")
        rewardedVideoAd = MobileAds.getRewardedVideoAdInstance(activity)
        this.rewardedVideoAdListener = rewardedVideoAdListener
        rewardedVideoAd.rewardedVideoAdListener = this.rewardedVideoAdListener
        var rewardedVideoAdId = adId
        if (isDebugBuild) {
            Log.d("RewardAdController", "Debug")
            rewardedVideoAdId = TEST_AD_UNIT_ID
        }
        analyticsEvent = analyticsCallback
        rewardedVideoAd.loadAd(rewardedVideoAdId, AdRequest.Builder().build())

        if (analyticsEvent != null) {
            sendEvent(REWARD_AD, "New Reward Request")
        }
    }

    fun showRewardVideoAd() {
        if (::rewardedVideoAd.isInitialized && rewardedVideoAd.isLoaded) {
            rewardedVideoAd.show()
        }
    }

    /* Reward Video Ad Lifecycle */
    /*
    Note: If your ad placement is configured for mediation, this context is passed to mediation
        adapters, and several adapters require an Activity context to load ads.
     */

    fun resumeRewardVideoAd(activity: Activity?) {
        activity ?: return
        if (::rewardedVideoAd.isInitialized && rewardedVideoAd.isLoaded) {
            rewardedVideoAd.resume(activity)
        } else if (::rewardedVideoAdListener.isInitialized) {
            requestRewardAd(activity, rewardedVideoAdListener)
        }
    }

    fun pauseRewardVideoAd(activity: Activity?) {
        activity ?: return
        if (::rewardedVideoAd.isInitialized) {
            rewardedVideoAd.pause(activity)
        }
    }

    fun destroyRewardVideoAd(activity: Activity?) {
        activity ?: return
        if (::rewardedVideoAd.isInitialized) {
            rewardedVideoAd.destroy(activity)
        }
    }

    private fun sendEvent(attrName: String = "", attrData: String = "") {
        if (analyticsEvent != null) {
            analyticsEvent?.invoke(REWARD_AD, attrName, attrData)
        }
    }
}
