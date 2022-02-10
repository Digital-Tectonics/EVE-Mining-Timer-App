/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.repo

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kotlinx.coroutines.CoroutineScope

/**
 * LocalShipDb
 *
 * @author Daniel Randall on 3/7/2020
 */
internal const val DATABASE_NAME = "mining.db"

@Database(
    entities = [
        ShipEntity::class
    ],
    version = 2,
//    exportSchema = false,
//    autoMigrations = [
//        AutoMigration(from = 1, to = 2)
//    ],
)
@TypeConverters(ShipDataConverter::class)
abstract class LocalShipDb : RoomDatabase() {
    abstract fun shipDao(): ShipsDao

    suspend fun populateDB() {
        val shipDao = shipDao()
        // Delete all content here.
        shipDao.deleteAll()

        // Add default Ships
        shipDao.insert(
            ShipEntity(
                itemId = 32880,
                shipName = "Venture",
                hullType = "Venture",
                laserCount = 2,
                isIceMining = false,
                laserYieldVolume = 40,
                laserCycleTime = 60000,
                cargoHoldVolume = 5000,
                isDroneMining = false,
                canDelete = false
            )
        )
        shipDao.insert(
            ShipEntity(
                itemId = 17480,
                shipName = "Procurer",
                hullType = "Procurer",
                laserCount = 2,
                isIceMining = true,
                laserYieldVolume = 1000,
                laserCycleTime = 60000,
                cargoHoldVolume = 16_500,
                isDroneMining = false,
                canDelete = false
            )
        )
        shipDao.insert(
            ShipEntity(
                itemId = 17478,
                shipName = "Retriever",
                hullType = "Retriever",
                laserCount = 2,
                isIceMining = true,
                laserYieldVolume = 1000,
                laserCycleTime = 60000,
                cargoHoldVolume = 27_500,
                isDroneMining = false,
                canDelete = false
            )
        )

        shipDao.insert(
            ShipEntity(
                itemId = 17476,
                shipName = "Covetor",
                hullType = "Covetor",
                laserCount = 2,
                isIceMining = true,
                laserYieldVolume = 1000,
                laserCycleTime = 60000,
                cargoHoldVolume = 9_000,
                isDroneMining = false,
                canDelete = false
            )
        )

        shipDao.insert(
            ShipEntity(
                itemId = 22546,
                shipName = "Skiff",
                hullType = "Skiff",
                techLevel = 2,
                laserCount = 2,
                isIceMining = true,
                laserYieldVolume = 1000,
                laserCycleTime = 60000,
                cargoHoldVolume = 18_500,
                isDroneMining = false,
                canDelete = false
            )
        )

        shipDao.insert(
            ShipEntity(
                itemId = 22544,
                shipName = "Hulk",
                hullType = "Hulk",
                techLevel = 2,
                laserCount = 2,
                isIceMining = true,
                laserYieldVolume = 1000,
                laserCycleTime = 60000,
                cargoHoldVolume = 11_500,
                isDroneMining = false,
                canDelete = false
            )
        )

        shipDao.insert(
            ShipEntity(
                itemId = 22548,
                shipName = "Mackinaw",
                hullType = "Mackinaw",
                techLevel = 2,
                laserCount = 2,
                isIceMining = true,
                laserYieldVolume = 1000,
                laserCycleTime = 60000,
                cargoHoldVolume = 31_500,
                isDroneMining = false,
                canDelete = false
            )
        )

        shipDao.insert(
            ShipEntity(
                itemId = 42244,
                shipName = "Porpoise",
                hullType = "Porpoise",
                laserCount = 0,
                isIceMining = false,
                laserYieldVolume = 0,
                laserCycleTime = 0,
                cargoHoldVolume = 50000,
                isDroneMining = true,
                droneCount = 5,
                droneCycleTime = 33000,
                droneYieldSize = 60f,
                droneSpeed = 500,
                droneMiningOnly = true,
                canDelete = false
            )
        )

        shipDao.insert(
            ShipEntity(
                itemId = 28606,
                shipName = "Orca",
                hullType = "Orca",
                laserCount = 0,
                isIceMining = false,
                laserYieldVolume = 0,
                laserCycleTime = 0,
                cargoHoldVolume = 150000,
                isDroneMining = true,
                droneCount = 5,
                droneCycleTime = 33000,
                droneYieldSize = 60f,
                droneSpeed = 500,
                droneMiningOnly = true,
                canDelete = false
            )
        )
        shipDao.insert(
            ShipEntity(
                itemId = 37135,
                shipName = "Endurance",
                hullType = "Endurance",
                techLevel = 2,
                laserCount = 1,
                isIceMining = false,
                laserYieldVolume = 40,
                laserCycleTime = 60000,
                cargoHoldVolume = 15000,
                isDroneMining = false,
                canDelete = false
            )
        )
        shipDao.insert(
            ShipEntity(
                itemId = 33697,
                shipName = "Prospect",
                hullType = "Prospect",
                techLevel = 2,
                laserCount = 2,
                isIceMining = false,
                laserYieldVolume = 40,
                laserCycleTime = 60000,
                cargoHoldVolume = 10000,
                isDroneMining = false,
                canDelete = false
            )
        )

        Log.d("Test", shipDao.toString())
    }

    companion object {
        val TAG: String = LocalShipDb::class.java.simpleName

        @Volatile
        private var INSTANCE: LocalShipDb? = null

        fun getDatabase(context: Context): LocalShipDb {
            return getDatabase(context, null)
        }

        fun getDatabase(context: Context, scope: CoroutineScope?): LocalShipDb {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LocalShipDb::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
//                        .addCallback(ShipsDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                // return instance
                instance
            }
        }

//        fun getInstance(context: Context) =
//                INSTANCE ?: synchronized(this) {
//                    INSTANCE ?: buildDatabase(context.applicationContext).also {
//                        INSTANCE = it
//                    }
//                }
//
//        private fun buildDatabase(context: Context) = Room.databaseBuilder(context,
//                LocalShipDb::class.java, DATABASE_NAME)
//                .build()
    }
}
