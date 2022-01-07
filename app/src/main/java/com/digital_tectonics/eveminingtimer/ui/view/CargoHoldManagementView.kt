/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui.view

import android.content.Context
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.model.ShipData
import kotlinx.android.synthetic.main.view_cargo_hold_management.view.*

/**
 * CargoHoldManagementView
 *
 * @author Daniel Randall on 3/23/2019
 */
class CargoHoldManagementView(
        context: Context,
        private val currentShipData: ShipData
) : ConstraintLayout(context) {
    companion object {
        private val TAG: String = CargoHoldManagementView::class.java.simpleName
    }

    private var cargoHoldMaxVolume: Int = -1
    private var cargoHoldCurrentVolume: Int = -1
    private var cargoHoldUpdateVolume: Int = 0

    init {
        LayoutInflater.from(context).inflate(R.layout.view_cargo_hold_management, this, true)
        // Switch this to use the [ShareViewModel] data
        cargoHoldMaxVolume = currentShipData.cargoHoldVolume
        tvCargoHoldValue.text = cargoHoldMaxVolume.toString()
//        etUpdateHoldStorage.updateInputValue(currentShipData.)
//        var editText = etUpdateHoldStorage.getEditText()
//        editText.addTextChangedListener(TextWatcher())
    }

    fun setCurrentVolume(volume: Int) {
        cargoHoldCurrentVolume = volume
        etUpdateHoldStorage.updateInputValue(cargoHoldCurrentVolume.toString())
    }

    /**
     * If -1 passed in the value is set from itself
     * TODO: Move this internal
     */
    fun setUpdatedVolume(volume: Int) {
        cargoHoldUpdateVolume = if (volume == -1) {
            etUpdateHoldStorage.getIntValue()
        } else {
            volume
        }
    }

    fun getUpdatedVolume(): Int {
        return cargoHoldUpdateVolume
    }

    fun isValidate(): Boolean {
        if (cargoHoldMaxVolume != -1 && cargoHoldCurrentVolume != -1 && cargoHoldMaxVolume > cargoHoldUpdateVolume && cargoHoldUpdateVolume >= 0) {
            return true
        }
        return false
    }
}
