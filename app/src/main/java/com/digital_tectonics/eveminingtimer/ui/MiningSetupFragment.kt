/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.content.Context
import android.os.Bundle
import android.preference.PreferenceManager
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.CheckBox
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.digital_tectonics.eveminingtimer.AppConstants
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.databinding.FragmentMiningSetupBinding
import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.DroneMath
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SetupViewModel
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import kotlinx.android.synthetic.main.fragment_mining_setup.*

/**
 * MiningSetupFragment
 *
 * @author Daniel Randall on 6/16/18.
 */
class MiningSetupFragment : Fragment() {
    companion object {
        val TAG: String = MiningSetupFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_setup
    }

    private var isFirstResume = true
    private var warningColorId = R.color.red
    private lateinit var fragmentMiningSetupBinding: FragmentMiningSetupBinding
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var cbLaserMining: CheckBox
    private lateinit var cbIceMining: CheckBox
    private lateinit var cbDroneMining: CheckBox
    private val setupViewModel: SetupViewModel by lazy { ViewModelProvider(this).get(SetupViewModel::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedViewModel = activity?.run {
            ViewModelProvider(this).get(SharedViewModel::class.java)
        } ?: throw Exception(AppConstants.INVALID_ACTIVITY)
        setupViewModel.setShipData(sharedViewModel.currentShipData.value)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        fragmentMiningSetupBinding = FragmentMiningSetupBinding.inflate(inflater, container, false).apply {
            viewmodel = setupViewModel
        }
        setupViewModel.shipData.value?.apply {
            fragmentMiningSetupBinding.etMiningLaserCount.updateInputValue(this.laserCount)
            fragmentMiningSetupBinding.etMiningCycleTime.updateInputValue(this.laserCycleTime)
            fragmentMiningSetupBinding.etMiningYield.updateInputValue(this.laserYieldVolume)

            fragmentMiningSetupBinding.etCargoholdVolume.updateInputValue(this.cargoHoldVolume)
            // Check Drone Mining State
            if (this.isDroneMining) {
                updateDroneData(this.droneData)
            }
        }

        return fragmentMiningSetupBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // TODO: Check to see if the user is colorBlind
        cbLaserMining = fragmentMiningSetupBinding.cbMiningLaser
        cbIceMining = fragmentMiningSetupBinding.cbIceMining
        cbDroneMining = fragmentMiningSetupBinding.cbDroneMining
        setupViewModel.laserMiningState.observe(viewLifecycleOwner, Observer { isVisible ->
            if (isVisible) {
                if (!cbIceMining.isChecked) {
                    fragmentMiningSetupBinding.etMiningYield.visibility = View.VISIBLE
                }
                fragmentMiningSetupBinding.groupLaserData.visibility = View.VISIBLE
            } else {
                if (!cbIceMining.isChecked) {
                    fragmentMiningSetupBinding.etMiningYield.visibility = View.GONE
                }
                fragmentMiningSetupBinding.groupLaserData.visibility = View.GONE
            }
        })

        setupViewModel.iceMiningState.observe(viewLifecycleOwner, Observer { isVisible ->
            if (isVisible) {
                etMiningYield.isEnabled = false
                etMiningYield.visibility = View.GONE
                etDroneYield.visibility = View.GONE
                etDroneCount.updateInputValue("1")
                etDroneYield.updateInputValue("1000")
                etDroneDuration.updateInputValue("330")
                etDroneSpeed.updateInputValue("200")
            } else {
                if (cbLaserMining.isChecked) {
                    etMiningYield.visibility = View.VISIBLE
                    etMiningYield.isEnabled = true
                }
                updateDroneData(setupViewModel.shipData.value?.droneData)
                if (cbDroneMining.isChecked) {
                    etDroneYield.visibility = View.VISIBLE
                }
            }
        })

        cbIceMining.isChecked = setupViewModel.iceMiningState.value ?: false

        setupViewModel.droneMiningState.observe(viewLifecycleOwner, Observer { isVisible ->
            if(isVisible) {
                fragmentMiningSetupBinding.groupDroneData.visibility = View.VISIBLE
            } else {
                fragmentMiningSetupBinding.groupDroneData.visibility = View.GONE
            }
        })
        Log.d(TAG, "ShipData: " + setupViewModel.shipData.value?.laserCount)

        Log.d(TAG, "Mining Laser: " + cbLaserMining.isChecked)
        // Check if there is saved data for Drone Mining
        if (cbDroneMining.isChecked) {
            val droneInfo = context?.let { PrefUtil.getDroneData(it) } ?: DroneData(330000L, 1000f, 200)
            etDroneDuration.updateInputValue(droneInfo.droneCycleTime)
            etDroneSpeed.updateInputValue(droneInfo.droneSpeed)
        }

        fragmentMiningSetupBinding.saveBtn.setOnClickListener {
            AnalyticsUtil.sendEvent("Calculate Button", "Calculate Button Tapped", view::class.java.simpleName)
            if (validate()) {
                var shipLaserCount = etMiningLaserCount.getIntValue()
                var shipMiningCycleTime = etMiningCycleTime.getLongValue()
                var droneInfo: DroneData? = null
                val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
                if (!cbLaserMining.isChecked) {
                    shipLaserCount = 0
                }
                if (cbDroneMining.isChecked) {
                    Log.d(TAG, (DroneMath.getDroneCycleTime(etDroneDuration.getLongValue(), etTargetDistance.getIntValue(), etTargetRadius.getIntValue(), etDroneSpeed.getIntValue()).toString()))
                    droneInfo = DroneData(etDroneDuration.getLongValue(), etDroneYield.getText().toFloat(), etDroneSpeed.getIntValue())
                    // TODO: Allow for Target Volumes to be added
                    val miningTarget = MiningTarget(-1,-1, etCargoholdVolume.getIntValue(), etCargoholdVolume.getIntValue(), etTargetRadius.getIntValue(), etTargetDistance.getIntValue())
                    editor.putString(PrefUtil.DRONE_DATA, Gson().toJson(droneInfo))
                    editor.putString(PrefUtil.MINING_TARGET_DATA, Gson().toJson(miningTarget))
                } else {
                    shipMiningCycleTime = etMiningCycleTime.getLongValue()
                }
                editor.putLong(PrefUtil.LASER_CYCLE_TIME, shipMiningCycleTime)
                val shipMiningYield = if (cbIceMining.isChecked) { 1000 } else {
                    etMiningYield.getIntValue()
                }
                // All Ship Stats
                val shipSetupInfo = ShipData(0,"", shipLaserCount, cbIceMining.isChecked, shipMiningYield, shipMiningCycleTime,
                        etCargoholdVolume.getIntValue(), cbDroneMining.isChecked, etDroneCount.getIntValue(), droneInfo)
                editor.putString(PrefUtil.STORED_SHIP, Gson().toJson(shipSetupInfo))
                editor.apply()
                context?.let {
                    PrefUtil.setCargoHoldSize(it, etCargoholdVolume.getIntValue())
                }
                sharedViewModel.setShipData(shipData = shipSetupInfo)
                AnalyticsUtil.sendEvent("DroneMining", "DroneMining", view::class.java.simpleName)
                closeKeyboard()
                findNavController().navigate(R.id.mining_timing_fragment)
//                (activity as MainActivity).setFragment(MiningTimerFragment(), MiningTimerFragment.TAG, R.id.nav_timer)
            } else {
                val snackbar = Snackbar.make(view, R.string.something_is_off_check_your_setup, Snackbar.LENGTH_LONG)
                snackbar.show()
                AnalyticsUtil.sendEvent("Mining Setup", "Setup Problem", "Yes")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (isFirstResume) {
            isFirstResume = false
        } else {
            // TODO: Update this to use the [ShipData]
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            // TODO: Get Saved State of all Checkboxes
            if (preferences.contains(PrefUtil.LASER_CYCLE_TIME)) {
                etMiningCycleTime.updateInputValue(preferences.getLong(PrefUtil.LASER_CYCLE_TIME, 200000))
            }
            if (preferences.contains(PrefUtil.LASER_YIELD_VOLUME)) {
                etMiningYield.updateInputValue(preferences.getInt(PrefUtil.LASER_YIELD_VOLUME, 1000))
            }
            if (preferences.contains(PrefUtil.CARGO_HOLD_VOLUME)) {
                etCargoholdVolume.updateInputValue(preferences.getInt(PrefUtil.CARGO_HOLD_VOLUME, 5000))
            }
        }
    }

    override fun onPause() {
        super.onPause()
        closeKeyboard()
    }

    private fun updateDroneData(droneData: DroneData?) {
        fragmentMiningSetupBinding.apply {
            if (droneData != null) {
                this.etDroneCount.updateInputValue(setupViewModel.shipData.value?.droneCount ?: 5)
                this.etDroneDuration.updateInputValue(droneData.droneCycleTime)
                this.etDroneYield.updateInputValue(droneData.droneYieldSize)
                this.etDroneSpeed.updateInputValue(droneData.droneSpeed)
            } else { // Load the default drone data
                this.etDroneCount.updateInputValue("5")
                this.etDroneDuration.updateInputValue("60")
                this.etDroneYield.updateInputValue("33")
                this.etDroneSpeed.updateInputValue("500")
            }
        }
    }

    /**
     * Ensure that the input values make sense
     * TODO: Make this better
     */
    private fun validate(): Boolean {
        if (cbLaserMining.isChecked) {
            if (etMiningLaserCount.getIntValue() > AppConstants.MAX_MINING_LASERS || etMiningLaserCount.getIntValue() < 1) {
                etMiningLaserCount.setTitleColor(warningColorId)
                return false
            }
            if (etMiningCycleTime.getLongValue() > AppConstants.MAX_MINING_LASER_CYCLE_TIME ||
                    etMiningCycleTime.getLongValue() < AppConstants.MIN_MINING_LASER_CYCLE_TIME) {
                etMiningCycleTime.setTitleColor(warningColorId)
                return false
            }
            if (etMiningYield.getIntValue() < AppConstants.MIN_MINING_LASER_YIELD) {
                etMiningYield.setTitleColor(warningColorId)
                return false
            }
        }
        if (etCargoholdVolume.getIntValue() > AppConstants.MAX_CARGO_HOLD_VOLUME ||
                etCargoholdVolume.getIntValue() < AppConstants.MIN_CARGO_HOLD_VOLUME) {
            etCargoholdVolume.setTitleColor(warningColorId)
            return false
        }
        if (cbIceMining.isChecked) {
            if ((etMiningLaserCount.getIntValue() * 1000) > etCargoholdVolume.getIntValue()) {
                return false
            }
        } else if (cbLaserMining.isChecked) {
            if ((etMiningLaserCount.getIntValue() * etMiningYield.getIntValue()) > etCargoholdVolume.getIntValue()) {
                return false
            }
        }
        // TODO: Add Mining Drone Input Check Logic
        if (cbDroneMining.isChecked) {
            if (etDroneCount.getIntValue() > AppConstants.MAX_DRONES) {
                etDroneCount.setTitleColor(warningColorId)
                return false
            }
        }
        if (!cbLaserMining.isChecked && !cbDroneMining.isChecked) {
            return false
        }
        return true
    }

    private fun closeKeyboard() {
        val focusedView = view?.findFocus()
        if (focusedView != null) {
            (activity?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?)?.hideSoftInputFromWindow(focusedView.windowToken, 0)
        }
    }
}
