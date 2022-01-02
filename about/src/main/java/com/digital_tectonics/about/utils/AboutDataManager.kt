/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.about.utils

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import com.digital_tectonics.about.BuildConfig
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * AboutDataManager
 *
 * @author Daniel Randall on 3/31/2020
 */
object AboutDataManager {
    val TAG: String = AboutDataManager::class.java.simpleName
    private const val ONE = "1.0"
    const val DESTINATION = "Destination"

    var isPopulated = false
    var appIcon: Drawable? = null
    var companyName: String = ""
    var urlCompany: String = ""
    var version: String = ONE
    var urlPlayStore: String = ""
    var urlYouTube: String = ""
    var urlGitHub: String = ""

    lateinit var intentPrivacyPolicy: Intent
    lateinit var intentEmail: Intent
    lateinit var analytics: FirebaseAnalytics

    lateinit var analyticsInstance: Any

    /**
     * Set Data for the About Fragment
     *
     * @param appIcon [Drawable]
     */
    fun setAboutData(
            appIcon: Drawable?,
            companyName: String,
            urlCompany: String,
            version: String = ONE,
            urlMarketing: String = "",
            urlYouTube: String = "",
            urlGitHub: String = "",
            privacyPolicyIntent: Intent,
            emailIntent: Intent,
            analytics: FirebaseAnalytics?
    ) {
        this.appIcon = appIcon
        this.companyName = companyName
        this.urlCompany = urlCompany
        this.version = version
        this.urlPlayStore = urlMarketing
        this.urlYouTube = urlYouTube
        this.urlGitHub = urlGitHub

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
