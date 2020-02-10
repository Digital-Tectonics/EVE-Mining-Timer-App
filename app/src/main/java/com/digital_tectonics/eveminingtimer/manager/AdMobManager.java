package com.digital_tectonics.eveminingtimer.manager;

import android.app.Activity;
import android.util.Log;
import android.view.View;

import com.digital_tectonics.eveminingtimer.BuildConfig;
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.reward.RewardedVideoAd;

/**
 * AdMobManager
 *
 * @author Daniel Randall on 5/7/18.
 */
public class AdMobManager {
    private static final String TAG = AdMobManager.class.getSimpleName();
    private boolean isAdShown = true;
    private boolean isAdReady = false;
    private AdView currentAdView;
    private RewardedVideoAd rewardedVideoAd;
    private AdRequest adRequest;
    private AdListener adListener;

    private static class LazyHolder {
        private static AdMobManager INSTANCE = new AdMobManager();

        private LazyHolder() {
            // Alter here
        }
    }

    public static AdMobManager getInstance() { return LazyHolder.INSTANCE; }

    private void createAdListener() {
        adListener = new AdListener() {
            @Override
            public void onAdLoaded() {
                if(currentAdView != null && isAdShown) {
                	Log.d(TAG, "Ad to be shown");
                    currentAdView.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onAdFailedToLoad(int errorCode) {
                // Code to be executed when an ad request fails.
	            String reasonString = AdErrorCodeType.from(errorCode).getDisplayText();
                Log.e(TAG, "onAdFailedToLoad Error: " + reasonString + " type: " + errorCode);
	            AnalyticsUtil.sendAnswersEvent("onAdFailedToLoad", "Error", reasonString);
	            currentAdView.setVisibility(View.GONE);
                requestAd();
            }

            @Override
            public void onAdOpened() {
                // Code to be executed when an ad opens an overlay that covers the screen.
            }

            @Override
            public void onAdLeftApplication() {
                // Code to be executed when the user has left the app.
            }

            @Override
            public void onAdClosed() {
                // Code to be executed when when the user is about to return
                // to the app after tapping on an ad.
            }
        };
    }

    public AdRequest requestAd() {
        adRequest = new AdRequest.Builder().build();
        isAdReady = true;
        return adRequest;
    }

    public void requestRewardAd(Activity activity) {
        rewardedVideoAd = MobileAds.getRewardedVideoAdInstance(activity);
//        rewardedVideoAd.rewardedVideoAdListener = this
        String adId = "ca-app-pub-3940256099942544/5224354917";
        if (!BuildConfig.DEBUG) {
            adId ="ca-app-pub-2172108039355131/6105256159";
        }
        rewardedVideoAd.loadAd(adId, new AdRequest.Builder().build());
    }

    public void loadAdToView(AdView adView) {
        if(isAdReady) {
            adView.loadAd(adRequest);
            isAdReady = false;
        } else {
            requestAd();
        }
        if(adListener == null) {
            createAdListener();
        }
        currentAdView = adView;
        adView.setAdListener(adListener);
    }

    public void toggleShowingAds(boolean willShow) {
    	isAdShown = willShow;
    }

    public RewardedVideoAd getRewardedVideoAd() {
        return rewardedVideoAd;
    }
}