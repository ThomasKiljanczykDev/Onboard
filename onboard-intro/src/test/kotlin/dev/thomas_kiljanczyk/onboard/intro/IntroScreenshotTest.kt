package dev.thomas_kiljanczyk.onboard.intro

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = RobolectricDeviceQualifiers.MediumPhone)
class IntroScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setCarousel() {
        composeTestRule.setContent {
            MaterialTheme {
                IntroCarousel(pageCount = PAGES.size, onComplete = {}, onSkip = {}) { page ->
                    IntroPage(
                        illustration = {
                            Surface(Modifier.fillMaxSize(), shape = CircleShape, color = LocalContentColor.current) {}
                        },
                        title = { Text(PAGES[page].first) },
                        body = { Text(PAGES[page].second) }
                    )
                }
            }
        }
    }

    @Test
    fun introFirstPage() {
        setCarousel()

        captureScreenRoboImage()
    }

    @Test
    fun introLastPage() {
        setCarousel()
        repeat(PAGES.size - 1) {
            composeTestRule.onNodeWithText("Next").performClick()
            composeTestRule.waitForIdle()
        }

        captureScreenRoboImage()
    }

    @Test
    @Config(qualifiers = RobolectricDeviceQualifiers.MediumTablet)
    fun introFirstPageOnTablet() {
        setCarousel()

        captureScreenRoboImage()
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land")
    fun introFirstPageOnLandscapePhone() {
        setCarousel()

        captureScreenRoboImage()
    }

    private companion object {
        val PAGES = listOf(
            "Welcome" to "A short introduction to what the app does and who it is for.",
            "Build a library" to "Add your content once and find it again in seconds.",
            "Share it" to "Show your content on a big screen or on other devices nearby."
        )
    }
}
