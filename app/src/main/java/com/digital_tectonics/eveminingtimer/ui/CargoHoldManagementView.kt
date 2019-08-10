package com.digital_tectonics.eveminingtimer.ui

import android.content.Context
import androidx.constraintlayout.widget.ConstraintLayout
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import kotlinx.android.synthetic.main.view_cargo_hold_management.view.*

/**
 * CargoHoldManagementView
 *
 * @author Daniel Randall on 3/23/2019
 */
class CargoHoldManagementView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {
    private val TAG: String = CargoHoldManagementView::class.java.simpleName
    private var cargoHoldMaxVolume: Int = -1
    private var cargoHoldCurrentVolume: Int = -1
    private var cargoHoldUpdateVolume: Int = 0

    init {
        LayoutInflater.from(context).inflate(R.layout.view_cargo_hold_management, this, true)
        cargoHoldMaxVolume = PrefUtil.getCargoHoldVolume(context)
        tvCargoHoldValue.text = cargoHoldMaxVolume.toString()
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
        if (volume == -1) {
            cargoHoldUpdateVolume = etUpdateHoldStorage.getIntValue()
        } else {
            cargoHoldUpdateVolume = volume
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