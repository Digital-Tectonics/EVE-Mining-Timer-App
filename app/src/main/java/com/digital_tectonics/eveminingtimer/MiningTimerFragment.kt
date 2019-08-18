package com.digital_tectonics.eveminingtimer

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.media.Ringtone
import android.os.Bundle
import android.os.CountDownTimer
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AlertDialog
import android.util.Log
import android.view.*
import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent
import com.digital_tectonics.eveminingtimer.dialog.DialogUtil
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.notification.TimerExpiredReceiver
import com.digital_tectonics.eveminingtimer.ui.CargoHoldManagementView
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.DroneMath
import com.digital_tectonics.eveminingtimer.util.NotificationUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import kotlinx.android.synthetic.main.fragment_mining_timer.*
import kotlinx.android.synthetic.main.mining_drone_info.view.*
import kotlinx.android.synthetic.main.mining_target_info.view.*
import kotlinx.android.synthetic.main.view_timer.*
import java.util.*

/**
 * MiningTimerFragment
 *
 * @author Daniel Randall on 6/23/18.
 */
class MiningTimerFragment : Fragment() {
    companion object {
        val TAG: String = MiningTimerFragment::class.java.simpleName
        var isTimerRunning: Boolean = false

        private const val CURRENT_MINING_CYCLE_TIME = "CURRENT_MINING_CYCLE_TIME"
        private const val timerBufferAmount: Long = 5000 // Amount of Time to alarm after timer should have completed
        private var defaultTextColor: Int = 0
        private var alertTextColor: Int = 0
        private var timerLengthSeconds: Long = 0
        private var secondsRemaining: Long = 0
        private var miningLaserCycleTime: Long = 40900
        private var defaultCycleCount: Int = 80
        private var totalTimerLength: Long = 0
        private var individualMiningCycleYield: Int = 0
        private var totalMiningCycleYield: Int = 0
        private var currentCargoHoldUsage: Int = 0

        val nowSeconds: Long get() = Calendar.getInstance().timeInMillis / 1000

        fun setAlarm(context: Context, nowTime: Long, secondsRemaining: Long): Long {
            val wakeupTime = (nowTime + secondsRemaining) * 1000
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, TimerExpiredReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, 0)
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, wakeupTime, pendingIntent)

