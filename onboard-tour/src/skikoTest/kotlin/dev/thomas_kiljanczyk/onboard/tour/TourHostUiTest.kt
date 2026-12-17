package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TourHostUiTest {

    private val finishes = mutableListOf<Boolean>()

    private fun step(key: String) = TourStep(
        key = key,
        anchor = key,
        title = { Text("Title $key") },
        body = { Text("Body $key") }
    )

    private fun ComposeUiTest.setTour() {
        setContent {
            MaterialTheme {
                val state = rememberTourState(listOf(step("a"), step("b")))
                LaunchedEffect(Unit) { state.start() }
                TourHost(state, onFinish = { finishes += it }) {
                    Column {
                        Text("Anchor a", Modifier.size(80.dp).tourAnchor("a"))
                        Text("Anchor b", Modifier.size(80.dp).tourAnchor("b"))
                    }
                }
            }
        }
    }

    @Test
    fun nextWalksTheStepsAndDoneCompletes() = runComposeUiTest {
        setTour()
        onNodeWithText("Title a").assertIsDisplayed()
        onNodeWithText("1 of 2").assertIsDisplayed()

        onNodeWithText("Next").performClick()
        onNodeWithText("Title b").assertIsDisplayed()
        onNodeWithText("2 of 2").assertIsDisplayed()

        onNodeWithText("Done").performClick()
        waitForIdle()
        assertEquals(listOf(true), finishes)
    }

    @Test
    fun skipEndsTheTourIncomplete() = runComposeUiTest {
        setTour()
        onNodeWithText("Skip").performClick()
        waitForIdle()

        onNodeWithText("Title a").assertDoesNotExist()
        assertEquals(listOf(false), finishes)
    }

    @Test
    fun theCardControlsCarryTheTestTags() = runComposeUiTest {
        setTour()
        onNodeWithTag(TourTestTags.CARD).assertIsDisplayed()
        onNodeWithTag(TourTestTags.STEP_COUNTER).assertTextEquals("1 of 2")
        onNodeWithTag(TourTestTags.SKIP).assertIsDisplayed()

        onNodeWithTag(TourTestTags.NEXT).assertTextEquals("Next").performClick()
        onNodeWithTag(TourTestTags.STEP_COUNTER).assertTextEquals("2 of 2")

        onNodeWithTag(TourTestTags.NEXT).assertTextEquals("Done").performClick()
        waitForIdle()
        onNodeWithTag(TourTestTags.CARD).assertDoesNotExist()
        assertEquals(listOf(true), finishes)
    }
}
