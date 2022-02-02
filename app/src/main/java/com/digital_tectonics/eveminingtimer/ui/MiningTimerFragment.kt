/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.ui

import android.annotation.SuppressLint
import android.content.*
import android.media.Ringtone
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.*
import android.widget.ImageButton
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.fragment.findNavController
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.constant.APP_PACKAGE
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.constant.TIME_INTERVAL
import com.digital_tectonics.eveminingtimer.dialog.DialogUtil
import com.digital_tectonics.eveminingtimer.manager.SystemAlarmManager
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.notification.TimerNotificationActionReceiver
import com.digital_tectonics.eveminingtimer.pip.PictureInPictureActivity
import com.digital_tectonics.eveminingtimer.ui.view.CargoHoldManagementView
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.NotificationUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.android.synthetic.main.fragment_mining_timer.*
import kotlinx.android.synthetic.main.mining_drone_info.view.*
import kotlinx.android.synthetic.main.mining_target_info.view.*
import kotlinx.android.synthetic.main.view_timer.*

/**
 * MiningTimerFragment
 *
 * @author Daniel Randall on 6/23/18.
 */
class MiningTimerFragment : Fragment() {
    companion object {
        val TAG: String = MiningTimerFragment::class.java.simpleName

        val TITLE: Int? = R.string.action_timer

        var isTimerRunning: Boolean = false

        private const val CURRENT_MINING_CYCLE_TIME = "CURRENT_MINING_CYCLE_TIME"

        private const val timerBufferAmount: Long =
            5000L // Amount of Time to alarm after timer should have completed
        private var defaultTextColor: Int = 0
        private var alertTextColor: Int = 0
        private var timerLengthMilliSeconds: Long = 0
        private var secondsRemaining: Long = 0
        private var longestMiningCycleTime: Long = -1
        private var miningLaserCycleTime: Long = 40900
        private var individualMiningCycleYield: Int = 0
        private var currentCargoHoldUsage: Int = 0
    }

//    private val viewModelFactory: ViewModelProvider.Factory = ViewModelProvider.Factory
//    private val sharedViewModel: SharedViewModel by viewModels(
//            ownerProducer = { activity as FragmentActivity },
//            factoryProducer = { viewModelFactory }
//    )

    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var timerCountDown: CountDownTimer
    private lateinit var ringTone: Ringtone
    private lateinit var shipData: ShipData
    private lateinit var currentMiningTarget: MiningTarget
    private var isAlarming: Boolean = false
    private var timerFinishDateTime: Long = 0
    private var currentMiningLaserCycleTime: Long = 0
    private var currentMiningDroneCycleTime: Long = -1

    // TODO: Make these Floats
    private var individualMiningDroneCycleYield: Int = 0
    private var totalMiningDroneCycleYield: Int = 0
    private var isCheckingMiningTargetCapacity = false

    private lateinit var fabGo: FloatingActionButton
    private lateinit var fabStop: FloatingActionButton
    private lateinit var fabPause: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
        sharedViewModel = activity?.run {
            ViewModelProvider(this).get(SharedViewModel::class.java)
        } ?: throw Exception("Invalid Activity")
        shipData = sharedViewModel.currentShipData.value ?: SharedViewModel.defaultShipData
        currentMiningTarget = context?.let { PrefUtil.getMiningTargetData(it) } ?: MiningTarget()
        // TODO: Add listeners to these values

        Log.d(TAG, "Shared ViewModel: $sharedViewModel")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        (activity as? MainActivity)?.setNavBarTitle(TITLE)
        val view = inflater.inflate(R.layout.fragment_mining_timer, container, false)
        defaultTextColor = resources.getColor(R.color.white)
        alertTextColor = resources.getColor(R.color.red)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d(TAG, "onViewCreated()")
        include_TimerView.setOnClickListener { v ->
            Log.d(TAG, "OnClick: " + v::class.java.simpleName)
            AnalyticsUtil.sendEvent("TimerTapped", "AppUsage", "Terminated")
            onTapFunction(v)
        }

