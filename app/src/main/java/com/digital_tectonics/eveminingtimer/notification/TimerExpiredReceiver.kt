package com.digital_tectonics.eveminingtimer.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * TimerExpireReceiver
 *
 * @author Daniel Randall on 5/10/2019
 */
class TimerExpiredReceiver : BroadcastReceiver() {
    private val TAG: String = TimerExpiredReceiver::class.java.simpleName

    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d(TAG, "Received")
    }
}