/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import android.util.Log
import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent
import com.crashlytics.android.answers.PurchaseEvent
import com.digital_tectonics.eveminingtimer.BuildConfig
import java.math.BigDecimal

/**
 * AnalyticsUtil
 *
 * @author Daniel Randall on 3/30/2019
 */
class AnalyticsUtil {
    companion object {
        private val TAG: String = AnalyticsUtil::class.java.simpleName

        fun getAnswerInstance(): Answers? {
            if (!BuildConfig.DEBUG) {
                return Answers.getInstance()
            }
            return null
        }

        /**
         * Checks for Debug state and then sends and Answer's customLog with 1 attribute
         * @JvmStatic is needed to allow Java to utilize the static function
         */
        @JvmStatic fun sendAnswersEvent(eventName: String, attrName: String, attrData: String) {
            if (!BuildConfig.DEBUG) {
                Answers.getInstance().logCustom(CustomEvent(eventName)
                        .putCustomAttribute(attrName, attrData))
            } else {
                Log.d(TAG, "Analytics: $eventName, $attrName: $attrData")
            }
        }

        @JvmStatic fun sendAnswersPurchase(itemPrice: BigDecimal) {
            if (!BuildConfig.DEBUG) {
                Answers.getInstance().logPurchase(PurchaseEvent()
                        .putItemPrice(itemPrice))
            } else {
                Log.d(TAG, "Purchase: $itemPrice")
            }
        }

        @JvmStatic fun sendAnswersPurchaseEvent(purchaseEvent: PurchaseEvent) {
            if (!BuildConfig.DEBUG) {
                Answers.getInstance().logPurchase(purchaseEvent)
            } else {
                Log.d(TAG, "Purchase: $purchaseEvent")
            }
        }

        //TODO: Add a func that has a state for handling logs while in debug

        //TODO: Add a func that has the ability to handle multiple CustomAttributes
    }
}