            return wakeupTime
        }

        fun clearAlarm(context: Context) {
            val intent = Intent(context, TimerExpiredReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, 0)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)
        }
    }

    private lateinit var timerCountDown: CountDownTimer
    private lateinit var ringTone: Ringtone
    private lateinit var currentMiningTarget: MiningTarget
    private var isAlarming: Boolean = false
    private var timerFinishDateTime: Long = 0
    private var currentMiningCycleTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_mining_timer, container, false)
        if (activity is MainActivity) {
            (activity as MainActivity).setNavBarTitle(R.string.action_timer)
        }
        defaultTextColor = resources.getColor(R.color.white)
        alertTextColor = resources.getColor(R.color.red)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d(TAG, "onViewCreated()")
        currentMiningTarget = context?.let { PrefUtil.getMiningTargetData(it) }!!
        include_TimerView.setOnClickListener { v ->
            Log.d(TAG, "OnClick: " + v::class.java.simpleName)
            AnalyticsUtil.sendAnswersEvent("TimerTapped", "AppUsage", "Terminated")
            onTapFunction(v)
        }

        fab_stop.setOnClickListener { v ->
            isTimerRunning = false
            timerCountDown.cancel()
            lockScreenState(false)
            onTimerFinished()
            AnalyticsUtil.sendAnswersEvent("FAB", "StopFAB", "Clicked")
        }

        if (context?.let {PrefUtil.getDroneMiningStatus(it) }!!) {
            btnMiningDrone.visibility = View.VISIBLE
            btnMiningDrone.setOnClickListener { v ->
                Log.d(TAG, "Mining Drone Update Tapped")
                // TODO: Preset Dialog with current values and allow them to be updated
                setupMiningDroneDialog()
            }
        }

        btnMiningTarget.setOnClickListener { v ->
            Log.d(TAG, "Mining Target Update Tapped")
            // TODO: Preset Dialog with current values and allow them to be updated
            setupMiningTargetDialog()
        }

        progressHoldPercentage.setOnClickListener { v ->
            Log.d(TAG, "Cargo Hold Tapped")
            setupCargoHoldManagerDialog()

            // TODO: Track the preference
            AnalyticsUtil.sendAnswersEvent("CargoHoldProgress", "Reset", "Clicked")
        }

        val nonTimingData = PrefUtil.getMiningNonTimeData(activity!!.baseContext)
        individualMiningCycleYield = nonTimingData[1]
        totalMiningCycleYield = nonTimingData[0] * individualMiningCycleYield
        progressHoldPercentage.max = nonTimingData[2] // Cargohold Size
    }

    override fun onResume() {
        Log.d(TAG, "onResume")
        super.onResume()
        if (context?.let {PrefUtil.getDroneMiningStatus(it) }!!) {
            btnMiningDrone.visibility = View.VISIBLE
        } else {
            btnMiningDrone.visibility = View.GONE
        }
        // TODO: Update colors for timer

        if (activity is MainActivity) {
            ringTone = (activity as MainActivity).getRingtone()
        }

        if (isTimerRunning) {
            tvTimerInstructions.text = resources.getString(R.string.tap_to_refresh)
        }

        // TODO: These don't need to be saved, they need to be calculated based on remaining time
        if (arguments != null) {
            Log.d(TAG, "arguments")
            currentMiningCycleTime = arguments!!.getLong(CURRENT_MINING_CYCLE_TIME, 0)
            currentCargoHoldUsage = arguments!!.getInt(PrefUtil.CARGO_HOLD_USAGE, 0)
            progressHoldPercentage.progress = currentCargoHoldUsage
        }
        initTimer()
        //TODO: remove background timer, hide notification
        context?.let {
            clearAlarm(it)
            NotificationUtil.hideTimerNotification(it)
        }!!
        Log.d(TAG, "Progress: " + progressHoldPercentage.progress + " Max: " + progressHoldPercentage.max)
    }

    override fun onPause() {
        super.onPause()

        if (isTimerRunning && ::timerCountDown.isInitialized) {
            Log.d(TAG, "Timer Running")
            timerCountDown.cancel()
            //TODO: start background timer and show notification
            val wakeUpTime = context?.let { setAlarm(it, nowSeconds, secondsRemaining) }
            context?.let { wakeUpTime?.let { it1 -> NotificationUtil.showTimerRunning(it, it1) } }
        }

        Log.d(TAG, "SecondsRemaining: $secondsRemaining")

        PrefUtil.setPreviousTimerLengthSeconds(timerLengthSeconds, activity!!.baseContext)
        PrefUtil.setSecondsRemaining(secondsRemaining, activity!!.baseContext)
        PrefUtil.setTimerFinishDateTime(timerFinishDateTime, activity!!.baseContext)
        Log.d(TAG, "Bar: $progressHoldPercentage.progress saved: $currentCargoHoldUsage")
    }

    override fun onSaveInstanceState(state: Bundle) {
        Log.d(TAG, "onSaveInstanceState")
        super.onSaveInstanceState(state)
        state.putLong(CURRENT_MINING_CYCLE_TIME, currentMiningCycleTime)
        state.putInt(PrefUtil.CARGO_HOLD_USAGE, currentCargoHoldUsage)
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.clear()
        inflater.inflate(R.menu.mining_timer, menu)
//        optionsMenu = menu
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_mining_target -> setupMiningTargetDialog()
            R.id.action_drones_mining -> setupMiningDroneDialog()
            R.id.action_cargo_hold -> setupCargoHoldManagerDialog()
            R.id.action_remove_ads -> (activity as MainActivity).setFragment(RewardFragment(), RewardFragment.TAG)
        }
        AnalyticsUtil.sendAnswersEvent("Timer Menu", "Action", item.title.toString())

        return false
    }

    private fun initTimer() {
        //we don't want to change the length of the timer which is already running
        //if the length was changed in settings while it was backgrounded
        if (!isTimerRunning) {
            Log.d(TAG, "Set New Timer")
            setNewTimerLength()
        } else {
            setPreviousTimerLength()
        }

        secondsRemaining = if (isTimerRunning) {
            Log.d(TAG, "Finish: " + PrefUtil.getTimerFinishDateTime(activity!!.baseContext) + " System: " + System.currentTimeMillis())
            (PrefUtil.getTimerFinishDateTime(activity!!.baseContext) - System.currentTimeMillis()) / 1000L
        } else {
            timerLengthSeconds
        }
        //TODO: change secondsRemaining according to where the background timer stopped

        //resume where we left off
        if (isTimerRunning) {
            startTimer()
        } else {
            resetUI()
        }
    }

    private fun startTimer() {
        lockScreenState(true)

        timerCountDown = object : CountDownTimer((secondsRemaining * 1000) + miningLaserCycleTime + timerBufferAmount, 1000) {
            override fun onFinish() = onTimerFinished()

            override fun onTick(millisUntilFinished: Long) {
                if (isTimerRunning) {
                    if (timerBufferAmount >= millisUntilFinished || isAlarming) {
                        if (isAlarming) {
                            // TODO: Update All Instruction Text on why Alarming
                            tvCountDown.setTextColor(alertTextColor)
                            tvCountDown.setText(R.string.zero_time)
                        }
                        if (progressCountdown.getSecondaryProgress() != progressCountdown.maxValue) {
                            progressCountdown.setSecondaryProgress(progressCountdown.maxValue)
                        }
                        if(!ringTone.isPlaying) {
                            playAlarmSound()
                        }
                    } else if (miningLaserCycleTime + timerBufferAmount >= millisUntilFinished) {
                        if(ringTone.isPlaying) {
                            stopAlarmSound()
                        }
                        if(tvCycleName.visibility != View.VISIBLE) {
                            tvCycleName.visibility = View.VISIBLE
                            tvTimerTitle.text = resources.getString(R.string.time_until_full)
                        }
                        if (progressCountdown.getProgress() != progressCountdown.maxValue) {
                            progressCountdown.setProgress(progressCountdown.maxValue)
                        }
                        if(tvCountDown.currentTextColor != alertTextColor) {
                            tvCountDown.setTextColor(alertTextColor)
                            playAlarmSound()
                        }
                        secondsRemaining = (millisUntilFinished - timerBufferAmount) / 1000
                        updateFinalCycleUI()
                    } else {
                        if(ringTone.isPlaying) {
                            stopAlarmSound()
                        }
                        secondsRemaining = (millisUntilFinished - miningLaserCycleTime - timerBufferAmount) / 1000
                        updateCountdownUI()
                    }
                    currentMiningCycleTime -= 1000L
                    if (currentMiningCycleTime <= 0) {
                        Log.d(TAG, "Current Cargo Hold: $currentCargoHoldUsage")
                        // Reset the currentMiningCycleTime
                        currentMiningCycleTime = miningLaserCycleTime
                        // Add to Cargohold based on Target Data
                        if (currentMiningTarget.targetCurrentCapacity <= individualMiningCycleYield) {
                            currentCargoHoldUsage += currentMiningTarget.targetCurrentCapacity
                            currentMiningTarget.targetCurrentCapacity = 0
                            //TODO: Update Target (btnMiningTarget) to indicate it is empty
                        } else {
                            for (index in 1..(totalMiningCycleYield / individualMiningCycleYield)) {
                                if (currentMiningTarget.targetCurrentCapacity <= individualMiningCycleYield) {
                                    currentCargoHoldUsage += currentMiningTarget.targetCurrentCapacity
                                    currentMiningTarget.targetCurrentCapacity = 0
                                    break
                                } else {
                                    currentMiningTarget.targetCurrentCapacity -= individualMiningCycleYield
                                    currentCargoHoldUsage += individualMiningCycleYield
                                }
                            }
                        }

                        Log.d(TAG, "Updated Cargo Hold: $currentCargoHoldUsage")
                        progressHoldPercentage.progress = currentCargoHoldUsage
                        val holdPercentage: Int = ((progressHoldPercentage.progress.toDouble() / progressHoldPercentage.max.toDouble() * 100).toInt())
                        Log.d(TAG, "Hold %: $holdPercentage progress: " + progressHoldPercentage.progress + " & max: " + progressHoldPercentage.max)
                        tvHoldPercentage.text = "$holdPercentage%"
                        if (currentMiningTarget.targetCurrentCapacity < 1) {
                            isAlarming = true
                        }
                        if (context?.let { PrefUtil.getAlertOnCycle(it) }!!) {
                            playAlarmSound()
                        }
                    }
                } else {
                    this.cancel()
                }
            }
        }.start()
        isTimerRunning = true
        updateButtons()
    }

    private fun onTimerFinished() {
        isTimerRunning = false
        isAlarming = false
        if(ringTone.isPlaying) {
            stopAlarmSound()
        }
        //set the length of the timer to be the one set in SettingsActivity
        //if the length was changed when the timer was running
        setNewTimerLength()

        PrefUtil.setSecondsRemaining(timerLengthSeconds, activity!!.baseContext)
        secondsRemaining = timerLengthSeconds

        // Refill the Mining Target
        currentMiningTarget.targetCurrentCapacity = currentMiningTarget.targetCapacity
        // Reset UI
        resetUI()
    }

    private fun loadProgressCountDown() {
        if (progressCountdown != null) {
            progressCountdown.maxValue = timerLengthSeconds.toInt()
            // TimerData used the information needed
            progressCountdown.setSections((timerLengthSeconds * 1000L / miningLaserCycleTime).toInt())
        }
    }

    private fun setNewTimerLength() {
        val timerData = PrefUtil.getTimerLength(activity!!.baseContext)
        timerLengthSeconds = timerData[0] / 1000L
        miningLaserCycleTime = timerData[1]
        currentMiningCycleTime = miningLaserCycleTime
        loadProgressCountDown()
        totalTimerLength = timerLengthSeconds * defaultCycleCount.toLong()
        timerFinishDateTime = System.currentTimeMillis() + timerData[0]
        Log.d(TAG, "Finish Time: $timerFinishDateTime")
        AnalyticsUtil.sendAnswersEvent("Timer", "Length", (totalTimerLength / 1000).toString())
    }

    private fun setPreviousTimerLength() {
        Log.d(TAG, "PreviousTimer")
        timerLengthSeconds = PrefUtil.getPreviousTimerLengthSeconds(activity!!.baseContext)
        loadProgressCountDown()
        Log.d(TAG, "Hold: " + progressHoldPercentage.progress)
        progressHoldPercentage.progress = currentCargoHoldUsage
    }

    private fun updateCountdownUI() {
        val minutesUntilFinished = secondsRemaining / 60
        val secondsInMinuteUntilFinished = secondsRemaining - minutesUntilFinished * 60
        val secondsStr = secondsInMinuteUntilFinished.toString()
        tvCountDown?.text = "$minutesUntilFinished:${if (secondsStr.length == 2) secondsStr else "0$secondsStr"}"
        progressCountdown?.setProgress((timerLengthSeconds - secondsRemaining).toInt())
//        progressCountdown.secondaryProgress = (timerLengthSeconds - secondsRemaining).toInt()
    }

    private fun updateFinalCycleUI() {
        val minutesUntilFinished = secondsRemaining / 60
        val secondsInMinuteUntilFinished = secondsRemaining - minutesUntilFinished * 60
        val secondsStr = secondsInMinuteUntilFinished.toString()
        tvCountDown?.text = "$minutesUntilFinished:${if (secondsStr.length == 2) secondsStr else "0$secondsStr"}"
        progressCountdown?.setSecondaryProgress((timerLengthSeconds - secondsRemaining).toInt())
//        progress_countdown.progress = ((timerLengthSeconds / (miningLaserCycleTime / 1000L)) * cargoHoldTimeRemaining / 1000).toInt()
    }

    private fun onTapFunction(view: View) {
        if(isTimerRunning) {
            AnalyticsUtil.sendAnswersEvent("Timer Started", "TimerUsage", "Refreshed")
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "TimerUsage: Refreshed")
            }
