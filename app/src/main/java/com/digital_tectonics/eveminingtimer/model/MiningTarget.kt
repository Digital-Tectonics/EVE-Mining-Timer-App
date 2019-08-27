package com.digital_tectonics.eveminingtimer.model

import com.google.gson.annotations.SerializedName

/**
 * MiningTarget
 *
 * @author Daniel Randall on 3/23/2019
 */
data class MiningTarget (
    @SerializedName("targetId") var targetId: Int,
    @SerializedName("materialType") var materialType: Int,
    @SerializedName("targetCapacity") var targetCapacity: Int,
    @SerializedName("targetCurrentCapacity") var targetCurrentCapacity: Int,
    @SerializedName("targetRadiusSize") var targetRadiusSize: Int,
    @SerializedName("targetDistance") var targetDistance: Int
)