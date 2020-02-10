package com.digital_tectonics.eveminingtimer

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager
import android.view.View
import android.view.ViewGroup
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.filters.LargeTest
import androidx.test.rule.ActivityTestRule
import androidx.test.runner.AndroidJUnit4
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

    @Before fun beforeTests() {
       sharedPreferences = PreferenceManager.getDefaultSharedPreferences(ApplicationProvider.getApplicationContext<Context>())
    }

    @Rule
    @JvmField
    var activityTestRule = ActivityTestRule(MainActivity::class.java)

    @Test
    fun mainActivityTest() {
        Thread.sleep(7000) // Startup delay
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

            // Added a sleep statement to match the app's execution delay.
            // The recommended way to handle such scenarios is to use Espresso idling resources:
            // https://google.github.io/android-testing-support-library/docs/espresso/idling-resource/index.html
            Thread.sleep(7000)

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

            // Added a sleep statement to match the app's execution delay.
            // The recommended way to handle such scenarios is to use Espresso idling resources:
            // https://google.github.io/android-testing-support-library/docs/espresso/idling-resource/index.html
            Thread.sleep(7000)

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
}
