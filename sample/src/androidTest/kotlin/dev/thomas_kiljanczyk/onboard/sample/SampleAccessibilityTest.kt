package dev.thomas_kiljanczyk.onboard.sample

import androidx.activity.ComponentActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.thomas_kiljanczyk.onboard.tour.TourHost
import dev.thomas_kiljanczyk.onboard.tour.rememberTourState
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Runs the Accessibility Test Framework checks on every intro page and tour step. They need a device. */
@RunWith(AndroidJUnit4::class)
class SampleAccessibilityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun enableChecks() {
        composeTestRule.enableAccessibilityChecks()
    }

    private fun button(label: String) = composeTestRule.onNode(hasText(label) and hasClickAction())

    @Test
    fun everyIntroPagePassesTheChecks() {
        composeTestRule.setContent {
            SampleTheme { SampleIntro(onComplete = {}, onSkip = {}) }
        }

        repeat(INTRO_PAGES - 1) { button("Next").performClick() }

        button("Get started").tryPerformAccessibilityChecks()
    }

    @Test
    fun everyTourStepPassesTheChecks() {
        composeTestRule.setContent {
            SampleTheme {
                val state = rememberTourState(rememberSampleTour())
                LaunchedEffect(Unit) { state.start() }
                TourHost(state) { NotesScreen(onReplayTour = {}, onReplayIntro = {}) }
            }
        }

        repeat(TOUR_STEPS - 1) { button("Next").performClick() }

        button("Done").tryPerformAccessibilityChecks()
    }

    private companion object {
        const val INTRO_PAGES = 3
        const val TOUR_STEPS = 6
    }
}
