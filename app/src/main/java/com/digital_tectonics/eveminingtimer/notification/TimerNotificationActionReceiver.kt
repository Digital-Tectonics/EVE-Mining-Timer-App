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
import com.digital_tectonics.eveminingtimer.constant.ACTION_STOP
import com.digital_tectonics.eveminingtimer.manager.SystemAlarmManager
import com.digital_tectonics.eveminingtimer.ui.MiningTimerFragment
import com.digital_tectonics.eveminingtimer.util.NotificationUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil

/**
 * TimerNotificationActionReceiver
 *
 * @author Daniel Randall on 5/10/2019
 */
class TimerNotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "onReceive: Intent: $intent")
        when (intent.action) {
            ACTION_STOP -> {
                SystemAlarmManager.clearAlarm(context)
                MiningTimerFragment.isTimerRunning = false
                // The timer screen continues with the ore that was mined up to now
                PrefUtil.getMiningRun(context)?.let {
                    PrefUtil.setCargoHoldUsage(
                        it.getHoldUsage(System.currentTimeMillis()).toInt(), context
                    )
                }
                // Otherwise the timer is started again when the app is reopened
                PrefUtil.setTimerFinishDateTime(0, context)
                NotificationUtil.hideTimerNotification(context)
            }
            else -> Log.d(TAG, "Failed")
        }
    }

    companion object {
        val TAG: String = TimerNotificationActionReceiver::class.java.simpleName
    }
}
