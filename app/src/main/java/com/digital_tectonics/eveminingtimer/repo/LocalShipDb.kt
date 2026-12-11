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
import com.digital_tectonics.eveminingtimer.data.EVEShipType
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
    version = 3,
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
        EVEShipType.entries.forEach { shipDao.insert(it.toShipEntity()) }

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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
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
