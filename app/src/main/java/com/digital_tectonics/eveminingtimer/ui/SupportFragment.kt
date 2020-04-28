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
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.adapter.FeedbackAdapter
import com.digital_tectonics.eveminingtimer.manager.AdMobManager
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.model.FeedbackOption
import com.digital_tectonics.eveminingtimer.remote_config.FirebaseKey
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.google.android.gms.ads.reward.RewardItem
import com.google.android.gms.ads.reward.RewardedVideoAd
import com.google.android.gms.ads.reward.RewardedVideoAdListener

/**
 * SupportFragment
 *
 * @author Daniel Randall on 10/27/18.
 */
class SupportFragment : Fragment(R.layout.fragment_support), RewardedVideoAdListener {
    private lateinit var rewardedVideoAd: RewardedVideoAd
    private lateinit var labelLoading: TextView
    private lateinit var buttonReward: Button
    private lateinit var tvThankYou: TextView
    private lateinit var progressRewardAdLoading: ProgressBar
    private lateinit var feedbackList: RecyclerView
    private lateinit var feedbackAdapter: FeedbackAdapter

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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(R.string.action_support)
        }
        rewardedVideoAd = AdMobManager.getInstance().rewardedVideoAd
        rewardedVideoAd.rewardedVideoAdListener = this

        labelLoading = view.findViewById(R.id.tvLoading)
        progressRewardAdLoading = view.findViewById(R.id.progressRewardAdLoading)
        buttonReward = view.findViewById<Button>(R.id.buttonReward)

        toggleLoadRewardAdDisplay(rewardedVideoAd.isLoaded)
        buttonReward.setOnClickListener {
            AnalyticsUtil.sendAnswersEvent(REWARD_AD, REWARD_AD, "Opened")
            buttonReward.isEnabled = false
            if (rewardedVideoAd.isLoaded) {
                rewardedVideoAd.show()
            }
        }

        val isFeedbackPollShown = RemoteConfigManager.getInstance().getBoolean(FirebaseKey.FEEDBACK_POLL_SHOWN)
//        val isFeedbackPollShown = true // FOR TESTING ONLY
        if (isFeedbackPollShown) {
            // TODO: Populate the poll
            val titleFeedbackList = view.findViewById<TextView>(R.id.tvFeedbackListTitle)
            titleFeedbackList.visibility = View.VISIBLE
            feedbackList = view.findViewById(R.id.rcvFeedbackList)
            initFeedbackAdapter(generateFeedbackOptionList())
            val comingSoonText = view.findViewById<TextView>(R.id.tvUpcoming)
            comingSoonText.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        if (rewardedVideoAd.isLoaded) {
            rewardedVideoAd.resume(activity)
        } else {
            AdMobManager.getInstance().requestRewardAd(activity)
        }
    }

    override fun onPause() {
        super.onPause()
        rewardedVideoAd.pause(activity)
    }

    override fun onDestroy() {
        super.onDestroy()
        rewardedVideoAd.destroy(activity)
    }

    /**
     * Request to load a Reward Ad
     */
    fun requestNewRewardAd() {
        toggleLoadRewardAdDisplay(false)
        AdMobManager.getInstance().requestRewardAd(activity)
        AnalyticsUtil.sendAnswersEvent(REWARD_AD, REWARD_AD, "New Reward Request")
    }

    override fun onRewardedVideoAdClosed() {
        AnalyticsUtil.sendAnswersEvent(REWARD_AD, REWARD_AD, "onRewardedVideoAdClosed")
        requestNewRewardAd()
    }

    override fun onRewardedVideoAdLeftApplication() {
    }

    override fun onRewardedVideoAdLoaded() {
        AnalyticsUtil.sendAnswersEvent(REWARD_AD, REWARD_AD, "Ad Loaded")
        toggleLoadRewardAdDisplay(true)
    }

    override fun onRewardedVideoAdOpened() {
        AnalyticsUtil.sendAnswersEvent(REWARD_AD, REWARD_AD, "VideoAdOpened")
    }

    override fun onRewardedVideoCompleted() {
        onRewardedVideoAdLoaded()
    }

    override fun onRewarded(rewardItem: RewardItem?) {
        tvThankYou.visibility = View.VISIBLE
        Log.d(TAG, "You received ${rewardItem?.amount} ${rewardItem?.type}\n")
        AnalyticsUtil.sendAnswersEvent(REWARD_AD, REWARD_AD, "Paidout")
        if (interactionListener != null) {
            Log.d(TAG, "Reward Updated")
            interactionListener?.onFragmentInteraction(rewardItem?.type)
        } else {
            Log.d(TAG, "No Listener")
        }
        AdMobManager.getInstance().toggleShowingAds(false)
    }

    override fun onRewardedVideoStarted() {
        AnalyticsUtil.sendAnswersEvent(REWARD_AD, REWARD_AD, "VideoStarted")
    }

    override fun onRewardedVideoAdFailedToLoad(error: Int) {
        AnalyticsUtil.sendAnswersEvent(REWARD_AD, REWARD_AD, "ErrorLoading")
        AnalyticsUtil.sendAnswersEvent("RewardAdError", "ErrorLoading", error.toString())
        requestNewRewardAd()
    }

    /**
     * Default is loading views VISIBLE
     */
    private fun toggleLoadRewardAdDisplay(isLoaded: Boolean) {
        if (isLoaded) {
            labelLoading.visibility = View.GONE
            progressRewardAdLoading.visibility = View.GONE
            buttonReward.isEnabled = true
        } else {
            labelLoading.visibility = View.VISIBLE
            progressRewardAdLoading.visibility = View.VISIBLE
            buttonReward.isEnabled = false
        }
    }

    private fun initFeedbackAdapter(list: List<FeedbackOption>) {
        feedbackAdapter = FeedbackAdapter(list)
        feedbackList.adapter = feedbackAdapter
    }

    /**
     * This is for testing
     */
    private fun generateFeedbackOptionList(): List<FeedbackOption> {
        val list = ArrayList<FeedbackOption>()
        list.add(FeedbackOption("Rorqual Mining"))
        list.add(FeedbackOption("Pause Button"))
        list.add(FeedbackOption("Record Mining Amount for Session"))
        list.add(FeedbackOption("Link Ore Type"))

        return list
    }

    companion object {
        val TAG: String = SupportFragment::class.java.simpleName

        private const val REWARD_AD = "RewardAd"
    }
}