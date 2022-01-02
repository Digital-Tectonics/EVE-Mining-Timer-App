/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.interfaces

/**
 * OnBackPressedHandler
 *
 * Reference: https://stackoverflow.com/questions/5448653/how-to-implement-onbackpressed-in-fragments
 *
 * @author Daniel Randall on 8/10/2019
 */
interface OnBackPressedHandler {
    fun onBackPressed(): Boolean
}