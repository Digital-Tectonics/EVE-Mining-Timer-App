/**
 * Copyright (C) 2019 Digital Tectonics
 */
package com.digital_tectonics.eveminingtimer.viewmodels

import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * SharedViewModel
 *
 * @author Daniel Randall on 10/24/2019
 */
class SharedViewModel : ViewModel() {
    companion object {
        val TAG: String = SharedViewModel::class.java.simpleName

        const val ONE_SECOND = 1000L
        const val COUNTDOWN_TIME_MIN = 2400L * ONE_SECOND
    }

    private val _timeDisplay: MutableLiveData<Long> = MutableLiveData(0L)
    val timeDisplay: LiveData<Long> get() = _timeDisplay

    private val timer: CountDownTimer

    init {
        timer = object : CountDownTimer(COUNTDOWN_TIME_MIN, ONE_SECOND) {
            override fun onTick(millisUntilFinished: Long) {

            }

            override fun onFinish() {

            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timer.cancel()
    }
}