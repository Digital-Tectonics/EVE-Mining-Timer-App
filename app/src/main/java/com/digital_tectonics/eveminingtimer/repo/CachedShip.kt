/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.repo

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.ShipData

/**
 * CachedShip
 *
 * @author Daniel Randall on 3/7/2020
 */
@Entity(tableName = "purchase_table")
@TypeConverters(ShipDataConverter::class)
class CachedShip(val data: ShipData) {
    @PrimaryKey(autoGenerate = true)
    var id: Int = 1

}

class ShipDataConverter {
    @TypeConverter
    fun toString(shipData: ShipData): String = "ShipData.shipItemId"

    @TypeConverter
    fun toShipData(ship: ShipEntity): ShipData {
        val droneData = if (ship.isDroneMining && ship.droneCycleTime != null &&
                ship.droneYieldSize != null && ship.droneSpeed != null) {
            DroneData(ship.droneCycleTime!!, ship.droneYieldSize!!, ship.droneSpeed!!)
        } else {
            null
        }

        return ShipData(ship.itemId, ship.shipName, ship.laserCount,
                ship.isIceMining, ship.laserYieldVolume, ship.laserCycleTime,
                ship.cargoHoldVolume, ship.isDroneMining, ship.droneCount,
                droneData)
    }
}
