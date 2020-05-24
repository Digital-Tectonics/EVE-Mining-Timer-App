/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.os.Bundle
import android.preference.PreferenceFragment

/**
 * SettingsControlFragment
 *
 * @author Daniel Randall on 3/9/2019
 */
class SettingsControlFragment : PreferenceFragment() {
    companion object {
        private val TAG = SettingsControlFragment::class.java.simpleName
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        val newThemeWrapped = ContextThemeWrapper(activity, R.style.PreferenceSettings)
//        activity.layoutInflater.cloneInContext(newThemeWrapped)
        addPreferencesFromResource(R.xml.timer_settings)
    }
}
