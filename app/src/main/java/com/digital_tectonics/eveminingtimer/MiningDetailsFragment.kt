package com.digital_tectonics.eveminingtimer

import android.os.Bundle
import androidx.preference.PreferenceFragmentCompat
import android.util.Log

/**
 * MiningDetailsFragment
 *
 * @author Daniel Randall on 6/16/18.
 */
class MiningDetailsFragment : PreferenceFragmentCompat() {
    private val TAG: String = MiningDetailsFragment::class.java.simpleName

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        Log.d(TAG, "Creating")
        addPreferencesFromResource(R.xml.preferences)
    }
}