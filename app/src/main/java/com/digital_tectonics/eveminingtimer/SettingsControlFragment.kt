package com.digital_tectonics.eveminingtimer

import android.os.Bundle
import android.preference.PreferenceFragment
import android.view.ContextThemeWrapper

/**
 * SettingsControlFragment
 *
 * @author Daniel Randall on 3/9/2019
 */
class SettingsControlFragment : PreferenceFragment() {
    private val TAG = SettingsControlFragment::class.java.simpleName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        val newThemeWrapped = ContextThemeWrapper(activity, R.style.PreferenceSettings)
//        activity.layoutInflater.cloneInContext(newThemeWrapped)
        addPreferencesFromResource(R.xml.timer_settings)
    }
}