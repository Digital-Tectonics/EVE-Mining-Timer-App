/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.digital_tectonics.eveminingtimer.AppConstants
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * IceBeltTimerFragment
 *
 * @author Daniel Randall on 7/31/2020
 */
class IceBeltTimerFragment : Fragment() {
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedViewModel = activity?.run {
            ViewModelProvider(this).get(SharedViewModel::class.java)
        } ?: throw Exception(AppConstants.INVALID_ACTIVITY)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        val view = inflater.inflate(R.layout.fragment_ice_belt_timer, container, false)
        fabAdd = view.findViewById(R.id.fabAddTimer)

        return view
    }

    companion object {
        val TAG: String = IceBeltTimerFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_ice_belt_timer
    }
}
