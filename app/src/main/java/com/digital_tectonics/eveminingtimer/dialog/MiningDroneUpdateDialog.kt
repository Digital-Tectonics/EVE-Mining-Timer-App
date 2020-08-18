/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDialogFragment
import com.digital_tectonics.eveminingtimer.R

/**
 * MiningDroneUpdateDialog
 *
 * @author Daniel Randall on 3/16/2019
 */
class MiningDroneUpdateDialog : AppCompatDialogFragment() {
    lateinit var customView: View;

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // return the already inflated custom view
        return customView
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        customView = layoutInflater.inflate(R.layout.mining_drone_info, null)
        // TODO: Remove !!
        return AlertDialog.Builder(requireContext())
                .setTitle(R.string.update_drones)
                .setView(customView)
                .setNegativeButton(android.R.string.cancel, null)
                .create()
    }

    companion object {
        val TAG: String = MiningDroneUpdateDialog::class.java.simpleName
    }
}
