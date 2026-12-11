/*
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import com.digital_tectonics.eveminingtimer.constant.ONE_SECOND

/**
 * DroneMath
 *
 * @author Daniel Randall on 3/16/2019
 */

const val TARGET_DISTANCE_ROUND_TRIP_FACTOR = 0.48
const val DRONE_FLIGHT_RADIUS = 200

/**
 * Drones fly to the rock, mine for one cycle, and fly back to the ship to deliver the ore
 *
 * @param cycleTime is the mining time in milliseconds
 * @param targetDistance is in meters
 * @param targetRadius is in meters
 * @param droneSpeed is in meters per second
 *
 * @return the time between deliveries in milliseconds
 */
fun getDroneCycleTime(
    cycleTime: Long,
    targetDistance: Int,
    targetRadius: Int,
    droneSpeed: Int,
): Long {
    if (droneSpeed <= 0) return cycleTime
    val flightDistance = 2 * (targetDistance - DRONE_FLIGHT_RADIUS).coerceAtLeast(0) +
        Math.PI * TARGET_DISTANCE_ROUND_TRIP_FACTOR * targetRadius
    return cycleTime + (ONE_SECOND * flightDistance / droneSpeed).toLong()
}
