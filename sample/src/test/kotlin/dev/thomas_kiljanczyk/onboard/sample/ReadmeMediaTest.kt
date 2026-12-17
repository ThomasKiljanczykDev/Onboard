package dev.thomas_kiljanczyk.onboard.sample

import androidx.activity.ComponentActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoboVideoOptions
import com.github.takahirom.roborazzi.recordScreenRoboVideo
import com.github.takahirom.roborazzi.roborazziSystemPropertyTaskType
import dev.thomas_kiljanczyk.onboard.tour.TourHost
import dev.thomas_kiljanczyk.onboard.tour.rememberTourState
import java.io.File
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the README animations into `docs/images`. Runs only in record mode:
 * `./gradlew :sample:recordRoborazziDebug --tests '*ReadmeMediaTest*'`.
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-hdpi")
class ReadmeMediaTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val options = RoboVideoOptions(fps = 10, settleTimeoutMillis = 1_000)

    // GIF palettes differ between macOS and Linux in most pixels of a frame, so these files cannot be verified on CI.
    @Before
    fun assumeRecording() {
        assumeTrue(roborazziSystemPropertyTaskType().isRecording())
    }

    @Test
    fun intro() {
        composeTestRule.setContent {
            SampleTheme { SampleIntro(onComplete = {}, onSkip = {}) }
        }

        recordScreenRoboVideo(composeTestRule, File(MEDIA_DIR, "intro.gif"), options) {
            delay(PAUSE_MILLIS)
            repeat(2) {
                composeTestRule.onNodeWithText("Next").performClick()
                delay(PAUSE_MILLIS)
            }
        }
    }

    @Test
    fun tour() {
        composeTestRule.setContent {
            SampleTheme {
                val state = rememberTourState(rememberSampleTour())
                LaunchedEffect(Unit) { state.start() }
                TourHost(state) { NotesScreen(onReplayTour = {}, onReplayIntro = {}) }
            }
        }

        recordScreenRoboVideo(composeTestRule, File(MEDIA_DIR, "tour.gif"), options) {
            delay(PAUSE_MILLIS)
            repeat(STEP_COUNT - 1) {
                composeTestRule.onNodeWithText("Next").performClick()
                delay(PAUSE_MILLIS)
            }
        }
    }

    private companion object {
        const val MEDIA_DIR = "../docs/images"
        const val PAUSE_MILLIS = 1_800L
        const val STEP_COUNT = 6
    }
}
