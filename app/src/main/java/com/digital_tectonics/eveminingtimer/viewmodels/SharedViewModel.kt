/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.viewmodels

import android.app.Application
import android.content.Context
import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.digital_tectonics.eveminingtimer.constant.ONE_SECOND
import com.digital_tectonics.eveminingtimer.data.EVEShipType
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.MiningTimerDisplay
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.repo.LocalShipDb
import com.digital_tectonics.eveminingtimer.repo.ShipEntity
import com.digital_tectonics.eveminingtimer.util.PrefUtil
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

    private val _fragmentId: MutableLiveData<Int> = MutableLiveData()
    val fragmentId: LiveData<Int> get() = _fragmentId

    private val _miningTimerDisplay: MutableLiveData<MiningTimerDisplay> = MutableLiveData()
    val miningTimerDisplay: LiveData<MiningTimerDisplay> get() = _miningTimerDisplay

    private val _currentShipData: MutableLiveData<ShipData> = 
        MutableLiveData(PrefUtil.getShipData(application) ?: defaultShipData)
    val currentShipData: LiveData<ShipData> get() = _currentShipData

    private val _currentMiningTarget: MutableLiveData<MiningTarget> = MutableLiveData()
    val currentMiningTarget: LiveData<MiningTarget> get() = _currentMiningTarget

    private val _currentCargoHold: MutableLiveData<Float> = MutableLiveData(0F)
    val currentCargoHold: LiveData<Float> get() = _currentCargoHold

    private val _timeDisplay: MutableLiveData<Long> = MutableLiveData(0L)
    val timeDisplay: LiveData<Long> get() = _timeDisplay

    val shipData = LocalShipDb.getDatabase(application).shipDao()
    var hasGivenFeedback = false

    private lateinit var timer: CountDownTimer

    init {
        Log.d(TAG, "Shared VM Started")
    }

    /**
     * Update the current [ShipData]
     * @param context [Context] is used to save the ship
     * Note: this can be removed when room replaces shared pref
     */
    fun setShipData(context: Context? = null, shipData: ShipData?) {
        _currentShipData.value = shipData ?: defaultShipData
        if (context != null) {
            PrefUtil.setShipData(context, _currentShipData.value)
        }
    }

    /**
     * Set the Ship Data
     * @param [context] [Context] this is default null
     * @param [ship] [ShipEntity]
     */
    fun setShipData(context: Context? = null, ship: ShipEntity) {
        setShipData(context, ship.toShipData())
    }

    /**
     * Update the Screen Id
     * @param fragmentId [Int]
     */
    fun updateScreenId(fragmentId: Int) {
        _fragmentId.value = fragmentId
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
     * This stops the Continuous Timer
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

    /**
     * Sets the hasGivenFeedback = true,
     * Preventing more than 1 Feedback Option being recorded per use
     */
    fun hasGivenFeedback() {
        hasGivenFeedback = true
    }

    companion object {
        val TAG: String = SharedViewModel::class.java.simpleName

        // Designed to run for 4 hours
        const val COUNTDOWN_TIME_MIN = 4 * 3600 * ONE_SECOND

        val defaultShipData: ShipData = EVEShipType.RETRIEVER.toShipEntity().toShipData()
    }
}
