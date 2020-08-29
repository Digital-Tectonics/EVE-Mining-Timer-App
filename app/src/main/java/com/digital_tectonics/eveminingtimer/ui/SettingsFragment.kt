/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.SettingsControlFragment
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil

/**
 * SettingsFragment
 *
 * @author Daniel Randall on 10/27/18.
 */
class SettingsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceStaste: Bundle?): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        val view = inflater.inflate(R.layout.fragment_settings, container, false)
        val languageSelectionButton = view.findViewById<Button>(R.id.languageSelectionButton)
        val resetButton = view.findViewById<Button>(R.id.btnReset)
        val versionLabel = view.findViewById<TextView>(R.id.tvVersionName)
        languageSelectionButton.setOnClickListener {
            val languageOptions =
                    resources.getStringArray(R.array.language_options_array)
            AlertDialog.Builder(context)
                    .setTitle(getString(R.string.select_language))
                    .setSingleChoiceItems(
                            languageOptions,
                            0
                    ) { dialogInterface, i ->
                        PrefUtil.setLanguageSelection(it.context, i)
                        (activity as MainActivity).setDisplayLocal(i)
                        AnalyticsUtil.sendEvent("$LANGUAGE-$i")
                        dialogInterface.dismiss()
                    }
                    .setNegativeButton(getString(R.string.dialog_cancel), null)
                    .show()
        }

        resetButton.setOnClickListener {
            fullClearAppData()
        }
        versionLabel.text = context?.let { PrefUtil.getVersionName(it) }

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Settings for Preferences
        // As changing the Language cause the Activity to restart the state is saved
        // Prevent adding the fragment twice
        if (savedInstanceState == null) {
            val ftBaseFragment = activity?.fragmentManager?.beginTransaction()
            ftBaseFragment?.add(R.id.settingsContainer, SettingsControlFragment())?.commit()
        }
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

    companion object {
        val TAG: String = SettingsFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_settings
        const val LANGUAGE = "Language"
    }
}
