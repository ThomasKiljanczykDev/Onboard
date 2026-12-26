package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/**
 * Draws [content] with the guided tour of [state] on top.
 *
 * Place it around everything the tour points at, for example around the `NavHost`. It fills the available space.
 * While a step is on screen the host:
 * - dims [content] and cuts a spotlight around the step's anchor,
 * - takes pointer input, keyboard focus and accessibility focus away from [content],
 * - finishes the tour early on system Back or Escape.
 *
 * While a later step waits for its anchor, the host keeps [content] dimmed and blocked, and hides the spotlight
 * and the card. It does not dim [content] before the first step of a run is ready to show.
 *
 * @param onFinish called when the tour ends. `completed` is `false` when the user skipped it,
 *   or when [TourState.steps] no longer reach the current step.
 * @param scrimColor the color that dims [content].
 * @param strings the text of the default card and the screen reader announcement.
 * @param card the card for the current step. Call [TourCard] for the default card.
 * The card gets less than the full height when that keeps it off the anchor, so a custom card must scroll its text.
 */
@Composable
public fun TourHost(
    state: TourState,
    modifier: Modifier = Modifier,
    onFinish: (completed: Boolean) -> Unit = {},
    scrimColor: Color = TourDefaults.scrimColor(),
    strings: TourStrings = TourDefaults.strings(),
    card: @Composable TourCardScope.() -> Unit = { TourCard() },
    content: @Composable () -> Unit
) {
    val currentOnFinish by rememberUpdatedState(onFinish)
    SideEffect { state.onFinish = { currentOnFinish(it) } }

    val step = state.currentStep

    val isPastLastStep = state.isPastLastStep
    LaunchedEffect(state, isPastLastStep) { state.endIfPastLastStep() }

    // Runs once the step is current, so the anchor gets a layout pass before the overlay looks for it.
    LaunchedEffect(step) { step?.onEnter?.invoke() }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = step != null
    ) { state.skip() }

    CompositionLocalProvider(LocalTourStateProvider provides state) {
        Box(modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().then(if (step == null) Modifier else Modifier.blockedByOverlay())) {
                content()
            }

            if (step != null) {
                TourOverlay(
                    state = state,
                    step = step,
                    scrimColor = scrimColor,
                    strings = strings,
                    card = card,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}

private fun Modifier.blockedByOverlay(): Modifier =
    clearAndSetSemantics { }.focusProperties { onEnter = { cancelFocusChange() } }
