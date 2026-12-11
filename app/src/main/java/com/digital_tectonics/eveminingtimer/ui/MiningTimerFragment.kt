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
import androidx.navigation.fragment.findNavController
import com.digital_tectonics.eveminingtimer.MainActivity
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.constant.ONE_SECOND
import com.digital_tectonics.eveminingtimer.constant.TIME_INTERVAL
import com.digital_tectonics.eveminingtimer.databinding.FragmentMiningTimerBinding
import com.digital_tectonics.eveminingtimer.databinding.MiningDroneInfoBinding
import com.digital_tectonics.eveminingtimer.databinding.MiningTargetInfoBinding
import com.digital_tectonics.eveminingtimer.dialog.DialogUtil
import com.digital_tectonics.eveminingtimer.manager.SystemAlarmManager
import com.digital_tectonics.eveminingtimer.model.MiningRun
import com.digital_tectonics.eveminingtimer.model.MiningTarget
import com.digital_tectonics.eveminingtimer.model.ShipData
import com.digital_tectonics.eveminingtimer.pip.PictureInPictureActivity
import com.digital_tectonics.eveminingtimer.ui.view.CargoHoldManagementView
import com.digital_tectonics.eveminingtimer.util.AnalyticsUtil
import com.digital_tectonics.eveminingtimer.util.MiningMath
import com.digital_tectonics.eveminingtimer.util.NotificationUtil
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.viewmodels.SharedViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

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

        private const val timerBufferAmount: Long =
            5000L // Amount of Time to alarm after timer should have completed
        private var defaultTextColor: Int = 0
        private var alertTextColor: Int = 0
        private var timerLengthMilliSeconds: Long = 0
        private var secondsRemaining: Long = 0
        private var finalCycleTime: Long = 0
        private var currentCargoHoldUsage: Double = 0.0

        // The size of the hold that [currentCargoHoldUsage] is for
        private var currentCargoHoldVolume: Int = 0
    }

