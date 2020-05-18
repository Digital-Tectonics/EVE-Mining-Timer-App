/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.PurchaseEvent
import com.digital_tectonics.eveminingtimer.BuildConfig
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.remote_config.FirebaseKey
import com.google.firebase.analytics.FirebaseAnalytics
import java.math.BigDecimal

/**
 * AnalyticsUtil
 * May 4, 2020 is the last day of the Answers Event system
 *
 * @author Daniel Randall on 3/30/2019
 */
class AnalyticsUtil {
    companion object {
        private val TAG: String = AnalyticsUtil::class.java.simpleName

        const val DOCK = "Dock"

        const val LEFT_NAV = "LeftNav"
        const val DESTINATION = "Destination"
        const val OPTION = "Option"

        private lateinit var firebaseAnalytics: FirebaseAnalytics

        /**
         * This is required to be set before [FirebaseAnalytics] will work
         */
        fun setFirebaseAnalyticsInstance(context: Context) {
            firebaseAnalytics = FirebaseAnalytics.getInstance(context)
        }

        fun getAnalyticsInstance(): FirebaseAnalytics? {
            if (!BuildConfig.DEBUG && ::firebaseAnalytics.isInitialized) {
                return firebaseAnalytics
            }
            return null
        }

        /**
         * Checks for Debug state and then sends and Answer's customLog with 1 attribute
         * @JvmStatic is needed to allow Java to utilize the static function
         */
        @JvmStatic
        fun sendEvent(eventName: String, attrName: String = "", attrData: String = "") {
            if (!BuildConfig.DEBUG && ::firebaseAnalytics.isInitialized) { // Need after May 4th
                val bundle = Bundle()
                if (!attrName.isBlank()) {
                    bundle.putString(attrName, attrData)
//                bundle.putString(FirebaseAnalytics.Param.)
                }
                firebaseAnalytics.logEvent(eventName, bundle)
            } else {
                Log.d(TAG, "Analytics: $eventName, $attrName: $attrData")
                Log.d(TAG, "Firebase: " + RemoteConfigManager.getBoolean(FirebaseKey.FIREBASE_ANALYTIC))
            }
        }

        /**
         * Designed to send a Single Event with multiple Data points
         * @JvmStatic is needed to allow Java to utilize the static function
         */
        @JvmStatic
        fun sendEvents(eventName: String, attrNames: List<String>, attrDatas: List<String>) {
            if (!BuildConfig.DEBUG && ::firebaseAnalytics.isInitialized) { // Need after May 4th
                val bundle = Bundle()
                for ((index, value) in attrNames.withIndex()) {
                    bundle.putString(value, attrDatas[index])
                }
//                bundle.putString(FirebaseAnalytics.Param.)
                firebaseAnalytics.logEvent(eventName, bundle)
            } else {
                Log.d(TAG, "Analytics: $eventName, $attrNames: $attrDatas")
                Log.d(TAG, "Firebase: " + RemoteConfigManager.getBoolean(FirebaseKey.FIREBASE_ANALYTIC))
            }
        }

        @JvmStatic
        fun sendAnswersPurchase(itemPrice: BigDecimal) {
            if (!BuildConfig.DEBUG && ::firebaseAnalytics.isInitialized) {
                val bundle = Bundle()
                bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, itemPrice.toString())
                firebaseAnalytics.logEvent(FirebaseAnalytics.Event.ECOMMERCE_PURCHASE, bundle)
            } else {
                Log.d(TAG, "Purchase: $itemPrice")
            }
        }

        @JvmStatic
        fun sendAnswersPurchaseEvent(purchaseEvent: PurchaseEvent) {
            if (!BuildConfig.DEBUG && ::firebaseAnalytics.isInitialized) {
                Answers.getInstance().logPurchase(purchaseEvent)
            } else {
                Log.d(TAG, "Purchase: $purchaseEvent")
            }
        }

        //TODO: Add a func that has a state for handling logs while in debug

        //TODO: Add a func that has the ability to handle multiple CustomAttributes
    }
}
