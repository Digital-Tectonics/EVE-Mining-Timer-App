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
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.digital_tectonics.eveminingtimer.*
import com.digital_tectonics.eveminingtimer.constant.*
import com.digital_tectonics.eveminingtimer.databinding.FragmentMiningSetupBinding
import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SetupViewModel
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson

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

    private val sharedViewModel by activityViewModels<SharedViewModel>()
    private val setupViewModel by viewModels<SetupViewModel>()
    private var warningColorId = R.color.red
    private lateinit var fragmentMiningSetupBinding: FragmentMiningSetupBinding
    private val etCargoholdVolume get() = fragmentMiningSetupBinding.etCargoholdVolume
    private val etDroneCount get() = fragmentMiningSetupBinding.etDroneCount
    private val etDroneDuration get() = fragmentMiningSetupBinding.etDroneDuration
    private val etDroneSpeed get() = fragmentMiningSetupBinding.etDroneSpeed
    private val etDroneYield get() = fragmentMiningSetupBinding.etDroneYield
    private val etMiningCycleTime get() = fragmentMiningSetupBinding.etMiningCycleTime
    private val etMiningLaserCount get() = fragmentMiningSetupBinding.etMiningLaserCount
    private val etMiningYield get() = fragmentMiningSetupBinding.etMiningYield
    private val etTargetDistance get() = fragmentMiningSetupBinding.etTargetDistance
    private val etTargetRadius get() = fragmentMiningSetupBinding.etTargetRadius
    private lateinit var cbLaserMining: CheckBox
    private lateinit var cbIceMining: CheckBox
    private lateinit var cbDroneMining: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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
        context?.let { PrefUtil.getMiningTargetData(it) }?.apply {
            fragmentMiningSetupBinding.etTargetRadius.updateInputValue(this.targetRadiusSize)
            fragmentMiningSetupBinding.etTargetDistance.updateInputValue(this.targetDistance)
        }

        return fragmentMiningSetupBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // TODO: Check to see if the user is colorBlind
        cbLaserMining = fragmentMiningSetupBinding.cbMiningLaser
        cbIceMining = fragmentMiningSetupBinding.cbIceMining
        cbDroneMining = fragmentMiningSetupBinding.cbDroneMining
        setupViewModel.laserMiningState.observe(viewLifecycleOwner, Observer { isVisible ->
            if (!cbIceMining.isChecked) {
                fragmentMiningSetupBinding.etMiningYield.isVisible = isVisible
            }
            fragmentMiningSetupBinding.groupLaserData.isVisible = isVisible
        })

        setupViewModel.iceMiningState.observe(viewLifecycleOwner, Observer { isVisible ->
            if (isVisible) {
                etMiningYield.isEnabled = false
                etMiningYield.isVisible = false
                etDroneYield.isVisible = false
                val ship = setupViewModel.shipData.value
                if (ship?.isIceMining == true && ship.isDroneMining) {
                    updateDroneData(ship.droneData)
                } else { // Ice Harvesting Drone I
                    etDroneCount.updateInputValue("1")
                    etDroneYield.updateInputValue("1000")
                    etDroneDuration.updateInputValue("360")
                    etDroneSpeed.updateInputValue("200")
                }
            } else {
                // The checkboxes are not filled in yet when the screen opens
                etMiningYield.isVisible = setupViewModel.laserMiningState.value == true
                etMiningYield.isEnabled = true

                updateDroneData(setupViewModel.shipData.value?.droneData)
                etDroneYield.isVisible = setupViewModel.droneMiningState.value == true
            }
        })

        cbIceMining.isChecked = setupViewModel.iceMiningState.value ?: false

        setupViewModel.droneMiningState.observe(viewLifecycleOwner, Observer { isVisible ->
            fragmentMiningSetupBinding.groupDroneData.isVisible = isVisible
        })
        Log.d(TAG, "ShipData: " + setupViewModel.shipData.value?.laserCount)

        Log.d(TAG, "Mining Laser: " + cbLaserMining.isChecked)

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
                    droneInfo = DroneData(etDroneDuration.getLongValue(), etDroneYield.getFloatValue(), etDroneSpeed.getIntValue())
                    // TODO: Allow for Target Volumes to be added
                    val miningTarget = MiningTarget(-1,-1, etCargoholdVolume.getIntValue(), etCargoholdVolume.getFloatValue(), etTargetRadius.getIntValue(), etTargetDistance.getIntValue())
                    editor.putString(PrefUtil.DRONE_DATA, Gson().toJson(droneInfo))
                    editor.putString(PrefUtil.MINING_TARGET_DATA, Gson().toJson(miningTarget))
                } else {
                    shipMiningCycleTime = etMiningCycleTime.getLongValue()
                }
                editor.putLong(PrefUtil.LASER_CYCLE_TIME, shipMiningCycleTime)
                val shipMiningYield = if (cbIceMining.isChecked) { 1000f } else {
                    etMiningYield.getFloatValue()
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
                sharedViewModel.updateScreenId(R.id.nav_timer)
                AnalyticsUtil.sendEvent("DroneMining", "DroneMining", view::class.java.simpleName)
                closeKeyboard()
                findNavController().navigate(R.id.mining_timing_fragment)
            } else {
                val snackbar = Snackbar.make(view, R.string.something_is_off_check_your_setup, Snackbar.LENGTH_LONG)
                snackbar.show()
                AnalyticsUtil.sendEvent("Mining Setup", "Setup Problem", "Yes")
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
            if (etMiningLaserCount.getIntValue() > MAX_MINING_LASERS || etMiningLaserCount.getIntValue() < 1) {
                etMiningLaserCount.setTitleColor(warningColorId)
                return false
            }
            if (etMiningCycleTime.getLongValue() > MAX_MINING_LASER_CYCLE_TIME ||
                    etMiningCycleTime.getLongValue() < MIN_MINING_LASER_CYCLE_TIME
            ) {
                etMiningCycleTime.setTitleColor(warningColorId)
                return false
            }
            if (etMiningYield.getFloatValue() < MIN_MINING_LASER_YIELD) {
                etMiningYield.setTitleColor(warningColorId)
                return false
            }
        }
        if (etCargoholdVolume.getIntValue() > MAX_CARGO_HOLD_VOLUME ||
                etCargoholdVolume.getIntValue() < MIN_CARGO_HOLD_VOLUME
        ) {
            etCargoholdVolume.setTitleColor(warningColorId)
            return false
        }
        if (cbIceMining.isChecked) {
            if ((etMiningLaserCount.getIntValue() * 1000) > etCargoholdVolume.getIntValue()) {
                return false
            }
        } else if (cbLaserMining.isChecked) {
            if ((etMiningLaserCount.getIntValue() * etMiningYield.getFloatValue()) > etCargoholdVolume.getIntValue()) {
                return false
            }
        }
        // TODO: Add Mining Drone Input Check Logic
        if (cbDroneMining.isChecked) {
            if (etDroneCount.getIntValue() > MAX_DRONES) {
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
