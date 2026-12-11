/*
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.pip.ui

import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.pip.ui.base.BasePipFragment

/**
 * TimerPipFragment
 *
 * @author Daniel Randall on 10/1/2020
 */
class TimerPipFragment : BasePipFragment() {
    private lateinit var pipPrimaryLayout: LinearLayout
    private lateinit var remainingTimeLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intentFilter = IntentFilter()
        intentFilter.addAction(RESET_TIMER_ACTION)

        inputReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                Log.d(TAG, "Intent: ${intent?.action}")
                when (intent?.action) {
                    RESET_TIMER_ACTION -> Unit
                    else -> Unit
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_timer_pip, container, false)
        pipPrimaryLayout = view.findViewById(R.id.pipPrimaryLayout)
        remainingTimeLabel = view.findViewById(R.id.remainingTimeLabel)

        return view
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun setup(context: Context): ArrayList<RemoteAction> {
        val actions: ArrayList<RemoteAction> = ArrayList()
        val iconPIPActionReset = Icon.createWithResource(context,
            R.drawable.ic_reset_24dp
        )
        val actionIntentReset = Intent(RESET_TIMER_ACTION).setPackage(context.packageName)
        val pendingIntentReset = PendingIntent.getBroadcast(
            context,
            TIMER_DISPLAY_REQUEST_CODE, actionIntentReset, FLAG_IMMUTABLE
        )
        actions.add(
            RemoteAction(
                iconPIPActionReset,
                context.resources.getString(R.string.time_until_full),
                context.resources.getString(R.string.time_until_full),
                pendingIntentReset
            )
        )

        return actions
    }

    override fun updateWithIntentData(intent: Intent) {
        val bundle = intent.extras
        val waveInfoDataPoints = if (bundle != null) {
//            bundle.getIntegerArrayList(WAVE_DATA) ?: arrayListOf<Int>()
            arrayListOf<Int>()
        } else {
            arrayListOf<Int>()
        }
    }

    companion object {
        val TAG: String = TimerPipFragment::class.java.simpleName

        const val RESET_TIMER_ACTION = "RESET_TIMER_ACTION"
        const val TIMER_DISPLAY_REQUEST_CODE = 9870
    }
}
