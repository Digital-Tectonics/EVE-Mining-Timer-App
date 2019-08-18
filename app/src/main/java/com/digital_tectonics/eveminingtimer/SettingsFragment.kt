package com.digital_tectonics.eveminingtimer

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent
import kotlinx.android.synthetic.main.fragment_settings.*
import com.digital_tectonics.eveminingtimer.util.PrefUtil

/**
 * SettingsFragment
 *
 * @author Daniel Randall on 10/27/18.
 */
class SettingsFragment : Fragment() {
    companion object {
        val TAG: String = SettingsFragment::class.java.simpleName
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceStaste: Bundle?): View? {
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(R.string.action_settings)
        }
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
        if (!BuildConfig.DEBUG) {
            Answers.getInstance().logCustom(CustomEvent("SettingOption")
                    .putCustomAttribute("Clicked", "Reset"))
        }

        Runtime.getRuntime().exit(0)
    }
}