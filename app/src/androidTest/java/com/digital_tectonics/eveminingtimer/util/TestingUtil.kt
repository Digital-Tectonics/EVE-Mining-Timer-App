/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.util

import android.util.Log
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
                    description.appendText(" Child at position $position in parent")
                    parentMatcher.describeTo(description)
                }

                override fun matchesSafely(view: View): Boolean {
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

        /**
         * Get the count of child views within the parent
         * @param parentMatcher [Matcher<View>]
         * @param childViewClass [Class<T>]
         * @return [Int]
         */
        fun <T> getCountOfChildOfType(parentMatcher: Matcher<View>, childViewClass: Class<T>): Int {
            val viewSetup = object : TypeSafeMatcher<View>() {
                var childViewCount = 0
                override fun describeTo(description: Description) {
                    description.appendText(" parent Found")
                    parentMatcher.describeTo(description)
                }

                public override fun matchesSafely(view: View): Boolean {
                    val parent = view.parent
                    Log.d("TEST", "Parent: ${parent.javaClass}, View: ${view.javaClass}")
                    return if (parent is ViewGroup && parentMatcher.matches(parent)
                            && view.javaClass == childViewClass) {
                        this.childViewCount = parent.childCount
                        true
                    } else {
                        false
                    }
                }
            }
            Log.d("TEST", "Count: ${viewSetup.childViewCount}")
            return viewSetup.childViewCount
        }


        fun getCountOfChildOfView(parentMatcher: Matcher<View>): Int {
            val viewSetup = object : TypeSafeMatcher<View>() {
                var childViewCount = 0
                override fun describeTo(description: Description) {
                    description.appendText(" parent Found")
                    parentMatcher.describeTo(description)
                }

                override fun matchesSafely(view: View): Boolean {
                    val parent = view.parent
                    Log.d("TEST", "Parent: ${parent.javaClass}, View: ${view.javaClass}")
                    return if (parent is ViewGroup && parentMatcher.matches(parent)) {
                        this.childViewCount = parent.childCount
                        true
                    } else {
                        false
                    }
                }
            }
            Log.d("TEST", "Count: ${viewSetup.childViewCount}")
            return viewSetup.childViewCount
        }
    }
}
