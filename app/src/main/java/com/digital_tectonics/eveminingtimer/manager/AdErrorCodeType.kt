/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.manager

/**
 * AdErrorCodeType
 *
 * @see https://developers.google.com/android/reference/com/google/android/gms/ads/AdRequest#ERROR_CODE_NO_FILL
 *
 * @author Daniel Randall on 2/9/2020
 */
enum class AdErrorCodeType(val codeIndex: Int, val displayText: String) {
    ERROR_CODE_INTERNAL_ERROR(0, "INTERNAL_ERROR"),
    ERROR_CODE_INVALID_REQUEST(1, "INVALID_REQUEST"),
    ERROR_CODE_NETWORK_ERROR(2, "NETWORK_ERROR"),
    ERROR_CODE_NO_FILL(3, "NO_FILL");

    companion object {
        val TAG: String = AdErrorCodeType::class.java.simpleName

        @JvmStatic
        fun from(findValue: Int): AdErrorCodeType {
            return values().find { it.codeIndex == findValue } ?: ERROR_CODE_NO_FILL
        }
    }
}
