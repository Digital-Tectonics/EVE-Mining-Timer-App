/**
 * Copyright (C) 2019 Digital Tectonics
 */
package com.digital_tectonics.eveminingtimer.model

/**
 * MiningTimerDisplay
 *
 * @author Daniel Randall on 2/9/2020
 */
data class MiningTimerDisplay(var shipData: ShipData,
                              var miningTarget: MiningTarget) {

    fun calculateLongestMiningCycleTime(): Long {
        var cycleLength: Long = 0
        if (shipData.laserCount > 0) {
            cycleLength = shipData.laserCycleTime
        } else if (shipData.isDroneMining && shipData.droneCount > 0) {
            cycleLength = shipData.droneData?.calculateTrueCycleTime(miningTarget) ?: 0L
        }
        return cycleLength
    }
}