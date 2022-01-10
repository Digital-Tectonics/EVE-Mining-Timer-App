/*
 * Copyright (C) 2022 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.adcontrol

/**
 * AdConstants
 *
 * @author Daniel Randall on 2022-01-09.
 */

// Times
const val ONE_SECOND: Long = 1_000L
const val TIME_INTERVAL: Long = ONE_SECOND

// Ads
const val ADS_SHOWN = "adsDisplayed"
const val AD_PAUSE = "AdPause"
const val AD_INTERVAL_DEFAULT = 30 * ONE_SECOND

const val AD_VIEW = "AdView"
const val ADMOB_AD = "AdMobAd"
const val APPLOVIN_AD = "AppLovinAd"
const val BANNER_HEIGHT_PHONE = 50
const val BANNER_HEIGHT_TABLET = 90

const val BANNER_AD = "BannerAd"
const val REWARD_AD = "RewardAd"

/* TypeAlias */
typealias AnalyticsEvent = (eventName: String, attrName: String, attrData: String) -> Unit
