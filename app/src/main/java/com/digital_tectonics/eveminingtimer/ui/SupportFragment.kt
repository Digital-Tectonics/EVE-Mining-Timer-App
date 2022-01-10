/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.digital_tectonics.adcontrol.REWARD_AD
import com.digital_tectonics.adcontrol.viewmodel.AdControllerViewModel
import com.digital_tectonics.adcontrol.viewmodel.RewardAdControllerViewModel
import com.digital_tectonics.eveminingtimer.BuildConfig
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.gms.ads.reward.RewardItem
import com.google.android.gms.ads.reward.RewardedVideoAdListener

/**
 * SupportFragment
 *
 * @author Daniel Randall on 10/27/18.
 */
class SupportFragment : Fragment(R.layout.fragment_support), RewardedVideoAdListener {

    private val sharedViewModel by activityViewModels<SharedViewModel>()
    private val adControllerViewModel by activityViewModels<AdControllerViewModel>()
    private val rewardAdViewModel by viewModels<RewardAdControllerViewModel>()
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
        requestNewRewardAd()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)

        labelLoading = view.findViewById(R.id.tvLoading)
        progressRewardAdLoading = view.findViewById(R.id.progressRewardAdLoading)
        buttonReward = view.findViewById(R.id.buttonReward)
        tvThankYou = view.findViewById(R.id.tvThankYou)

        buttonReward.setOnClickListener {
            AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "Opened")
            buttonReward.isEnabled = false
            rewardAdViewModel.showRewardVideoAd()
        }

        view.findViewById<Button>(R.id.btnFeedBackPoll).setOnClickListener {
            sharedViewModel.updateScreenId(R.id.nav_feedback)
            findNavController().navigate(R.id.feedback_fragment)
        }

        rewardAdViewModel.isAdLoaded.observe(viewLifecycleOwner, {
            Log.d(TAG, "Reward Ad Load Status: $it")
            toggleLoadRewardAdDisplay(it)
        })
    }

    override fun onResume() {
        super.onResume()
        if (!isFirstResume) {
            reloadAttempts = 0
            rewardAdViewModel.resumeRewardVideoAd(activity)
        }
    }

    override fun onPause() {
        super.onPause()
        rewardAdViewModel.pauseRewardVideoAd(activity)
    }

    override fun onDestroy() {
        super.onDestroy()
        rewardAdViewModel.destroyRewardVideoAd(activity)
    }

    override fun onRewardedVideoAdClosed() {
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "onRewardedVideoAdClosed")
        toggleLoadRewardAdDisplay(false)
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
        tvThankYou.isVisible = true
        Log.d(TAG, "You received ${rewardItem?.amount} ${rewardItem?.type}\n")
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "Paidout")
        if (interactionListener != null) {
            Log.d(TAG, "Reward Updated")
            interactionListener?.onFragmentInteraction(rewardItem?.type)
        } else {
            Log.d(TAG, "No Listener")
        }
        adControllerViewModel.toggleShowingAds(false)
    }

    override fun onRewardedVideoStarted() {
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "VideoStarted")
    }

    override fun onRewardedVideoAdFailedToLoad(error: Int) {
        AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "ErrorLoading")
        AnalyticsUtil.sendEvent("RewardAdError", "ErrorLoading", error.toString())
        reloadAttempts++
        if (reloadAttempts < MAX_RELOADS) {
            toggleLoadRewardAdDisplay(false)
            requestNewRewardAd()
        } else {
            AnalyticsUtil.sendEvent(REWARD_AD, REWARD_AD, "Max Attempts")
        }
    }

    /**
     * Request to load a Reward Ad
     */
    private fun requestNewRewardAd() {
        rewardAdViewModel.requestRewardAd(
            activity,
            this,
            "ca-app-pub-2172108039355131/6105256159",
            AnalyticsUtil::sendEvent,
            BuildConfig.DEBUG,
        )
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
        const val MAX_RELOADS = 2
    }
}
