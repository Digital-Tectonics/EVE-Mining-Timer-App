/**
 * Copyright (C) 2021 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.billing

/**
 * SkuState
 *
 * @author Daniel Randall on 12/19/2021
 */
enum class SkuState {
    SKU_STATE_UNPURCHASED,
    SKU_STATE_PENDING,
    SKU_STATE_PURCHASED,
    SKU_STATE_PURCHASED_AND_ACKNOWLEDGED,
    ;
}
