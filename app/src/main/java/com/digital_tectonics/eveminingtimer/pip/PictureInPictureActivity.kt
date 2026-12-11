/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.pip

import android.app.PictureInPictureParams
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.pip.ui.TimerPipFragment
import com.digital_tectonics.eveminingtimer.pip.ui.base.BasePipFragment

/**
 * PictureInPictureActivity
 *
 * @author Daniel Randall on 9/8/2020
 */
@RequiresApi(Build.VERSION_CODES.N)
class PictureInPictureActivity : AppCompatActivity() {
    private lateinit var childFragment: BasePipFragment
    private lateinit var intentFilter: IntentFilter
    private lateinit var inputReceiver: BroadcastReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        setContentView(R.layout.activity_pip)
        setupChildFragment(intent)
    }

    override fun onResume() {
        super.onResume()
        if (::childFragment.isInitialized) {
            inputReceiver = childFragment.inputReceiver
            intentFilter = childFragment.intentFilter
            childFragment.updateWithIntentData(intent)

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val pipParams = PictureInPictureParams.Builder()
                        .setActions(childFragment.setup(this))
                        .build()
                    this.enterPictureInPictureMode(pipParams)
                } else {
                    this.enterPictureInPictureMode()
                }
            } catch (error: IllegalStateException) {
                Toast.makeText(
                    applicationContext, error.toString(),
                    Toast.LENGTH_LONG
                ).show()
                // TODO: Log / save and remove the option for the user's view
                finish()
            }
        } else {
            finish()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        if (isInPictureInPictureMode) {
            ContextCompat.registerReceiver(
                this, inputReceiver, intentFilter, ContextCompat.RECEIVER_NOT_EXPORTED
            )
            // Hide the full-screen UI (controls, etc.) while in picture-in-picture mode.
        } else {
            if (::inputReceiver.isInitialized) {
                try {
                    unregisterReceiver(inputReceiver)
                } catch (exception: IllegalArgumentException) {
                    Log.d(TAG, "Error: $exception")
                }
            }
            finish()
            // Restore the full-screen UI.
        }
    }

    override fun onUserLeaveHint() {
        if (userWantsToBeInPipModeNow()) {
            enterPictureInPictureMode()
        }
    }

    private fun userWantsToBeInPipModeNow(): Boolean {
        return true
    }

    private fun setupChildFragment(intent: Intent) {
        val bundle = intent.extras
        childFragment = if (bundle != null) {
             when (bundle.getInt(PIP_FRAGMENT_ID, 0)) {
                else -> TimerPipFragment()
            }
        } else {
            TimerPipFragment()
        }

        if (::childFragment.isInitialized) {
            val pipNav = supportFragmentManager.beginTransaction() // Begin the transaction
            pipNav.replace(R.id.pipPrimaryLayout, childFragment)
            pipNav.commit()
        }
    }

    companion object {
        val TAG: String = PictureInPictureActivity::class.java.simpleName

        const val PIP_FRAGMENT_ID = "PIP_FRAGMENT_ID"
        // Feature Usage TAG
        const val FEATURE_PIP = "PIP"
    }
}
