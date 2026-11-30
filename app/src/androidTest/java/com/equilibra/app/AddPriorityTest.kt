package com.equilibra.app

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.hamcrest.Matchers.allOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The main scenario, done on the phone like a user would: open Priorities, add a new
 * priority marked "Important", save it, and see it in the list in the "Plan it" group.
 * Runs with an empty database in memory and a signed-in test user (TestDatabaseModule,
 * FakeAuthModule), so it never touches my real data and needs no internet.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AddPriorityTest {
    // Hilt first (order 0), so the test modules are ready before the activity starts (order 1).
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun addPriority_showsItInThePlanItGroup() {
        val title = "Mobile apps exam"

        // The Priorities tab in the bottom bar.
        onView(withId(R.id.prioritiesFragment)).perform(click())

        // "Add", then the form in the dialog.
        onView(withId(R.id.fab_add_task)).perform(click())
        onView(withId(R.id.edit_title)).perform(typeText(title), closeSoftKeyboard())
        onView(withId(R.id.check_important)).perform(click())
        onView(withText(R.string.action_save)).inRoot(isDialog()).perform(click())

        // The new priority is in the list, inside the "Plan it" group (important, not urgent).
        onView(allOf(withText(title), isDescendantOfA(withId(R.id.group_ii)))).check(matches(isDisplayed()))
    }
}
