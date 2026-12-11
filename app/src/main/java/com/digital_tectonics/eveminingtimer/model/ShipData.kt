/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.model

import com.digital_tectonics.eveminingtimer.util.MiningMath
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.google.gson.annotations.SerializedName

/**
 * ShipData
 *
 * @author Daniel Randall on 3/20/19.
 */
data class ShipData (
        @SerializedName(PrefUtil.ITEM_ID) var shipItemId: Int,
        @SerializedName(PrefUtil.SHIP_NAME) var shipName: String,
        @SerializedName(PrefUtil.LASER_COUNT) var laserCount: Int,
        @SerializedName(PrefUtil.ICE_MINING) var isIceMining: Boolean,
        @SerializedName(PrefUtil.LASER_YIELD_VOLUME) var laserYieldVolume: Float,
        @SerializedName(PrefUtil.LASER_CYCLE_TIME) var laserCycleTime: Long,
        @SerializedName(PrefUtil.CARGO_HOLD_VOLUME) var cargoHoldVolume: Int,
        @SerializedName(PrefUtil.DRONE_MINING) var isDroneMining: Boolean,
        @SerializedName(PrefUtil.DRONE_COUNT) var droneCount: Int = 0,
        @SerializedName("droneData") var droneData: DroneData?
) {
    fun hasLasers(): Boolean = laserCount > 0

    fun hasDrones(): Boolean = isDroneMining && droneCount > 0 && droneData != null

    fun getLaserSource(): MiningMath.Source = if (hasLasers()) {
        MiningMath.Source(laserCount * laserYieldVolume.toDouble(), laserCycleTime)
    } else {
        NOT_MINING
    }

    fun getDroneSource(miningTarget: MiningTarget): MiningMath.Source {
        val drones = droneData
        return if (hasDrones() && drones != null) {
            MiningMath.Source(
                droneCount * drones.droneYieldSize.toDouble(),
                drones.calculateTrueCycleTime(miningTarget),
            )
        } else {
            NOT_MINING
        }
    }

    /**
     * @return the cycle time that the timer is divided into, at least 1 to prevent dividing by zero
     */
    fun getMainCycleTime(miningTarget: MiningTarget): Long =
        (if (hasLasers()) laserCycleTime else getDroneSource(miningTarget).cycleTime).coerceAtLeast(1)

    companion object {
        private val NOT_MINING = MiningMath.Source(0.0, 0)
    }
}
