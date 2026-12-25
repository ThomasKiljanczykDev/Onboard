package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

/** The scrim, the spotlights and the card of [step]. */
@Composable
internal fun TourOverlay(
    state: TourState,
    step: TourStep,
    scrimColor: Color,
    strings: TourStrings,
    card: @Composable TourCardScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    val ready = rememberStepReady(state, step)
    var visible by remember { mutableStateOf(false) }
    // Once up, the overlay stays composed while later steps wait, so the scrim does not flash.
    if (!ready && !visible) {
        return
    }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(ENTER_FADE_MILLIS)),
        modifier = modifier
    ) {
        TourOverlayContent(
            state = state,
            step = step,
            ready = ready,
            scrimColor = scrimColor,
            strings = strings,
            card = card
        )
    }
}

/** Whether [step] can show. Advances the tour when none of its anchors appears within the settle delay. */
@Composable
private fun rememberStepReady(state: TourState, step: TourStep): Boolean {
    val anchorMissing = step.anchors.any { it !in state.anchors }
    var settled by remember(step) { mutableStateOf(false) }
    LaunchedEffect(step, anchorMissing) {
        if (anchorMissing) {
            delay(ANCHOR_SETTLE_MILLIS.milliseconds)
            if (!step.keepWhenAnchorMissing && step.anchors.none { it in state.anchors }) {
                state.next()
            } else {
                settled = true
            }
        }
    }
    // A single missing anchor with keepWhenAnchorMissing shows the centered card at once, as it would after waiting.
    val waitForAll = !step.keepWhenAnchorMissing || step.anchors.size > 1
    return !anchorMissing || settled || !waitForAll
}

@Composable
private fun TourOverlayContent(
    state: TourState,
    step: TourStep,
    ready: Boolean,
    scrimColor: Color,
    strings: TourStrings,
    card: @Composable TourCardScope.() -> Unit
) {
    BringAnchorsIntoViewEffect(state.anchors, step, ready)

    val cardFocusRequester = remember { FocusRequester() }
    // Without the card, something in the overlay has to hold focus for Escape to reach it.
    val waitingFocusRequester = remember { FocusRequester() }
    OverlayFocusEffect(step, ready, cardFocusRequester, waitingFocusRequester)

    val scope = remember(step, state.currentIndex, state.steps.size, strings) {
        HostTourCardScope(state, step, state.currentIndex, state.steps.size, strings, cardFocusRequester)
    }

    // Anchor bounds are in screen space (see TourAnchorRegistry), so rebase them on the overlay.
    var rootOffset by remember { mutableStateOf(Offset.Zero) }
    val localAnchors = step.anchors.mapNotNull { state.anchors[it]?.translate(-rootOffset.x, -rootOffset.y) }

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOffset = it.positionOnScreen() }
            .onEscape(state::skip)
            .semantics {
                isTraversalGroup = true
                if (ready) {
                    paneTitle = strings.stepAnnouncement(scope.stepIndex + 1, scope.stepCount)
                }
            }
    ) {
        // Not on the parent: consuming there cancels the card's scroll before it passes touch slop.
        TourScrim(
            cutouts = if (!ready || step.anchorInPopup) emptyList() else localAnchors,
            color = scrimColor,
            modifier = Modifier.fillMaxSize().consumeAllPointerInput(key = step)
        )

        if (ready) {
            TourCardLayout(anchors = localAnchors, position = step.cardPosition, modifier = Modifier.fillMaxSize()) {
                scope.card()
            }
        } else {
            Box(Modifier.focusRequester(waitingFocusRequester).focusable())
        }
    }
}

@Composable
private fun BringAnchorsIntoViewEffect(anchors: TourAnchorRegistry, step: TourStep, ready: Boolean) {
    // Keyed on presence rather than on the bounds, so the scroll it causes does not restart it.
    val presentAnchors = step.anchors.filter { it in anchors }
    LaunchedEffect(step, ready, presentAnchors) {
        if (ready) {
            presentAnchors.forEach { anchors.bringIntoView(it) }
        }
    }
}

@Composable
private fun OverlayFocusEffect(step: TourStep, ready: Boolean, card: FocusRequester, waiting: FocusRequester) {
    LaunchedEffect(step, ready) {
        if (ready) {
            card.requestFocus(FocusDirection.Enter)
        } else {
            waiting.requestFocus()
        }
    }
}

private class HostTourCardScope(
    private val state: TourState,
    override val step: TourStep,
    override val stepIndex: Int,
    override val stepCount: Int,
    override val strings: TourStrings,
    private val focusRequester: FocusRequester
) : TourCardScope {
    override fun next() {
        state.next()
    }

    override fun skip() {
        state.skip()
    }

    override fun Modifier.initialFocus(): Modifier = focusRequester(focusRequester)
}

private const val ANCHOR_SETTLE_MILLIS = 350L
private const val ENTER_FADE_MILLIS = 300
