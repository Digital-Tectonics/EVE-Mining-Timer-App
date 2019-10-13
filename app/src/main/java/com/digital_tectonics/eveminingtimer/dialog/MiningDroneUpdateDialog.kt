package com.digital_tectonics.eveminingtimer.dialog

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDialogFragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.digital_tectonics.eveminingtimer.R

/**
 * MiningDroneUpdateDialog
 *
 * @author Daniel Randall on 3/16/2019
 */
class MiningDroneUpdateDialog : AppCompatDialogFragment() {
    private val TAG: String = MiningDroneUpdateDialog::class.java.simpleName
    lateinit var customView: View;

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // return the already inflated custom view
        return customView
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        customView = layoutInflater.inflate(R.layout.mining_drone_info, null)
        // TODO: Remove !!
        return AlertDialog.Builder(context!!)
                .setTitle(R.string.update_drones)
                .setView(customView)
                .setNegativeButton(android.R.string.cancel, null)
                .create()
    }
}