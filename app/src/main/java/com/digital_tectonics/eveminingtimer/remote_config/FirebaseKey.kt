/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.remote_config

/**
 * FirebaseKey
 *
 * @author Daniel Randall on 3/8/2020
 */
class FirebaseKey {
    companion object {
        val TAG: String = FirebaseKey::class.java.simpleName

        const val FIREBASE_ANALYTIC = "useFirebaseAnalytics"
        const val DOCK_SHOWN = "isDockShown"
        const val DONATION_SHOWN = "isDonationShown"
        const val STORE_SHOWN = "isStoreShown"
        const val FEEDBACK_POLL_SHOWN = "isFeedBackPollShown"
        const val ADS_SHOWN = "areAdsShown"
        const val WHATS_NEW = "whatsNew"
        const val ICE_BELT_TIMER_SHOWN = "isIceBeltTimerShown"
    }
}
