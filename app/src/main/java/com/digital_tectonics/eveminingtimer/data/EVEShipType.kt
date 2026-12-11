/*
 * Copyright (C) 2022 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.data

import com.digital_tectonics.eveminingtimer.repo.ShipEntity

// Tech 1 modules and Mining Drone II, before any skills, upgrades or crystals
private const val MINER_YIELD = 10
private const val MINER_CYCLE_TIME = 15_000L
private const val ICE_YIELD = 1_000
private const val ICE_HARVESTER_CYCLE_TIME = 240_000L
private const val DRONE_YIELD = 33f
private const val DRONE_CYCLE_TIME = 60_000L
private const val DRONE_SPEED = 500

/**
 * EVEShipType
 * EVE Mining Ships
 *
 * The ships that come with the app. The values are from EVE's public API, see
 * https://esi.evetech.net/latest/universe/types/32880/ and were last checked on 2026-12-10.
 * They include the ship's role bonuses, as those don't depend on skills.
 *
 * After changing a value also add a database migration, like MIGRATION_2_3, or only new installs
 * will have it.
 *
 * @author Daniel Randall on 2022-02-02.
 */
enum class EVEShipType(
    val itemId: Int,
    val hullType: String,
    val cargoHoldVolume: Int,
    val laserCount: Int = 2,
    val laserYieldVolume: Int = ICE_YIELD,
    val laserCycleTime: Long = ICE_HARVESTER_CYCLE_TIME,
    val isIceMining: Boolean = true,
    val techLevel: Int = 1,
    val droneMiningOnly: Boolean = false,
) {
    // 100% more ore
    VENTURE(32880, "Venture", 5_000, 2, 2 * MINER_YIELD, MINER_CYCLE_TIME, isIceMining = false),
    PROCURER(17480, "Procurer", 16_000),
    // 12.5% faster ice harvesting
    RETRIEVER(17478, "Retriever", 27_500, laserCycleTime = 210_000L),
    // 30% faster ice harvesting
    COVETOR(17476, "Covetor", 9_000, laserCycleTime = 168_000L),
    SKIFF(22546, "Skiff", 18_500, techLevel = 2),
    // 30% faster ice harvesting
    HULK(22544, "Hulk", 11_500, laserCycleTime = 168_000L, techLevel = 2),
    // 12.5% faster ice harvesting
    MACKINAW(22548, "Mackinaw", 31_500, laserCycleTime = 210_000L, techLevel = 2),
    PORPOISE(42244, "Porpoise", 50_000, 0, 0, 0, isIceMining = false, droneMiningOnly = true),
    ORCA(28606, "Orca", 150_000, 0, 0, 0, isIceMining = false, droneMiningOnly = true),
    // 300% more ore
    ENDURANCE(
        37135, "Endurance", 19_000, 1, 4 * MINER_YIELD, MINER_CYCLE_TIME,
        isIceMining = false, techLevel = 2,
    ),
    // 100% more ore
    PROSPECT(
        33697, "Prospect", 12_500, 2, 2 * MINER_YIELD, MINER_CYCLE_TIME,
        isIceMining = false, techLevel = 2,
    );

    fun toShipEntity(): ShipEntity = ShipEntity(
        itemId = itemId,
        shipName = hullType,
        hullType = hullType,
        techLevel = techLevel,
        laserCount = laserCount,
        isIceMining = isIceMining,
        laserYieldVolume = laserYieldVolume,
        laserCycleTime = laserCycleTime,
        cargoHoldVolume = cargoHoldVolume,
        isDroneMining = droneMiningOnly,
        droneCount = if (droneMiningOnly) 5 else 0,
        droneCycleTime = if (droneMiningOnly) DRONE_CYCLE_TIME else null,
        droneYieldSize = if (droneMiningOnly) DRONE_YIELD else null,
        droneSpeed = if (droneMiningOnly) DRONE_SPEED else null,
        droneMiningOnly = droneMiningOnly,
        canDelete = false,
    )
}