        fabGo = view.findViewById(R.id.fab_go)
        fabGo.setOnClickListener {
            onTapFunction(it)
            AnalyticsUtil.sendEvent("FAB_Go")
        }

        fabStop = view.findViewById(R.id.fab_stop)
        fabStop.setOnClickListener {
            isTimerRunning = false
            PrefUtil.setTimerFinishDateTime(0, requireContext() )
            sharedViewModel.stopTimer()
            timerCountDown.cancel()
            lockScreenState(false)
            onTimerFinished()
            AnalyticsUtil.sendEvent("FAB_Stop")
        }

        fabPause = view.findViewById(R.id.fab_pause)
        fabPause.setOnClickListener {
            isTimerRunning = false
            sharedViewModel.stopTimer()
            timerCountDown.cancel()
            lockScreenState(false)
            onTimerFinished(false)
            AnalyticsUtil.sendEvent("FAB_Pause")
        }

        btnMiningSetup.setOnClickListener {
            findNavController().navigate(R.id.mining_setup_fragment)
            AnalyticsUtil.sendEvent("MiningSetup")
        }

        val buttonMiningTarget = view.findViewById<ImageButton>(R.id.btnMiningTarget)
        buttonMiningTarget.setOnClickListener {
            Log.d(TAG, "Mining Target Update Tapped")
            // TODO: Preset Dialog with current values and allow them to be updated
            setupMiningTargetDialog()
            AnalyticsUtil.sendEvent("MiningTargetData", "MiningTargetButton", "Clicked")
        }

        val cargoHoldProgressView = view.findViewById<ConstraintLayout>(R.id.cargoHoldProgressView)
        cargoHoldProgressView.setOnClickListener {
            Log.d(TAG, "Cargo Hold Tapped")
            setupCargoHoldManagerDialog()

            // TODO: Track the preference
            AnalyticsUtil.sendEvent("CargoHoldProgressReset")
        }

        if (shipData.laserCount > 0) {
            individualMiningCycleYield = shipData.laserYieldVolume
        }
        progressHoldPercentage.max = shipData.cargoHoldVolume

        if (shipData.isDroneMining) {
            btnMiningDrone.isVisible = true
            btnMiningDrone.setOnClickListener {
                Log.d(TAG, "Mining Drone Update Tapped")
                // TODO: Preset Dialog with current values and allow them to be updated
                setupMiningDroneDialog()
            }
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        // TODO: Observe shareViewModel
        Log.d(TAG, "VM: " + sharedViewModel.currentShipData.value)
    }

