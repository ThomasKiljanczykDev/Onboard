package dev.thomas_kiljanczyk.onboard.tour

import android.view.View
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TourHostTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val finishes = mutableListOf<Boolean>()
    private val entered = mutableListOf<Any>()
    private lateinit var backDispatcher: OnBackPressedDispatcher

    private fun step(
        key: Any,
        anchor: Any? = key,
        keepWhenAnchorMissing: Boolean = false,
        anchorInPopup: Boolean = false
    ) = TourStep(
        key = key,
        anchor = anchor,
        keepWhenAnchorMissing = keepWhenAnchorMissing,
        anchorInPopup = anchorInPopup,
        onEnter = { entered += key },
        title = { Text("Title $key") },
        body = { Text("Body $key") }
    )

    private fun steps(vararg anchors: Any) = TourStep(
        key = anchors.first(),
        anchors = anchors.toList(),
        title = { Text("Title ${anchors.first()}") },
        body = { Text("Body ${anchors.first()}") }
    )

    private fun setContent(state: TourState, keyboard: Boolean = false, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            // The rule starts in touch mode, where buttons do not take focus.
            if (keyboard) {
                val inputModeManager = LocalInputModeManager.current
                LaunchedEffect(Unit) { inputModeManager.requestInputMode(InputMode.Keyboard) }
            }
            MaterialTheme {
                TourHost(state = state, onFinish = { finishes += it }, content = content)
            }
        }
    }

    @Composable
    private fun Anchor(key: Any) {
        Box(Modifier.size(48.dp).tourAnchor(key))
    }

    private fun running(vararg steps: TourStep, index: Int = 0) = TourState(steps.toList()).apply { start(index) }

    @Test
    fun `a long card shrinks to stay off a popup that expands upward`() {
        assertLongCardStaysClear(Alignment.BottomCenter, TourCardPosition.Top)
    }

    @Test
    fun `a long card shrinks to stay off an anchor near the top`() {
        assertLongCardStaysClear(Alignment.TopCenter, TourCardPosition.Auto)
    }

    private fun assertLongCardStaysClear(alignment: Alignment, position: TourCardPosition) {
        val longStep = TourStep(
            key = A,
            anchor = A,
            cardPosition = position,
            title = { Text("Title") },
            body = { Column { repeat(100) { Text("Body") } } }
        )
        setContent(running(longStep)) {
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.align(alignment).fillMaxWidth().height(200.dp).testTag(BEHIND).tourAnchor(A))
            }
        }

        val card = composeTestRule.onNodeWithTag(TourTestTags.CARD).getBoundsInRoot()
        val anchor = composeTestRule.onNodeWithTag(BEHIND, useUnmergedTree = true).getBoundsInRoot()
        assertThat(card.bottom <= anchor.top || card.top >= anchor.bottom).isTrue()
        composeTestRule.onNodeWithTag(TourTestTags.NEXT).assertIsDisplayed()
    }

    @Test
    fun `a state that is not running shows only the content`() {
        setContent(TourState(listOf(step(A)))) { Text(BEHIND) }

        composeTestRule.onNodeWithText(BEHIND).assertIsDisplayed()
        composeTestRule.onNodeWithText("Title $A").assertDoesNotExist()
    }

    @Test
    fun `an anchored step shows its title, body and counter`() {
        setContent(running(step(A), step(B), step(C))) { Anchor(A) }

        composeTestRule.onNodeWithText("Title $A").assertIsDisplayed()
        composeTestRule.onNodeWithText("Body $A").assertIsDisplayed()
        composeTestRule.onNodeWithText("1 of 3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next").assertIsDisplayed()
        composeTestRule.onNodeWithText("Skip").assertIsDisplayed()
    }

    @Test
    fun `the last step offers Done instead of Next`() {
        setContent(running(step(A), step(B), index = 1)) { Anchor(B) }

        composeTestRule.onNodeWithText("2 of 2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Done").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next").assertDoesNotExist()
    }

    @Test
    fun `Next advances and Done finishes as completed`() {
        val state = running(step(A), step(B))
        setContent(state) {
            Column {
                Anchor(A)
                Anchor(B)
            }
        }

        composeTestRule.onNodeWithText("Next").performClick()
        assertThat(state.currentIndex).isEqualTo(1)

        composeTestRule.onNodeWithText("Done").performClick()
        assertThat(state.isRunning).isFalse()
        assertThat(finishes).containsExactly(true)
    }

    @Test
    fun `dropping the current step finishes as not completed`() {
        val state = running(step(A), step(B), index = 1)
        setContent(state) { Anchor(B) }

        state.steps = listOf(step(A))
        composeTestRule.waitForIdle()

        assertThat(state.currentIndex).isEqualTo(-1)
        assertThat(finishes).containsExactly(false)
    }

    @Test
    fun `a restored index past the last step finishes as not completed`() {
        var steps = listOf(step(A), step(B))
        lateinit var state: TourState
        val restoration = StateRestorationTester(composeTestRule)
        restoration.setContent {
            state = rememberTourState(steps)
            MaterialTheme {
                TourHost(state = state, onFinish = { finishes += it }) { Anchor(B) }
            }
        }
        composeTestRule.runOnIdle { state.start(1) }
        composeTestRule.waitForIdle()

        steps = listOf(step(A))
        restoration.emulateSavedInstanceStateRestore()
        composeTestRule.waitForIdle()

        assertThat(state.currentIndex).isEqualTo(-1)
        assertThat(finishes).containsExactly(false)
    }

    @Test
    fun `a tour resumes when steps that were cleared arrive again`() {
        val all = listOf(step(A), step(B))
        val state = TourState(all).apply { start(1) }
        setContent(state) { Anchor(B) }

        state.steps = emptyList()
        composeTestRule.waitForIdle()
        state.steps = all

        composeTestRule.onNodeWithText("Title $B").assertIsDisplayed()
        assertThat(finishes).isEmpty()
    }

    @Test
    fun `replacing the steps of a stopped tour reports nothing`() {
        val state = TourState(listOf(step(A), step(B)))
        setContent(state) { Anchor(A) }

        state.steps = listOf(step(A))
        composeTestRule.waitForIdle()

        assertThat(finishes).isEmpty()
    }

    @Test
    fun `Skip finishes as not completed`() {
        val state = running(step(A), step(B))
        setContent(state) { Anchor(A) }

        composeTestRule.onNodeWithText("Skip").performClick()

        assertThat(state.isRunning).isFalse()
        assertThat(finishes).containsExactly(false)
        composeTestRule.onNodeWithText("Title $A").assertDoesNotExist()
    }

    @Test
    fun `the card and its controls carry the public test tags`() {
        val state = running(step(A), step(B))
        setContent(state) {
            Column {
                Anchor(A)
                Anchor(B)
            }
        }

        composeTestRule.onNodeWithTag(TourTestTags.CARD).assertIsDisplayed()
        composeTestRule.onNodeWithTag(TourTestTags.STEP_COUNTER).assertTextEquals("1 of 2")
        composeTestRule.onNodeWithTag(TourTestTags.SKIP).assertIsDisplayed()

        composeTestRule.onNodeWithTag(TourTestTags.NEXT).assertTextEquals("Next").performClick()
        composeTestRule.onNodeWithTag(TourTestTags.STEP_COUNTER).assertTextEquals("2 of 2")

        composeTestRule.onNodeWithTag(TourTestTags.NEXT).assertTextEquals("Done").performClick()
        assertThat(finishes).containsExactly(true)
        composeTestRule.onNodeWithTag(TourTestTags.CARD).assertDoesNotExist()
    }

    @Test
    fun `a custom card carries the card tag`() {
        composeTestRule.setContent {
            MaterialTheme {
                TourHost(state = running(step(A)), card = { Text("Custom") }) { Anchor(A) }
            }
        }

        composeTestRule.onNode(hasTestTag(TourTestTags.CARD) and hasAnyDescendant(hasText("Custom")))
            .assertIsDisplayed()
    }

    @Test
    fun `each step is entered once when it becomes current`() {
        val state = running(step(A), step(B))
        setContent(state) {
            Column {
                Anchor(A)
                Anchor(B)
            }
        }

        composeTestRule.onNodeWithText("Next").performClick()
        composeTestRule.waitForIdle()

        assertThat(entered).containsExactly(A, B).inOrder()
    }

    @Test
    fun `an active step hides the content from accessibility services`() {
        val state = running(step(A))
        setContent(state) {
            Column {
                Text(BEHIND)
                Anchor(A)
            }
        }

        composeTestRule.onNodeWithText(BEHIND).assertDoesNotExist()

        state.skip()

        composeTestRule.onNodeWithText(BEHIND).assertIsDisplayed()
    }

    @Test
    fun `an active step swallows touches meant for the content`() {
        var contentClicks = 0
        val state = TourState(listOf(step(A, anchor = null)))
        setContent(state) { Box(Modifier.fillMaxSize().clickable { contentClicks++ }) }
        val corner = Offset(10f, 10f)

        composeTestRule.onRoot().performTouchInput { click(corner) }
        assertThat(contentClicks).isEqualTo(1)

        state.start()
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().performTouchInput { click(corner) }

        assertThat(contentClicks).isEqualTo(1)
    }

    @Test
    fun `an anchorless step shows a card`() {
        setContent(running(step(A, anchor = null))) { }

        composeTestRule.onNodeWithText("Title $A").assertIsDisplayed()
    }

    @Test
    fun `a missing anchor skips the step after the settle delay`() {
        composeTestRule.mainClock.autoAdvance = false
        val state = running(step(A), step(B, anchor = null))
        setContent(state) { }

        composeTestRule.mainClock.advanceTimeBy(300)
        assertThat(state.currentIndex).isEqualTo(0)
        composeTestRule.onNodeWithText("Title $A").assertDoesNotExist()

        composeTestRule.mainClock.advanceTimeBy(100)
        assertThat(state.currentIndex).isEqualTo(1)
    }

    @Test
    fun `an anchor that appears within the settle delay keeps the step`() {
        composeTestRule.mainClock.autoAdvance = false
        var anchorShown by mutableStateOf(false)
        val state = running(step(A))
        setContent(state) { if (anchorShown) Anchor(A) }

        composeTestRule.mainClock.advanceTimeBy(200)
        anchorShown = true
        // A paused mainClock does not apply test-thread state writes before it runs frames.
        Snapshot.sendApplyNotifications()
        composeTestRule.mainClock.advanceTimeBy(1_000)

        assertThat(state.currentIndex).isEqualTo(0)
        composeTestRule.onNodeWithText("Title $A").assertIsDisplayed()
    }

    @Test
    fun `keepWhenAnchorMissing shows the card without its anchor`() {
        composeTestRule.mainClock.autoAdvance = false
        val state = running(step(A, keepWhenAnchorMissing = true))
        setContent(state) { }

        composeTestRule.mainClock.advanceTimeBy(1_000)

        assertThat(state.currentIndex).isEqualTo(0)
        composeTestRule.onNodeWithText("Title $A").assertIsDisplayed()
    }

    @Test
    fun `a step with several anchors shows when all are laid out`() {
        composeTestRule.mainClock.autoAdvance = false
        val state = running(steps(A, B))
        setContent(state) {
            Column {
                Anchor(A)
                Anchor(B)
            }
        }

        composeTestRule.mainClock.advanceTimeBy(100)

        assertThat(state.currentIndex).isEqualTo(0)
        composeTestRule.onNodeWithText("Title $A").assertIsDisplayed()
    }

    @Test
    fun `a step with some anchors missing shows with the rest after the settle delay`() {
        composeTestRule.mainClock.autoAdvance = false
        val state = running(steps(A, B))
        setContent(state) { Anchor(A) }

        composeTestRule.mainClock.advanceTimeBy(300)
        composeTestRule.onNodeWithText("Title $A").assertDoesNotExist()

        composeTestRule.mainClock.advanceTimeBy(1_000)
        assertThat(state.currentIndex).isEqualTo(0)
        composeTestRule.onNodeWithText("Title $A").assertIsDisplayed()
    }

    @Test
    fun `a step with all anchors missing skips after the settle delay`() {
        composeTestRule.mainClock.autoAdvance = false
        val state = running(steps(A, B), step(C, anchor = null))
        setContent(state) { }

        composeTestRule.mainClock.advanceTimeBy(400)

        assertThat(state.currentIndex).isEqualTo(1)
    }

    @Test
    fun `an anchor below the fold is scrolled into view`() {
        lateinit var scrollState: ScrollState
        val state = TourState(listOf(step(A)))
        setContent(state) {
            scrollState = rememberScrollState()
            Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
                Spacer(Modifier.height(3_000.dp))
                Anchor(A)
            }
        }
        assertThat(scrollState.value).isEqualTo(0)

        state.start()
        composeTestRule.waitForIdle()

        assertThat(scrollState.value).isGreaterThan(0)
        composeTestRule.onNodeWithText("Title $A").assertIsDisplayed()
    }

    @Test
    fun `the current step is provided to the content`() {
        var currentAnchor: Any? = null
        val state = running(step(A), step(B))
        setContent(state) {
            currentAnchor = LocalTourState.current?.currentStep?.anchor
            Column {
                Anchor(A)
                Anchor(B)
            }
        }
        assertThat(currentAnchor).isEqualTo(A)

        state.next()
        composeTestRule.waitForIdle()

        assertThat(currentAnchor).isEqualTo(B)
    }

    @Test
    fun `an anchor inside a popup menu keeps the step`() {
        val state = running(step(A, anchorInPopup = true))
        setContent(state) {
            Box {
                DropdownMenu(expanded = true, onDismissRequest = {}) {
                    DropdownMenuItem(
                        text = { Text(MENU_ITEM) },
                        onClick = {},
                        modifier = Modifier
                            .tourAnchor(A)
                            .tourSpotlight(A, Color.Yellow)
                    )
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(1_000)

        assertThat(state.currentIndex).isEqualTo(0)
        assertThat(state.anchors[A]).isNotNull()
        composeTestRule.onNodeWithText(MENU_ITEM).assertIsDisplayed()
        composeTestRule.onNodeWithText("Title $A").assertIsDisplayed()
    }

    @Test
    fun `Next takes keyboard focus when a step appears`() {
        setContent(running(step(A), step(B)), keyboard = true) { Anchor(A) }

        composeTestRule.onNode(hasText("Next") and hasClickAction()).assertIsFocused()
    }

    @Test
    fun `Escape skips the tour`() {
        val state = running(step(A), step(B))
        setContent(state, keyboard = true) { Anchor(A) }

        composeTestRule.onNode(hasText("Next") and hasClickAction()).performKeyInput { pressKey(Key.Escape) }

        assertThat(state.isRunning).isFalse()
        assertThat(finishes).containsExactly(false)
    }

    @Test
    fun `the overlay announces the step as a pane title`() {
        setContent(running(step(A), step(B), index = 1)) { Anchor(B) }

        composeTestRule
            .onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Step 2 of 2"))
            .assertExists()
    }

    /** A tour on [A] followed by a step on [B], whose anchor the content never composes unless told to. */
    private fun advanceToWaitingStep(
        content: @Composable () -> Unit = {},
        keyboard: Boolean = false,
        onContentClick: () -> Unit = {}
    ): TourState {
        composeTestRule.mainClock.autoAdvance = false
        val state = running(step(A), step(B), step(C, anchor = null))
        composeTestRule.setContent {
            backDispatcher = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
            if (keyboard) {
                val inputModeManager = LocalInputModeManager.current
                LaunchedEffect(Unit) { inputModeManager.requestInputMode(InputMode.Keyboard) }
            }
            MaterialTheme {
                TourHost(state = state, onFinish = { finishes += it }, scrimColor = Color.Black) {
                    Box(Modifier.fillMaxSize().background(Color.White).clickable(onClick = onContentClick)) {
                        Anchor(A)
                        content()
                    }
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(1_000)
        state.next()
        Snapshot.sendApplyNotifications()
        composeTestRule.mainClock.advanceTimeBy(100)
        return state
    }

    private fun bottomCornerColor(): Color {
        val pixels = composeTestRule.onRoot().captureToImage().toPixelMap()
        return pixels[pixels.width - 1, pixels.height - 1]
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `the scrim stays up while the next step waits for its anchor`() {
        var anchorShown by mutableStateOf(false)
        advanceToWaitingStep(content = { if (anchorShown) Anchor(B) })

        assertThat(bottomCornerColor()).isEqualTo(Color.Black)
        composeTestRule.onNodeWithTag(TourTestTags.CARD).assertDoesNotExist()

        anchorShown = true
        Snapshot.sendApplyNotifications()
        composeTestRule.mainClock.advanceTimeBy(32)

        // No second fade: the scrim is opaque on the frames right after the anchor appears.
        assertThat(bottomCornerColor()).isEqualTo(Color.Black)
        composeTestRule.onNodeWithText("Title $B").assertIsDisplayed()
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `the scrim stays up while a step with a missing anchor is skipped`() {
        val state = advanceToWaitingStep()

        assertThat(bottomCornerColor()).isEqualTo(Color.Black)

        composeTestRule.mainClock.advanceTimeBy(300)

        assertThat(state.currentIndex).isEqualTo(2)
        assertThat(bottomCornerColor()).isEqualTo(Color.Black)
        composeTestRule.onNodeWithText("Title $C").assertIsDisplayed()
    }

    @Test
    fun `touches do not reach the content while a step waits for its anchor`() {
        var contentClicks = 0
        advanceToWaitingStep(onContentClick = { contentClicks++ })

        composeTestRule.onRoot().performTouchInput { click(bottomRight - Offset(10f, 10f)) }
        composeTestRule.mainClock.advanceTimeBy(32)

        assertThat(contentClicks).isEqualTo(0)
    }

    @Test
    fun `Escape skips the tour while a step waits for its anchor`() {
        val state = advanceToWaitingStep(keyboard = true)

        composeTestRule.onRoot().performKeyInput { pressKey(Key.Escape) }

        assertThat(state.isRunning).isFalse()
        assertThat(finishes).containsExactly(false)
    }

    @Test
    fun `Back skips the tour while a step waits for its anchor`() {
        val state = advanceToWaitingStep()

        composeTestRule.runOnUiThread { backDispatcher.onBackPressed() }

        assertThat(state.isRunning).isFalse()
        assertThat(finishes).containsExactly(false)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `the scrim is not shown before the first step with an anchor`() {
        composeTestRule.mainClock.autoAdvance = false
        val state = running(step(A), step(B))
        composeTestRule.setContent {
            MaterialTheme {
                TourHost(state = state, scrimColor = Color.Black) {
                    Box(Modifier.fillMaxSize().background(Color.White))
                }
            }
        }

        repeat(10) {
            composeTestRule.mainClock.advanceTimeBy(100)
            assertThat(bottomCornerColor()).isEqualTo(Color.White)
        }
        assertThat(state.isRunning).isFalse()
    }

    private fun tallStep() = TourStep(
        key = A,
        title = { Text("Title $A") },
        body = {
            Column {
                Spacer(Modifier.height(800.dp))
                Text(BODY_END)
            }
        }
    )

    @Test
    @Config(qualifiers = "w800dp-h360dp-land")
    fun `a card taller than the screen keeps the counter and the buttons on screen`() {
        setContent(running(tallStep(), step(B))) { Anchor(A) }

        composeTestRule.onNodeWithTag(TourTestTags.STEP_COUNTER).assertIsDisplayed()
        composeTestRule.onNodeWithTag(TourTestTags.SKIP).assertIsDisplayed()
        composeTestRule.onNodeWithTag(TourTestTags.NEXT).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land")
    fun `a card taller than the screen scrolls its body by touch`() {
        setContent(running(tallStep())) { Anchor(A) }
        composeTestRule.onNodeWithText(BODY_END).assertIsNotDisplayed()

        composeTestRule.onNodeWithTag(TourTestTags.CARD)
            .performTouchInput { swipeUp(startY = centerY, endY = centerY - 2_000f) }

        composeTestRule.onNodeWithText(BODY_END).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-mdpi")
    fun `the card stays clear of system bars at the sides`() {
        lateinit var view: View
        val state = running(step(A))
        setContent(state) {
            view = LocalView.current
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.align(Alignment.TopEnd).size(48.dp).tourAnchor(A))
            }
        }

        composeTestRule.runOnUiThread {
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 120, 0))
                .build()
            ViewCompat.dispatchApplyWindowInsets(view, insets)
        }
        composeTestRule.waitForIdle()

        val root = composeTestRule.onRoot().getBoundsInRoot()
        val card = composeTestRule.onNodeWithTag(TourTestTags.CARD).getBoundsInRoot()
        assertThat(card.right.value).isAtMost(root.right.value - 120)
    }

    private companion object {
        const val A = "a"
        const val B = "b"
        const val C = "c"
        const val BEHIND = "Behind the overlay"
        const val MENU_ITEM = "Import"
        const val BODY_END = "End of the body"
    }
}
