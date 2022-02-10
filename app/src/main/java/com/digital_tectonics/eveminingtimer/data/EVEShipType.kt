/*
 * Copyright (C) 2022 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.data


/**
 * EVEShipType
 * EVE Mining Ships
 *
 * @author Daniel Randall on 2022-02-02.
 */
enum class EVEShipType(
    val itemId: Int,
    val hullType: String,
    val cargoHoldVolume: Int,
    val laserCount: Int = 2,
    val techLevel: Int = 1,
    val droneMiningOnly: Boolean = false,
) {
    VENTURE(32880, "Venture", 5_000,),
    PROCURER(17480, "Procurer",16_500,),
    RETRIEVER(17478, "Retriever", 27_500,),
    COVETOR(17476, "Covetor", 9_000,),
    SKIFF(22546, "Skiff", 18_500, techLevel = 2),
    HULK(22544, "Hulk",11_500, techLevel = 2),
    MACKINAW(22548, "Mackinaw", 31_500, techLevel = 2),
    PORPOISE(42244,"Porpoise", 50_000, 0, droneMiningOnly = true,),
    ORCA(28606, "Orca", 150_000, 0, droneMiningOnly = true,),
    ENDURANCE(37135, "Endurance", 15_000, 2, 2),
    PROSPECT(33697,"Prospect",10_000, 2, 2),
}
