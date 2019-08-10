package com.digital_tectonics.eveminingtimer.interfaces

import com.digital_tectonics.eveminingtimer.model.MiningObject

/**
 * IRowClickListener
 *
 * @author Daniel Randall on 4/5/2019
 */
interface IRowClickListener {
    fun selectedRow(objectType: MiningObject)
}