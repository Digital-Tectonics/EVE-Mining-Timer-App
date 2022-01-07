/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.digital_tectonics.eveminingtimer.constant.INVALID_ACTIVITY
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.manager.AdMobManager
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.gms.ads.reward.RewardItem
import com.google.android.gms.ads.reward.RewardedVideoAd
import com.google.android.gms.ads.reward.RewardedVideoAdListener

/**
 * SupportFragment
 *
 * @author Daniel Randall on 10/27/18.
 */
class SupportFragment : Fragment(R.layout.fragment_support), RewardedVideoAdListener {

    private val sharedViewModel by activityViewModels<SharedViewModel>()
    private lateinit var rewardedVideoAd: RewardedVideoAd
    private lateinit var labelLoading: TextView
    private lateinit var buttonReward: Button
    private lateinit var tvThankYou: TextView
    private lateinit var progressRewardAdLoading: ProgressBar
    private var isFirstResume = true
    private var reloadAttempts: Int = 0

    private var interactionListener: OnFragmentInteractionListener? = null

    /**
     * This interface must be implemented by activities that contain this fragment to allow an
     * interaction in this fragment to be communicated to the activity and potentially other
     * fragments contained in that activity.
     */
    interface OnFragmentInteractionListener {
        fun onFragmentInteraction(rewardType: String?)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnFragmentInteractionListener) {
            interactionListener = context
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate()")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        rewardedVideoAd = AdMobManager.getInstance().rewardedVideoAd
        rewardedVideoAd.rewardedVideoAdListener = this

        labelLoading = view.findViewById(R.id.tvLoading)
        progressRewardAdLoading = view.findViewById(R.id.progressRewardAdLoading)
        buttonReward = view.findViewById(R.id.buttonReward)
        tvThankYou = view.findViewById(R.id.tvThankYou)

        toggleLoadRewardAdDisplay(rewardedVideoAd.isLoaded)
        buttonReward.setOnClickListener {
            AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "Opened")
            buttonReward.isEnabled = false
            if (rewardedVideoAd.isLoaded) {
                rewardedVideoAd.show()
            }
        }

        view.findViewById<Button>(R.id.btnFeedBackPoll).setOnClickListener {
            sharedViewModel.updateScreenId(R.id.nav_feedback)
            findNavController().navigate(R.id.feedback_fragment)
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isFirstResume) {
            reloadAttempts = 0
            if (rewardedVideoAd.isLoaded) {
                rewardedVideoAd.resume(activity)
            } else {
                AdMobManager.getInstance().requestRewardAd(activity)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        rewardedVideoAd.pause(activity)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::rewardedVideoAd.isInitialized) {
            rewardedVideoAd.destroy(activity)
        }
    }

    /**
     * Request to load a Reward Ad
     */
    fun requestNewRewardAd() {
        toggleLoadRewardAdDisplay(false)
        AdMobManager.getInstance().requestRewardAd(activity)
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "New Reward Request")
    }

    override fun onRewardedVideoAdClosed() {
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "onRewardedVideoAdClosed")
        requestNewRewardAd()
    }

    override fun onRewardedVideoAdLeftApplication() {
    }

    override fun onRewardedVideoAdLoaded() {
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "Ad Loaded")
        toggleLoadRewardAdDisplay(true)
    }

    override fun onRewardedVideoAdOpened() {
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "VideoAdOpened")
    }

    override fun onRewardedVideoCompleted() {
        onRewardedVideoAdLoaded()
    }

    override fun onRewarded(rewardItem: RewardItem?) {
        tvThankYou.visibility = View.VISIBLE
        Log.d(TAG, "You received ${rewardItem?.amount} ${rewardItem?.type}\n")
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "Paidout")
        if (interactionListener != null) {
            Log.d(TAG, "Reward Updated")
            interactionListener?.onFragmentInteraction(rewardItem?.type)
        } else {
            Log.d(TAG, "No Listener")
        }
        AdMobManager.getInstance().toggleShowingAds(false)
    }

    override fun onRewardedVideoStarted() {
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "VideoStarted")
    }

    override fun onRewardedVideoAdFailedToLoad(error: Int) {
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "ErrorLoading")
        AnalyticsUtil.sendEvent("RewardAdError", "ErrorLoading", error.toString())
        reloadAttempts++
        if (reloadAttempts < MAX_RELOADS) {
            requestNewRewardAd()
        } else {
            AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "Max Attempts")
        }
    }

    /**
     * Default is loading views VISIBLE
     */
    private fun toggleLoadRewardAdDisplay(isLoaded: Boolean) {
        Log.d(TAG, "toggleLoadRewardAdDisplay isLoaded: $isLoaded")
        labelLoading.isVisible = !isLoaded
        progressRewardAdLoading.isVisible = !isLoaded
        buttonReward.isEnabled = isLoaded
    }

    companion object {
        val TAG: String = SupportFragment::class.java.simpleName

        private val TITLE: Int = R.string.action_support
        private const val REWARD_AD = "RewardAd"
        const val MAX_RELOADS = 2
    }
}
