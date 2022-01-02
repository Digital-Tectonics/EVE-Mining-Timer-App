/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.repo

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Ships
 *
 * @author Daniel Randall on 3/7/2020
 */
@Entity(tableName = ShipsDao.SHIPS_TABLE)
data class ShipEntity(
        // Insert methods treat 0 as not-set while inserting the item
        @PrimaryKey(autoGenerate = true) var shipId: Int = 0,
        @ColumnInfo(name = "itemId") var itemId: Int,
        @ColumnInfo(name = "shipName") var shipName: String = "default",
        @ColumnInfo var hullType: String,
//        @ColumnInfo var techLevel: Int = 1,
        @ColumnInfo var laserCount: Int,
        @ColumnInfo var isIceMining: Boolean,
        @ColumnInfo var laserYieldVolume: Int,
        @ColumnInfo var laserCycleTime: Long,
        @ColumnInfo var cargoHoldVolume: Int,
        @ColumnInfo var isDroneMining: Boolean,
        @ColumnInfo var droneCount: Int = 0,
        @ColumnInfo var droneCycleTime: Long? = null,
        @ColumnInfo var droneYieldSize: Float? = null,
        @ColumnInfo var droneSpeed: Int? = null,
        @ColumnInfo var droneMiningOnly: Boolean = false,
        @ColumnInfo var canDelete: Boolean = true,
        @ColumnInfo var isBookmarked: Boolean = false
)