//            setNewTimerLength()
//            timerFinishDateTime - currentMiningCycleTime
            // Reset Method
            view.isEnabled = false
            timerCountDown.cancel()
            onTimerFinished()
        } else {
            // Check Cargo Hold Status
            if (currentCargoHoldUsage == progressHoldPercentage.max) {
                if (!BuildConfig.DEBUG) {
                    Answers.getInstance().logCustom(CustomEvent("Timer Started")
                            .putCustomAttribute("Tap Point", view::class.java.simpleName)
                            .putCustomAttribute("TimerUsage", "Started")
                            .putCustomAttribute("CargoHoldVolume", "Full"))
                } else {
                    Log.d(TAG, "CargoHoldVolume: Full")
                }
            }
            // TODO: Move this to the end of the fun and record starts and stops, maybe refresh
            if (!BuildConfig.DEBUG) {
                Answers.getInstance().logCustom(CustomEvent("Timer Started")
                        .putCustomAttribute("Tap Point", view::class.java.simpleName)
                        .putCustomAttribute("TimerUsage", "Started"))
            }
            updateButtons()
        }
        startTimer()
    }

    @SuppressLint("RestrictedApi")
    private fun updateButtons() {
        Log.d(TAG, "isTimerRunning: $isTimerRunning")
        if(isTimerRunning) {
            fab_stop.visibility = View.VISIBLE
            tvTimerInstructions.setText(R.string.tap_to_refresh)
        } else {
            tvTimerInstructions.setText(R.string.tap_to_start)
            fab_stop.visibility = View.INVISIBLE
        }
        include_TimerView.isEnabled = true
    }

    private fun resetUI() {
        Log.d(TAG, "resetUI")
        tvCountDown.setTextColor(defaultTextColor)
        tvCycleName.visibility = View.GONE
        tvTimerTitle.text = resources.getString(R.string.time_until_final_cycle)
        progressCountdown.softReset()
        // TODO: Check CurrentMiningTarget if set don't reset cargohold display
        if (context?.let { PrefUtil.isCargoHoldReset(it) }!!) {
            currentCargoHoldUsage = 0
            progressHoldPercentage.progress = 0
            tvHoldPercentage.text = resources.getString(R.string.zero_percent)
        }
        updateButtons()
        updateCountdownUI()
    }

    private fun playAlarmSound() {
        try {
            ringTone.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopAlarmSound() {
        try {
            ringTone.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun lockScreenState(isOn :Boolean) {
        if(activity is MainActivity) {
            if (isTimerRunning) {
                (activity as MainActivity).window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                // Not sure why the pass thru is not working
//            (activity as MainActivity).setWindowFlags(isOn)
            } else {
                (activity as MainActivity).window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    private fun setupCargoHoldManagerDialog() {
        if (!context?.let { PrefUtil.isCargoHoldReset(it) }!! && progressHoldPercentage.progress > 0) {
            // If user doesn't want the cargo hold reset on timer do it on tap
            val customView = CargoHoldManagementView(context!!, null)
            customView.setCurrentVolume(currentCargoHoldUsage)
            val neutralButtonListener = { dialog: DialogInterface, which: Int ->
                currentCargoHoldUsage = 0
                progressHoldPercentage.progress = currentCargoHoldUsage
                Log.d(TAG, "Percentage: " + ((currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()))
                tvHoldPercentage.text = getString(R.string.x_percent, ((currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()).toString())
            }
            val positiveButtonListener = { dialog: DialogInterface, which: Int ->
                AnalyticsUtil.sendAnswersEvent("CargoHoldUpdate", "Update", "Clicked")
                customView.setUpdatedVolume(-1)
                if (customView.isValidate()) {
                    // TODO: Look at refactoring the follow cargohold process into a fun
                    currentCargoHoldUsage = customView.getUpdatedVolume()
                    progressHoldPercentage.progress = currentCargoHoldUsage
                    Log.d(TAG, "Percentage: " + ((currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()))
                    tvHoldPercentage.text = getString(R.string.x_percent, ((currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()).toString())
                    // TODO: Look at updating Timer
                }
            }
            DialogUtil.createAlertDialog3OptionCustomView(context!!, R.string.cargo_hold_management, customView,
                    R.string.empty, neutralButtonListener, R.string.update, positiveButtonListener)
        } else {
            Log.d(TAG, "Cargohold Reset on Set true or Cargohold empty")
        }
    }

    private fun setupMiningTargetDialog() {
        val customView = layoutInflater.inflate(R.layout.mining_target_info, null)
        var titleStringId = R.string.add_target
        // TODO: Research why following is not Kotlin compile friendly
//            if (::currentMiningTarget.isInitialized) {
//                titleStringId = R.string.update_target
//            }
        if (currentMiningTarget.targetId != -1) {
            titleStringId = R.string.update_target
        }
        val positiveButtonListener = { dialog: DialogInterface, which: Int ->
            AnalyticsUtil.sendAnswersEvent("MiningTargetUpdate", "Update", "Clicked")
            val miningTargetInfo = context?.let { PrefUtil.getMiningTargetData(it) }!!
            miningTargetInfo.targetId = 0
            miningTargetInfo.targetCapacity = customView.etTargetCapacity.getIntValue()
            miningTargetInfo.targetCurrentCapacity = miningTargetInfo.targetCapacity
            miningTargetInfo.targetRadiusSize = customView.etTargetRadius.getIntValue()
            currentMiningTarget = miningTargetInfo
            // val newCycleTime = DroneMath.getDroneCycleTime(droneInfo.droneCycleTime, customView.etTargetDistance.getIntValue(), customView.etTargetRadius.getIntValue(), droneInfo.droneSpeed)
            context?.let { PrefUtil.setMiningTargetData(miningTargetInfo, it) }!!
            if (isTimerRunning) {
                timerCountDown.cancel()
            }
            onTimerFinished()
        }
        DialogUtil.createAlertDialogCustomView(context!!, titleStringId, customView, R.string.update, positiveButtonListener)
    }

    private fun setupMiningDroneDialog() {
        val customView = layoutInflater.inflate(R.layout.mining_drone_info, null)
        val updateDialog = AlertDialog.Builder(context!!)
                .setTitle(R.string.update_drones)
                .setView(customView)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.update) { dialog, which ->
                    AnalyticsUtil.sendAnswersEvent("TimerDroneUpdate", "Update", "Clicked")
                    val droneInfo = context?.let { PrefUtil.getDroneData(it) }!!
                    val newCycleTime = DroneMath.getDroneCycleTime(droneInfo.droneCycleTime, customView.etTargetDistance.getIntValue(), customView.etRockRadius.getIntValue(), droneInfo.droneSpeed)
                    Log.d(TAG, "New Cycle Time: $newCycleTime")
                    context?.let { PrefUtil.updateCycleTimerWithDroneData(newCycleTime.toLong(), droneInfo, it) }!!
                    if (isTimerRunning) {
                        timerCountDown.cancel()
                    }
                    onTimerFinished()
                }
                .create()
        updateDialog.show()
    }
}