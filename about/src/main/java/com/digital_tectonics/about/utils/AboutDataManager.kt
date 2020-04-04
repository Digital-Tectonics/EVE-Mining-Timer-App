/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.about.utils

import android.content.Intent
import android.graphics.drawable.Drawable
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * AboutDataManager
 *
 * @author Daniel Randall on 3/31/2020
 */
object AboutDataManager {
    var isPopulated = false
    var appIcon: Drawable? = null
    var companyName: String = ""
    var urlCompany: String = ""
    var version: String = "1.0"
    var urlPlayStore: String = ""

    lateinit var intentPrivacyPolicy: Intent
    lateinit var intentEmail: Intent
    lateinit var analytics: FirebaseAnalytics

    lateinit var analyticsInstance: Any

    /**
     * Set Data for the About Fragment
     */
    fun setAboutData(
            appIcon: Drawable?, companyName: String, urlCompany: String, version: String,
            urlMarketing: String, privacyPolicyIntent: Intent, emailIntent: Intent,
            analytics: FirebaseAnalytics?
    ) {
        this.appIcon = appIcon
        this.companyName = companyName
        this.urlCompany = urlCompany
        this.version = version
        this.urlPlayStore = urlMarketing

        this.intentPrivacyPolicy = privacyPolicyIntent
        this.intentEmail = emailIntent
        analytics?.let { this.analytics = it }
        isPopulated = true
    }

    /**
     * Used to setup for Answer Analytics
     */
    fun setAnswers() {

    }
}