/**
 * Copyright (C) 2019 Digital Tectonics
 */
package com.digital_tectonics.eveminingtimer

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProviders
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.MiningTimerDisplay
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import kotlinx.android.synthetic.main.fragment_mining_timer.*
import kotlinx.android.synthetic.main.mining_drone_info.view.*
import kotlinx.android.synthetic.main.mining_target_info.view.*
import kotlinx.android.synthetic.main.view_timer.*

/**
 * NewMiningTimerFragment
 *
 * @author Daniel Randall on 12/1/2019
 */
class NewMiningTimerFragment : Fragment() {
    companion object {
        val TAG: String = NewMiningTimerFragment::class.java.simpleName
    }

    private val defaultTextColor: Int = resources.getColor(R.color.white)
    private val alertTextColor: Int = resources.getColor(R.color.red)

    private var isAlarming: Boolean = false

    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var miningTimerDisplay: MiningTimerDisplay

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
        // TODO: Add listeners to these values
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_mining_timer, container, false)
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(R.string.action_timer)
        }

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d(TAG, "onViewCreated()")
        include_TimerView.setOnClickListener { v ->
            Log.d(TAG, "OnClick: " + v::class.java.simpleName)
            AnalyticsUtil.sendAnswersEvent("TimerTapped", "AppUsage", "Terminated")
//            onTapFunction(v)
        }

        fab_stop.setOnClickListener {
            sharedViewModel.stopTimer()
//            lockScreenState(false)
            onTimerFinished()
            AnalyticsUtil.sendAnswersEvent("FAB", "StopFAB", "Clicked")
        }

        if (miningTimerDisplay.shipData.isDroneMining) {
            btnMiningDrone.visibility = View.VISIBLE
            btnMiningDrone.setOnClickListener {
                Log.d(TAG, "Mining Drone Update Tapped")
                // TODO: Preset Dialog with current values and allow them to be updated
//                setupMiningDroneDialog()
            }
        }

        btnMiningTarget.setOnClickListener {
            Log.d(TAG, "Mining Target Update Tapped")
            // TODO: Preset Dialog with current values and allow them to be updated
//            setupMiningTargetDialog()
            AnalyticsUtil.sendAnswersEvent("MiningTargetData", "MiningTargetButton", "Clicked")
        }

        progressHoldPercentage.setOnClickListener {
            Log.d(TAG, "Cargo Hold Tapped")
//            setupCargoHoldManagerDialog()

            // TODO: Track the preference
            AnalyticsUtil.sendAnswersEvent("CargoHoldProgress", "Reset", "Clicked")
        }

        progressHoldPercentage.max = miningTimerDisplay.shipData.cargoHoldVolume
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        sharedViewModel = ViewModelProviders.of(this).get(SharedViewModel::class.java)
        // TODO: Observe shareViewModel
//        sharedViewModel.timeDisplay.observe(viewLifecycleOwner)
    }

    private fun onTimerFinished() {
        isAlarming = false
//        if (ringTone.isPlaying) {
//            stopAlarmSound()
//        }
//        //set the length of the timer to be the one set in SettingsActivity
//        //if the length was changed when the timer was running
//        setNewTimerLength()
//
//        activity?.baseContext?.let { PrefUtil.setSecondsRemaining(MiningTimerFragment.timerLengthMilliSeconds, it) }
//        MiningTimerFragment.secondsRemaining = MiningTimerFragment.timerLengthMilliSeconds / 1000
//
//        // Refill the Mining Target
//        currentMiningTarget.targetCurrentCapacity = currentMiningTarget.targetCapacity
//        // Reset UI
//        resetUI()
    }
}