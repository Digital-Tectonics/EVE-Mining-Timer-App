/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager
import android.text.format.DateUtils
import android.util.Log
import com.digital_tectonics.eveminingtimer.constant.ADS_SHOWN
import com.digital_tectonics.eveminingtimer.constant.AD_PAUSE
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.manager.RemoteConfigManager
import com.digital_tectonics.eveminingtimer.model.DroneData
import com.digital_tectonics.eveminingtimer.model.IceBeltTimer
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.google.gson.Gson

/**
 * PrefUtil
 *
 * @author Daniel Randall on 6/14/18.
 */
class PrefUtil {
    companion object {
        private val TAG: String = PrefUtil::class.java.simpleName
        const val USER_APP_USES = "USER_APP_USES"
        const val APP_RATING_PROMPT_DATE = "APP_RATING_PROMPT_DATE"
        const val APP_RATED_DATE = "APP_RATED_DATE"
        const val WHATS_NEW_PROMPT_VERSION = "WHATS_NEW_PROMPT_VERSION"
        const val EXACT_ALARM_PROMPTED = "EXACT_ALARM_PROMPTED"
        const val APP_ENTITLEMENTS = "APP_ENTITLEMENTS"
        private const val TIMER_STATE_ID = "com.digital_tectonics.eveminingtimer.timer_state"
        private const val SECONDS_REMAINING_ID =
            "com.digital_tectonics.eveminingtimer.seconds_remaining"
        private const val PREVIOUS_TIMER_LENGTH_SECONDS_ID =
            "com.digital_tectonics.eveminingtimer.previous_timer_length_seconds"
        private const val TIMER_FINISHES_SECONDS_ID =
            "com.digital_tectonics.eveminingtimer.timer_finishes_seconds"

        // Version
        fun getVersionName(context: Context): String {
            return try {
                val manager = context.packageManager
                val info = manager.getPackageInfo(context.packageName, 0)
                val version = info.versionName
                context.getString(com.digital_tectonics.about.R.string.about_version, version)
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }

        const val STORED_SHIP = "STORED_SHIP"
        const val STORED_SHIPS = "STORED_SHIPS"

        // Ship Values
        const val CURRENT_SHIP_INDEX = "CURRENT_SHIP_INDEX"
        const val ITEM_ID = "ITEM_ID"
        const val SHIP_NAME = "SHIP_NAME"
        const val ICE_MINING = "ICE_MINING"

        // Calc Values
        const val CARGO_HOLD_VOLUME = "CARGO_HOLD_VOLUME"
        const val LASER_MINING = "LASER_MINING"
        const val DRONE_MINING = "DRONE_MINING"
        const val DRONE_COUNT = "DRONE_COUNT"
        const val MINING_TARGET_DATA = "MINING_TARGET_DATA"
        const val DRONE_DATA = "DRONE_DATA"
        const val LASER_COUNT = "LASER_COUNT"
        const val LASER_YIELD_VOLUME = "LASER_YIELD_VOLUME"
        const val LASER_CYCLE_TIME = "LASER_CYCLE_TIME"
        const val CARGO_HOLD_USAGE = "CARGO_HOLD_USAGE"

        // Timed States
        const val DOCK_INSTRUCTION_TEXT = "DOCK_INSTRUCTION_TEXT"
        const val ICE_BELT_TIMERS = "ICE_BELT_TIMERS"

        // Settings
        const val MINING_TARGET_CAPACITY_CHECK = "MINING_TARGET_CAPACITY_CHECK"
        const val CARGO_RESET_ON_STOP = "CARGO_RESET_ON_STOP"
        const val ALERT_ON_CYCLE = "ALERT_ON_CYCLE"
        const val INSTRUCTION_TEXT = "INSTRUCTION_TEXT"
        const val LANGUAGE_CODE = "LANGUAGE_CODE"
        const val DOCK_COLUMN_COUNT = "DOCK_COLUMN_COUNT"

        fun getUserAppUses(context: Context): Int {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            return preferences.getInt(USER_APP_USES, 0)
        }

        fun setUserAppUses(context: Context) {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            val editor = preferences.edit()
            editor.putInt(USER_APP_USES, preferences.getInt(USER_APP_USES, 0) + 1)
            editor.apply()
        }

        /**
         * Checks if the User was prompted for a Rating today
         * @return [Boolean]
         */
        fun didPromptUserForRatingToday(context: Context): Boolean {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            val latestPrompt = preferences.getString(APP_RATING_PROMPT_DATE, "") ?: ""
            val latestRating = preferences.getString(APP_RATED_DATE, "") ?: ""
            // Allow the Review to be shown once per week
            // if User hasn't been prompted, prompt was more than a week ago and not rated, or rated more than 5 weeks ago
            return !(latestPrompt.isEmpty() || (System.currentTimeMillis() - java.lang.Long.parseLong(
                latestPrompt
            ) > DateUtils.WEEK_IN_MILLIS && latestRating.isEmpty())
                || (System.currentTimeMillis() - java.lang.Long.parseLong(latestPrompt) > (DateUtils.WEEK_IN_MILLIS * 5) && latestRating.isNotEmpty()))
        }

        fun setAppRatingPromptDate(context: Context, date: String) {
            getSharedPreferencesEditor(context)
                ?.putString(APP_RATING_PROMPT_DATE, date)?.apply()
        }

        fun setAppRatedDate(context: Context, date: String) {
            getSharedPreferencesEditor(context)
                ?.putString(APP_RATED_DATE, date)?.apply()
        }

        fun setAppEntitlements(context: Context, isEntitled: Boolean) {
            getSharedPreferencesEditor(context)
                ?.putBoolean(APP_ENTITLEMENTS, isEntitled)?.apply()
        }

        fun getAppEntitlements(context: Context) : Boolean {
            return getSharedPreferences(context)?.getBoolean(APP_ENTITLEMENTS, false) ?: false
        }

        /**
         * The user is only asked to allow exact alarms once
         */
        fun didPromptForExactAlarms(context: Context): Boolean {
            return getSharedPreferences(context)?.getBoolean(EXACT_ALARM_PROMPTED, false) ?: false
        }

        fun setPromptedForExactAlarms(context: Context) {
            getSharedPreferencesEditor(context)?.putBoolean(EXACT_ALARM_PROMPTED, true)?.apply()
        }

        /**
         * Checks if the User was prompted for a What's New for this version
         * @param context [Context]
         * @return [Boolean]
         */
        fun didPromptUserWithWhatsNew(context: Context): Boolean {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            val latestPrompt = preferences.getInt(WHATS_NEW_PROMPT_VERSION, 0)
            return RemoteConfigManager.getWhatsNewData().first > latestPrompt
        }

        /**
         * Sets the version of the app for the prompted What's New data
         * @param context [Context]
         * @param version [Int]
         */
        fun setWhatsNewPromptVersion(context: Context, version: Int) {
            getSharedPreferencesEditor(context)
                ?.putInt(WHATS_NEW_PROMPT_VERSION, version)?.apply()
        }

        /* Ads Based Methods */

        /**
         * Get the Time (ms) that the pause in Ads being displayed ends
         * @param context [Context]
         * @return [Long]
         */
        fun getAdDisplayPauseDateTime(context: Context): Long {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            return preferences.getLong(AD_PAUSE, 0)
        }

        /**
         * Set the Ad Display Pause DateTime
         * @param context [Context]
         * @param dateTime [Long]
         */
        fun setAdDisplayPauseDateTime(context: Context, dateTime: Long) {
            getSharedPreferencesEditor(context)
                ?.putLong(AD_PAUSE, dateTime)?.apply()
        }

        /**
         * Get Ad Display State i.e. if Ads should be shown or not
         * @param context [Context]
         * @return [Boolean]
         */
        fun getAdDisplayState(context: Context): Boolean {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            return preferences.getBoolean(ADS_SHOWN, true)
        }

        /**
         * State if Ads should be displayed to the user
         * @param context [Context]
         * @param areAdsToBeShown [Boolean]
         */
        fun setAdDisplayState(context: Context, areAdsToBeShown: Boolean) {
            getSharedPreferencesEditor(context)
                ?.putBoolean(ADS_SHOWN, areAdsToBeShown)?.apply()
        }

        fun getMiningNonTimeData(context: Context): Array<Int> {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)

            val miningLaserCount: Int = preferences.getInt(LASER_COUNT, 2)
            val miningLaserYield: Int = preferences.getInt(LASER_YIELD_VOLUME, 1000)
            val spaceCargoHold: Int = preferences.getInt(CARGO_HOLD_VOLUME, 5000)
            return arrayOf(miningLaserCount, miningLaserYield, spaceCargoHold)
        }

        fun getMiningRunLength(context: Context): Array<Long> {
            return getTimerLength(context)
        }

        fun getTimerLength(context: Context): Array<Long> {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            val miningOutputVolume: Int =
                if (!preferences.getString(MINING_TARGET_DATA, "").isNullOrEmpty()) {
                    val miningTargetInfo = getMiningTargetData(context)
                    miningTargetInfo.targetCapacity
                } else {
                    preferences.getInt(CARGO_HOLD_VOLUME, 5000)
                }
            val miningLaserCount: Int = preferences.getInt(LASER_COUNT, 2)
            val miningLaserYield: Int = preferences.getInt(LASER_YIELD_VOLUME, 1000)
            val miningLaserCycleTime: Long = preferences.getLong(LASER_CYCLE_TIME, 200000)
            val nonFullCycleCount: Int =
                if (miningOutputVolume / (miningLaserCount * miningLaserYield) < 1) {
                    1
                } else {
                    (miningOutputVolume / (miningLaserCount * miningLaserYield))
                }
            Log.d(TAG, nonFullCycleCount.toString())
            return arrayOf((miningLaserCycleTime * nonFullCycleCount), miningLaserCycleTime)
        }

        fun getTimerFinishDateTime(context: Context): Long {
            return PreferenceManager.getDefaultSharedPreferences(context)
                .getLong(TIMER_FINISHES_SECONDS_ID, 0)
        }

        /**
         * Sets the value of when the timer should stop
         * @param seconds [Long]
         * @param context [Context]
         */
        fun setTimerFinishDateTime(seconds: Long, context: Context) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
            editor.putLong(TIMER_FINISHES_SECONDS_ID, seconds)
            editor.apply()
        }

