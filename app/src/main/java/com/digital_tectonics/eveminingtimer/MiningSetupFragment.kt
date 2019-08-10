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
import com.digital_tectonics.eveminingtimer.model.ShipData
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

    private val TARGET_DISTANCE_ROUND_TRIP_FACTOR = 0.48
    private val DRONE_FLIGHT_RADIUS = 200
    private var warningColorId = R.color.red

    private lateinit var cbIceMining: CheckBox
    private lateinit var cbDroneMining: CheckBox

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(R.string.action_setup)
        }
        return inflater.inflate(R.layout.fragment_mining_setup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // TODO: Check to see if the user is colorBlind
        cbIceMining = view.findViewById(R.id.cbIceMining)
        cbIceMining.setOnCheckedChangeListener { _, isChecked ->
            if (!isChecked) {
                etMiningYield.visibility = View.VISIBLE
            } else {
                etMiningYield.visibility = View.GONE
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

        // Check if there is saved data for Drone Mining
        if (context?.let {PrefUtil.getDroneMiningStatus(it) }!!) {
            cbDroneMining.isChecked = true
            val droneInfo = context?.let {PrefUtil.getDroneData(it) }!!
            etMiningCycleTime.updateInputValue(droneInfo.droneCycleTime.toString())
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
                var shipMiningCycleTime = 0L
                var droneInfo: DroneData? = null
                val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
                editor.putInt(PrefUtil.LASER_COUNT, etMiningLaserCount.getIntValue())
                if (cbDroneMining.isChecked) {
                    Log.d(TAG, ((etTargetDistance.getIntValue() + (3.14 * TARGET_DISTANCE_ROUND_TRIP_FACTOR * (etTargetRadius.getIntValue() + DRONE_FLIGHT_RADIUS))) / etDroneSpeed.getIntValue()).toString())
                    val droneCycleTime = DroneMath.getDroneCycleTime(etMiningCycleTime.getLongValue(), etTargetDistance.getIntValue(), etTargetRadius.getIntValue(), etDroneSpeed.getIntValue())
                    droneInfo = DroneData(etMiningCycleTime.getLongValue(), etDroneSpeed.getIntValue())
                    Log.d(TAG, "Drone Time: " + droneCycleTime)
                    editor.putBoolean(PrefUtil.DRONE_MINING, true)
                    editor.putString(PrefUtil.DRONE_DATA, Gson().toJson(droneInfo))
                    shipMiningCycleTime = droneCycleTime.toLong()
                } else {
                    editor.putBoolean(PrefUtil.DRONE_MINING, false)
                    shipMiningCycleTime = etMiningCycleTime.getLongValue()
                }
                editor.putLong(PrefUtil.LASER_CYCLE_TIME, shipMiningCycleTime)
                var shipMiningYield = 0
                if (cbIceMining.isChecked) {
                    shipMiningYield = 1000
                } else {
                    shipMiningYield = etMiningYield.getIntValue()
                }
                editor.putInt(PrefUtil.LASER_YIELD_VOLUME, shipMiningYield)
                editor.putInt(PrefUtil.CARGO_HOLD_VOLUME, etCargoholdVolume.getIntValue())
                // All Ship Stats
//                if (droneInfo)
                val shipSetupInfo = ShipData("", etMiningLaserCount.getIntValue(), cbIceMining.isChecked, shipMiningYield, shipMiningCycleTime,
                        etCargoholdVolume.getIntValue(), cbDroneMining.isChecked, droneInfo)
                editor.putString(PrefUtil.CURRENT_SHIP_INDEX, Gson().toJson(shipSetupInfo))
                editor.apply()
                if (!BuildConfig.DEBUG && cbDroneMining.isChecked) {
                    Answers.getInstance().logCustom(CustomEvent("DroneMining")
                            .putCustomAttribute("DroneMining", view::class.java.simpleName))
                } else {
                    Log.d(TAG, "Drone Mining: " + cbDroneMining.isChecked)
                }
                closeKeyboard()
                (activity as MainActivity).setFragment(MiningTimerFragment(), "MiningTimerFragment", R.id.nav_timer)
            } else {
                val snackbar = Snackbar.make(view, R.string.something_is_off_check_your_setup, Snackbar.LENGTH_LONG)
                snackbar.show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        if (preferences.contains(PrefUtil.LASER_COUNT)) {
            etMiningLaserCount.updateInputValue(preferences.getInt(PrefUtil.LASER_COUNT, 2).toString())
        }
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
        if (etMiningLaserCount.getIntValue() > 8) {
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
        if (etCargoholdVolume.getIntValue() > 2100000 || etCargoholdVolume.getIntValue() < 10) {
            etCargoholdVolume.setTitleColor(warningColorId)
            return false
        }
        if (cbIceMining.isChecked) {
            if ((etMiningLaserCount.getIntValue() * 1000) > etCargoholdVolume.getIntValue()) {
                return false
            }
        } else {
            if ((etMiningLaserCount.getIntValue() * etMiningYield.getIntValue()) > etCargoholdVolume.getIntValue()) {
                return false
            }
        }
        return true
    }

    private fun closeKeyboard() {
        val focusedView = view?.findFocus()
        if (focusedView != null) {
            val imm = activity?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?
            if (imm != null) {
                imm.hideSoftInputFromWindow(focusedView.windowToken, 0)
            }
        }
    }
}