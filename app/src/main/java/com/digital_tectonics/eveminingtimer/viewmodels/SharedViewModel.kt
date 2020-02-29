/**
 * Copyright (C) 2019 Digital Tectonics
 */
package com.digital_tectonics.eveminingtimer.viewmodels

import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.digital_tectonics.eveminingtimer.model.MiningTimerDisplay
import com.digital_tectonics.eveminingtimer.model.ShipData

/**
 * SharedViewModel
 *
 * @author Daniel Randall on 10/24/2019
 */
class SharedViewModel : ViewModel() {
    override fun onCleared() {
        super.onCleared()
        if (::timer.isInitialized) {
            timer.cancel()
        }
    }

    val defaultShipData = ShipData(17478,"Retriever", 2, true, 1000, 60,
            22000, false, 0, null)

    private val _miningTimerDisplay: MutableLiveData<MiningTimerDisplay> = MutableLiveData()
    val miningTimerDisplay: LiveData<MiningTimerDisplay> get() = _miningTimerDisplay

    private val _currentShipData: MutableLiveData<ShipData> = MutableLiveData(defaultShipData)
    val currentShipData: LiveData<ShipData> get() = _currentShipData

    private val _timeDisplay: MutableLiveData<Long> = MutableLiveData(0L)
    val timeDisplay: LiveData<Long> get() = _timeDisplay

    private lateinit var timer: CountDownTimer

    init {
        Log.d(TAG, "Shared VM Started")
    }

    /**
     * Update the current [ShipData]
     */
    fun setShipData(shipData: ShipData?) {
        _currentShipData.value = shipData ?: defaultShipData
    }

    fun generateContinuousTimer() {
        if (!::timer.isInitialized) {
            timer = object : CountDownTimer(COUNTDOWN_TIME_MIN, ONE_SECOND) {
                override fun onTick(millisUntilFinished: Long) {

                }

                override fun onFinish() {

                }
            }
        }
    }

    fun stopTimer() {
        if (::timer.isInitialized) {
            timer.cancel()
        }
    }

    companion object {
        val TAG: String = SharedViewModel::class.java.simpleName

        const val ONE_SECOND = 1000L
        const val COUNTDOWN_TIME_MIN = 2400L * ONE_SECOND // Designed to run for 4 hours
    }
}