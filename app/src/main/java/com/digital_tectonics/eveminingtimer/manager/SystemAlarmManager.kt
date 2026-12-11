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
import com.digital_tectonics.eveminingtimer.constant.ONE_SECOND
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
            val wakeupTime = (nowTime + secondsRemaining) * ONE_SECOND
            val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                0,
                Intent(appContext, TimerExpiredReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            if (canScheduleExactAlarms(appContext)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    wakeupTime,
                    pendingIntent
                )
            } else {
                // The alarm may be late, but asking for an exact one would throw a SecurityException
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    wakeupTime,
                    pendingIntent
                )
            }
            return wakeupTime
        }

        /**
         * From Android 12 the user can refuse exact alarms, and from Android 14 they are refused by default
         */
        fun canScheduleExactAlarms(context: Context): Boolean {
            return Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        }

        /**
         * Clears any Alarm
         * @param context [Context]
         */
        fun clearAlarm(context: Context) {
            AnalyticsUtil.sendEvent(NOTIFICATION, ALARM, "Clear")
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                Intent(context, TimerExpiredReceiver::class.java),
                PendingIntent.FLAG_IMMUTABLE,
            )
            pendingIntent?.run {
                (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(this)
            }
        }

        /**
         * @return [Long]
         */
        fun getNowSeconds(): Long {
            return Calendar.getInstance().timeInMillis / ONE_SECOND
        }
    }
}
