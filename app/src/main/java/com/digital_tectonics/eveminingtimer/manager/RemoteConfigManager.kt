/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.manager

import android.app.Activity
import android.util.Log
import com.digital_tectonics.eveminingtimer.BuildConfig
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.remote_config.FirebaseKey
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil.Companion.sendEvent
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import org.json.JSONObject
import java.util.*

/**
 * RemoteConfigManager
 *
 * @author Daniel Randall on 11/7/18.
 */
object RemoteConfigManager {
    private val TAG = RemoteConfigManager::class.java.simpleName

    private const val fetchDelayMilliseconds = 10_000L
    // this is the default that Firebase uses
    private var fetchTimeout = 43_200L

    /**
     * This is the most flexible way to transfer the data of the RemoteConfig
     *
     * @return  remoteConfigFirebase as a whole
     */
    private var remoteConfigFirebase: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
    private var success = false

    /**
     * Fetch the RemoteConfig file from Firebase
     * Notes: cacheExpirationSeconds is set to cacheExpiration here, indicating the next fetch request
     * will use fetch data from the Remote Config service, rather than cached parameter values,
     * if cached parameter values are more than cacheExpiration seconds old.
     *
     * @param activity  Firebase RemoteConfig needs an active Activity
     */
    fun fetchRemoteConfigData(activity: Activity?) {
        activity?.run {
            if (BuildConfig.DEBUG) {
                fetchTimeout = fetchDelayMilliseconds
            }
            val configSettings: FirebaseRemoteConfigSettings = FirebaseRemoteConfigSettings.Builder()
                    .setMinimumFetchIntervalInSeconds(fetchTimeout).build()

            remoteConfigFirebase.setConfigSettingsAsync(configSettings)
            remoteConfigFirebase.setDefaultsAsync(R.xml.remote_config_defaults)
            remoteConfigFirebase.fetch(fetchTimeout).addOnCompleteListener(this) { task ->
                if (task.isSuccessful) { // After config data is successfully fetched, it must be activated before
// newly fetched values are returned.
                    remoteConfigFirebase.activate().addOnCompleteListener {
                        success = it.result
                        Log.d(TAG, "Was Success: $success")
                    }
                    sendEvent("RemoteConfigSuccess")
                } else {
                    sendEvent("RemoteConfigFailed")
                }
            }
        }
    }

    /**
     * Due to Firebase RemoteConfig not providing a function for getInt() we created one here
     * @param key   String from the Firebase RemoteConfig
     * @param defaultValue  To prevent a hardcoded default value this asks for a NonNull value
     * @return  int
     * @exception  NumberFormatException if the build is DEBUG and the `String`
     * does not contain a parsable `int`.
     */
    @Throws(NumberFormatException::class)
    fun getInt(key: String?, defaultValue: Int): Int {
        key?.run {
            val value = remoteConfigFirebase.getString(this)
            if (value.isNotEmpty()) {
                Log.d(TAG, value)
                return try {
                    value.toInt()
                } catch (error: NumberFormatException) {
                    if (BuildConfig.DEBUG) {
                        throw NumberFormatException(error.message)
                    } else {
                        defaultValue
                    }
                }
            }
        }

        return defaultValue
    }

    /**
     * Get the List based off the provided key
     *
     * @param remoteConfigKey [String]
     * @return  [List<String>]
     */
    fun getList(remoteConfigKey: String): List<String> {
        val list: MutableList<String> = ArrayList()
        val remoteValue = remoteConfigFirebase.getString(remoteConfigKey)
        if (remoteValue.isNotEmpty()) {
            val values = remoteValue.split("[,]").toTypedArray()
            for (value in values) {
                if (value.trim { it <= ' ' }.isNotEmpty()) {
                    list.add(value.trim { it <= ' ' })
                }
            }
        }

        return list
    }

    /**
     * Get the Boolean based off the provided key
     *
     * @param remoteConfigKey [String]
     * @return [Boolean]
     */
    fun getBoolean(remoteConfigKey: String): Boolean {
        return remoteConfigFirebase.getBoolean(remoteConfigKey)
    }

    /**
     * Get the String based off the provided key
     *
     * @param remoteConfigKey [String]
     * @return [String]
     */
    fun getString(remoteConfigKey: String): String {
        return remoteConfigFirebase.getString(remoteConfigKey)
    }

    /**
     * TODO: Move this out of this class
     */
    fun getWhatsNewData(): Pair<Int, List<String>> {
        val whatsNewObject = remoteConfigFirebase.getString(FirebaseKey.WHATS_NEW)
        Log.d(TAG, "Whats New: $whatsNewObject")
        return if (whatsNewObject != null && whatsNewObject.isNotEmpty()) {
            val textCollection: MutableList<String> = mutableListOf()
            try {
                val info = JSONObject(whatsNewObject)
                val text = info.getJSONArray("text")
                text?.let {
                    for (i in 0 until it.length()) {
                        textCollection.add(i, it.getString(i))
                    }
                }
                Pair(info.getInt("version"), textCollection)
            } catch (e: Exception) {
                Log.d(TAG, "Still Text")
                textCollection.add(0, "Bug Fixes")
            }
            Pair(1, textCollection)
        } else {
            Pair(1, mutableListOf("Bug Fixes"))
        }
    }
}
