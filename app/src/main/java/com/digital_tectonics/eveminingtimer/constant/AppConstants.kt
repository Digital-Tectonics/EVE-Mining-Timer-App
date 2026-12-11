/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.constant

/**
 * AppConstants
 *
 * @author Daniel Randall on 5/10/2019
 */

const val APP_PACKAGE = "com.digital_tectonics.eveminingtimer"
const val APP_STORE_URL = "https://play.google.com/store/apps/details?id=$APP_PACKAGE"
const val YOUTUBE_URL = "https://www.youtube.com/channel/UCe12XWN_kQ3v9eje-GJHYmQ"
const val GITHUB_URL = "https://github.com/Digital-Tectonics/EVE-Mining-Timer-App"
const val DISCORD_INVITE_URL = "https://discordapp.com/invite/tnvEKnS"
const val MARKET_BASE_URL = "https://market.fuzzwork.co.uk/aggregates/"

// Times
const val ONE_SECOND: Long = 1_000L
const val ONE_MINUTES: Long = 60 * ONE_SECOND
const val FIVE_MINUTES: Long = ONE_SECOND * 300
const val ONE_HOUR: Long = ONE_SECOND * 3600
// An ice belt comes back this long after it was mined out
const val ICE_BELT_RESPAWN_TIME: Long = 6 * ONE_HOUR
const val TIME_INTERVAL: Long = ONE_SECOND

// Ship Data
const val MAX_MINING_LASERS = 8
// The slowest is the Ice Mining Laser I at 360 seconds
const val MAX_MINING_LASER_CYCLE_TIME = 400_000L
const val MIN_MINING_LASER_CYCLE_TIME = 2_000L
const val MIN_MINING_LASER_YIELD = 10
const val MAX_CARGO_HOLD_VOLUME = 2_100_000
const val MIN_CARGO_HOLD_VOLUME = 10
const val MAX_DRONES = 5

// Ads
const val ADS_SHOWN = "adsDisplayed"
const val AD_PAUSE = "AdPause"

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
