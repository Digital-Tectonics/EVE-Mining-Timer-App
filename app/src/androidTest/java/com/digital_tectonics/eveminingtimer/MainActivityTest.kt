/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.content.SharedPreferences
import android.preference.PreferenceManager
import android.view.View
import android.view.ViewGroup
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry.getInstrumentation
import androidx.test.rule.ActivityTestRule
import androidx.test.runner.AndroidJUnit4
import com.digital_tectonics.eveminingtimer.ui.DockFragment
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.Matchers.`is`
import org.hamcrest.Matchers.allOf
import org.hamcrest.TypeSafeMatcher
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * MainActivityTest
 *
 * @author Daniel Randall on 7/20/18.
 */
@LargeTest
@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    private lateinit var sharedPreferences: SharedPreferences

    @Before
    fun beforeTests() {
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(getInstrumentation().targetContext)
        // Clear the Ship Data
        PrefUtil.setShipData(getInstrumentation().targetContext, null)
    }

    @Rule
    @JvmField
    var activityTestRule = ActivityTestRule(MainActivity::class.java)

    /**
     * Check what a new user would see
     */
    @Test
    fun firstTimeAppStartup() {
        val firstTitleId = DockFragment.TITLE ?: 0
        val labelTitle = onView(
                allOf(withId(R.id.tvTitle), withText(firstTitleId),
                        childAtPosition(
                                childAtPosition(
                                        withId(R.id.toolbar),
                                        1),
                                0),
                        isDisplayed()))
        labelTitle.check(matches(withText(firstTitleId)))
    }

    @Test
    fun goToDockLeftHandNav() {
        Thread.sleep(FIVE_SECONDS)
        val appCompatImageButton = onView(
                allOf(withContentDescription("Navigate up"),
                        childAtPosition(
                                allOf(withId(R.id.toolbar),
                                        childAtPosition(
                                                withClassName(`is`("androidx.constraintlayout.widget.ConstraintLayout")),
                                                2)),
                                0),
                        isDisplayed()))
        appCompatImageButton.perform(click())
    }

    @Test
    fun mainActivityTest() {
        if (sharedPreferences.getString(PrefUtil.STORED_SHIP, "").isEmpty()) {
            val textView = onView(
                    allOf(withId(R.id.tvTitle), withText("Setup"),
                            childAtPosition(
                                    childAtPosition(
                                            withId(R.id.toolbar),
                                            0),
                                    1),
                            isDisplayed()))
            textView.check(matches(withText("Setup")))

            val appCompatButton = onView(
                    allOf(withId(R.id.saveBtn), withText("Calculate Timer"),
                            childAtPosition(
                                    childAtPosition(
                                            withClassName(`is`("android.widget.ScrollView")),
                                            0),
                                    9)))
            appCompatButton.perform(scrollTo(), click())

            val constraintLayout = onView(
                    allOf(withId(R.id.include_TimerView),
                            childAtPosition(
                                    childAtPosition(
                                            withId(R.id.fragmentContainer),
                                            0),
                                    0),
                            isDisplayed()))
            constraintLayout.perform(click())

            Thread.sleep(FIVE_SECONDS)

            val imageButton = onView(
                    allOf(withId(R.id.fab_stop),
                            childAtPosition(
                                    childAtPosition(
                                            withId(R.id.fragmentContainer),
                                            0),
                                    2),
                            isDisplayed()))
            imageButton.check(matches(isDisplayed()))
        }
    }

    private fun childAtPosition(
            parentMatcher: Matcher<View>, position: Int): Matcher<View> {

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

    companion object {
        val TAG = MainActivityTest::class.java.simpleName

        const val FIVE_SECONDS = 5000L
    }
}
