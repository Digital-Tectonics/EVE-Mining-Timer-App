/*
 * Copyright (C) 2026 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.model

import com.digital_tectonics.eveminingtimer.util.MiningMath
import com.google.gson.annotations.SerializedName

/**
 * MiningRun
 *
 * The state of the hold and the cycles when the timer was started. Everything since then can be
 * calculated from it, so it is still right after the app was in the background or closed.
 *
 * @param finalCycleDateTime is when the last cycle that fits in the hold starts
 * @param fullDateTime is when the hold is full
 */
data class MiningRun(
    @SerializedName("startDateTime") val startDateTime: Long,
    @SerializedName("finalCycleDateTime") val finalCycleDateTime: Long,
    @SerializedName("fullDateTime") val fullDateTime: Long,
    @SerializedName("holdVolume") val holdVolume: Int,
    @SerializedName("startHoldUsage") val startHoldUsage: Double,
    @SerializedName("lasers") val lasers: MiningMath.Source,
    @SerializedName("drones") val drones: MiningMath.Source,
) {
    constructor(
        startDateTime: Long,
        timerLength: MiningMath.TimerLength,
        holdVolume: Int,
        startHoldUsage: Double,
        lasers: MiningMath.Source,
        drones: MiningMath.Source,
    ) : this(
        startDateTime,
        startDateTime + timerLength.untilFinalCycle,
        startDateTime + timerLength.untilFull,
        holdVolume,
        startHoldUsage,
        lasers,
        drones,
    )

    fun getHoldUsage(dateTime: Long): Double {
        val volumeMined = MiningMath.volumeMined(dateTime - startDateTime, listOf(lasers, drones))
        return (startHoldUsage + volumeMined).coerceIn(0.0, holdVolume.toDouble())
    }

    /**
     * @return false if the ship or its setup was changed since the timer was started
     */
    fun isFor(ship: ShipData, target: MiningTarget): Boolean =
        holdVolume == ship.cargoHoldVolume &&
            lasers.isSameSetup(ship.getLaserSource()) &&
            drones.isSameSetup(ship.getDroneSource(target))

    private fun MiningMath.Source.isSameSetup(other: MiningMath.Source): Boolean =
        yieldPerCycle == other.yieldPerCycle && cycleTime == other.cycleTime
}
