/**
 * Copyright (C) 2020 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.action

import androidx.annotation.StringRes
import androidx.test.espresso.Espresso
import androidx.test.espresso.ViewInteraction
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.assertion.ViewAssertions
import androidx.test.espresso.matcher.ViewMatchers
import com.digital_tectonics.eveminingtimer.MainActivityTest
import com.digital_tectonics.eveminingtimer.R
import com.digital_tectonics.eveminingtimer.util.TestingUtil
import org.hamcrest.Matchers

/**
 * MainActivityUIActions
 *
 * @author Daniel Randall on 8/4/2020
 */
class MainActivityUIActions {
    companion object {
        val TAG: String = MainActivityUIActions::class.java.simpleName

        private const val NAV_MENU_DESCRIPTION = "Navigate up"

        /**
         * Get Toolbar Title TextView
         */
        fun getToolbarTitleLabel(): ViewInteraction {
            return Espresso.onView(
                    Matchers.allOf(
                            ViewMatchers.withId(R.id.tvTitle),
                            TestingUtil.nestedChildAtPosition(
                                    ViewMatchers.withId(R.id.toolbar),
                                    1
                            ),
                            ViewMatchers.isDisplayed()
                    )
            )
        }

        /**
         * Get LeftHandNav Menu Button
         */
        fun getLeftHandNavMenuButton(): ViewInteraction {
            return Espresso.onView(
                    Matchers.allOf(
                            ViewMatchers.withContentDescription(NAV_MENU_DESCRIPTION),
                            TestingUtil.childAtPosition(
                                    ViewMatchers.withId(R.id.toolbar),
                                    0
                            ),
                            ViewMatchers.isDisplayed()
                    )
            )
        }

        /**
         * Get LeftHandNav Menu HeaderView
         */
        fun getLeftHandNavHeaderView(): ViewInteraction {
            return Espresso.onView(
                    Matchers.allOf(
                            ViewMatchers.withId(R.id.nav_view),
                            TestingUtil.childAtPosition(
                                    ViewMatchers.withId(R.id.drawer_layout),
                                    1
                            ),
                            ViewMatchers.isDisplayed()
                    )
            )
        }

        /**
         * Click LeftHandNav Item at the id
         * @param itemTextId [Int] String Resource
         */
        fun clickLeftHandNavItem(@StringRes itemTextId: Int) {
            Espresso.onView(
                    Matchers.allOf(
                            ViewMatchers.withId(com.google.android.material.R.id.design_menu_item_text),
                            ViewMatchers.withText(itemTextId),
                            ViewMatchers.isDisplayed()
                    )
            ).perform(ViewActions.click())
        }

        /**
         * Open LeftHandNav Menu and select a Fragment
         * @param itemTextId [Int] String Resource
         * @param toolbarTitleId [Int]
         */
        fun goToFragment(@StringRes itemTextId: Int, toolbarTitleId: Int) {
            Thread.sleep(MainActivityTest.ONE_SECOND)
            val lefHandNavMenu = getLeftHandNavMenuButton()
            lefHandNavMenu.perform(ViewActions.click())

            Thread.sleep(MainActivityTest.ONE_SECOND)
            getLeftHandNavHeaderView()
            clickLeftHandNavItem(itemTextId)
            val toolbarTitleLabel = getToolbarTitleLabel()
            toolbarTitleLabel.check(ViewAssertions.matches(ViewMatchers.withText(toolbarTitleId)))
        }
    }
}
