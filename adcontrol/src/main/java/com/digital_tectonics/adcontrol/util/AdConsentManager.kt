/*
 * Copyright (C) 2026 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.adcontrol.util

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/**
 * AdConsentManager
 *
 * Gathers the user's ad consent (required in the EEA, UK and Switzerland) and starts the Ads SDK
 * once ads may be requested. The consent message itself is configured in the AdMob console under
 * "Privacy & messaging".
 */
object AdConsentManager {
    private val TAG: String = AdConsentManager::class.java.simpleName

    private var isAdsSdkStarted = false

    fun canRequestAds(context: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(context).canRequestAds()

    /**
     * @return true if the user must be given a way to change their consent
     */
    fun isPrivacyOptionsRequired(context: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(context).privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    /**
     * Updates the consent state, showing the consent form if it is needed
     *
     * @param onAdsAllowed is called if ads could not be requested before now, but can be from here on
     * @param onFinished is called when there is nothing more to ask the user
     */
    fun gatherConsent(activity: Activity, onAdsAllowed: () -> Unit, onFinished: () -> Unit) {
        UserMessagingPlatform.getConsentInformation(activity).requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    formError?.let { Log.w(TAG, "Consent form: ${it.errorCode} ${it.message}") }
                    if (startAdsIfAllowed(activity)) onAdsAllowed()
                    onFinished()
                }
            },
            { requestError ->
                Log.w(TAG, "Consent update: ${requestError.errorCode} ${requestError.message}")
                if (startAdsIfAllowed(activity)) onAdsAllowed()
                onFinished()
            },
        )
        // Consent from a previous session can be used while the update is running
        startAdsIfAllowed(activity)
    }

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            formError?.let { Log.w(TAG, "Privacy options: ${it.errorCode} ${it.message}") }
        }
    }

    /**
     * @return true if this call started the Ads SDK
     */
    private fun startAdsIfAllowed(context: Context): Boolean {
        if (isAdsSdkStarted || !canRequestAds(context)) return false
        isAdsSdkStarted = true
        MobileAds.initialize(context.applicationContext)
        return true
    }
}
