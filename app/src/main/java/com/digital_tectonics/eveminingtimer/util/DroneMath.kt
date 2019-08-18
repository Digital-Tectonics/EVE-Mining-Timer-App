package com.digital_tectonics.eveminingtimer.util

/**
 * DroneMath
 *
 * @author Daniel Randall on 3/16/2019
 */
class DroneMath {
    companion object {
        private val TAG: String = DroneMath::class.java.simpleName
        private const val TARGET_DISTANCE_ROUND_TRIP_FACTOR = 0.48
        private const val DRONE_FLIGHT_RADIUS = 200

        fun getDroneCycleTime(cycleTime: Long, targetDistance: Int, targetRadius: Int, droneSpeed: Int): Double {
            return cycleTime + (1000L * ((targetDistance - DRONE_FLIGHT_RADIUS + (3.14 * TARGET_DISTANCE_ROUND_TRIP_FACTOR * targetRadius)) / droneSpeed))
        }
    }
}