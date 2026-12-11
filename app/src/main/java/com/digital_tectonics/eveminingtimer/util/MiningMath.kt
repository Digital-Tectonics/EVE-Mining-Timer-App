/*
 * Copyright (C) 2026 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import com.google.gson.annotations.SerializedName
import kotlin.math.max
import kotlin.math.min

/**
 * MiningMath
 *
 * The timer's calculations. EVE delivers ore in full cycles, so the hold is filled in steps and not
 * evenly. All times are in milliseconds and all volumes are in m3.
 */
object MiningMath {
    // Covers the rounding of yields like 163.35 m3, so it can't add a cycle
    private const val VOLUME_TOLERANCE = 0.01

    /**
     * Everything delivering ore on the same cycle: all of the lasers, or all of the drones
     *
     * @param firstCycleTime is the time until the next delivery, when the cycle is already running
     */
    data class Source(
        @SerializedName("yieldPerCycle") val yieldPerCycle: Double,
        @SerializedName("cycleTime") val cycleTime: Long,
        @SerializedName("firstCycleTime") val firstCycleTime: Long = cycleTime,
    ) {
        val isMining: Boolean get() = yieldPerCycle > 0 && cycleTime > 0

        fun completedCycles(elapsedTime: Long): Long = when {
            !isMining || elapsedTime < firstCycleTime -> 0
            else -> 1 + (elapsedTime - firstCycleTime) / cycleTime
        }

        fun volumeMined(elapsedTime: Long): Double = completedCycles(elapsedTime) * yieldPerCycle

        /**
         * @return this source as it is after [elapsedTime], part way through a cycle
         */
        fun after(elapsedTime: Long): Source = if (!isMining) {
            this
        } else {
            copy(
                firstCycleTime = firstCycleTime + completedCycles(elapsedTime) * cycleTime - elapsedTime
            )
        }
    }

    /**
     * @param untilFinalCycle is the time until the last cycle that fits in the hold starts
     * @param finalCycle is the length of that last cycle, after it the hold is full
     */
    data class TimerLength(val untilFinalCycle: Long, val finalCycle: Long) {
        val untilFull: Long get() = untilFinalCycle + finalCycle
    }

    fun volumeMined(elapsedTime: Long, sources: List<Source>): Double =
        sources.sumOf { it.volumeMined(elapsedTime) }

    /**
     * @param freeVolume is the space left in the hold
     *
     * @return the time of the delivery that fills the hold, or 0 if there is nothing to wait for
     */
    fun timeUntilFull(freeVolume: Double, sources: List<Source>): Long {
        val activeSources = sources.filter { it.isMining }
        if (freeVolume <= 0 || activeSources.isEmpty()) return 0

        val neededVolume = max(freeVolume - VOLUME_TOLERANCE, 0.0)
        // Any one of the sources would fill the hold by itself in this time
        var latest = activeSources.minOf {
            it.firstCycleTime + (neededVolume / it.yieldPerCycle).toLong() * it.cycleTime
        }
        var earliest = 0L
        while (earliest < latest) {
            val middle = earliest + (latest - earliest) / 2
            if (volumeMined(middle, activeSources) >= neededVolume) {
                latest = middle
            } else {
                earliest = middle + 1
            }
        }
        return latest
    }

    /**
     * @param finalCycleTime is the cycle time of the main source, usually the lasers
     */
    fun timerLength(freeVolume: Double, sources: List<Source>, finalCycleTime: Long): TimerLength {
        val untilFull = timeUntilFull(freeVolume, sources)
        val finalCycle = min(finalCycleTime, untilFull)
        return TimerLength(untilFull - finalCycle, finalCycle)
    }
}
