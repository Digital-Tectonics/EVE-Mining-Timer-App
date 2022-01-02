/*
 * Copyright (C) 2021 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.about.data

import android.graphics.drawable.Drawable

private const val ONE = "1.0"

/**
 * AboutData
 *
 * @author Daniel Randall on 2021-12-10.
 */
data class AboutData(
    val appIcon: Drawable? = null,
    val companyName: String = "",
    val urlCompany: String = "",
    val version: String = ONE,
    val urlPlayStore: String = "",
    val urlYouTube: String = "",
    val urlGitHub: String = "",
)
