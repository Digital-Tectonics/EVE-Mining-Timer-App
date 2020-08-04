/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.SettingsControlFragment
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import kotlinx.android.synthetic.main.fragment_settings.*

/**
 * SettingsFragment
 *
 * @author Daniel Randall on 10/27/18.
 */
class SettingsFragment : Fragment() {
    companion object {
        val TAG: String = SettingsFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_settings
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceStaste: Bundle?): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Settings for Preferences
        val ftBaseFragment = activity?.fragmentManager?.beginTransaction() // Begin the transaction
        ftBaseFragment?.add(R.id.settingsContainer, SettingsControlFragment())?.commit()

        btnReset.setOnClickListener{
            fullClearAppData()
        }

        tvVersionName.text = context?.let { PrefUtil.getVersionName(it) }
    }

    /**
     * Clears SharedPreferences and restarts the app
     */
    @SuppressLint("ApplySharedPref")
    private fun fullClearAppData() {
        val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
        editor.clear().commit()
        val intent = Intent(context, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        AnalyticsUtil.sendEvent("SettingOptionReset")

        Runtime.getRuntime().exit(0)
    }
}
