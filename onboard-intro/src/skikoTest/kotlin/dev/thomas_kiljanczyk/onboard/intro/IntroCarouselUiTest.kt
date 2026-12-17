package dev.thomas_kiljanczyk.onboard.intro

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class IntroCarouselUiTest {

    private var completed = 0
    private var skipped = 0

    private fun ComposeUiTest.setCarousel() {
        setContent {
            MaterialTheme {
                IntroCarousel(pageCount = 2, onComplete = { completed++ }, onSkip = { skipped++ }) { page ->
                    IntroPage(illustration = {}, title = { Text("Title $page") }, body = { Text("Body $page") })
                }
            }
        }
    }

    @Test
    fun nextPagesForwardAndGetStartedCompletes() = runComposeUiTest {
        setCarousel()
        onNodeWithText("Title 0").assertIsDisplayed()
        onNodeWithText("Back").assertIsNotEnabled()

        onNodeWithText("Next").performClick()
        onNodeWithText("Title 1").assertIsDisplayed()
        onNodeWithText("Back").assertIsEnabled()

        onNodeWithText("Get started").performClick()
        waitForIdle()
        assertEquals(1, completed)
    }

    @Test
    fun skipCallsOnSkip() = runComposeUiTest {
        setCarousel()
        onNodeWithText("Skip").performClick()
        waitForIdle()
        assertEquals(1, skipped)
    }

    @Test
    fun theControlsCarryTheTestTags() = runComposeUiTest {
        setCarousel()
        onNodeWithTag(IntroTestTags.SKIP).assertIsDisplayed()
        onNodeWithTag(IntroTestTags.BACK).assertIsNotEnabled()
        onNodeWithTag(IntroTestTags.PAGE_INDICATOR).assertContentDescriptionEquals("Page 1 of 2")

        onNodeWithTag(IntroTestTags.NEXT).assertTextEquals("Next").performClick()
        onNodeWithTag(IntroTestTags.BACK).assertIsEnabled()
        onNodeWithTag(IntroTestTags.PAGE_INDICATOR).assertContentDescriptionEquals("Page 2 of 2")

        onNodeWithTag(IntroTestTags.NEXT).assertTextEquals("Get started").performClick()
        waitForIdle()
        assertEquals(1, completed)
    }
}
