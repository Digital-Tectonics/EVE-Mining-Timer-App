/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.constant.ICE_BELT_RESPAWN_TIME
import com.digital_tectonics.eveminingtimer.extension.generateTimeAsWordsString
import com.digital_tectonics.eveminingtimer.model.IceBeltTimer
import com.digital_tectonics.eveminingtimer.notification.TimerExpiredReceiver
import com.digital_tectonics.eveminingtimer.unwrapActivity

/**
 * RemindersUtil
 *
 * @author Daniel Randall on 9/3/2020
 */
class RemindersUtil {
    companion object {
        val TAG: String = RemindersUtil::class.java.simpleName

        const val TIMER_SYSTEM_NAME = "TIMER_SYSTEM_NAME"
        const val TIMER_SYSTEM_BELT_NUMBER = "TIMER_SYSTEM_BELT_NUMBER"

        /**
         * Set an Ice Belt Timer
         * @param context [Context] optional
         * @param systemName [String]
         * @param iceBeltNumber [Int]
         * @param timeInterval [Long]
         */
        fun setIceBeltTimer(
                context: Context?,
                systemName: String,
                iceBeltNumber: Int = 1,
                timeInterval: Long = ICE_BELT_RESPAWN_TIME,
        ): IceBeltTimer {
            val intent = Intent(context?.applicationContext, TimerExpiredReceiver::class.java).apply {
                putExtra(TIMER_SYSTEM_NAME, systemName)
                putExtra(TIMER_SYSTEM_BELT_NUMBER, iceBeltNumber)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                    context?.unwrapActivity, 1313, intent, PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val alarmManager =
                    context?.applicationContext?.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val iceBeltTimeStamp = System.currentTimeMillis() + timeInterval
//            alarmManager.setInexactRepeating(
//                    AlarmManager.RTC_WAKEUP, iceBeltTimeStamp,
//                    AlarmManager.INTERVAL_HOUR, pendingIntent
//            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, iceBeltTimeStamp, pendingIntent
                )
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, iceBeltTimeStamp, pendingIntent)
            }
            val newIceBeltTimer = IceBeltTimer(systemName, iceBeltNumber, iceBeltTimeStamp)
            PrefUtil.updateIceBeltTimerList(context, newIceBeltTimer)

            AnalyticsUtil.sendEvent("IceBeltTimerSet", "System", systemName)
            context?.let {
                Toast.makeText(
                        it,
                        it.getString(
                            R.string.notification_will_be_sent_in_x,
                            timeInterval.generateTimeAsWordsString(it),
                        ),
                        Toast.LENGTH_SHORT
                ).show()
            }

            return newIceBeltTimer
        }
    }
}