    override fun onResume() {
        Log.d(TAG, "onResume")
        super.onResume()
        if (shipData.isDroneMining) {
            btnMiningDrone.visibility = View.VISIBLE
            individualMiningDroneCycleYield = (shipData.droneData?.droneYieldSize?.toInt() ?: 0)
            totalMiningDroneCycleYield = shipData.droneCount * individualMiningDroneCycleYield
        } else {
            btnMiningDrone.visibility = View.GONE
        }
        // TODO: Update colors for timer

        if (activity is MainActivity) {
            ringTone = (activity as MainActivity).getRingtone()
        }

        // TODO: These don't need to be saved, they need to be calculated based on remaining time
        Log.d(TAG, "arguments: $arguments")
        arguments?.let {
            currentMiningLaserCycleTime = it.getLong(CURRENT_MINING_CYCLE_TIME, 0)
            currentCargoHoldUsage = it.getInt(PrefUtil.CARGO_HOLD_USAGE, 0)
            progressHoldPercentage.progress = currentCargoHoldUsage
            Log.d(TAG, "Cargo Hold %: ${calculateHoldPercentage()}%")
            tvHoldPercentage.text = getString(R.string.d_percent, calculateHoldPercentage())
        }

        context?.let {
            timerFinishDateTime = PrefUtil.getTimerFinishDateTime(it)
            if (timerFinishDateTime > 0) {
                val currentTime = System.currentTimeMillis()
                if (currentTime > timerFinishDateTime) {
                    isTimerRunning = false
                    currentCargoHoldUsage =
                        sharedViewModel.currentShipData.value?.cargoHoldVolume ?: 0
                    progressHoldPercentage.progress = currentCargoHoldUsage
                    updateButtons()
                    PrefUtil.setTimerFinishDateTime(0, it)
                    PrefUtil.setCargoHoldUsage(currentCargoHoldUsage, it)
                } else {
                    isTimerRunning = true
                    // TODO: Calculate the Cargo hold usage
                    Log.d(TAG, "ShipData: ${sharedViewModel.currentShipData.value}")
                    currentCargoHoldUsage = sharedViewModel.calculateCargoHoldUsage(
                        currentTime,
                        timerFinishDateTime
                    )
                    // Allow other systems to set the values correctly
                    progressHoldPercentage.progress = 0
//                progressHoldPercentage.progress = sharedViewModel.calculateCargoHoldUsagePercentage(
//                        currentTime,
//                        timerFinishDateTime
//                )
                }
                tvHoldPercentage.text = getString(R.string.d_percent, calculateHoldPercentage())
            }
        }

        initTimer()
        // Now Check the current cycle offset
        if (currentMiningLaserCycleTime == 0L) {
            Log.d(TAG, "Timing Problem")
            context?.let {
                val currentRemainingTime =
                    PrefUtil.getTimerFinishDateTime(it) - System.currentTimeMillis()
                val offsetPartialSecond = currentRemainingTime % 1000L
                currentMiningLaserCycleTime =
                    (currentRemainingTime - offsetPartialSecond) % calculateLongestMiningCycleTime()
                Log.d(TAG, "Problem: $currentMiningLaserCycleTime")
            }
        }
        //TODO: remove background timer, hide notification
        context?.let {
            SystemAlarmManager.clearAlarm(it)
            NotificationUtil.hideTimerNotification(it)
        }
        tvHoldPercentage.text = getString(R.string.d_percent, calculateHoldPercentage())
        Log.d(
            TAG,
            "Progress: " + progressHoldPercentage.progress + " Max: " + progressHoldPercentage.max
        )
        isCheckingMiningTargetCapacity =
            context?.let { PrefUtil.isMiningTargetCapacityCheck(it) } ?: false

        // Notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context?.let {
//                LocalBroadcastManager.getInstance(it).unregisterReceiver(broadcastReceiver)
            }
        }
    }

    override fun onPause() {
        Log.d(TAG, "onPause")
        super.onPause()

        if (isTimerRunning && ::timerCountDown.isInitialized) {
            Log.d(TAG, "Timer Running")
            timerCountDown.cancel()
            //TODO: start background timer and show notification
            activity?.let { activityContext: Context ->
                val wakeUpTime = activityContext.applicationContext?.let {
                    SystemAlarmManager.setAlarm(
                        it,
                        SystemAlarmManager.getNowSeconds(),
                        secondsRemaining
                    )
                }
                wakeUpTime?.let { time ->
                    NotificationUtil.showTimerRunning(
                        activityContext,
                        time
                    )
                }
            }
        }

        Log.d(TAG, "SecondsRemaining: $secondsRemaining")
        context?.let {
            PrefUtil.setPreviousTimerLengthSeconds(it, timerLengthMilliSeconds)
            PrefUtil.setSecondsRemaining(it, secondsRemaining)
            PrefUtil.setTimerFinishDateTime(timerFinishDateTime, it)
        }
        Log.d(
            TAG,
            "Bar: " + progressHoldPercentage.progress + " onTimerFinishedsaved: $currentCargoHoldUsage"
        )

        // Notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val broadcastReceiver: BroadcastReceiver = TimerNotificationActionReceiver()
            val filter = IntentFilter().apply {
                addAction(APP_PACKAGE)
            }
            context?.let {
                LocalBroadcastManager.getInstance(it).registerReceiver(broadcastReceiver, filter)
            }
        }
    }

    override fun onSaveInstanceState(state: Bundle) {
        Log.d(TAG, "onSaveInstanceState")
        super.onSaveInstanceState(state)
        state.putLong(CURRENT_MINING_CYCLE_TIME, currentMiningLaserCycleTime)
        state.putInt(PrefUtil.CARGO_HOLD_USAGE, currentCargoHoldUsage)
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        menu.clear()
        inflater.inflate(R.menu.menu_mining_timer, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_setup -> findNavController().navigate(R.id.mining_setup_fragment)
            R.id.action_cargo_hold -> setupCargoHoldManagerDialog()
            R.id.action_mining_target -> setupMiningTargetDialog()
            R.id.action_drones_mining -> setupMiningDroneDialog()
            R.id.action_picture_in_picture -> {
                val intent = Intent(context, PictureInPictureActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
            R.id.action_remove_ads -> findNavController().navigate(R.id.action_mining_timing_fragment_to_support_fragment)
        }
        AnalyticsUtil.sendEvent("TimerMenu", "Action", item.title.toString())

        return false
    }

    private fun initTimer() {
        //we don't want to change the length of the timer which is already running
        //if the length was changed in settings while it was backgrounded
        if (!isTimerRunning) {
            Log.d(TAG, "Set New Timer")
            try {
                setNewTimerLength()
            } catch (ex: NullPointerException) {
                AnalyticsUtil.sendEvent("New_Timer")
            }
        } else {
            tvTimerInstructions.text = resources.getString(R.string.tap_to_refresh)
            setPreviousTimerLength()
        }

        secondsRemaining = if (isTimerRunning) {
            activity?.baseContext?.let {
                Log.d(
                    TAG,
                    "Finish: " + PrefUtil.getTimerFinishDateTime(it) + " System: " + System.currentTimeMillis()
                )
                (PrefUtil.getTimerFinishDateTime(it) - System.currentTimeMillis()) / TIME_INTERVAL
            } ?: 0L
        } else {
            timerLengthMilliSeconds / 1000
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
        /**
         * CountDownTimer amount is based on Time Remaining + LongestMiningCycleTime (To allow for an overflow)
         * + timerBufferAmount (Allow for Alarm to be heard)
         */
        timerCountDown = object : CountDownTimer(
            (secondsRemaining * 1000) + longestMiningCycleTime + timerBufferAmount,
            TIME_INTERVAL
        ) {
            override fun onFinish() = onTimerFinished()

            override fun onTick(millisUntilFinished: Long) {
                if (isTimerRunning) {
                    if (timerBufferAmount >= millisUntilFinished || isAlarming) {
                        if (isAlarming) {
                            // TODO: Update All Instruction Text on why Alarming
                            tvCountDown.setTextColor(alertTextColor)
                            tvCountDown.setText(R.string.zero_time)
                        }
                        if (progressCountdown.getSecondaryProgress() != progressCountdown.getMaxValue()) {
                            progressCountdown.setSecondaryProgress(progressCountdown.getMaxValue())
                        }
                        if (!ringTone.isPlaying) {
                            playAlarmSound()
                        }
                    } else if (longestMiningCycleTime + timerBufferAmount >= millisUntilFinished) {
                        if (ringTone.isPlaying) {
                            stopAlarmSound()
                        }
                        if (tvCycleName.visibility != View.VISIBLE) {
                            tvCycleName.visibility = View.VISIBLE
                            tvTimerTitle.text = resources.getString(R.string.time_until_full)
                        }
                        if (progressCountdown.getProgress() != progressCountdown.getMaxValue()) {
                            progressCountdown.setProgress(progressCountdown.getMaxValue())
                        }
                        if (tvCountDown.currentTextColor != alertTextColor) {
                            tvCountDown.setTextColor(alertTextColor)
                            playAlarmSound()
                        }
                        secondsRemaining = (millisUntilFinished - timerBufferAmount) / 1000
                        updateCountdownUI(true)
                    } else {
                        if (ringTone.isPlaying) {
                            stopAlarmSound()
                        }
                        secondsRemaining =
                            (millisUntilFinished - longestMiningCycleTime - timerBufferAmount) / 1000
                        updateCountdownUI()
                    }
                    if (shipData.laserCount > 0) {
                        currentMiningLaserCycleTime -= TIME_INTERVAL
                        if (currentMiningLaserCycleTime <= 0) {
                            Log.d(TAG, "Current Cargo Hold: $currentCargoHoldUsage")
                            // Reset the currentMiningLaserCycleTime
                            currentMiningLaserCycleTime = shipData.laserCycleTime
                            // Add to Cargohold based on Target Data
                            calculateMiningCollectionOnCycle(
                                individualMiningCycleYield,
                                shipData.getMiningLaserTotalYield()
                            )
                            if (currentMiningTarget.targetCurrentCapacity < 1) {
                                isAlarming = true
                            }
                            if (context?.let { PrefUtil.getAlertOnCycle(it) } == true) {
                                playAlarmSound()
                            }
                        }
                    }
                    if (shipData.isDroneMining && shipData.droneCount > 0) {
                        currentMiningDroneCycleTime -= TIME_INTERVAL
                        if (currentMiningDroneCycleTime <= 0) {
                            Log.d(TAG, "Current Cargo Hold: $currentCargoHoldUsage")
                            // Reset the currentMiningLaserCycleTime
                            currentMiningDroneCycleTime += shipData.droneData?.calculateTrueCycleTime(
                                currentMiningTarget
                            ) ?: 0L
                            // Add to Cargohold based on Target Data
                            calculateMiningCollectionOnCycle(
                                individualMiningDroneCycleYield,
                                totalMiningDroneCycleYield
                            )
                            if (currentMiningTarget.targetCurrentCapacity < 1) {
                                isAlarming = true
                            }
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

    private fun onTimerFinished(isUIReset: Boolean = true) {
        isTimerRunning = false
        isAlarming = false
        if (ringTone.isPlaying) {
            stopAlarmSound()
        }
        context?.run { PrefUtil.setTimerFinishDateTime(0, this) }
        if (isUIReset) {
            //if the length was changed when the timer was running
            setNewTimerLength()

            secondsRemaining = timerLengthMilliSeconds / 1000

            // Refill the Mining Target
            currentMiningTarget.targetCurrentCapacity = currentMiningTarget.targetCapacity
            // Reset UI
            resetUI()
        } else {
            fabGo.visibility = View.VISIBLE
            fabPause.visibility = View.GONE
        }
    }

    private fun loadProgressCountDown() {
        if (longestMiningCycleTime <= 0) {
            longestMiningCycleTime = calculateLongestMiningCycleTime()
        }
        if (progressCountdown != null) {
            progressCountdown.setMaxValue(timerLengthMilliSeconds)
            // TimerData used the information needed
            val sectionCount = (timerLengthMilliSeconds / longestMiningCycleTime).toInt()
            Log.d(TAG, "Section Count: $sectionCount")
            if (longestMiningCycleTime > 0) {
                progressCountdown.setSections(sectionCount)
            }
        }
    }

    private fun setNewTimerLength() {
        timerLengthMilliSeconds = sharedViewModel.calculateMiningTimerLength()
        miningLaserCycleTime = if (shipData.laserCount > 0) {
            shipData.laserCycleTime
        } else {
            0
        }
        longestMiningCycleTime = calculateLongestMiningCycleTime()
        currentMiningLaserCycleTime = miningLaserCycleTime
        if (shipData.isDroneMining && shipData.droneCount > 0) {
            currentMiningDroneCycleTime =
                shipData.droneData?.calculateTrueCycleTime(currentMiningTarget) ?: 0
        }
        loadProgressCountDown()
        AnalyticsUtil.sendEvent(
            "Timer",
            "Length",
            (timerLengthMilliSeconds / progressCountdown.getSections() / 1000).toString()
        )
    }

    private fun setPreviousTimerLength() {
        Log.d(TAG, "PreviousTimer")
        timerLengthMilliSeconds = PrefUtil.getPreviousTimerLengthMilliSeconds(context)
        loadProgressCountDown()
        Log.d(TAG, "Hold: " + progressHoldPercentage.progress)
        progressHoldPercentage.progress = currentCargoHoldUsage
    }

    private fun updateCountdownUI(isFinalCycle: Boolean = false) {
        updateCountDownLabel()
        val progressValue = (timerLengthMilliSeconds / 1000 - secondsRemaining).toInt()
        if (isFinalCycle) {
            progressCountdown?.setSecondaryProgress(progressValue)
//        progress_countdown.progress = ((timerLengthMilliSeconds / (miningLaserCycleTime / 1000L)) * cargoHoldTimeRemaining / 1000).toInt()
        } else {
            progressCountdown?.setProgress(progressValue)
        }
    }

    private fun updateCountDownLabel() {
        val minutesUntilFinished = secondsRemaining / 60
        val secondsInMinuteUntilFinished = secondsRemaining - minutesUntilFinished * 60
        val secondsStr = secondsInMinuteUntilFinished.toString()
        val secondsAsString = if (secondsStr.length == 2) secondsStr else "0$secondsStr"
        tvCountDown?.text =
            getString(R.string.xx_colon_yy_time, minutesUntilFinished, secondsAsString)
    }

    /**
     * To prevent dividing by zero default return is now 1
     */
    private fun calculateLongestMiningCycleTime(): Long {
        var cycleLength: Long = 1
        if (shipData.laserCount > 0) {
            cycleLength = shipData.laserCycleTime
        } else if (shipData.isDroneMining && shipData.droneCount > 0) {
            cycleLength = shipData.droneData?.calculateTrueCycleTime(currentMiningTarget) ?: 1L
        }
        Log.d(TAG, "Timer Length: $cycleLength")
        return cycleLength
    }

    private fun onTapFunction(view: View) {
        if (isTimerRunning) {
            AnalyticsUtil.sendEvent("TimerUsage", "TimerState", "Refreshed")

            // Reset Method
            view.isEnabled = false
            timerCountDown.cancel()
            onTimerFinished()
        } else {
            timerFinishDateTime = System.currentTimeMillis() + timerLengthMilliSeconds
            Log.d(TAG, "Finish Time: $timerFinishDateTime")
            // TODO: Move this to the end of the fun and record starts and stops, maybe refresh
            AnalyticsUtil.sendEvent("TimerUsage", "Started", view::class.java.simpleName)
            // Check Cargo Hold Status
            if (currentCargoHoldUsage == progressHoldPercentage.max) {
                AnalyticsUtil.sendEvent("TimerUsage", "CargoHoldVolume", "Full")
            }

            updateButtons()
        }
        startTimer()
    }

    @SuppressLint("RestrictedApi")
    private fun updateButtons() {
        Log.d(TAG, "isTimerRunning: $isTimerRunning")
        if (isTimerRunning) {
            fabGo.visibility = View.GONE
            fabStop.visibility = View.VISIBLE
            fabPause.visibility = View.VISIBLE
            tvTimerInstructions.setText(R.string.tap_to_refresh)
        } else {
            tvTimerInstructions.setText(R.string.tap_to_start)
            fabGo.visibility = View.VISIBLE
            fabStop.visibility = View.INVISIBLE
            fabPause.visibility = View.GONE
        }
        include_TimerView.isEnabled = true
    }

    /**
     * Calculates the amount of yield to add to the Cargo Hold and adds it
     * Does check [isCheckingMiningTargetCapacity] value
     */
    fun calculateMiningCollectionOnCycle(individualCycleYield: Int, totalCycleYield: Int) {
        if (isCheckingMiningTargetCapacity) {
            if (currentMiningTarget.targetCurrentCapacity <= individualCycleYield) {
                currentCargoHoldUsage += currentMiningTarget.targetCurrentCapacity
                currentMiningTarget.targetCurrentCapacity = 0
                //TODO: Update Target (btnMiningTarget) to indicate it is empty
            } else {
                for (index in 1..(totalCycleYield / individualCycleYield)) {
                    if (currentMiningTarget.targetCurrentCapacity <= individualCycleYield) {
                        currentCargoHoldUsage += currentMiningTarget.targetCurrentCapacity
                        currentMiningTarget.targetCurrentCapacity = 0
                        break
                    } else {
                        currentMiningTarget.targetCurrentCapacity -= individualCycleYield
                        currentCargoHoldUsage += individualCycleYield
                    }
                }
            }
        } else {
            currentCargoHoldUsage += totalCycleYield
        }
        if (currentCargoHoldUsage > shipData.cargoHoldVolume) {
            currentCargoHoldUsage = shipData.cargoHoldVolume
        }
        if (isCheckingMiningTargetCapacity && currentMiningTarget.targetCurrentCapacity <= 0) {
            view?.let {
                Snackbar.make(it, R.string.mining_target_empty, Snackbar.LENGTH_LONG).show()
            }
        }
        Log.d(TAG, "Updated Cargo Hold: $currentCargoHoldUsage")
        progressHoldPercentage?.progress = currentCargoHoldUsage
        val holdPercentage: Int = calculateHoldPercentage()
        Log.d(
            TAG,
            "Hold %: $holdPercentage progress: " + progressHoldPercentage?.progress + " & max: " + progressHoldPercentage.max
        )
        tvHoldPercentage.text = getString(R.string.d_percent, holdPercentage)
    }

    private fun calculateHoldPercentage(): Int {
        return ((progressHoldPercentage.progress.toDouble() / progressHoldPercentage.max.toDouble() * 100).toInt())
    }

    private fun resetUI() {
        Log.d(TAG, "resetUI")
        tvCountDown.setTextColor(defaultTextColor)
        tvCycleName.visibility = View.GONE
        tvTimerTitle.text = resources.getString(R.string.time_until_final_cycle)
        progressCountdown.softReset()
        // TODO: Check CurrentMiningTarget if set don't reset cargohold display
        context?.let {
            if (PrefUtil.isCargoHoldReset(it)) {
                currentCargoHoldUsage = 0
                progressHoldPercentage.progress = 0
                tvHoldPercentage.text = resources.getString(R.string.zero_percent)
            }
        }
        updateButtons()
        updateCountdownUI()
        context?.let {
            Log.d(TAG, "Stop Time: ${PrefUtil.getTimerFinishDateTime(it)}")
        }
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

    private fun lockScreenState(isOn: Boolean) {
        if (activity is MainActivity) {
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
        Log.d(TAG, "setupCargoHoldManagerDialog")
        // TODO: Double check this true/false logic
        val isReset = context?.run { PrefUtil.isCargoHoldReset(this) } ?: false
        if (!isReset) {
            // If user doesn't want the cargo hold reset on timer do it on tap
            context?.let {
                sharedViewModel.currentShipData.value?.let { shipData ->
                    val customView = CargoHoldManagementView(it, shipData)
                    customView.setCurrentVolume(currentCargoHoldUsage)
                    // Setup Empty Option
                    val neutralButtonListener = { _: DialogInterface, _: Int ->
                        currentCargoHoldUsage = 0
                        progressHoldPercentage.progress = currentCargoHoldUsage
                        val holdValue =
                            (currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()
                        Log.d(TAG, "Percentage: $holdValue")
                        tvHoldPercentage.text = getString(R.string.d_percent, holdValue)
                    }
                    val positiveButtonListener = { _: DialogInterface, _: Int ->
                        AnalyticsUtil.sendEvent("CargoHoldUpdate", "Update", "Clicked")
                        customView.setUpdatedVolume(-1)
                        if (customView.isValidate()) {
                            // TODO: Look at refactoring the follow cargohold process into a fun
                            currentCargoHoldUsage = customView.getUpdatedVolume()
                            progressHoldPercentage.progress = currentCargoHoldUsage
                            val holdValue =
                                (currentCargoHoldUsage / progressHoldPercentage.max.toDouble() * 100).toInt()
                            Log.d(TAG, "Percentage: $holdValue")
                            tvHoldPercentage.text = getString(R.string.d_percent, holdValue)
                            // TODO: Look at updating Timer
                        }
                    }
                    DialogUtil.createAlertDialog3OptionCustomView(
                        it,
                        R.string.cargo_hold_management,
                        customView,
                        R.string.empty,
                        neutralButtonListener,
                        R.string.update,
                        positiveButtonListener
                    )
                }
            }
        } else {
            if (progressHoldPercentage.progress == 0) {
                Log.d(TAG, "Cargohold Reset on Set true and Cargohold empty")
                view?.let {
                    Snackbar.make(it, R.string.empty_cargo_hold, Snackbar.LENGTH_LONG).show()
                }
                AnalyticsUtil.sendEvent("Cargo hold Management", "Volume", "Empty")
            } else {
                Log.d(TAG, "Cargohold Reset on Set true and NOT Cargohold empty")
                currentCargoHoldUsage = 0
                progressHoldPercentage.progress = 0
                tvHoldPercentage.text = "0%"
            }
        }
    }

    private fun setupMiningTargetDialog() {
        val customView = layoutInflater.inflate(R.layout.mining_target_info, null)
        var titleStringId = R.string.add_target
        if (currentMiningTarget.targetId != -1) {
            titleStringId = R.string.update_target
            customView.etTargetCapacity.updateInputValue(currentMiningTarget.targetCapacity)
            if (currentMiningTarget.targetCurrentCapacity < currentMiningTarget.targetCapacity) {
                customView.etTargetCurrentCapacity.updateInputValue(currentMiningTarget.targetCurrentCapacity)
                customView.etTargetCurrentCapacity.isVisible = true
            }
        }
        customView.tvTargetCapacityCheckWarning.isVisible = !isCheckingMiningTargetCapacity

        val positiveButtonListener = { _: DialogInterface, _: Int ->
            AnalyticsUtil.sendEvent("MiningTargetUpdate", "Update", "Clicked")
            val miningTargetInfo =
                context?.let { PrefUtil.getMiningTargetData(it) } ?: MiningTarget()
            miningTargetInfo.targetId = 0
            miningTargetInfo.targetCapacity = customView.etTargetCapacity.getIntValue()
            if (customView.etTargetCurrentCapacity.isVisible) {
                miningTargetInfo.targetCurrentCapacity =
                    customView.etTargetCurrentCapacity.getIntValue()
            } else {
                miningTargetInfo.targetCurrentCapacity = miningTargetInfo.targetCapacity
            }
            miningTargetInfo.targetRadiusSize = customView.etTargetRadius.getIntValue()
            currentMiningTarget = miningTargetInfo
            // val newCycleTime = DroneMath.getDroneCycleTime(droneInfo.droneCycleTime, customView.etTargetDistance.getIntValue(), customView.etTargetRadius.getIntValue(), droneInfo.droneSpeed)
            context?.let { PrefUtil.setMiningTargetData(miningTargetInfo, it) }
            if (isTimerRunning) {
                timerCountDown.cancel()
            }
            onTimerFinished()
        }
        context?.let {
            DialogUtil.createAlertDialog3OptionCustomView(
                it,
                titleStringId,
                customView,
                R.string.action_settings,
                { _: DialogInterface, _: Int -> findNavController().navigate(R.id.settings_fragment) },
                R.string.update,
                positiveButtonListener
            )
        }
    }

    private fun setupMiningDroneDialog() {
        context?.let {
            val customView = layoutInflater.inflate(R.layout.mining_drone_info, null)
            // TODO: Update Radius Value based on Mining Target
            val updateDialog = AlertDialog.Builder(it)
                .setTitle(R.string.update_drones)
                .setView(customView)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.update) { dialog, which ->
                    AnalyticsUtil.sendEvent("TimerDroneUpdate", "Update", "Clicked")
                    currentMiningTarget.targetRadiusSize = customView.etRockRadius.getIntValue()
                    currentMiningTarget.targetDistance = customView.etTargetDistance.getIntValue()
                    PrefUtil.setMiningTargetData(currentMiningTarget, it)
                    if (isTimerRunning) {
                        timerCountDown.cancel()
                    }
                    onTimerFinished()
                }
                .create()
            updateDialog.show()
        }
    }
}
