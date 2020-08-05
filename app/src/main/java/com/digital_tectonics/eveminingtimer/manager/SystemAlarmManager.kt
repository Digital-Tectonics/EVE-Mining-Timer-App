/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.manager

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.digital_tectonics.eveminingtimer.AppConstants
import com.digital_tectonics.eveminingtimer.notification.TimerExpiredReceiver
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import java.util.*

/**
 * SystemAlarmManager
 *
 * @author Daniel Randall on 8/5/2020
 */
class SystemAlarmManager {
    companion object {
        val TAG: String = SystemAlarmManager::class.java.simpleName

        private const val NOTIFICATION = "Notification"
        private const val ALARM = "Alarm"

        /**
         * Set an Alarm and send a Notification with the information
         * @param appContext [Context]
         * @param nowTime [Long]
         * @param secondsRemaining [Long]
         *
         * @return [Long] wakeupTime
         */
        fun setAlarm(appContext: Context, nowTime: Long, secondsRemaining: Long): Long {
            AnalyticsUtil.sendEvent(NOTIFICATION, ALARM, "Set")
            val wakeupTime = (nowTime + secondsRemaining) * AppConstants.ONE_SECOND
            val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(appContext, TimerExpiredReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                    appContext,
                    0,
                    intent,
                    PendingIntent. FLAG_UPDATE_CURRENT
            )

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, wakeupTime, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, wakeupTime, pendingIntent)
            }
            return wakeupTime
        }

        /**
         * Clears any Alarm
         * @param context [Context]
         */
        fun clearAlarm(context: Context) {
            AnalyticsUtil.sendEvent(NOTIFICATION, ALARM, "Clear")
            val intent = Intent(context, TimerExpiredReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, 0)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
        }

        /**
         * @return [Long]
         */
        fun getNowSeconds(): Long {
            return Calendar.getInstance().timeInMillis / AppConstants.ONE_SECOND
        }
    }
}
