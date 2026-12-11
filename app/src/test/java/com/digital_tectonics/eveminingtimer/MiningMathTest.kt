/*
 * Copyright (C) 2026 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.MiningRun
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.util.InputFormat
import com.digital_tectonics.eveminingtimer.util.MiningMath
import com.digital_tectonics.eveminingtimer.util.MiningMath.Source
import com.digital_tectonics.eveminingtimer.util.getDroneCycleTime
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MiningMathTest {
    private val target = MiningTarget(targetRadiusSize = 100, targetDistance = 1000)

    private fun ship(
        hold: Int, lasers: Int = 0, laserYield: Float = 0f, laserCycle: Long = 0,
        drones: Int = 0, droneData: DroneData? = null,
    ) = ShipData(0, "", lasers, false, laserYield, laserCycle, hold, drones > 0, drones, droneData)

    private fun timerLength(ship: ShipData, usage: Double = 0.0) = MiningMath.timerLength(
        ship.cargoHoldVolume - usage,
        listOf(ship.getLaserSource(), ship.getDroneSource(target)),
        ship.getMainCycleTime(target),
    )

    /** Adds up each delivery one at a time, to check the calculation against */
    private fun simulate(freeVolume: Double, sources: List<Source>): Long {
        var volume = 0.0
        val next = sources.map { it.firstCycleTime }.toMutableList()
        while (true) {
            val now = next.min()
            sources.forEachIndexed { index, source ->
                if (next[index] == now) {
                    volume += source.yieldPerCycle
                    next[index] += source.cycleTime
                }
            }
            if (volume >= freeVolume - 0.01) return now
        }
    }

    @Test
    fun lasers_fillTheHoldInWholeCycles() {
        // Venture with 2 Miner I: 40 m3 every 15 seconds needs exactly 125 cycles
        val venture = timerLength(ship(5_000, 2, 20f, 15_000))
        assertEquals(125 * 15_000L, venture.untilFull)
        assertEquals(15_000L, venture.finalCycle)

        // Procurer with 2 Strip Miner I: 53.3 cycles, so the 54th one fills it
        assertEquals(54 * 45_000L, timerLength(ship(16_000, 2, 150f, 45_000)).untilFull)
    }

    @Test
    fun ice_isDeliveredInBlocks() {
        val retriever = timerLength(ship(27_500, 2, 1000f, 210_000))
        assertEquals(14 * 210_000L, retriever.untilFull)
        assertEquals(13 * 210_000L, retriever.untilFinalCycle)
    }

    @Test
    fun drones_areAddedToTheLasers() {
        val drones = DroneData(60_000, 33f, 500)
        val lasersOnly = timerLength(ship(27_500, 2, 165f, 45_000)).untilFull
        val both = ship(27_500, 2, 165f, 45_000, 5, drones)
        val withDrones = timerLength(both).untilFull

        assertEquals(84 * 45_000L, lasersOnly)
        assertEquals(simulate(27_500.0, listOf(both.getLaserSource(), both.getDroneSource(target))), withDrones)
        assertTrue("$withDrones", withDrones in 44 * 60_000L..47 * 60_000L)
    }

    @Test
    fun combinedSources_matchASimulation() {
        for (free in listOf(1.0, 99.9, 1_234.5, 8_750.0, 35_000.0)) {
            for (laserYield in listOf(10.5, 163.35, 553.0)) {
                for (firstCycle in listOf(1L, 20_000L, 33_750L)) {
                    val sources = listOf(
                        Source(laserYield, 33_750, firstCycle), Source(119.1, 63_501, 12_345)
                    )
                    assertEquals(simulate(free, sources), MiningMath.timeUntilFull(free, sources))
                }
            }
        }
    }

    @Test
    fun dronesOnly_useTheDroneCycle() {
        val orca = ship(150_000, drones = 5, droneData = DroneData(60_000, 33f, 500))
        val cycle = DroneData(60_000, 33f, 500).calculateTrueCycleTime(target)
        assertEquals(910 * cycle, timerLength(orca).untilFull)
        assertEquals(cycle, timerLength(orca).finalCycle)
    }

    @Test
    fun oreInTheHold_shortensTheTimer() {
        val venture = ship(5_000, 2, 20f, 15_000)
        assertEquals(50 * 15_000L, timerLength(venture, 3_000.0).untilFull)
        // Less than one cycle of space left
        assertEquals(MiningMath.TimerLength(0, 15_000), timerLength(venture, 4_990.0))
        assertEquals(MiningMath.TimerLength(0, 0), timerLength(venture, 5_000.0))
    }

    @Test
    fun nothingMining_hasNoTimer() {
        assertEquals(0L, timerLength(ship(5_000)).untilFull)
        assertEquals(0L, timerLength(ship(5_000, 2, 0f, 15_000)).untilFull)
        assertEquals(0L, timerLength(ship(5_000, 2, 20f, 0)).untilFull)
    }

    @Test
    fun decimalYields_countInFull() {
        // 3 x 33.3 m3 would be 3 x 33 m3 as whole numbers, which takes an extra cycle
        assertEquals(10 * 15_000L, timerLength(ship(999, 3, 33.3f, 15_000)).untilFull)
    }

    @Test
    fun droneFlight_isThereAndBack() {
        assertEquals(63_501L, getDroneCycleTime(60_000, 1_000, 100, 500))
        assertEquals(99_501L, getDroneCycleTime(60_000, 10_000, 100, 500))
        // Next to the ship there is nothing to fly
        assertEquals(60_000L, getDroneCycleTime(60_000, 0, 0, 500))
        assertEquals(60_000L, getDroneCycleTime(60_000, 1_000, 100, 0))
    }

    @Test
    fun miningRun_knowsTheHoldLater() {
        val venture = ship(5_000, 2, 20f, 15_000)
        val lasers = venture.getLaserSource().copy(firstCycleTime = 5_000)
        val drones = venture.getDroneSource(target)
        val length = MiningMath.timerLength(4_900.0, listOf(lasers, drones), 15_000)
        val run = MiningRun(1_000_000, length, 5_000, 100.0, lasers, drones)

        assertEquals(100.0, run.getHoldUsage(1_004_999), 0.001)
        assertEquals(140.0, run.getHoldUsage(1_005_000), 0.001)
        assertEquals(180.0, run.getHoldUsage(1_020_000), 0.001)
        assertTrue(run.getHoldUsage(run.finalCycleDateTime) < 5_000.0)
        assertEquals(5_000.0, run.getHoldUsage(run.fullDateTime), 0.001)
        assertEquals(5_000.0, run.getHoldUsage(99_000_000), 0.001)

        assertTrue(run.isFor(venture, target))
        assertFalse(run.isFor(venture.copy(laserYieldVolume = 21f), target))
        assertFalse(run.isFor(venture.copy(cargoHoldVolume = 8_000), target))
    }

    @Test
    fun miningRun_isRestoredFromJson() {
        val lasers = Source(40.0, 15_000, 5_000)
        val run = MiningRun(1_000_000, MiningMath.TimerLength(60_000, 15_000), 5_000, 12.5, lasers, Source(0.0, 0))
        assertEquals(run, Gson().fromJson(Gson().toJson(run), MiningRun::class.java))
    }

    @Test
    fun source_continuesPartWayThroughACycle() {
        val source = Source(40.0, 15_000, 5_000)
        assertEquals(3_000L, source.after(2_000).firstCycleTime)
        assertEquals(15_000L, source.after(5_000).firstCycleTime)
        assertEquals(8_000L, source.after(27_000).firstCycleTime)
    }

    @Test
    fun inputs_keepTheirDecimals() {
        for (milliseconds in listOf(15_000L, 33_750L, 32_510L, 240_000L, 100L)) {
            assertEquals(
                milliseconds, InputFormat.secondsToMilliseconds(InputFormat.toDisplay(milliseconds))
            )
        }
        assertEquals("33.75", InputFormat.toDisplay(33_750L))
        assertEquals("240", InputFormat.toDisplay(240_000L))
        assertEquals("33", InputFormat.toDisplay(33f))
        assertEquals("163.35", InputFormat.toDisplay(163.35f))
        assertEquals(163.35, InputFormat.toDouble("163,35")!!, 0.0001)
        assertNull(InputFormat.toDouble("."))
    }
}
