/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.digital_tectonics.eveminingtimer.AppConstants
import com.digital_tectonics.eveminingtimer.manager.SystemAlarmManager
import com.digital_tectonics.eveminingtimer.ui.MiningTimerFragment
import com.digital_tectonics.eveminingtimer.util.NotificationUtil

/**
 * TimerNotificationActionReceiver
 *
 * @author Daniel Randall on 5/10/2019
 */
class TimerNotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "onReceive: Intent: $intent")
        when (intent.action) {
            AppConstants.ACTION_STOP -> {
                SystemAlarmManager.clearAlarm(context)
                MiningTimerFragment.isTimerRunning = false
                NotificationUtil.hideTimerNotification(context)
            }
            else -> Log.d(TAG, "Failed")
        }
    }

    companion object {
        val TAG: String = TimerNotificationActionReceiver::class.java.simpleName
    }
}
