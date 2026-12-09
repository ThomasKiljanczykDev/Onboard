package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.RoborazziOptions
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
@OptIn(ExperimentalRoborazziApi::class)
class TourScreenshotTest {

    // Linux and macOS anti-alias curved edges differently: up to 0.04% of pixels.
    private val options = RoborazziOptions(compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.0005f))

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setTour(
        anchor: Any?,
        anchors: List<Any> = listOfNotNull(anchor),
        anchorInPopup: Boolean = false,
        cardPosition: TourCardPosition = TourCardPosition.Auto,
        content: @Composable () -> Unit
    ) {
        val shown = TourStep(
            key = "shown",
            anchors = anchors,
            keepWhenAnchorMissing = anchors.isEmpty(),
            anchorInPopup = anchorInPopup,
            cardPosition = cardPosition,
            title = { Text(TITLE) },
            body = { Text(BODY) }
        )
        val other = TourStep(key = "other", title = {}, body = {})
        val state = TourState(listOf(other, shown, other, other)).apply { start(1) }
        composeTestRule.setContent {
            MaterialTheme {
                TourHost(state = state) {
                    Surface(Modifier.fillMaxSize()) { content() }
                }
            }
        }
    }

    @Composable
    private fun Target(key: Any, modifier: Modifier = Modifier) {
        Box(
            modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .tourAnchor(key)
        )
    }

    @Test
    fun tourCardBelowAnchor() {
        setTour(TABS) {
            Box(Modifier.fillMaxSize()) {
                Target(TABS, Modifier.offset(24.dp, 120.dp).size(200.dp, 48.dp))
            }
        }

        captureScreenRoboImage(roborazziOptions = options)
    }

    @Test
    fun tourCardAboveAnchor() {
        setTour(FAB) {
            Box(Modifier.fillMaxSize()) {
                Target(FAB, Modifier.align(Alignment.BottomEnd).padding(24.dp).size(56.dp))
            }
        }

        captureScreenRoboImage(roborazziOptions = options)
    }

    @Test
    fun tourCardBelowSeveralAnchors() {
        setTour(anchor = null, anchors = listOf(BACK, FORWARD)) {
            Box(Modifier.fillMaxSize().padding(top = 120.dp, start = 24.dp, end = 24.dp)) {
                Target(BACK, Modifier.align(Alignment.TopStart).size(96.dp, 48.dp))
                Target(FORWARD, Modifier.align(Alignment.TopEnd).size(96.dp, 48.dp))
            }
        }

        captureScreenRoboImage(roborazziOptions = options)
    }

    @Test
    fun tourCardWithoutAnchor() {
        setTour(anchor = null) { }

        captureScreenRoboImage(roborazziOptions = options)
    }

    @Test
    fun tourSpotlightInsidePopupMenu() {
        setTour(EXPORT, anchorInPopup = true, cardPosition = TourCardPosition.Bottom) {
            Box(Modifier.fillMaxSize().padding(top = 8.dp, end = 8.dp)) {
                Box(Modifier.align(Alignment.TopEnd).size(48.dp)) {
                    DropdownMenu(expanded = true, onDismissRequest = {}) {
                        val items = listOf(IMPORT to "Import", EXPORT to "Export", CATEGORIES to "Categories")
                        items.forEach { (key, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {},
                                modifier = Modifier
                                    .tourAnchor(key)
                                    .tourSpotlight(key, MaterialTheme.colorScheme.secondaryContainer)
                            )
                        }
                    }
                }
            }
        }

        captureScreenRoboImage(roborazziOptions = options)
    }

    private companion object {
        const val TITLE = "Add something new"
        const val BODY =
            "Write a song from scratch, or build a setlist by picking songs from your library and putting them in order."
        const val TABS = "tabs"
        const val FAB = "fab"
        const val BACK = "back"
        const val FORWARD = "forward"
        const val IMPORT = "import"
        const val EXPORT = "export"
        const val CATEGORIES = "categories"
    }
}
