/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.model

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

/**
 * IceBeltTimer
 *
 * @author Daniel Randall on 9/5/2020
 */
data class IceBeltTimer (
        @SerializedName("iceBeltSystemName") val iceBeltSystemName: String,
        @SerializedName("iceBeltTimerBeltNumber") val iceBeltTimerBeltNumber: Int,
        @SerializedName("iceBeltAlarmDate") val iceBeltAlarmDate: Long,
) {
    // Allow this to be stored in a HashSet<String>
    override fun toString(): String {
        return Gson().toJson(this)
    }
}
