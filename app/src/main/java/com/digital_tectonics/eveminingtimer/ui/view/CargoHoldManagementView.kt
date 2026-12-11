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
import com.digital_tectonics.eveminingtimer.databinding.ViewCargoHoldManagementBinding
import com.digital_tectonics.eveminingtimer.model.ShipData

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

    private val binding = ViewCargoHoldManagementBinding.inflate(LayoutInflater.from(context), this, true)
    private var cargoHoldMaxVolume: Int = -1
    private var cargoHoldCurrentVolume: Int = -1
    private var cargoHoldUpdateVolume: Int = 0

    init {
        // Switch this to use the [ShareViewModel] data
        cargoHoldMaxVolume = currentShipData.cargoHoldVolume
        binding.tvCargoHoldValue.text = cargoHoldMaxVolume.toString()
//        etUpdateHoldStorage.updateInputValue(currentShipData.)
//        var editText = etUpdateHoldStorage.getEditText()
//        editText.addTextChangedListener(TextWatcher())
    }

    fun setCurrentVolume(volume: Int) {
        cargoHoldCurrentVolume = volume
        binding.etUpdateHoldStorage.updateInputValue(cargoHoldCurrentVolume.toString())
    }

    /**
     * If -1 passed in the value is set from itself
     * TODO: Move this internal
     */
    fun setUpdatedVolume(volume: Int) {
        cargoHoldUpdateVolume = if (volume == -1) {
            binding.etUpdateHoldStorage.getIntValue()
        } else {
            volume
        }
    }

    fun getUpdatedVolume(): Int {
        return cargoHoldUpdateVolume
    }

    fun isValidate(): Boolean {
        return (cargoHoldMaxVolume != -1 && cargoHoldCurrentVolume != -1 && cargoHoldMaxVolume > cargoHoldUpdateVolume && cargoHoldUpdateVolume >= 0)
    }
}
