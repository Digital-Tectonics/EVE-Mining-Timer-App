/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.util.Log
import androidx.room.Room
import androidx.test.InstrumentationRegistry
import androidx.test.espresso.matcher.ViewMatchers.assertThat
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner
import com.digital_tectonics.eveminingtimer.repo.LocalShipDb
import com.digital_tectonics.eveminingtimer.repo.ShipEntity
import com.digital_tectonics.eveminingtimer.repo.ShipsDao
import kotlinx.coroutines.runBlocking
import org.hamcrest.core.IsEqual.equalTo
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

/**
 * EntityReadWriteTest
 *
 * @author Daniel Randall on 3/7/2020
 */
@RunWith(AndroidJUnit4ClassRunner::class)
class EntityReadWriteTest {
    private lateinit var shipsDao: ShipsDao
    private lateinit var db: LocalShipDb

    private val defaultShip: ShipEntity = ShipEntity(
            itemId = 17478,
            shipName = "Default",
            hullType = "Retriever",
            laserCount = 2,
            isIceMining = true,
            laserYieldVolume = 1000,
            laserCycleTime = 60000,
            cargoHoldVolume = 22000,
            isDroneMining = false,
            droneCount = 0
    )
    private val bookmarkedShip: ShipEntity = ShipEntity(
            itemId = 17478,
            shipName = "Orca",
            hullType = "Venture",
            laserCount = 2,
            isIceMining = true,
            laserYieldVolume = 1000,
            laserCycleTime = 60000,
            cargoHoldVolume = 5000,
            isDroneMining = false,
            droneCount = 0,
            isBookmarked = true
    )

    @Before
    fun createDb() {
        val context = InstrumentationRegistry.getContext()
        db = Room.inMemoryDatabaseBuilder(
                context, LocalShipDb::class.java).build()
        shipsDao = db.shipDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.clearAllTables()
        db.close()
    }

    /**
     * This test uses a coroutine to access the Db
     */
    @Test
    @Throws(Exception::class)
    fun writeShipAndReadInList() = runBlocking {
        shipsDao.insert(defaultShip)
        assertThat(1, equalTo(shipsDao.getShipEntityCount()))
        val shipItem = shipsDao.findById(1)
        defaultShip.shipId = 1 // As Insert method with determine Zero as unset
        assertThat(shipItem, equalTo(defaultShip))
    }

    @Test
    @Throws(Exception::class)
    fun writeTwoShipsAndReadInListInOrder() = runBlocking {
//        withContext(Dispatchers.IO) {
            shipsDao.insertAll(defaultShip)
            shipsDao.insert(bookmarkedShip)
//        }
        Log.d("Test", "All ships: " + shipsDao.getAllShips())
        assertThat(2, equalTo(shipsDao.getShipEntityCount()))
        val shipItem = shipsDao.getShipsInOrderOfBookmarks()
        assertThat(shipItem.first().shipName, equalTo(bookmarkedShip.shipName))
    }

    @Test
    @Throws(Exception::class)
    fun writeShipAndReadListAndDelete() = runBlocking {
        shipsDao.insert(defaultShip)
        assertThat(1, equalTo(shipsDao.getShipEntityCount()))
        val shipItem = shipsDao.findById(1)
        defaultShip.shipId = 1 // As Insert method with determine Zero as unset
        assertThat(shipItem, equalTo(defaultShip))
        shipsDao.deleteShipEntity(defaultShip)
        assertThat(0, equalTo(shipsDao.getShipEntityCount()))
    }

    companion object {
        val TAG: String = EntityReadWriteTest::class.java.simpleName
    }
}
