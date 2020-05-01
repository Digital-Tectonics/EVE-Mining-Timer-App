package com.digital_tectonics.eveminingtimer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * AlarmReceiver
 *
 * @author Daniel Randall on 6/23/18.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(p0: Context?, p1: Intent?) {
        Log.d(TAG, "onReceive")
    }

    companion object {
        val TAG: String = AlarmReceiver::class.java.simpleName
    }
}
