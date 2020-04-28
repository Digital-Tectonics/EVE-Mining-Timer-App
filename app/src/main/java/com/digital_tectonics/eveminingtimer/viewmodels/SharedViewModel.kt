/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.viewmodels

import android.app.Application
import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.MiningTimerDisplay
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.repo.LocalShipDb
import kotlinx.coroutines.launch

/**
 * SharedViewModel
 *
 * @author Daniel Randall on 10/24/2019
 */
class SharedViewModel(application: Application) : AndroidViewModel(application) {
    override fun onCleared() {
        super.onCleared()
        if (::timer.isInitialized) {
            timer.cancel()
        }
    }

    val defaultShipData = ShipData(17478,"Retriever", 2, true, 1000, 60000,
            22000, false, 0, null)

    private val _miningTimerDisplay: MutableLiveData<MiningTimerDisplay> = MutableLiveData()
    val miningTimerDisplay: LiveData<MiningTimerDisplay> get() = _miningTimerDisplay

    private val _currentShipData: MutableLiveData<ShipData> = MutableLiveData(defaultShipData)
    val currentShipData: LiveData<ShipData> get() = _currentShipData

    private val _currentMiningTarget: MutableLiveData<MiningTarget> = MutableLiveData()
    val currentMiningTarget: LiveData<MiningTarget> get() = _currentMiningTarget

    private val _currentCargoHold: MutableLiveData<Float> = MutableLiveData(0F)
    val currentCargoHold: LiveData<Float> get() = _currentCargoHold

    private val _timeDisplay: MutableLiveData<Long> = MutableLiveData(0L)
    val timeDisplay: LiveData<Long> get() = _timeDisplay

    val shipData = LocalShipDb.getDatabase(application).shipDao()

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

    /**
     * This stops the con
     */
    fun stopContinuousTimer() {
        if (::timer.isInitialized) {
            timer.cancel()
        }
    }

    /**
     * For stopping smaller timers
     */
    fun stopTimer() {

    }

    /**
     * TODO: Look into moving this to an Int
     * TODO: See if this is better in the [ShipData]
     */
    fun calculateMiningTimerLength(): Long {
        var timing = 0L
        currentShipData.value?.run {
            if (this.laserCount > 0) {
                timing = this.laserCycleTime *
                        (this.cargoHoldVolume / (this.laserCount * this.laserYieldVolume)) // (miningOutputVolume / (miningLaserCount * miningLaserYield))
            } else if (this.droneCount > 0) {
                // Add Default [MiningTarget] to [SharedViewModel]
                if (currentMiningTarget.value != null) {
                    currentMiningTarget.value?.let {
                        // TODO: Review for a better more readable math statement
                        val droneYieldSize: Float = this.droneData?.droneYieldSize ?: 0f
                        timing = (this.droneData?.calculateTrueCycleTime(it)?.times((this.cargoHoldVolume / (this.droneCount * droneYieldSize))))?.toLong()
                                ?: 0L
                    }
                } else {
                    val droneYieldSize: Float = this.droneData?.droneYieldSize ?: 0f
                    timing = (this.droneData?.calculateTrueCycleTime(MiningTarget())?.times((this.cargoHoldVolume / (this.droneCount * droneYieldSize))))?.toLong()
                            ?: 0L
                }
            }
        }

        return timing
    }

    fun updateShipData(shipData: ShipData?) {

    }

    /**
     * Allows a ship to be Bookmarked, or not
     * @param shipId [Int]
     * @param isBookmarked [Boolean]
     */
    fun bookmarkShip(shipId: Int, isBookmarked: Boolean) = viewModelScope.launch {
        shipData.updateShipById(shipId, isBookmarked)
    }

    companion object {
        val TAG: String = SharedViewModel::class.java.simpleName

        const val ONE_SECOND = 1000L
        const val COUNTDOWN_TIME_MIN = 2400L * ONE_SECOND // Designed to run for 4 hours
    }
}