/*
 * Copyright (C) 2022 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.extension

import android.content.Context
import android.util.Log
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.constant.ONE_SECOND
import com.digital_tectonics.eveminingtimer.ui.adapter.IceBeltTimerAdapter

/**
 * TimeExtensions
 *
 * @author Daniel Randall on 2022-01-21.
 */

fun Long.generateFormattedTimeString(): String {
    val secondsRemaining = this / ONE_SECOND
    val hoursUntilFinished = if (secondsRemaining < 3600) {
        0
    } else {
        (secondsRemaining / 3600L)
    }
    val minutesUntilFinished = if (secondsRemaining < 60) {
        0
    } else {
        (secondsRemaining % 3600 / 60)
    }
    val secondsInMinuteUntilFinished =
        secondsRemaining - minutesUntilFinished * 60 - hoursUntilFinished * 3600
    Log.d(
        IceBeltTimerAdapter.TAG,
        "Time- Hours: $hoursUntilFinished, $minutesUntilFinished, $secondsInMinuteUntilFinished"
    )

//    return context.getString(
//        R.string.hh_colon_mm_time,
//        hoursUntilFinished.longAsString(),
//        minutesUntilFinished.longAsString()
//    )
    return "${hoursUntilFinished.longAsString()}:${minutesUntilFinished.longAsString()}"
}

/**
 * The time left in this many milliseconds, as a localized "x h y min" phrase for the user
 */
fun Long.generateTimeAsWordsString(context: Context): String {
    val secondsRemaining = this / ONE_SECOND
    val hoursUntilFinished = if (secondsRemaining < 3600) {
        0
    } else {
        (secondsRemaining / 3600L)
    }
    val minutesUntilFinished = if (secondsRemaining < 60) {
        0
    } else {
        (secondsRemaining % 3600 / 60)
    }

    return context.getString(
        R.string.x_hours_y_minutes,
        hoursUntilFinished.toInt(),
        minutesUntilFinished.toInt(),
    )
}

fun Long.longAsString(): String {
    val numberString = this.toString()
    return if (numberString.length == 2) numberString else "0$numberString".trim()
}
