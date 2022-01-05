/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.model

import com.digital_tectonics.eveminingtimer.util.DRONE_FLIGHT_RADIUS
import com.digital_tectonics.eveminingtimer.util.TARGET_DISTANCE_ROUND_TRIP_FACTOR
import com.google.gson.annotations.SerializedName

/**
 * DroneData
 *
 * @author Daniel Randall on 3/16/2019
 */
data class DroneData(
    @SerializedName("droneCycleTime") var droneCycleTime: Long = 330000L,
    @SerializedName("droneYieldSize") var droneYieldSize: Float = 1000f,
    @SerializedName("droneSpeed") var droneSpeed: Int = 200,
) {
    fun calculateTrueCycleTime(miningTarget: MiningTarget): Long? {
        return (droneCycleTime + (1000L * ((miningTarget.targetDistance - DRONE_FLIGHT_RADIUS + (3.14 * TARGET_DISTANCE_ROUND_TRIP_FACTOR * miningTarget.targetRadiusSize)) / droneSpeed))).toLong()
    }
}
