/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.action

import androidx.test.espresso.Espresso
import androidx.test.espresso.ViewInteraction
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.matcher.ViewMatchers
import com.digital_tectonics.eveminingtimer.R
import org.hamcrest.Matchers

/**
 * MiningSetupFragmentUIAction
 *
 * @author Daniel Randall on 8/4/2020
 */
class MiningSetupFragmentUIAction {
    companion object {
        val TAG: String = MiningSetupFragmentUIAction::class.java.simpleName

        private var calculateTimerButton: ViewInteraction? = null

        fun clickCalculateTimerButton() {
            val calculateTimerButton = Espresso.onView(
                    Matchers.allOf(
                            ViewMatchers.withId(R.id.saveBtn),
                            ViewMatchers.withText(R.string.calculate_timer)
                    )
            )
            calculateTimerButton.perform(ViewActions.scrollTo(), ViewActions.click())
        }
    }
}
