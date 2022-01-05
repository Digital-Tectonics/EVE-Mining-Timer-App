/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.preference.PreferenceManager
import android.util.Log
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.filters.LargeTest
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner
import androidx.test.platform.app.InstrumentationRegistry.getInstrumentation
import androidx.test.rule.ActivityTestRule
import com.digital_tectonics.eveminingtimer.action.DockFragmentUIActions
import com.digital_tectonics.eveminingtimer.action.MainActivityUIActions
import com.digital_tectonics.eveminingtimer.action.MiningSetupFragmentUIAction
import com.digital_tectonics.eveminingtimer.ui.DockFragment
import com.digital_tectonics.eveminingtimer.ui.MiningSetupFragment
import com.digital_tectonics.eveminingtimer.ui.MiningTimerFragment
import com.digital_tectonics.eveminingtimer.util.PrefUtil
import com.digital_tectonics.eveminingtimer.util.TestingUtil
import com.google.gson.Gson
import org.hamcrest.Matchers.`is`
import org.hamcrest.Matchers.allOf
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
@RunWith(AndroidJUnit4ClassRunner::class)
class MainActivityTest {

    @Before
    fun beforeTests() {
        val context = getInstrumentation().targetContext
        // Clear the Ship Data
        PrefUtil.setShipData(context, null)
    }

    @Rule
    @JvmField
    var activityTestRule = ActivityTestRule(MainActivity::class.java)

    /**
     * Check what a new user would see - The Dock Screen
     */
    @Test
    fun firstTimeAppStartup() {
//        runBlocking {
//            val localShipDb = LocalShipDb.getDatabase(
//                    getInstrumentation().targetContext,
//                    this
//            )
//            localShipDb.shipDao().deleteAll()
//            localShipDb.populateDB()
//        }
        val firstTitleId = DockFragment.TITLE ?: 0
        val toolbarTitleLabel = MainActivityUIActions.getToolbarTitleLabel()
        toolbarTitleLabel.check(matches(withText(firstTitleId)))
        val shipsDisplayed = DockFragmentUIActions.getShipsDisplayedCount()
        Log.d(TAG, "shipsDisplayed: $shipsDisplayed")
        // TODO: Compare the number of Ships displayed
//        if (EVEMiningTimerApplication.SHIP_ENTITY_DEFAULT_COUNT >= shipsDisplayed) {
//            fail("Required: ${EVEMiningTimerApplication.SHIP_ENTITY_DEFAULT_COUNT}, Found: $shipsDisplayed");
//        }
//        DockFragmentUIActions.compare()
    }

    @Test
    fun goToDockLeftHandNav() {
        Thread.sleep(ONE_SECOND)
        val lefHandNavMenu = MainActivityUIActions.getLeftHandNavMenuButton()
//        val appCompatImageButton = onView(
//                allOf(withContentDescription("Navigate up"),
//                        TestingUtil.childAtPosition(
//                                allOf(withId(R.id.toolbar),
//                                        TestingUtil.childAtPosition(
//                                                withClassName(`is`("androidx.constraintlayout.widget.ConstraintLayout")),
//                                                2)),
//                                0),
//                        isDisplayed()))
        lefHandNavMenu.perform(click())
        Thread.sleep(ONE_SECOND)
        MainActivityUIActions.getLeftHandNavHeaderView()
    }

    @Test
    fun testMiningSetupFragment() {
        MainActivityUIActions.goToFragment(
                R.string.action_setup,
                MiningSetupFragment.TITLE ?: 0
        )
        MiningSetupFragmentUIAction.clickCalculateTimerButton()
        val fragmentTitleId = MiningTimerFragment.TITLE ?: 0
        val toolbarTitleLabel = MainActivityUIActions.getToolbarTitleLabel()
        toolbarTitleLabel.check(matches(withText(fragmentTitleId)))
    }

    @Deprecated("Test needs to be reworked")
    @Test
    fun mainActivityTest() {
//        if (PrefUtil.getStoredShips(getInstrumentation().targetContext).isNullOrEmpty()) {
//            val textView = onView(
//                    allOf(withId(R.id.tvTitle), withText(SETUP_TEXT),
//                            TestingUtil.childAtPosition(
//                                    TestingUtil.childAtPosition(
//                                            withId(R.id.toolbar),
//                                            0),
//                                    1),
//                            isDisplayed()))
//            textView.check(matches(withText(SETUP_TEXT)))
//
//            val appCompatButton = onView(
//                    allOf(withId(R.id.saveBtn), withText("Calculate Timer"),
//                            TestingUtil.childAtPosition(
//                                    TestingUtil.childAtPosition(
//                                            withClassName(`is`("android.widget.ScrollView")),
//                                            0),
//                                    9)))
//            appCompatButton.perform(scrollTo(), click())
//
//            val constraintLayout = onView(
//                    allOf(withId(R.id.include_TimerView),
//                            TestingUtil.childAtPosition(
//                                    TestingUtil.childAtPosition(
//                                            withId(R.id.fragmentContainer),
//                                            0),
//                                    0),
//                            isDisplayed()))
//            constraintLayout.perform(click())
//
//            Thread.sleep(FIVE_SECONDS)
//
//            val imageButton = onView(
//                    allOf(withId(R.id.fab_stop),
//                            TestingUtil.childAtPosition(
//                                    TestingUtil.childAtPosition(
//                                            withId(R.id.fragmentContainer),
//                                            0),
//                                    2),
//                            isDisplayed()))
//            imageButton.check(matches(isDisplayed()))
//        }
    }

    companion object {
        val TAG = MainActivityTest::class.java.simpleName

        const val SETUP_TEXT = "Setup"
        // Times
        const val ONE_SECOND: Long = 1000L
        const val FIVE_SECONDS = 5000L
    }
}
