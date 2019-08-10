package com.digital_tectonics.eveminingtimer.model

import com.google.gson.annotations.SerializedName

/**
 * DroneData
 *
 * @author Daniel Randall on 3/16/2019
 */
data class DroneData (
        @SerializedName("droneCycleTime") var droneCycleTime: Long,
        @SerializedName("droneSpeed") var droneSpeed: Int
)