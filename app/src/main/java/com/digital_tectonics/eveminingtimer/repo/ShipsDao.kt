/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.repo

import androidx.room.*

/**
 * ShipsDao
 *
 * @author Daniel Randall on 3/7/2020
 */
@Dao
interface ShipsDao {
     /**
     * Gets the total number of entities in the "ship_data" table
     */
    @Query("SELECT COUNT() FROM $SHIPS_TABLE")
    suspend fun getShipEntityCount(): Int

    @Query("SELECT * FROM $SHIPS_TABLE")
    suspend fun getAllShips(): List<ShipEntity>

    /**
     * Get all ships in the "ship_data" table, in order of [isBookmarked]
     */
    @Query("SELECT * FROM $SHIPS_TABLE ORDER BY isBookmarked DESC")
    suspend fun getShipsInOrderOfBookmarks(): List<ShipEntity>

    @Query("SELECT * FROM $SHIPS_TABLE WHERE shipId LIKE :shipId")
    suspend fun findById(shipId: Int): ShipEntity

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(ship: ShipEntity)

    @Insert
    suspend fun insertAll(vararg ship: ShipEntity)

    @Query("UPDATE SHIP_DATA SET isBookmarked = :bookmarkState WHERE shipId LIKE :shipId")
    suspend fun updateShipById(shipId: Int, bookmarkState: Boolean)

    @Update
    suspend fun updateShip(vararg ship: ShipEntity)

    @Delete
    suspend fun deleteShipEntity(ship: ShipEntity)

    @Query("DELETE FROM $SHIPS_TABLE")
    suspend fun deleteAll()

    companion object {
        val TAG: String = ShipsDao::class.java.simpleName

        const val SHIPS_TABLE = "ship_data"
    }
}
