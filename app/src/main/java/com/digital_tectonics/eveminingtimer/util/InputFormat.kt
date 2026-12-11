/*
 * Copyright (C) 2026 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import java.math.BigDecimal
import kotlin.math.roundToLong

/**
 * Converts between stored values and the text in the Setup inputs, without losing the decimals
 */
object InputFormat {
    private const val MILLISECOND_DECIMALS = 3

    /**
     * [Long] values are milliseconds and are displayed as seconds
     */
    fun toDisplay(value: Any): String = when (value) {
        is Long -> plain(BigDecimal.valueOf(value, MILLISECOND_DECIMALS))
        is Float -> plain(BigDecimal(value.toString()))
        is Double -> plain(BigDecimal(value.toString()))
        else -> value.toString()
    }

    /**
     * Some notation systems use a comma for the decimals
     */
    fun toDouble(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

    fun secondsToMilliseconds(text: String): Long? = toDouble(text)?.let { (it * 1000).roundToLong() }

    private fun plain(value: BigDecimal): String = if (value.signum() == 0) {
        "0"
    } else {
        value.stripTrailingZeros().toPlainString()
    }
}