//    private val viewModelFactory: ViewModelProvider.Factory = ViewModelProvider.Factory
//    private val sharedViewModel: SharedViewModel by viewModels(
//            ownerProducer = { activity as FragmentActivity },
//            factoryProducer = { viewModelFactory }
//    )

    private lateinit var binding: FragmentMiningTimerBinding
    private val btnMiningSetup get() = binding.btnMiningSetup
    private val btnMiningDrone get() = binding.btnMiningDrone
    private val progressHoldPercentage get() = binding.progressHoldPercentage
    private val tvHoldPercentage get() = binding.tvHoldPercentage
    private val timerView get() = binding.includeTimerView.root
    private val progressCountdown get() = binding.includeTimerView.progressCountdown
    private val tvCountDown get() = binding.includeTimerView.tvCountDown
    private val tvCycleName get() = binding.includeTimerView.tvCycleName
    private val tvTimerTitle get() = binding.includeTimerView.tvTimerTitle
    private val tvTimerInstructions get() = binding.includeTimerView.tvTimerInstructions

    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var timerCountDown: CountDownTimer
    private lateinit var ringTone: Ringtone
    private lateinit var shipData: ShipData
    private lateinit var currentMiningTarget: MiningTarget
    private var isAlarming: Boolean = false

    // The running timer, null when it is stopped or paused
    private var miningRun: MiningRun? = null
    private var isPaused: Boolean = false

    // How the next timer starts, after a pause this is part way through a cycle
    private lateinit var laserSource: MiningMath.Source
    private lateinit var droneSource: MiningMath.Source

    // The cycles of the [miningRun] that are already in the hold
    private var deliveredLaserCycles: Long = 0
    private var deliveredDroneCycles: Long = 0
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
        binding = FragmentMiningTimerBinding.inflate(inflater, container, false)
        defaultTextColor = resources.getColor(R.color.white)
        alertTextColor = resources.getColor(R.color.red)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d(TAG, "onViewCreated()")
        timerView.setOnClickListener { v ->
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
            sharedViewModel.stopTimer()
            cancelCountDown()
            onTimerFinished()
            lockScreenState(false)
            AnalyticsUtil.sendEvent("FAB_Stop")
        }

        fabPause = view.findViewById(R.id.fab_pause)
        fabPause.setOnClickListener {
            sharedViewModel.stopTimer()
            pauseTimer()
            lockScreenState(false)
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
        } else {
            btnMiningDrone.visibility = View.GONE
        }
        // TODO: Update colors for timer

        if (activity is MainActivity) {
            ringTone = (activity as MainActivity).getRingtone()
        }

        isCheckingMiningTargetCapacity =
            context?.let { PrefUtil.isMiningTargetCapacityCheck(it) } ?: false
        initTimer()
        //TODO: remove background timer, hide notification
        context?.let {
            SystemAlarmManager.clearAlarm(it)
            NotificationUtil.hideTimerNotification(it)
        }
    }

    override fun onPause() {
        Log.d(TAG, "onPause")
        super.onPause()

        val run = miningRun
        if (isTimerRunning && run != null) {
            Log.d(TAG, "Timer Running")
            addDeliveries(run)
            cancelCountDown()
            //TODO: start background timer and show notification
            activity?.let { activityContext: Context ->
                val now = System.currentTimeMillis()
                // Alert for the final cycle, or when the hold is full if that is already running
                val alertDateTime =
                    if (now < run.finalCycleDateTime) run.finalCycleDateTime else run.fullDateTime
                val wakeUpTime = SystemAlarmManager.setAlarm(
                    activityContext.applicationContext,
                    SystemAlarmManager.getNowSeconds(),
                    ((alertDateTime - now) / ONE_SECOND).coerceAtLeast(0),
                )
                NotificationUtil.showTimerRunning(activityContext, wakeUpTime)
            }
        }

        context?.let {
            PrefUtil.setPreviousTimerLengthSeconds(it, timerLengthMilliSeconds)
            PrefUtil.setSecondsRemaining(it, secondsRemaining)
            PrefUtil.setTimerFinishDateTime(run?.finalCycleDateTime ?: 0, it)
            PrefUtil.setMiningRun(it, run)
        }
        Log.d(TAG, "SecondsRemaining: $secondsRemaining Hold: $currentCargoHoldUsage")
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
        val context = context ?: return
        val savedRun = PrefUtil.getMiningRun(context)
        val finishDateTime = PrefUtil.getTimerFinishDateTime(context)

        if (currentCargoHoldVolume != shipData.cargoHoldVolume) { // A different ship
            currentCargoHoldVolume = shipData.cargoHoldVolume
            currentCargoHoldUsage = 0.0
        }
        isTimerRunning = false
        miningRun = null
        if (savedRun != null && savedRun.isFor(shipData, currentMiningTarget)) {
            if (finishDateTime > 0) {
                val now = System.currentTimeMillis()
                currentCargoHoldUsage = savedRun.getHoldUsage(now)
                if (now < savedRun.fullDateTime) {
                    resumeTimer(savedRun, now)
                    return
                }
            } else { // Stopped from the notification
                currentCargoHoldUsage = PrefUtil.getCargoHoldUsage(context).toDouble()
            }
        }
        PrefUtil.setTimerFinishDateTime(0, context)
        PrefUtil.setMiningRun(context, null)
        setupNewTimer()
    }

    /**
     * Continue the timer that was running when the screen was closed
     */
    private fun resumeTimer(run: MiningRun, now: Long) {
        miningRun = run
        isPaused = false
        deliveredLaserCycles = run.lasers.completedCycles(now - run.startDateTime)
        deliveredDroneCycles = run.drones.completedCycles(now - run.startDateTime)
        laserSource = run.lasers
        droneSource = run.drones
        finalCycleTime = run.fullDateTime - run.finalCycleDateTime
        timerLengthMilliSeconds = PrefUtil.getPreviousTimerLengthMilliSeconds(context)
        tvTimerInstructions.text = resources.getString(R.string.tap_to_refresh)
        loadProgressCountDown()
        updateHoldDisplay()
        startTimer(run)
    }

    /**
     * Get everything ready for the timer to be started
     */
    private fun setupNewTimer() {
        isPaused = false
        laserSource = shipData.getLaserSource()
        droneSource = shipData.getDroneSource(currentMiningTarget)
        // TODO: Check CurrentMiningTarget if set don't reset cargohold display
        if (PrefUtil.isCargoHoldReset(context)) {
            currentCargoHoldUsage = 0.0
        }
        updateTimerLength()
        resetUI()
    }

    /**
     * The time that is needed to fill what is left of the hold
     */
    private fun calculateTimerLength(): MiningMath.TimerLength {
        // A full hold has to be emptied before mining again
        val usedVolume = if (isHoldFull()) 0.0 else currentCargoHoldUsage
        return MiningMath.timerLength(
            shipData.cargoHoldVolume - usedVolume,
            listOf(laserSource, droneSource),
            shipData.getMainCycleTime(currentMiningTarget),
        )
    }

    private fun updateTimerLength() {
        val timerLength = calculateTimerLength()
        timerLengthMilliSeconds = timerLength.untilFinalCycle
        finalCycleTime = timerLength.finalCycle
        secondsRemaining = timerLengthMilliSeconds / ONE_SECOND
        loadProgressCountDown()
        AnalyticsUtil.sendEvent(
            "Timer",
            "Length",
            (timerLengthMilliSeconds / progressCountdown.getSections() / ONE_SECOND).toString()
        )
    }

    private fun isHoldFull(): Boolean = currentCargoHoldUsage >= shipData.cargoHoldVolume

    private fun startNewTimer() {
        if (isHoldFull()) {
            currentCargoHoldUsage = 0.0
            updateHoldDisplay()
        }
        val timerLength = calculateTimerLength()
        finalCycleTime = timerLength.finalCycle
        if (!isPaused) {
            timerLengthMilliSeconds = timerLength.untilFinalCycle
            loadProgressCountDown()
        }
        isPaused = false
        deliveredLaserCycles = 0
        deliveredDroneCycles = 0
        val run = MiningRun(
            System.currentTimeMillis(),
            timerLength,
            shipData.cargoHoldVolume,
            currentCargoHoldUsage,
            laserSource,
            droneSource,
        )
        miningRun = run
        startTimer(run)
    }

    private fun startTimer(run: MiningRun) {
        isTimerRunning = true
        lockScreenState(true)
        /**
         * CountDownTimer amount is based on the time until the hold is full
         * + timerBufferAmount (Allow for Alarm to be heard)
         */
        timerCountDown = object : CountDownTimer(
            run.fullDateTime - System.currentTimeMillis() + timerBufferAmount,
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
                    } else if (finalCycleTime + timerBufferAmount >= millisUntilFinished) {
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
                        secondsRemaining = (millisUntilFinished - timerBufferAmount) / ONE_SECOND
                        updateCountdownUI(true)
                    } else {
                        if (ringTone.isPlaying) {
                            stopAlarmSound()
                        }
                        secondsRemaining =
                            (millisUntilFinished - finalCycleTime - timerBufferAmount) / ONE_SECOND
                        updateCountdownUI()
                    }
                    addDeliveries(run)
                } else {
                    this.cancel()
                }
            }
        }.start()
        updateButtons()
    }

    private fun cancelCountDown() {
        if (::timerCountDown.isInitialized) {
            timerCountDown.cancel()
        }
    }

    /**
     * Adds the ore of every cycle that has finished since the last time
     */
    private fun addDeliveries(run: MiningRun) {
        val elapsedTime = System.currentTimeMillis() - run.startDateTime

        val laserCycles = run.lasers.completedCycles(elapsedTime)
        if (laserCycles > deliveredLaserCycles) {
            val newCycles = laserCycles - deliveredLaserCycles
            deliveredLaserCycles = laserCycles
            addToCargoHold(newCycles * shipData.laserCount, shipData.laserYieldVolume)
            if (context?.let { PrefUtil.getAlertOnCycle(it) } == true) {
                playAlarmSound()
            }
        }
        val droneCycles = run.drones.completedCycles(elapsedTime)
        if (droneCycles > deliveredDroneCycles) {
            val newCycles = droneCycles - deliveredDroneCycles
            deliveredDroneCycles = droneCycles
            addToCargoHold(
                newCycles * shipData.droneCount,
                shipData.droneData?.droneYieldSize ?: 0f,
            )
        }
    }

    private fun onTimerFinished() {
        isTimerRunning = false
        isAlarming = false
        miningRun = null
        if (ringTone.isPlaying) {
            stopAlarmSound()
        }
        context?.run {
            PrefUtil.setTimerFinishDateTime(0, this)
            PrefUtil.setMiningRun(this, null)
        }
        // Refill the Mining Target
        currentMiningTarget.targetCurrentCapacity = currentMiningTarget.targetCapacity.toFloat()
        setupNewTimer()
    }

    /**
     * Stops the timer, and keeps how far the cycles are so it can be continued
     */
    private fun pauseTimer() {
        val run = miningRun ?: return
        cancelCountDown()
        holdCycles(run)
        isTimerRunning = false
        isAlarming = false
        isPaused = true
        miningRun = null
        if (ringTone.isPlaying) {
            stopAlarmSound()
        }
        context?.run {
            PrefUtil.setTimerFinishDateTime(0, this)
            PrefUtil.setMiningRun(this, null)
        }
        fabGo.visibility = View.VISIBLE
        fabPause.visibility = View.GONE
    }

    private fun holdCycles(run: MiningRun) {
        addDeliveries(run)
        val elapsedTime = System.currentTimeMillis() - run.startDateTime
        laserSource = run.lasers.after(elapsedTime)
        droneSource = run.drones.after(elapsedTime)
    }

    /**
     * The user knows better how much there is in the hold, so the timer is changed to match
     */
    private fun setCargoHoldUsage(volume: Double) {
        miningRun?.let {
            cancelCountDown()
            holdCycles(it)
        }
        currentCargoHoldUsage = volume
        updateHoldDisplay()
        resetCountdownDisplay()
        updateTimerLength()
        updateCountdownUI()
        if (isTimerRunning) {
            startNewTimer()
        }
    }

    private fun loadProgressCountDown() {
        progressCountdown.setMaxValue(timerLengthMilliSeconds)
        val sectionCount =
            (timerLengthMilliSeconds / shipData.getMainCycleTime(currentMiningTarget)).toInt()
        Log.d(TAG, "Section Count: $sectionCount")
        progressCountdown.setSections(sectionCount)
    }

    private fun updateCountdownUI(isFinalCycle: Boolean = false) {
        updateCountDownLabel()
        val progressValue = (timerLengthMilliSeconds / 1000 - secondsRemaining).toInt()
        if (isFinalCycle) {
            progressCountdown.setSecondaryProgress(progressValue)
//        progress_countdown.progress = ((timerLengthMilliSeconds / (miningLaserCycleTime / 1000L)) * cargoHoldTimeRemaining / 1000).toInt()
        } else {
            progressCountdown.setProgress(progressValue)
        }
    }

    private fun updateCountDownLabel() {
        val minutesUntilFinished = secondsRemaining / 60
        val secondsInMinuteUntilFinished = secondsRemaining - minutesUntilFinished * 60
        val secondsStr = secondsInMinuteUntilFinished.toString()
        val secondsAsString = if (secondsStr.length == 2) secondsStr else "0$secondsStr"
        tvCountDown.text =
            getString(R.string.xx_colon_yy_time, minutesUntilFinished, secondsAsString)
    }

    private fun onTapFunction(view: View) {
        if (isTimerRunning) {
            AnalyticsUtil.sendEvent("TimerUsage", "TimerState", "Refreshed")

            // Reset Method
            view.isEnabled = false
            miningRun?.let { addDeliveries(it) }
            cancelCountDown()
            onTimerFinished()
        } else {
            (activity as? MainActivity)?.requestTimerPermissions()
            // TODO: Move this to the end of the fun and record starts and stops, maybe refresh
            AnalyticsUtil.sendEvent("TimerUsage", "Started", view::class.java.simpleName)
            // Check Cargo Hold Status
            if (isHoldFull()) {
                AnalyticsUtil.sendEvent("TimerUsage", "CargoHoldVolume", "Full")
            }
        }
        startNewTimer()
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
        timerView.isEnabled = true
    }

    /**
     * Adds the yield to the Cargo Hold
     * Does check [isCheckingMiningTargetCapacity] value
     *
     * @param count is the number of lasers or drones that delivered [yieldSize]
     */
    private fun addToCargoHold(count: Long, yieldSize: Float) {
        var volume = count * yieldSize.toDouble()
        if (isCheckingMiningTargetCapacity) {
            volume = volume.coerceAtMost(currentMiningTarget.targetCurrentCapacity.toDouble())
            currentMiningTarget.targetCurrentCapacity -= volume.toFloat()
            if (currentMiningTarget.targetCurrentCapacity < 1) {
                //TODO: Update Target (btnMiningTarget) to indicate it is empty
                isAlarming = true
                view?.let {
                    Snackbar.make(it, R.string.mining_target_empty, Snackbar.LENGTH_LONG).show()
                }
            }
        }
        currentCargoHoldUsage =
            (currentCargoHoldUsage + volume).coerceAtMost(shipData.cargoHoldVolume.toDouble())
        Log.d(TAG, "Updated Cargo Hold: $currentCargoHoldUsage")
        updateHoldDisplay()
    }

    private fun updateHoldDisplay() {
        progressHoldPercentage.progress = currentCargoHoldUsage.toInt()
        tvHoldPercentage.text = getString(R.string.d_percent, calculateHoldPercentage())
    }

    private fun calculateHoldPercentage(): Int {
        return ((progressHoldPercentage.progress.toDouble() / progressHoldPercentage.max.toDouble() * 100).toInt())
    }

    private fun resetUI() {
        Log.d(TAG, "resetUI")
        resetCountdownDisplay()
        updateHoldDisplay()
        updateButtons()
        updateCountdownUI()
    }

    private fun resetCountdownDisplay() {
        tvCountDown.setTextColor(defaultTextColor)
        tvCycleName.visibility = View.GONE
        tvTimerTitle.text = resources.getString(R.string.time_until_final_cycle)
        progressCountdown.softReset()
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
                    customView.setCurrentVolume(currentCargoHoldUsage.toInt())
                    // Setup Empty Option
                    val neutralButtonListener = { _: DialogInterface, _: Int ->
                        setCargoHoldUsage(0.0)
                    }
                    val positiveButtonListener = { _: DialogInterface, _: Int ->
                        AnalyticsUtil.sendEvent("CargoHoldUpdate", "Update", "Clicked")
                        customView.setUpdatedVolume(-1)
                        if (customView.isValidate()) {
                            setCargoHoldUsage(customView.getUpdatedVolume().toDouble())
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
                setCargoHoldUsage(0.0)
            }
        }
    }

    private fun setupMiningTargetDialog() {
        val customView = MiningTargetInfoBinding.inflate(layoutInflater)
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
                    customView.etTargetCurrentCapacity.getFloatValue()
            } else {
                miningTargetInfo.targetCurrentCapacity = miningTargetInfo.targetCapacity.toFloat()
            }
            miningTargetInfo.targetRadiusSize = customView.etTargetRadius.getIntValue()
            currentMiningTarget = miningTargetInfo
            // val newCycleTime = DroneMath.getDroneCycleTime(droneInfo.droneCycleTime, customView.etTargetDistance.getIntValue(), customView.etTargetRadius.getIntValue(), droneInfo.droneSpeed)
            context?.let { PrefUtil.setMiningTargetData(miningTargetInfo, it) }
            cancelCountDown()
            onTimerFinished()
        }
        context?.let {
            DialogUtil.createAlertDialog3OptionCustomView(
                it,
                titleStringId,
                customView.root,
                R.string.action_settings,
                { _: DialogInterface, _: Int -> findNavController().navigate(R.id.settings_fragment) },
                R.string.update,
                positiveButtonListener
            )
        }
    }

    private fun setupMiningDroneDialog() {
        context?.let {
            val customView = MiningDroneInfoBinding.inflate(layoutInflater)
            customView.etRockRadius.updateInputValue(currentMiningTarget.targetRadiusSize)
            customView.etTargetDistance.updateInputValue(currentMiningTarget.targetDistance)
            val updateDialog = AlertDialog.Builder(it)
                .setTitle(R.string.update_drones)
                .setView(customView.root)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.update) { dialog, which ->
                    AnalyticsUtil.sendEvent("TimerDroneUpdate", "Update", "Clicked")
                    currentMiningTarget.targetRadiusSize = customView.etRockRadius.getIntValue()
                    currentMiningTarget.targetDistance = customView.etTargetDistance.getIntValue()
                    PrefUtil.setMiningTargetData(currentMiningTarget, it)
                    cancelCountDown()
                    onTimerFinished()
                }
                .create()
            updateDialog.show()
        }
    }
}
