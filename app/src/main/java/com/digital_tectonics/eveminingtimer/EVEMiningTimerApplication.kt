/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.app.Application
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.crashlytics.android.Crashlytics
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.remote_config.FirebaseKey
import com.digital_tectonics.eveminingtimer.repo.LocalShipDb
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.NotificationUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.google.android.gms.ads.MobileAds
import io.fabric.sdk.android.Fabric
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * EVEMiningTimer
 *
 * @author Daniel Randall on 6/16/18.
 */
class EVEMiningTimerApplication : Application() {
    companion object {
        private val TAG: String = EVEMiningTimerApplication::class.java.simpleName
    }

    private val applicationScope = CoroutineScope(Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            // AdMob Test app ID: ca-app-pub-3940256099942544~3347511713
            MobileAds.initialize(this, "ca-app-pub-3940256099942544~3347511713")
            Log.d(TAG, "In Debug mode")
        } else {
            // Actual ca-app-pub-2172108039355131~5570035461
            MobileAds.initialize(this, "ca-app-pub-2172108039355131~5570035461")
            if (RemoteConfigManager.getInstance().getBoolean(FirebaseKey.FIREBASE_ANALYTIC)) {
                AnalyticsUtil.setFirebaseAnalyticsInstance(this)
            }
            // As Fabric Crashlytics is shutting down on May 4th, 2020
            try {
                Fabric.with(this, Crashlytics())
            } catch (e: Exception) {
                AnalyticsUtil.sendEvent("Opened App","Fabric", " Failed")
            }

            AnalyticsUtil.sendEvent("Opened App", "AppUsage", "Opened")
            AnalyticsUtil.sendEvent("Device Type", "Tablet", isTablet().toString())
        }
        // Setup Remote Config Firebase
        RemoteConfigManager.getInstance()

        // TODO: RC this
        // Chartboost
//        Chartboost.startWithAppId(this, "5e702b04288b430a4dcb281f", "004ae89af53dbab5df090651a38499c8b72e5999")

        PrefUtil.setUserAppUses(applicationContext)

        NotificationUtil.createNotificationChannel(this,
                NotificationManagerCompat.IMPORTANCE_DEFAULT, false,
                getString(R.string.app_name), "App notification channel.")

        // Setup Database
        applicationScope.launch {
            val localShipDb = LocalShipDb.getDatabase(applicationContext, this)
            if (localShipDb.shipDao().getShipEntityCount() < 5) {
                localShipDb.populateDB()
                AnalyticsUtil.sendEvent("App Database", "Database", "Populated")
            }
        }
    }

    /**
     * @return if true the device is a table
     */
    fun isTablet(): Boolean {
        return resources.getBoolean(R.bool.isTablet)
    }

    override fun onTerminate() {
        super.onTerminate()
        AnalyticsUtil.sendEvent("App Terminated", "AppUsage", "Terminated")
    }
}
