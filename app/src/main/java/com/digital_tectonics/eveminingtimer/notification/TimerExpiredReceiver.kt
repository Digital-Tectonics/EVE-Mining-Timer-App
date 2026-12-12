/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.notification

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.constant.APP_PACKAGE
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.util.NotificationUtil
import com.digital_tectonics.eveminingtimer.util.RemindersUtil.Companion.TIMER_SYSTEM_BELT_NUMBER
import com.digital_tectonics.eveminingtimer.util.RemindersUtil.Companion.TIMER_SYSTEM_NAME

/**
 * TimerExpireReceiver
 *
 * @author Daniel Randall on 5/10/2019
 */
class TimerExpiredReceiver : BroadcastReceiver() {
    companion object {
        val TAG: String = TimerExpiredReceiver::class.java.simpleName

        const val CHANNEL_ID_TIMER = "$APP_PACKAGE-Reminder"
        const val CHANNEL_NAME_TIMER = "EVE Mining Timer"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        Log.d(TAG, "Received")
        Toast.makeText(
                context, context.getString(R.string.mining_reminder),
                Toast.LENGTH_LONG
        ).show()

        intent?.let {
            val systemName = it.getStringExtra(TIMER_SYSTEM_NAME) ?: ""
            val iceBeltNumber = it.getIntExtra(TIMER_SYSTEM_BELT_NUMBER, 1)
            val notificationIconId = R.drawable.ic_iceberg_24dp
//            val contentText = when (reminderType) {
//                1 -> {
//                    notificationIconId = R.drawable.ic_skill_24dp
//                    "$charName - Training Queue need to be checked."
//                }
//                else -> {
//                    "$charName - Planet(s) need to be checked."
//                }
//            }
            val contentText =
                context.getString(R.string.ice_belt_x_needs_checking, systemName, iceBeltNumber)
            val notifBuilder = NotificationCompat.Builder(context, CHANNEL_NAME_TIMER)
                    .setSmallIcon(notificationIconId)
                    .setContentTitle(context.getString(R.string.reminder_times_up))
                    .setContentText(contentText)
                    .setContentIntent(NotificationUtil.getPendingIntentWithStack(context, MainActivity::class.java))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setAutoCancel(true)
                    .setChannelId(CHANNEL_ID_TIMER)

            val notificationBuilder = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationBuilder.notify("$systemName+$iceBeltNumber".hashCode(), notifBuilder.build())
        }
    }
}