        fun getPreviousTimerLengthMilliSeconds(context: Context?): Long {
            return if (context != null) {
                val preferences = PreferenceManager.getDefaultSharedPreferences(context)
                preferences.getLong(PREVIOUS_TIMER_LENGTH_SECONDS_ID, 0L)
            } else {
                0L
            }
        }

        fun setPreviousTimerLengthSeconds(context: Context, seconds: Long) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
            editor.putLong(PREVIOUS_TIMER_LENGTH_SECONDS_ID, seconds)
            editor.apply()
        }

        fun getSecondsRemaining(context: Context): Long {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            return preferences.getLong(SECONDS_REMAINING_ID, 0)
        }

        /**
         * Record the Remaining Seconds on the timer
         */
        fun setSecondsRemaining(context: Context, seconds: Long) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
            editor.putLong(SECONDS_REMAINING_ID, seconds)
            editor.apply()
        }

        fun getCargoHoldVolume(context: Context): Int {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            return preferences.getInt(CARGO_HOLD_VOLUME, 5000)
        }

        /**
         * Returning a String vs the Object
         * TODO: Look for a better way / ability to return null?
         */
        fun getShipData(context: Context): ShipData? {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
//            val storageIndex = preferences.getInt(CURRENT_SHIP_INDEX, 0)
            val json = preferences.getString(STORED_SHIP, "")
            return if (!json.isNullOrEmpty()) {
                Gson().fromJson(json, ShipData::class.java)?.apply {
                    // Versions up to 1.1.8.6 could save the drones under a name that can't be read back
                    if (isDroneMining && droneData == null) droneData = getDroneData(context)
                }
            } else {
                null
            }
        }

        /**
         * Save the Current Ship into Shared Preferences
         */
        fun setShipData(context: Context, shipData: ShipData?) {
            val editor = getSharedPreferencesEditor(context)
            editor?.putString(
                STORED_SHIP, if (shipData == null) {
                    Gson().toJson(shipData)
                } else {
                    null
                }
            )
            editor?.apply()
        }

        /**
         * For Multiple Ship Storage
         */
        fun getStoredShips(context: Context): String? {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            return preferences.getString(STORED_SHIPS, "")
        }

        fun setDroneData(droneInfo: DroneData, context: Context) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
            val json = Gson().toJson(droneInfo)
            editor.putString(DRONE_DATA, json)
            editor.apply()
        }

        fun getDroneData(context: Context): DroneData {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            val json = preferences.getString(DRONE_DATA, "")
            return if (json.isNullOrEmpty()) {
                DroneData(60000L, 33F, 500)
            } else {
                Gson().fromJson(json, DroneData::class.java)
            }
        }

        fun setMiningTargetData(miningTargetInfo: MiningTarget, context: Context) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
            val json = Gson().toJson(miningTargetInfo)
            editor.putString(MINING_TARGET_DATA, json)
            editor.apply()
        }

        fun getMiningTargetData(context: Context): MiningTarget {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            val json = preferences.getString(MINING_TARGET_DATA, "")
            return if (json.isNullOrEmpty()) {
                val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
                editor.apply()
                // Setup MiningTarget Data
                val targetVolume = preferences.getInt(CARGO_HOLD_VOLUME, 5000)
                MiningTarget(-1, 1, targetVolume, targetVolume, 100, 1000)
            } else {
                Gson().fromJson(json, MiningTarget::class.java)
            }
        }

        fun setCargoHoldSize(context: Context, size: Int) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
            editor.putInt(CARGO_HOLD_VOLUME, size)
            editor.apply()
        }

        // This possibly needs to be made a double or float
        fun setCargoHoldUsage(currentCargoHoldUsage: Int, context: Context) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
            editor.putInt(CARGO_HOLD_USAGE, currentCargoHoldUsage)
            editor.apply()
        }

        fun getCargoHoldUsage(context: Context): Int {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            return preferences.getInt(CARGO_HOLD_USAGE, 0)
        }

        fun setDockInstructionDisplay(context: Context) {
            val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
            editor.putBoolean(DOCK_INSTRUCTION_TEXT, false)
            editor.apply()
        }

        fun getDockInstructionDisplay(context: Context): Boolean {
            val preferences = PreferenceManager.getDefaultSharedPreferences(context)
            return preferences.getBoolean(DOCK_INSTRUCTION_TEXT, true)
        }

        /* Timers */

        fun getIceBeltTimerList(context: Context): HashSet<String> {
            getSharedPreferences(context)?.let {
                return HashSet(
                    it.getStringSet(
                        ICE_BELT_TIMERS,
                        HashSet<String>()
                    )
                )
            }
            return HashSet()
        }

        fun clearIceBeltTimerList(context: Context) {
            getSharedPreferencesEditor(context)
                ?.putStringSet(ICE_BELT_TIMERS, hashSetOf<String>())?.apply()
        }

        fun updateIceBeltTimerList(context: Context, newIceBeltTimer: IceBeltTimer) {
            getSharedPreferences(context)?.let { sharedPreferences ->
                val newSet: HashSet<String> = getIceBeltTimerList(context)
                for (it in newSet) {
                    if (it.contains(newIceBeltTimer.iceBeltSystemName) &&
                        it.contains(newIceBeltTimer.iceBeltTimerBeltNumber.toString())
                    ) {
//                        it.contains("iceBeltTimerBeltNumber\":${newIceBeltTimer.iceBeltTimerBeltNumber}")) {
                        Log.d(TAG, "Found Match: $it")
                        newSet.remove(it)
                        break
                    }
                }
                newSet.add(newIceBeltTimer.toString())
                Log.d(TAG, "New Set: $newSet")
                sharedPreferences.edit().putStringSet(ICE_BELT_TIMERS, newSet).commit()
            }
        }

        /* Settings */

        fun getAlertOnCycle(context: Context): Boolean {
            return getSharedPreferences(context)
                ?.getBoolean(ALERT_ON_CYCLE, false) ?: false
        }

        fun getInstructionDisplay(context: Context): Boolean {
            return getSharedPreferences(context)
                ?.getBoolean(INSTRUCTION_TEXT, true) ?: true
        }

        /**
         * When to ignore Mining Target Capacity
         * @return [Boolean]
         */
        fun isMiningTargetCapacityCheck(context: Context): Boolean {
            return getSharedPreferences(context)
                ?.getBoolean(MINING_TARGET_CAPACITY_CHECK, false) ?: false
        }

        /**
         * Will the Cargo Hold Reset
         * @return [Boolean]
         */
        fun isCargoHoldReset(context: Context?): Boolean {
            return getSharedPreferences(context)
                ?.getBoolean(CARGO_RESET_ON_STOP, false) ?: false
        }

        /**
         * The Number of Columns
         * @return [Int] if -1 no data has been saved
         */
        fun getDockDisplay(context: Context?): Int {
            return getSharedPreferences(context)
                ?.getInt(DOCK_COLUMN_COUNT, -1) ?: -1
        }

        /**
         * Set the preferred language for the user
         */
//        fun setLanguageSelection(context: Context?, languageId: Int) {
//            getSharedPreferencesEditor(context)
//                    ?.putInt(LANGUAGE_ID, languageId)?.apply()
//        }

        fun getLanguageSelection(context: Context?): String? {
            val value = getSharedPreferences(context)
                ?.getString(LANGUAGE_CODE, "")
            return if (value == "") {
                null
            } else {
                value
            }
        }

        /**
         * Save the Dock Column Count
         * @param columnCount [Int]
         */
        fun setDockDisplay(context: Context?, columnCount: Int) {
            getSharedPreferencesEditor(context)
                ?.putInt(DOCK_COLUMN_COUNT, columnCount)?.apply()
        }

        private fun getSharedPreferences(context: Context?):
            SharedPreferences? = context?.let {
            PreferenceManager.getDefaultSharedPreferences(it)
        }

        private fun getSharedPreferencesEditor(context: Context?):
            SharedPreferences.Editor? = context?.let {
            PreferenceManager.getDefaultSharedPreferences(it)?.edit()
        }
    }
}
