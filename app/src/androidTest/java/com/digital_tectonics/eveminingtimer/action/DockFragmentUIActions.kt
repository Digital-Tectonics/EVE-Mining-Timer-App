/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.action

import android.view.View
import android.view.ViewGroup
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.BoundedMatcher
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.espresso.matcher.ViewMatchers.withClassName
import androidx.test.espresso.matcher.ViewMatchers.withId
import com.digital_tectonics.eveminingtimer.EVEMiningTimerApplication
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.ui.view.ShipSummaryView
import com.digital_tectonics.eveminingtimer.util.TestingUtil
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.core.StringContains.containsString


/**
 * DockFragmentUIActions
 *
 * @author Daniel Randall on 8/5/2020
 */
class DockFragmentUIActions {
    companion object {
        val TAG: String = DockFragmentUIActions::class.java.simpleName

        fun getShipsDisplayedCount(): Int {
            val test = TestingUtil.childAtPosition(ViewMatchers.withId(R.id.rcvShipList), 1)
            ViewMatchers.withId(R.id.rcvShipList).toString()
//            return TestingUtil.getCountOfChildOfType(ViewMatchers.withId(R.id.rcvShipList), ShipSummaryView::class.java)
            return TestingUtil.getCountOfChildOfView(ViewMatchers.withId(R.id.rcvShipList))
        }

        fun compare() {
            onView(withId(R.id.rcvShipList)).check(matches(withChildViewCount(
                    EVEMiningTimerApplication.SHIP_ENTITY_DEFAULT_COUNT,
                    withClassName(containsString(ShipSummaryView.TAG)))))
        }

        fun withChildViewCount(count: Int, childMatcher: Matcher<View?>): Matcher<View?>? {
            return object : BoundedMatcher<View?, ViewGroup>(ViewGroup::class.java) {
                override fun matchesSafely(viewGroup: ViewGroup): Boolean {
                    var matchCount = 0
                    for (i in 0 until viewGroup.childCount) {
                        if (childMatcher.matches(viewGroup.getChildAt(i))) {
                            matchCount++
                        }
                    }
                    return matchCount == count
                }

                override fun describeTo(description: Description) {
                    description.appendText("ViewGroup with child-count=$count and ")
                    childMatcher.describeTo(description)
                }
            }
        }
    }
}
