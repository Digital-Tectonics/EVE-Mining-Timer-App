package com.digital_tectonics.eveminingtimer

import android.content.Context
import android.os.Bundle
import android.preference.PreferenceManager
import com.google.android.material.snackbar.Snackbar
import androidx.fragment.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.CheckBox
import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent
import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.DroneMath
import com.digital_tectonics.eveminingtimer.util.PrefUtil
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

        fun newInstance(): MiningSetupFragment {
            return MiningSetupFragment()
        }
    }

    private var warningColorId = R.color.red
    private lateinit var shipData: ShipData
    private lateinit var cbLaserMining: CheckBox
    private lateinit var cbIceMining: CheckBox
    private lateinit var cbDroneMining: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        shipData = context?.let { PrefUtil.getShipData(it) }!!
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(R.string.action_setup)
        }
        return inflater.inflate(R.layout.fragment_mining_setup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // TODO: Check to see if the user is colorBlind
        cbLaserMining = view.findViewById(R.id.cbMiningLaser)
        cbLaserMining.setOnCheckedChangeListener { _, isChecked ->
            if (!isChecked) {
                groupLaserData.visibility = View.GONE
            } else {
                groupLaserData.visibility = View.VISIBLE
            }
        }
        cbIceMining = view.findViewById(R.id.cbIceMining)
        cbIceMining.setOnCheckedChangeListener { _, isChecked ->
            if (!isChecked) {
                etMiningYield.visibility = View.VISIBLE
                etDroneCount.updateInputValue("5")
                etDroneYield.updateInputValue("33")
                etDroneDuration.updateInputValue("60")
                etDroneSpeed.updateInputValue("500")
                if (cbDroneMining.isChecked) {
                    etDroneYield.visibility = View.VISIBLE
                }
            } else {
                etMiningYield.visibility = View.GONE
                etDroneYield.visibility = View.GONE
                etDroneCount.updateInputValue("1")
                etDroneYield.updateInputValue("1000")
                etDroneDuration.updateInputValue("330")
                etDroneSpeed.updateInputValue("200")
            }
        }
        cbDroneMining = view.findViewById(R.id.cbDroneMining)
        cbDroneMining.setOnCheckedChangeListener { _, isChecked ->
            if (!isChecked) {
                groupDroneData.visibility = View.GONE
            } else {
                groupDroneData.visibility = View.VISIBLE
            }
        }
        Log.d(TAG, "ShipData: " + shipData.laserCount)
        cbLaserMining.isChecked = shipData.laserCount > 0
        Log.d(TAG, "Mining Laser: " + cbLaserMining.isChecked)
        cbIceMining.isChecked = shipData.isIceMining
        cbDroneMining.isChecked = shipData.isDroneMining

        // Check if there is saved data for Drone Mining
        if (cbDroneMining.isChecked) {
            val droneInfo = context?.let { PrefUtil.getDroneData(it) }!!
            etDroneDuration.updateInputValue((droneInfo.droneCycleTime / 1000L).toString())
            etDroneSpeed.updateInputValue(droneInfo.droneSpeed.toString())
        }

        val saveBtn: Button = view.findViewById(R.id.saveBtn)
        saveBtn.setOnClickListener {
            if (!BuildConfig.DEBUG) {
                Answers.getInstance().logCustom(CustomEvent("Calculate Button")
                        .putCustomAttribute("Calculate Button Tapped", view::class.java.simpleName))
            } else {
                Log.d(TAG, "Settings Calculating")
            }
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
                var shipMiningYield = 0
                if (cbIceMining.isChecked) {
                    shipMiningYield = 1000
                } else {
                    shipMiningYield = etMiningYield.getIntValue()
                }
                // All Ship Stats
                val shipSetupInfo = ShipData("", shipLaserCount, cbIceMining.isChecked, shipMiningYield, shipMiningCycleTime,
                        etCargoholdVolume.getIntValue(), cbDroneMining.isChecked, etDroneCount.getIntValue(), droneInfo)
                editor.putString(PrefUtil.STORED_SHIP, Gson().toJson(shipSetupInfo))
                editor.apply()
                AnalyticsUtil.sendAnswersEvent("DroneMining", "DroneMining", view::class.java.simpleName)
                closeKeyboard()
                (activity as MainActivity).setFragment(MiningTimerFragment(), MiningTimerFragment.TAG, R.id.nav_timer)
            } else {
                val snackbar = Snackbar.make(view, R.string.something_is_off_check_your_setup, Snackbar.LENGTH_LONG)
                snackbar.show()
                AnalyticsUtil.sendAnswersEvent("Mining Setup", "Setup Problem", "Yes")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        // TODO: Get Saved State of all Checkboxes
        if (preferences.contains(PrefUtil.LASER_CYCLE_TIME)) {
            etMiningCycleTime.updateInputValue((preferences.getLong(PrefUtil.LASER_CYCLE_TIME, 200000) / 1000L).toString())
        }
        if (preferences.contains(PrefUtil.LASER_YIELD_VOLUME)) {
            etMiningYield.updateInputValue(preferences.getInt(PrefUtil.LASER_YIELD_VOLUME, 1000).toString())
        }
        if (preferences.contains(PrefUtil.CARGO_HOLD_VOLUME)) {
            etCargoholdVolume.updateInputValue(preferences.getInt(PrefUtil.CARGO_HOLD_VOLUME, 5000).toString())
        }
    }

    override fun onPause() {
        super.onPause()
        closeKeyboard()
    }

    // TODO: Make this better
    private fun validate(): Boolean {
        if (cbLaserMining.isChecked) {
            if (etMiningLaserCount.getIntValue() > 8 || etMiningLaserCount.getIntValue() < 1) {
                etMiningLaserCount.setTitleColor(warningColorId)
                return false
            }
            if (etMiningCycleTime.getLongValue() > 200000 || etMiningCycleTime.getLongValue() < 2000) {
                etMiningCycleTime.setTitleColor(warningColorId)
                return false
            }
            if (etMiningYield.getIntValue() < 10) {
                etMiningYield.setTitleColor(warningColorId)
                return false
            }
        }
        if (etCargoholdVolume.getIntValue() > 2100000 || etCargoholdVolume.getIntValue() < 10) {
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