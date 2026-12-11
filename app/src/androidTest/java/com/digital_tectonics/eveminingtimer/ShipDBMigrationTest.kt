/*
 * Copyright (C) 2022 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.AndroidJUnit4
import com.digital_tectonics.eveminingtimer.data.EVEShipType
import com.digital_tectonics.eveminingtimer.repo.LocalShipDb
import com.digital_tectonics.eveminingtimer.repo.MIGRATION_1_2
import com.digital_tectonics.eveminingtimer.repo.MIGRATION_2_3
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

/**
 * ShipDBMigrationTest
 *
 * @author Daniel Randall on 2022-01-08.
 */
@RunWith(AndroidJUnit4::class)
class ShipDBMigrationTest {

    private val TEST_DB = "migration-test"

    // Array of all migrations
    private val ALL_MIGRATIONS = arrayOf(
        MIGRATION_1_2, MIGRATION_2_3
    )

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        LocalShipDb::class.java.canonicalName,
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    @Throws(IOException::class)
    fun migrateAll() {
        // Create earliest version of the database.
        helper.createDatabase(TEST_DB, 1).apply {
            close()
        }

        // Open latest version of the database. Room will validate the schema
        // once all migrations execute.
        Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            LocalShipDb::class.java,
            TEST_DB
        ).addMigrations(*ALL_MIGRATIONS).build().apply {
            openHelper.writableDatabase.close()
        }
    }

    /**
     * Existing users get the current values for the ships that came with the app, and nothing else changes
     */
    @Test
    fun migrateFrom2_updatesDefaultShips() {
        helper.createDatabase(TEST_DB, 2).apply {
            insertShip(this, 28606, "Orca", canDelete = 0, isBookmarked = 1)
            insertShip(this, 37135, "Endurance", canDelete = 0, isBookmarked = 0)
            insertShip(this, 37135, "My Endurance", canDelete = 1, isBookmarked = 0)
            close()
        }

        val db = Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            LocalShipDb::class.java,
            TEST_DB
        ).addMigrations(*ALL_MIGRATIONS).build()
        val ships = runBlocking { db.shipDao().getAllShips() }.associateBy { it.shipName }
        db.close()

        assertEquals(
            EVEShipType.ORCA.toShipEntity().copy(shipId = 1, isBookmarked = true), ships["Orca"]
        )
        assertEquals(EVEShipType.ENDURANCE.toShipEntity().copy(shipId = 2), ships["Endurance"])
        assertEquals(15_000, ships["My Endurance"]?.cargoHoldVolume)
    }

    private fun insertShip(
        db: SupportSQLiteDatabase, itemId: Int, name: String, canDelete: Int, isBookmarked: Int,
    ) {
        db.insert("ship_data", SQLiteDatabase.CONFLICT_FAIL, ContentValues().apply {
            put("itemId", itemId)
            put("shipName", name)
            put("hullType", name)
            put("techLevel", 1)
            put("laserCount", 1)
            put("isIceMining", 0)
            put("laserYieldVolume", 40)
            put("laserCycleTime", 60_000)
            put("cargoHoldVolume", 15_000)
            put("isDroneMining", 1)
            put("droneCount", 5)
            put("droneCycleTime", 33_000)
            put("droneYieldSize", 60f)
            put("droneSpeed", 500)
            put("droneMiningOnly", 1)
            put("canDelete", canDelete)
            put("isBookmarked", isBookmarked)
        })
    }
}
