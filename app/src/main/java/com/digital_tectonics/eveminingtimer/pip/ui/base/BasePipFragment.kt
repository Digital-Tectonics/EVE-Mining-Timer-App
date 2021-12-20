/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.pip.ui.base

import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment

/**
 * BasePipFragment
 *
 * @author Daniel Randall on 10/1/2020
 */
open class BasePipFragment : Fragment() {
    lateinit var intentFilter: IntentFilter
    lateinit var inputReceiver: BroadcastReceiver

    /**
     * Setup the PiP Fragment
     * @param context [Context]
     */
    @RequiresApi(Build.VERSION_CODES.O)
    open fun setup(context: Context): ArrayList<RemoteAction> {
        return ArrayList()
    }

    /**
     * Update the PiP Fragment with [Intent] data
     * @param intent [Intent]
     */
    open fun updateWithIntentData(intent: Intent) { }

    companion object {
        val TAG: String = BasePipFragment::class.java.simpleName
    }
}
