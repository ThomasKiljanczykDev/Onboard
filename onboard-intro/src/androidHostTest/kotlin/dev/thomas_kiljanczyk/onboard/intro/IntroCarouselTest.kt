package dev.thomas_kiljanczyk.onboard.intro

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class IntroCarouselTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private var completed = 0
    private var skipped = 0

    private fun setCarousel(pageCount: Int = 3) {
        composeTestRule.setContent {
            MaterialTheme {
                IntroCarousel(pageCount = pageCount, onComplete = { completed++ }, onSkip = { skipped++ }) { page ->
                    IntroPage(illustration = {}, title = { Text("Title $page") }, body = { Text("Body $page") })
                }
            }
        }
    }

    private fun announces(text: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(text))

    @Test
    fun `Next pages forward`() {
        setCarousel()
        composeTestRule.onNodeWithText("Title 0").assertIsDisplayed()

        composeTestRule.onNodeWithText("Next").performClick()

        composeTestRule.onNodeWithText("Title 1").assertIsDisplayed()
    }

    @Test
    fun `a second Next before the pager is halfway pages one further`() {
        setCarousel()
        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.onNodeWithText("Next").performClick()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.onNodeWithText("Next").performClick()
        composeTestRule.mainClock.autoAdvance = true

        composeTestRule.onNodeWithText("Title 2").assertIsDisplayed()
    }

    @Test
    fun `Back is disabled on the first page only`() {
        setCarousel()
        composeTestRule.onNodeWithText("Back").assertIsNotEnabled()

        composeTestRule.onNodeWithText("Next").performClick()
        composeTestRule.onNodeWithText("Back").assertIsEnabled().performClick()

        composeTestRule.onNodeWithText("Title 0").assertIsDisplayed()
        composeTestRule.onNodeWithText("Back").assertIsNotEnabled()
    }

    @Test
    fun `system Back returns to the previous page`() {
        setCarousel()
        composeTestRule.onNodeWithText("Next").performClick()
        composeTestRule.onNodeWithText("Title 1").assertIsDisplayed()

        composeTestRule.runOnUiThread { composeTestRule.activity.onBackPressedDispatcher.onBackPressed() }

        composeTestRule.onNodeWithText("Title 0").assertIsDisplayed()
    }

    @Test
    fun `the last page offers Get started, which completes`() {
        setCarousel(pageCount = 2)
        composeTestRule.onNodeWithText("Next").performClick()

        composeTestRule.onNodeWithText("Get started").performClick()

        assertThat(completed).isEqualTo(1)
        assertThat(skipped).isEqualTo(0)
    }

    @Test
    fun `Skip skips`() {
        setCarousel()

        composeTestRule.onNodeWithText("Skip").performClick()

        assertThat(skipped).isEqualTo(1)
        assertThat(completed).isEqualTo(0)
    }

    @Test
    fun `the indicator announces the current page`() {
        setCarousel()
        composeTestRule.onNode(announces("Page 1 of 3")).assertExists()

        composeTestRule.onNodeWithText("Next").performClick()

        composeTestRule.onNode(announces("Page 2 of 3")).assertExists()
    }

    @Test
    fun `the page title is a heading`() {
        setCarousel()

        composeTestRule.onNode(isHeading()).assertExists()
        composeTestRule.onNodeWithText("Title 0", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `the controls carry the public test tags`() {
        setCarousel(pageCount = 2)
        composeTestRule.onNodeWithTag(IntroTestTags.SKIP).assertIsDisplayed()
        composeTestRule.onNodeWithTag(IntroTestTags.BACK).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(IntroTestTags.PAGE_INDICATOR).assertContentDescriptionEquals("Page 1 of 2")

        composeTestRule.onNodeWithTag(IntroTestTags.NEXT).assertTextEquals("Next").performClick()
        composeTestRule.onNodeWithTag(IntroTestTags.BACK).assertIsEnabled()
        composeTestRule.onNodeWithTag(IntroTestTags.PAGE_INDICATOR).assertContentDescriptionEquals("Page 2 of 2")

        composeTestRule.onNodeWithTag(IntroTestTags.NEXT).assertTextEquals("Get started").performClick()
        assertThat(completed).isEqualTo(1)
    }
}
