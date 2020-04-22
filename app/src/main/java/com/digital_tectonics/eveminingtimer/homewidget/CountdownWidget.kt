/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.homewidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.util.Log
import android.widget.RemoteViews
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil

/**
 * CountdownWidget - Place a Count down timer on the home screen
 *
 * @author Daniel Randall on 4/20/2020
 */
class CountdownWidget: AppWidgetProvider() {
    var timer11 = 60000L

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {

        // There may be multiple widgets active, so update all of them
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
        AnalyticsUtil.sendAnswersEvent("Widget", "CountDown", "Added")
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
        AnalyticsUtil.sendAnswersEvent("Widget", "CountDown", "Removed")
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        timer11 -= ONE_SECOND
        val secondsRemaining = timer11 / ONE_SECOND
        Log.d(TAG, "Time: $timer11")
        val minutesUntilFinished = secondsRemaining / 60
        Log.d(TAG, "Time: $minutesUntilFinished")
        val secondsInMinuteUntilFinished = secondsRemaining - minutesUntilFinished * 60
        val secondsStr = secondsInMinuteUntilFinished.toString()
        val timeRemaining = "$minutesUntilFinished:${if (secondsStr.length == 2) secondsStr else "0$secondsStr"}"
        // Construct the RemoteViews object
        val views = RemoteViews(context.packageName, R.layout.simple_app_widget)
        views.setTextViewText(R.id.tvTimerTime, timeRemaining)

        // Instruct the widget manager to update the widget
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    companion object {
        val TAG = CountdownWidget::class.java.simpleName

        const val ONE_SECOND = 1000L
    }
}