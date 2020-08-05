/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import android.view.View
import android.view.ViewGroup
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.TypeSafeMatcher

/**
 * TestingUtil
 *
 * @author Daniel Randall on 8/4/2020
 */
class TestingUtil {
    companion object {
        val TAG: String = TestingUtil::class.java.simpleName

        /**
         * Find a child view at position
         * @param parentMatcher [Matcher<View>]
         * @param position [Int]
         */
        fun childAtPosition(
                parentMatcher: Matcher<View>,
                position: Int
        ): Matcher<View> {

            return object : TypeSafeMatcher<View>() {
                override fun describeTo(description: Description) {
                    description.appendText("Child at position $position in parent ")
                    parentMatcher.describeTo(description)
                }

                public override fun matchesSafely(view: View): Boolean {
                    val parent = view.parent
                    return parent is ViewGroup && parentMatcher.matches(parent)
                            && view == parent.getChildAt(position)
                }
            }
        }

        /**
         * Find a nested child view at position
         * @param parentMatcher [Matcher<View>]
         * @param position [Int]
         */
        fun nestedChildAtPosition(
                parentMatcher: Matcher<View>,
                position: Int
        ): Matcher<View> {
            return nestedChildAtPosition(parentMatcher, position, 0)
        }

        /**
         * Find a nested child view at position
         * @param parentMatcher [Matcher<View>]
         * @param topPosition [Int]
         * @param nestedPosition [Int]
         */
        fun nestedChildAtPosition(
                    parentMatcher: Matcher<View>,
                    topPosition: Int,
                    nestedPosition: Int
            ): Matcher<View> {

            return childAtPosition(
                    childAtPosition(
                            parentMatcher,
                            topPosition
                    ),
                    nestedPosition
            )
        }
    }
}
