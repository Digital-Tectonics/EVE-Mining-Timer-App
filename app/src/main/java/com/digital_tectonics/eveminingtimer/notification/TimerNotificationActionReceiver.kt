package com.digital_tectonics.eveminingtimer.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.digital_tectonics.eveminingtimer.AppConstants
import com.digital_tectonics.eveminingtimer.MiningTimerFragment
import com.digital_tectonics.eveminingtimer.util.NotificationUtil

/**
 * TimerNotificationActionReceiver
 *
 * @author Daniel Randall on 5/10/2019
 */
class TimerNotificationActionReceiver : BroadcastReceiver() {
    private val TAG: String = TimerNotificationActionReceiver::class.java.simpleName

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Received")
        when (intent.action) {
            AppConstants.ACTION_STOP -> {
                MiningTimerFragment.clearAlarm(context)
                MiningTimerFragment.isTimerRunning = false
                NotificationUtil.hideTimerNotification(context)
            }
        }
    }
}