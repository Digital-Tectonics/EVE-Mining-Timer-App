/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.about.utils

import android.content.Intent
import android.os.Bundle
import android.util.Log
import com.digital_tectonics.about.BuildConfig
import com.digital_tectonics.about.data.AboutData
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * AboutDataManager
 *
 * @author Daniel Randall on 3/31/2020
 */
object AboutDataManager {
    val TAG: String = AboutDataManager::class.java.simpleName

    const val DESTINATION = "Destination"

    var isPopulated = false
    var aboutData: AboutData = AboutData()

    lateinit var intentPrivacyPolicy: Intent
    lateinit var intentEmail: Intent
    lateinit var analytics: FirebaseAnalytics

    lateinit var analyticsInstance: Any

    /**
     * Set Data for the About Fragment
     *
     * @param aboutData [AboutData]
     */
    fun setAboutData(
            aboutData: AboutData,
            privacyPolicyIntent: Intent,
            emailIntent: Intent,
            analytics: FirebaseAnalytics?,
    ) {
        this.aboutData = aboutData

        this.intentPrivacyPolicy = privacyPolicyIntent
        this.intentEmail = emailIntent
        analytics?.let { this.analytics = it }
        isPopulated = true
    }

    /**
     * Checks for Debug state and then sends and Answer's customLog with 1 attribute
     * @JvmStatic is needed to allow Java to utilize the static function
     */
    @JvmStatic
    fun sendEvent(eventName: String, attrName: String, attrData: String) {
        if (!BuildConfig.DEBUG && ::analytics.isInitialized) {
            val bundle = Bundle()
            bundle.putString(attrName, attrData)
            analytics.logEvent(eventName, bundle)
        } else {
            Log.d(TAG, "Analytics: $eventName, $attrName: $attrData")
        }
    }
}
