package com.digital_tectonics.eveminingtimer

import android.app.Application
import androidx.core.app.NotificationManagerCompat
import android.util.Log
import com.crashlytics.android.Crashlytics
import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.google.android.gms.ads.MobileAds
import com.applovin.sdk.AppLovinSdk
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.util.NotificationUtil
import io.fabric.sdk.android.Fabric

/**
 * EVEMiningTimer
 *
 * @author Daniel Randall on 6/16/18.
 */
class EVEMiningTimerApplication : Application() {
    companion object {
        private val TAG: String = EVEMiningTimerApplication::class.java.simpleName
    }

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            // AdMob Test app ID: ca-app-pub-3940256099942544~3347511713
            MobileAds.initialize(this, "ca-app-pub-3940256099942544~3347511713")
            Log.d(TAG, "In Debug mode")
        } else {
            // Actual ca-app-pub-2172108039355131~5570035461
            MobileAds.initialize(this, "ca-app-pub-2172108039355131~5570035461")
            Fabric.with(this, Crashlytics())
            Answers.getInstance().logCustom(CustomEvent("Opened App")
                    .putCustomAttribute("AppUsage", "Opened"))
            Answers.getInstance().logCustom(CustomEvent("Device Type")
                    .putCustomAttribute("Tablet", isTablet().toString()))
        }
        // Setup Remote Config Firebase
        RemoteConfigManager.getInstance()

        AppLovinSdk.initializeSdk(this)
        PrefUtil.setUserAppUses(applicationContext)

//        NotificationUtil.createNotificationChannel(this,
//                NotificationManagerCompat.IMPORTANCE_DEFAULT, false,
//                getString(R.string.app_name), "App notification channel.")
    }

    fun isTablet(): Boolean {
        return resources.getBoolean(R.bool.isTablet)
    }

    override fun onTerminate() {
        super.onTerminate()
        if (!BuildConfig.DEBUG) {
            Answers.getInstance().logCustom(CustomEvent("App Terminated")
                    .putCustomAttribute("AppUsage", "Terminated"))
        }
    }
}