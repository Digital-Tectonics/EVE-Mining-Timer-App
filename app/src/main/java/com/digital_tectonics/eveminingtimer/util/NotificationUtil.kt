/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.digital_tectonics.eveminingtimer.*
import com.digital_tectonics.eveminingtimer.constant.ACTION_EMPTY
import com.digital_tectonics.eveminingtimer.constant.ACTION_START
import com.digital_tectonics.eveminingtimer.constant.ACTION_STOP
import com.digital_tectonics.eveminingtimer.notification.TimerNotificationActionReceiver
import java.text.SimpleDateFormat
import java.util.*

/**
 * NotificationHelper
 *
 * @author Daniel Randall on 5/10/2019
 */
class NotificationUtil {
    companion object {
        private const val CHANNEL_ID_TIMER = "com.digital_tectonics.timer"
        private const val CHANNEL_NAME_TIMER = "EVE Mining Timer"
        private const val TIMER_ID = 0
        private const val EXTRA_NOTIFICATION_ID = "notificationId"

        /**
         * Create Notification Channel
         */
        fun createNotificationChannel(context: Context, importance: Int, showBadge: Boolean, name: String, description: String) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channelId = "${context.packageName}-$name"
                val channel = NotificationChannel(channelId, name, importance)
                channel.description = description
                channel.setShowBadge(showBadge)

                val notificationManager = context.getSystemService(NotificationManager::class.java)
                notificationManager.createNotificationChannel(channel)
            }
        }

        fun showTimerExpired(context: Context) {
            val startIntent = Intent(context, TimerNotificationActionReceiver::class.java)
            startIntent.action = ACTION_START
            val startPendingIntent = PendingIntent.getBroadcast(context, 0, startIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            
            val notificationBuilder = getBasicNotificationBuilder(context, CHANNEL_ID_TIMER, true)
            notificationBuilder.setContentTitle(context.getString(R.string.mining_cycle_complete))
                    .setContentText(context.getString(R.string.start_mining_again))
                    .setContentIntent(getPendingIntentWithStack(context, MainActivity::class.java))
                    .addAction(R.drawable.ic_launcher_foreground, ACTION_START, startPendingIntent)

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(CHANNEL_ID_TIMER, CHANNEL_NAME_TIMER, true)

            notificationManager.notify(TIMER_ID, notificationBuilder.build())
        }

        /**
         * Show Timer Running
         */
        fun showTimerRunning(context: Context, wakeUpTime: Long) {
            val stopIntent = Intent(context, TimerNotificationActionReceiver::class.java).apply {
                action = ACTION_STOP
                flags = Intent.FLAG_INCLUDE_STOPPED_PACKAGES
                putExtra(EXTRA_NOTIFICATION_ID, TIMER_ID)
            }
            val stopPendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                PendingIntent.getBroadcast(context, 0, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            } else {
                PendingIntent.getBroadcast(context, 0, stopIntent,  PendingIntent.FLAG_IMMUTABLE)
            }
            val emptyIntent = Intent(context, TimerNotificationActionReceiver::class.java)
            emptyIntent.action = ACTION_EMPTY
            val emptyPendingIntent = PendingIntent.getBroadcast(context, 0, emptyIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            val dateFormat = SimpleDateFormat.getTimeInstance(SimpleDateFormat.SHORT)

            val notifBuilder = getBasicNotificationBuilder(context, CHANNEL_ID_TIMER, true)
            notifBuilder.setContentTitle(context.getString(R.string.timer_is_running))
                    .setContentText(
                        context.getString(R.string.timer_ends_at_x, dateFormat.format(Date(wakeUpTime)))
                    )
                    .setContentIntent(getPendingIntentWithStack(context, MainActivity::class.java))
                    .setOngoing(true)
                    .addAction(R.drawable.ic_stop, context.getString(R.string.stop), stopPendingIntent)
                    .setAutoCancel(true)
//                    .addAction(R.drawable.ic_efficiency_24dp, context.getString(R.string.empty), emptyPendingIntent)

            val notificationBuilder = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationBuilder.createNotificationChannel(CHANNEL_ID_TIMER, CHANNEL_NAME_TIMER, true)

            notificationBuilder.notify(TIMER_ID, notifBuilder.build())
        }

        /**
         * Hides the Timer Notification
         */
        fun hideTimerNotification(context: Context) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(TIMER_ID)
        }

        fun <T> getPendingIntentWithStack(context: Context, javaClass: Class<T>): PendingIntent {
            val resultIntent = Intent(context, javaClass)
            resultIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP

            val stackBuilder = TaskStackBuilder.create(context)
            stackBuilder.addParentStack(javaClass)
            stackBuilder.addNextIntent(resultIntent)

            return stackBuilder.getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        private fun getBasicNotificationBuilder(context: Context, channelId: String, playSound: Boolean): NotificationCompat.Builder {
            val notificationSound: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val notificationBuilder = NotificationCompat.Builder(context, channelId)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setColor(Color.BLACK)
                    .setAutoCancel(true)
                    .setDefaults(0)
            if (playSound) notificationBuilder.setSound(notificationSound)

            return notificationBuilder
        }

        private fun NotificationManager.createNotificationChannel(channelId: String, channelName: String, playSound: Boolean) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channelImportance = if (playSound) NotificationManager.IMPORTANCE_DEFAULT else NotificationManager.IMPORTANCE_DEFAULT
                val nChannel = NotificationChannel(channelId, channelName, channelImportance)
                nChannel.enableLights(true)
                nChannel.lightColor = Color.BLUE
                nChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                this.createNotificationChannel(nChannel)
            }
        }
    }
}
