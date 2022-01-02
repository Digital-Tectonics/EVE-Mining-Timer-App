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
import com.digital_tectonics.eveminingtimer.AppConstants
import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.MiningTimerDisplay
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.repo.LocalShipDb
import com.digital_tectonics.eveminingtimer.repo.ShipEntity
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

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

    private val _currentShipData: MutableLiveData<ShipData> = MutableLiveData(defaultShipData)
    val currentShipData: LiveData<ShipData> get() = _currentShipData

    private val _currentMiningTarget: MutableLiveData<MiningTarget> = MutableLiveData()
    val currentMiningTarget: LiveData<MiningTarget> get() = _currentMiningTarget

    private val _currentCargoHold: MutableLiveData<Float> = MutableLiveData(0F)
    val currentCargoHold: LiveData<Float> get() = _currentCargoHold

    private val _timeDisplay: MutableLiveData<Long> = MutableLiveData(0L)
    val timeDisplay: LiveData<Long> get() = _timeDisplay

    var miningSectionCount: Int = 0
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
        setShipData(context, toShipData(ship))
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
            timer = object : CountDownTimer(COUNTDOWN_TIME_MIN, AppConstants.ONE_SECOND) {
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

    /**
     * TODO: Look into moving this to an Int
     * TODO: See if this is better in the [ShipData]
     *
     * @return [Long]
     */
    fun calculateMiningTimerLength(): Long {
        var timing = 0L
        currentShipData.value?.run {
            if (this.laserCount > 0) {
                timing = this.laserCycleTime *
                        (this.cargoHoldVolume / (this.laserCount * this.laserYieldVolume)) // (miningOutputVolume / (miningLaserCount * miningLaserYield))
                miningSectionCount = (timing / this.laserCycleTime).toInt()
            } else if (this.droneCount > 0) {
                var droneCycleTime: Long? = 0L
                // Add Default [MiningTarget] to [SharedViewModel]
                if (currentMiningTarget.value != null) {
                    currentMiningTarget.value?.let {
                        // TODO: Review for a better more readable math statement
                        val droneYieldSize: Float = this.droneData?.droneYieldSize ?: 0f
                        droneCycleTime = this.droneData?.calculateTrueCycleTime(it)
                        timing = (droneCycleTime?.times((this.cargoHoldVolume / (this.droneCount * droneYieldSize))))?.toLong()
                                ?: 0L
                    }
                } else {
                    val droneYieldSize: Float = this.droneData?.droneYieldSize ?: 0f
                    droneCycleTime = this.droneData?.calculateTrueCycleTime(MiningTarget())
                    timing = (this.droneData?.calculateTrueCycleTime(MiningTarget())?.times((this.cargoHoldVolume / (this.droneCount * droneYieldSize))))?.toLong()
                            ?: 0L
                }
                miningSectionCount = droneCycleTime?.run {
                   (timing / this).toInt()
                } ?: 0
            }
        }

        return timing
    }

    /**
     * Uses the current stored ShipData for calculations
     * @param currentTime [Long]
     * @param finishTime [Long]
     *
     * @return [Int]
     */
    fun calculateCargoHoldUsage(currentTime: Long, finishTime: Long): Int {
        var usage: Int = 0
        val maxTime = calculateMiningTimerLength()
        val remainingTime = finishTime - currentTime
        if (miningSectionCount == 0) {
            calculateMiningTimerLength()
        }
        val intervalTime = maxTime / (miningSectionCount + 1)

        Log.d(TAG, "MaxTime: $maxTime , RemainingTime: $remainingTime , Interval: $intervalTime")
        val sectionsLeft = (remainingTime / intervalTime).toFloat().roundToInt()
        Log.d(TAG, "Sections Left: $sectionsLeft")
        val sectionCargoUsage = currentShipData.value?.run { this.cargoHoldVolume / miningSectionCount } ?: 0
        Log.d(TAG, "sectionCargoUsage: $sectionCargoUsage")
        usage = sectionCargoUsage * (miningSectionCount - sectionsLeft)

        Log.d(TAG, "Usage: $usage")
        return usage
    }

    /**
     * Uses the current stored ShipData for calculations
     * @param currentTime [Long]
     * @param finishTime [Long]
     *
     * @return [Int] is a percentage of the Cargo Hold usage
     */
    fun calculateCargoHoldUsagePercentage(currentTime: Long, finishTime: Long): Int {
        var usage = 0
        val maxTime = calculateMiningTimerLength()
        val remainingTime = finishTime - currentTime
        val intervalTime = maxTime / (miningSectionCount + 1)

        Log.d(TAG, "MaxTime: $maxTime , RemainingTime: $remainingTime , Interval: $intervalTime")
        val sectionsLeft = (remainingTime / intervalTime).toFloat().roundToInt()
        Log.d(TAG, "Sections Left: $sectionsLeft")
        val sectionCargoUsage = 100 / miningSectionCount
        Log.d(TAG, "sectionCargoUsage: $sectionCargoUsage")
        usage = sectionCargoUsage * (miningSectionCount - sectionsLeft)

        Log.d(TAG, "Usage: $usage")
        return usage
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

    private fun toShipData(ship: ShipEntity): ShipData {
        val droneData = if (ship.isDroneMining && ship.droneCycleTime != null &&
                ship.droneYieldSize != null && ship.droneSpeed != null) {
            DroneData(ship.droneCycleTime!!, ship.droneYieldSize!!, ship.droneSpeed!!)
        } else {
            null
        }

        return ShipData(ship.itemId, ship.shipName, ship.laserCount,
                ship.isIceMining, ship.laserYieldVolume, ship.laserCycleTime,
                ship.cargoHoldVolume, ship.isDroneMining, ship.droneCount,
                droneData)
    }

    companion object {
        val TAG: String = SharedViewModel::class.java.simpleName

        // Designed to run for 4 hours
        const val COUNTDOWN_TIME_MIN = 4 * 3600 * AppConstants.ONE_SECOND

        val defaultShipData = ShipData(17478,"Retriever", 2, true, 1000, 60000,
                22000, false, 0, null)
        val OrcaShipData: ShipData = ShipData(28606, "Orca", 0, false, 0,0,
                150000, true, 5, DroneData(33000, 60f, 500))
    }
}
