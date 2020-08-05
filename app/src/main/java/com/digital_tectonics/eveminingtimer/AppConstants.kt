/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

/**
 * AppConstants
 *
 * @author Daniel Randall on 5/10/2019
 */
class AppConstants {
    companion object {
        private val TAG: String = AppConstants::class.java.simpleName

        const val PACKAGE = "com.digital_tectonics.eveminingtimer"
        const val APP_STORE_URL = "https://play.google.com/store/apps/details?id=$PACKAGE"
        const val YOUTUBE_URL = "https://www.youtube.com/channel/UCe12XWN_kQ3v9eje-GJHYmQ"
        const val GITHUB_URL = "https://github.com/Digital-Tectonics/EVE-Mining-Timer-App"
        const val MARKET_BASE_URL = "https://market.fuzzwork.co.uk/aggregates/"

        // Times
        const val ONE_SECOND: Long = 1000L
        const val FIVE_MINUTES: Long = ONE_SECOND * 300
        const val ONE_HOUR: Long = ONE_SECOND * 3600
        const val TIME_INTERVAL: Long = ONE_SECOND

        // Ship Data
        const val MAX_MINING_LASERS = 8
        const val MAX_MINING_LASER_CYCLE_TIME = 200000L
        const val MIN_MINING_LASER_CYCLE_TIME = 2000L
        const val MIN_MINING_LASER_YIELD = 10
        const val MAX_CARGO_HOLD_VOLUME = 2100000
        const val MIN_CARGO_HOLD_VOLUME = 10
        const val MAX_DRONES = 5

        // Extra Tags
        const val TWITCH = "TWITCH"
        const val DISCORD = "DISCORD"

        // Ads
        const val ADS_SHOWN = "adsDisplayed"
        const val AD_PAUSE = "AdPause"
        const val AD_INTERVAL = 30 * ONE_SECOND

        // Notification
        const val ACTION_START = "action_start"
        const val ACTION_STOP = "action_stop"
        const val ACTION_PAUSE = "action_pause"
        const val ACTION_EMPTY = "action_empty_cargohold"

        // Errors
        const val INVALID_ACTIVITY = "Invalid Activity"

        /*
        ldpi (low) ~120dpi
        mdpi (medium) ~160dpi
        hdpi (high) ~240dpi
        xhdpi (extra-high) ~320dpi
        xxhdpi (extra-extra-high) ~480dpi
        xxxhdpi (extra-extra-extra-high) ~640dpi
         */
    }
}
