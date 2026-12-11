/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.preference.*
import com.digital_tectonics.eveminingtimer.ui.SupportFragment
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil

/**
 * SettingsControlFragment
 *
 * @author Daniel Randall on 3/9/2019
 */
class SettingsControlFragment : PreferenceFragmentCompat(), Preference.OnPreferenceChangeListener {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        // Load the preferences from an XML resource
        setPreferencesFromResource(R.xml.timer_settings, rootKey)

        val versionPrefDisplay = findPreference<PreferenceCategory>(VERSION)
        versionPrefDisplay?.summary = PrefUtil.getVersionName(requireContext())
        bindPreferenceSummaryToValue(findPreference(PrefUtil.LANGUAGE_CODE))
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        view.setBackgroundColor(resources.getColor(R.color.white))
    }

    override fun onPreferenceChange(preference: Preference, value: Any?): Boolean {
        val stringValue = value.toString()

        if (preference is ListPreference) {
            val prefIndex = preference.findIndexOfValue(stringValue)
            Log.d(TAG, "Value: $stringValue, Pref: ${preference.key}")
            if (prefIndex >= 0) {
                preference.setSummary(preference.entries[prefIndex])
            }
            when (preference.key) {
                PrefUtil.LANGUAGE_CODE -> {
                    (activity as MainActivity).setDisplayLocal(stringValue)
                }
            }
        } else {
            preference.summary = stringValue
        }
        return true
    }

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        return when (preference.key) {
            RESET -> {
                fullClearAppData()
                true
            }
            else -> {
                super.onPreferenceTreeClick(preference)
            }
        }
    }

    private fun bindPreferenceSummaryToValue(preference: Preference?) {
        preference ?: return
        preference.onPreferenceChangeListener = this

        onPreferenceChange(
                preference,
                PreferenceManager
                        .getDefaultSharedPreferences(preference.context)
                        .getString(preference.key, "")
        )
    }

    /**
     * Clears SharedPreferences and restarts the app
     */
    @SuppressLint("ApplySharedPref")
    private fun fullClearAppData() {
        val editor = android.preference.PreferenceManager.getDefaultSharedPreferences(context).edit()
        editor.clear().commit()
        val intent = Intent(context, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        AnalyticsUtil.sendEvent("SettingOptionReset")

        Runtime.getRuntime().exit(0)
    }

    companion object {
        private val TAG = SettingsControlFragment::class.java.simpleName
        private val TITLE: Int = R.string.action_settings
        const val RESET = "RESET"
        const val VERSION = "VERSION"
    }
}
