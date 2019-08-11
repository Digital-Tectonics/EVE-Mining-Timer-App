package com.digital_tectonics.eveminingtimer

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
//import com.android.billingclient.api.BillingClient
import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent
import com.digital_tectonics.eveminingtimer.manager.AdMobManager
import com.google.android.gms.ads.reward.RewardItem
import com.google.android.gms.ads.reward.RewardedVideoAd
import com.google.android.gms.ads.reward.RewardedVideoAdListener
import kotlinx.android.synthetic.main.fragment_reward.*

/**
 * RewardFragment
 *
 * @author Daniel Randall on 10/27/18.
 */
class RewardFragment : Fragment() , RewardedVideoAdListener {
    companion object {
        val TAG: String = RewardFragment::class.java.simpleName
    }
//    private lateinit var billingClient: BillingClient
    private lateinit var rewardedVideoAd: RewardedVideoAd

    private var mListener: OnFragmentInteractionListener? = null

    /**
     * This interface must be implemented by activities that contain this fragment to allow an
     * interaction in this fragment to be communicated to the activity and potentially other
     * fragments contained in that activity.
     */
    interface OnFragmentInteractionListener {
        fun onFragmentInteraction(rewardType: String?)
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        if (context is OnFragmentInteractionListener) {
            mListener = context
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(R.string.action_rewards)
        }
        return inflater.inflate(R.layout.fragment_reward, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        rewardedVideoAd = AdMobManager.getInstance().getRewardedVideoAd()
        rewardedVideoAd.rewardedVideoAdListener = this

        if (!rewardedVideoAd.isLoaded) {
            buttonReward.isEnabled = false
        } else {
            tvLoading.visibility = View.GONE
            progressRewardAdLoading.visibility = View.GONE
        }

        buttonReward.setOnClickListener {
            if (!BuildConfig.DEBUG) {
                Answers.getInstance().logCustom(CustomEvent("RewardAd")
                        .putCustomAttribute("RewardAd", "Opened"))
            }
            buttonReward.isEnabled = false
            if (rewardedVideoAd.isLoaded) {
                rewardedVideoAd.show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
//        billingClient = BillingClient.newBuilder(context!!).setListener(this).build()
//        billingClient.startConnection(object : BillingClientStateListener {
//            override fun onBillingSetupFinished(@BillingClient.BillingResponse billingResponseCode: Int) {
//                if (billingResponseCode == BillingClient.BillingResponse.OK) {
//                    // The billing client is ready. You can query purchases here.
//                }
//            }
//            override fun onBillingServiceDisconnected() {
//                // Try to restart the connection on the next request to
//                // Google Play by calling the startConnection() method.
//            }
//        })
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

    fun requestNewRewardAd() {
        tvLoading.visibility = View.VISIBLE
        progressRewardAdLoading.visibility = View.VISIBLE
        AdMobManager.getInstance().requestRewardAd(activity)
    }

    override fun onRewardedVideoAdClosed() {
    }

    override fun onRewardedVideoAdLeftApplication() {
    }

    override fun onRewardedVideoAdLoaded() {
        Log.d(TAG, "Ad Loaded")
        buttonReward.isEnabled = true
        tvLoading.visibility = View.GONE
        progressRewardAdLoading.visibility = View.GONE
    }

    override fun onRewardedVideoAdOpened() {
        if (!BuildConfig.DEBUG) {
            Answers.getInstance().logCustom(CustomEvent("RewardAd")
                    .putCustomAttribute("RewardAd", "VideoAdOpened"))
        }
    }

    override fun onRewardedVideoCompleted() {
        onRewardedVideoAdLoaded()
    }

    override fun onRewarded(rewardItem: RewardItem?) {
        tvThankYou.visibility = View.VISIBLE
        Log.d(TAG, "You received " + rewardItem?.amount + " " + rewardItem?.type + "\n")
        if (!BuildConfig.DEBUG) {
            Answers.getInstance().logCustom(CustomEvent("RewardAd")
                    .putCustomAttribute("RewardAd", "Paidout"))
        }
        if (mListener != null) {
            Log.d(TAG, "Reward Updated")
            mListener!!.onFragmentInteraction(rewardItem?.type)
        } else {
            Log.d(TAG, "No Listener")
        }
        AdMobManager.getInstance().toogleShowingAds(false)
    }

    override fun onRewardedVideoStarted() {
        if (!BuildConfig.DEBUG) {
            Answers.getInstance().logCustom(CustomEvent("RewardAd")
                    .putCustomAttribute("RewardAd", "VideoStarted"))
        }
    }

    override fun onRewardedVideoAdFailedToLoad(error: Int) {
        if (!BuildConfig.DEBUG) {
            Answers.getInstance().logCustom(CustomEvent("RewardAd")
                    .putCustomAttribute("RewardAd", "ErrorLoading"))
            Answers.getInstance().logCustom(CustomEvent("RewardAdError")
                    .putCustomAttribute("ErrorLoading", error))
        } else {
            Log.e(TAG, "Error: $error")
        }
        requestNewRewardAd()
    }
}