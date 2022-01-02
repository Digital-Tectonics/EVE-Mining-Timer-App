/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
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
