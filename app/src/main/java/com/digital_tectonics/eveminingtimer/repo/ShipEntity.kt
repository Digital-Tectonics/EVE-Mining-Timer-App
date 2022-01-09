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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * ShipEntity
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
    @ColumnInfo var techLevel: Int = 1,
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

// Migration from version 1 to 2
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
                CREATE TABLE IF NOT EXISTS new_ship_data (`shipId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `itemId` INTEGER NOT NULL, `shipName` TEXT NOT NULL, `hullType` TEXT NOT NULL, `techLevel` INTEGER NOT NULL DEFAULT 1, `laserCount` INTEGER NOT NULL, `isIceMining` INTEGER NOT NULL, `laserYieldVolume` INTEGER NOT NULL, `laserCycleTime` INTEGER NOT NULL, `cargoHoldVolume` INTEGER NOT NULL, `isDroneMining` INTEGER NOT NULL, `droneCount` INTEGER NOT NULL, `droneCycleTime` INTEGER, `droneYieldSize` REAL, `droneSpeed` INTEGER, `droneMiningOnly` INTEGER NOT NULL, `canDelete` INTEGER NOT NULL, `isBookmarked` INTEGER NOT NULL)
                """.trimIndent())
        database.execSQL("""
                INSERT INTO new_ship_data (shipId, itemId, shipName, hullType, laserCount, isIceMining,
                laserYieldVolume, laserCycleTime, cargoHoldVolume, isDroneMining, droneCount, 
                droneCycleTime, droneYieldSize, droneSpeed, droneSpeed, droneMiningOnly, canDelete, isBookmarked)
                SELECT shipId, itemId, shipName, hullType, laserCount, isIceMining,
                laserYieldVolume, laserCycleTime, cargoHoldVolume, isDroneMining, droneCount, 
                droneCycleTime, droneYieldSize, droneSpeed, droneSpeed, droneMiningOnly, canDelete, isBookmarked FROM ship_data
                """.trimIndent())
        database.execSQL("""
            UPDATE new_ship_data 
            SET techLevel = 2
            WHERE itemId IN (22544, 22546, 22548, 37135, 33697)
            """.trimIndent())
        database.execSQL("DROP TABLE ship_data")
        database.execSQL("ALTER TABLE new_ship_data RENAME TO ship_data")
    }
}
