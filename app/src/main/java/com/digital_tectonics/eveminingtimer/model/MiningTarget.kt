/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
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
    @SerializedName("targetCurrentCapacity") var targetCurrentCapacity: Float = 22000f,
    @SerializedName("targetRadiusSize") var targetRadiusSize: Int = 100,
    @SerializedName("targetDistance") var targetDistance: Int = 1000
)
