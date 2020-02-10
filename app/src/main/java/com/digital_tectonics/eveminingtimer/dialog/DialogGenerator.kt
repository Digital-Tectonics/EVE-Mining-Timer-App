/**
 * Copyright (C) 2019 Digital Tectonics
 */
package com.digital_tectonics.eveminingtimer.dialog

import android.content.Context
import android.content.DialogInterface
import android.util.Log
import com.digital_tectonics.eveminingtimer.MiningTimerFragment
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.ui.CargoHoldManagementView
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.google.android.material.snackbar.Snackbar

/**
 * DialogGenerator
 *
 * @author Daniel Randall on 2/9/2020
 */
class DialogGenerator {
    companion object {
        val TAG: String = DialogGenerator::class.java.simpleName
    }

    fun generateCargoHoldManagerDialog(context: Context?, progressHoldPercentage: Int) {
//        if (context?.let { PrefUtil.isCargoHoldReset(it) } != false && progressHoldPercentage > 0) {
//            // If user doesn't want the cargo hold reset on timer do it on tap
//            context?.let {
//                val customView = CargoHoldManagementView(it, null)
//                customView.setCurrentVolume(MiningTimerFragment.currentCargoHoldUsage)
//                val neutralButtonListener = { dialog: DialogInterface, which: Int ->
//                    MiningTimerFragment.currentCargoHoldUsage = 0
//                    progressHoldPercentage.progress = MiningTimerFragment.currentCargoHoldUsage
//                    Log.d(MiningTimerFragment.TAG, "Percentage: " + ((MiningTimerFragment.currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()))
//                    tvHoldPercentage.text = getString(R.string.x_percent, ((MiningTimerFragment.currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()).toString())
//                }
//                val positiveButtonListener = { dialog: DialogInterface, which: Int ->
//                    AnalyticsUtil.sendAnswersEvent("CargoHoldUpdate", "Update", "Clicked")
//                    customView.setUpdatedVolume(-1)
//                    if (customView.isValidate()) {
//                        // TODO: Look at refactoring the follow cargohold process into a fun
//                        MiningTimerFragment.currentCargoHoldUsage = customView.getUpdatedVolume()
//                        progressHoldPercentage.progress = MiningTimerFragment.currentCargoHoldUsage
//                        Log.d(MiningTimerFragment.TAG, "Percentage: " + ((MiningTimerFragment.currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()))
//                        tvHoldPercentage.text = getString(R.string.x_percent, ((MiningTimerFragment.currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()).toString())
//                        // TODO: Look at updating Timer
//                    }
//                }
//                DialogUtil.createAlertDialog3OptionCustomView(it, R.string.cargo_hold_management, customView,
//                        R.string.empty, neutralButtonListener, R.string.update, positiveButtonListener)
//            }
//        } else if (progressHoldPercentage == 0) {
//            context?.let { Snackbar.make(it, R.string.empty_cargo_hold, Snackbar.LENGTH_LONG).show() }
//            AnalyticsUtil.sendAnswersEvent("Cargo hold Management", "Volume", "Empty")
//        } else {
//            Log.d(MiningTimerFragment.TAG, "Cargohold Reset on Set true or Cargohold empty")
//        }
    }
}