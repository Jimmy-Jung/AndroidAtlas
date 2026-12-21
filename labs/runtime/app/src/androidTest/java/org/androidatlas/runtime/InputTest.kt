// 정준영 · 2026-12-21
package org.androidatlas.runtime

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import org.junit.Rule
import org.junit.Test

class InputTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun expect(value: String) {
        ui.onNodeWithTag("formula").assertTextEquals("Compose $value")
        onView(withId(R.id.readout)).check(matches(withText("View $value")))
    }

    @Test fun reopenThenTapOnce() {
        expect("0")
        onView(withId(R.id.enter)).perform(click())
        expect("12 + (1)")
        repeat(2) { onView(withId(R.id.toggle)).perform(click()) }
        expect("12 + (1)")
        onView(withId(R.id.enter)).perform(click())
        expect("12 + (2)")
    }

    @Test fun restoreAfterRecreation() {
        onView(withId(R.id.enter)).perform(click())
        ui.activityRule.scenario.recreate()
        expect("12 + (1)")
    }
}
