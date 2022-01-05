/**
 * Copyright (C) 2019 Digital Tectonics
 */
package com.digital_tectonics.eveminingtimer.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.digital_tectonics.eveminingtimer.model.ShipData

/**
 * SetupViewModel
 *
 * @author Daniel Randall on 10/19/2019
 */
class SetupViewModel : ViewModel() {
    companion object {
        val TAG: String = SetupViewModel::class.java.simpleName
    }

    private val _dataLoading = MutableLiveData<Boolean>()
    val dataLoading: LiveData<Boolean> get() = _dataLoading

    private val _shipData = MutableLiveData<ShipData>()
    val shipData: LiveData<ShipData> get() = _shipData // This maybe changed to the other method of data controlling

    private val _laserMiningState = MutableLiveData<Boolean>()
    val laserMiningState: LiveData<Boolean> get() = _laserMiningState

    private val _iceMiningState = MutableLiveData<Boolean>()
    val iceMiningState: LiveData<Boolean> get() = _iceMiningState

    private val _droneMiningState = MutableLiveData<Boolean>()
    val droneMiningState: LiveData<Boolean> get() = _droneMiningState

    init {
        setLaserMiningState(true)
        setIceMiningState(true)
        setDroneMiningState(true)
    }

    fun setShipData(shipData: ShipData?) {
        if (shipData != null) {
            _shipData.value = shipData
            setLaserMiningState(shipData.laserCount > 0)
            setIceMiningState(shipData.isIceMining)
            setDroneMiningState(shipData.isDroneMining)
        }
    }

    fun setLaserMiningState(isLaserMining: Boolean) {
        _laserMiningState.value = isLaserMining
    }

    fun setIceMiningState(isIceMining: Boolean) {
        _iceMiningState.value = isIceMining
    }

    fun setDroneMiningState(isDroneMining: Boolean) {
        _droneMiningState.value = isDroneMining
    }

    fun toggleLaserMiningState() {
        val isVisible = _laserMiningState.value
        if (isVisible != null) {
            _laserMiningState.value = !isVisible
        }
    }

    fun toggleIceMiningState() {
        val isVisible = _iceMiningState.value
        if (isVisible != null) {
            _iceMiningState.value = !isVisible
        }
    }

    fun toggleDroneMiningState() {
        val isVisible = _droneMiningState.value
        if (isVisible != null) {
            _droneMiningState.value = !isVisible
        }
    }
//    @InverseBindingAdapter(attribute = "android:checked", event = "android:onCheckedChanged")
//    fun setValue(view: CheckBox): Boolean {
//        return !view.isChecked
//    }
}
