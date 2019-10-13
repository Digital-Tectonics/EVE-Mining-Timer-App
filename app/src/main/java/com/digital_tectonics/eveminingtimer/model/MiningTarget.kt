package com.digital_tectonics.eveminingtimer.model

import com.google.gson.annotations.SerializedName

/**
 * MiningTarget
 *
 * @author Daniel Randall on 3/23/2019
 */
data class MiningTarget (
    @SerializedName("targetId") var targetId: Int = -1,
    @SerializedName("materialType") var materialType: Int = -1,
    @SerializedName("targetCapacity") var targetCapacity: Int = 22000,
    @SerializedName("targetCurrentCapacity") var targetCurrentCapacity: Int = 22000,
    @SerializedName("targetRadiusSize") var targetRadiusSize: Int = 100,
    @SerializedName("targetDistance") var targetDistance: Int = 1000
)