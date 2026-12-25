package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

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
 * @param onFinish called when the tour ends. `completed` is `false` when the user skipped it.
 * @param scrimColor the color that dims [content].
 * @param strings the text of the default card and the screen reader announcement.
 * @param card the card for the current step. Call [TourCard] for the default card.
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

    // Runs once the step is current, so the anchor gets a layout pass before the overlay looks for it.
    LaunchedEffect(step) { step?.onEnter?.invoke() }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = step != null
    ) { state.skip() }

    CompositionLocalProvider(LocalTourStateProvider provides state) {
        Box(modifier.fillMaxSize()) {
            Box(
                if (step == null) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxSize()
                        .clearAndSetSemantics { }
                        .focusProperties { onEnter = { cancelFocusChange() } }
                }
            ) {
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

@Composable
private fun TourOverlay(
    state: TourState,
    step: TourStep,
    scrimColor: Color,
    strings: TourStrings,
    card: @Composable TourCardScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    val anchorBounds = step.anchors.mapNotNull { state.anchors[it] }
    val anchorMissing = anchorBounds.size < step.anchors.size
    var settled by remember(step) { mutableStateOf(false) }
    LaunchedEffect(step, anchorMissing) {
        if (anchorMissing) {
            delay(ANCHOR_SETTLE_MILLIS.milliseconds)
            if (!step.keepWhenAnchorMissing && step.anchors.none { state.anchors[it] != null }) {
                state.next()
            } else {
                settled = true
            }
        }
    }
    // A single missing anchor with keepWhenAnchorMissing shows the centered card at once, as it would after waiting.
    val waitForAll = !step.keepWhenAnchorMissing || step.anchors.size > 1
    val ready = !anchorMissing || settled || !waitForAll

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
            anchorBounds = anchorBounds,
            scrimColor = scrimColor,
            strings = strings,
            card = card
        )
    }
}

@Composable
private fun TourOverlayContent(
    state: TourState,
    step: TourStep,
    ready: Boolean,
    anchorBounds: List<Rect>,
    scrimColor: Color,
    strings: TourStrings,
    card: @Composable TourCardScope.() -> Unit
) {
    // Keyed on presence rather than on the bounds, so the scroll it causes does not restart it.
    val presentAnchors = step.anchors.filter { state.anchors[it] != null }
    LaunchedEffect(step, ready, presentAnchors) {
        if (ready) {
            presentAnchors.forEach { state.anchors.bringIntoView(it) }
        }
    }

    val focusRequester = remember { FocusRequester() }
    val scope = remember(step, state.currentIndex, state.steps.size, strings) {
        HostTourCardScope(state, step, state.currentIndex, state.steps.size, strings, focusRequester)
    }
    // Without the card, something in the overlay has to hold focus for Escape to reach it.
    val waitingFocusRequester = remember { FocusRequester() }
    LaunchedEffect(step, ready) {
        if (ready) {
            focusRequester.requestFocus(FocusDirection.Enter)
        } else {
            waitingFocusRequester.requestFocus()
        }
    }

    val density = LocalDensity.current
    val spotlightPadding = with(density) { TourDefaults.SpotlightPadding.toPx() }
    val spotlightCorner = with(density) { TourDefaults.SpotlightCornerRadius.toPx() }
    val cardGap = with(density) { TourDefaults.CardGap.toPx() }

    // Anchor bounds are in screen space (see TourAnchorRegistry), so rebase them on the overlay.
    var rootOffset by remember { mutableStateOf(Offset.Zero) }
    val localAnchors = anchorBounds.map { it.translate(-rootOffset.x, -rootOffset.y) }

    val safeInsets = WindowInsets.safeDrawing.asPaddingValues()
    val layoutDirection = LocalLayoutDirection.current
    val insetLeft = with(density) { safeInsets.calculateLeftPadding(layoutDirection).toPx() }
    val insetRight = with(density) { safeInsets.calculateRightPadding(layoutDirection).toPx() }
    val insetTop = with(density) { safeInsets.calculateTopPadding().toPx() }
    val insetBottom = with(density) { safeInsets.calculateBottomPadding().toPx() }

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOffset = it.positionOnScreen() }
            .onPreviewKeyEvent {
                if (it.key == Key.Escape && it.type == KeyEventType.KeyUp) {
                    state.skip()
                    true
                } else {
                    false
                }
            }
            .semantics {
                isTraversalGroup = true
                if (ready) {
                    paneTitle = strings.stepAnnouncement(scope.stepIndex + 1, scope.stepCount)
                }
            }
    ) {
        // Not on the parent: consuming there cancels the card's scroll before it passes touch slop.
        Canvas(Modifier.fillMaxSize().consumeAllPointerInput(key = step)) {
            val cutouts = if (!ready || step.anchorInPopup) emptyList() else localAnchors
            // Non-zero fill unions overlapping spotlights; even-odd would dim where they overlap.
            val spotlights = Path().apply {
                cutouts.forEach {
                    addRoundRect(
                        RoundRect(
                            rect = it.inflate(spotlightPadding),
                            cornerRadius = CornerRadius(spotlightCorner, spotlightCorner)
                        )
                    )
                }
            }
            clipPath(spotlights, ClipOp.Difference) { drawRect(scrimColor) }
        }

        if (!ready) {
            Box(Modifier.focusRequester(waitingFocusRequester).focusable())
            return@Box
        }

        val cardMaxWidth = with(density) { TourDefaults.CardMaxWidth.roundToPx() }
        Layout(
            content = {
                Box(
                    Modifier
                        .padding(horizontal = CARD_HORIZONTAL_MARGIN)
                        .testTag(TourTestTags.CARD)
                ) {
                    scope.card()
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { measurables, constraints ->
            val cardConstraints = Constraints(
                maxWidth = (constraints.maxWidth - insetLeft - insetRight).toInt().coerceIn(0, cardMaxWidth),
                maxHeight = (constraints.maxHeight - insetTop - insetBottom).toInt().coerceAtLeast(0)
            )
            val placeable = measurables.first().measure(cardConstraints)
            val (x, y) = TourCardPlacement.offsetFor(
                anchor = localAnchors.union(),
                cardWidth = placeable.width.toFloat(),
                cardHeight = placeable.height.toFloat(),
                containerWidth = constraints.maxWidth.toFloat(),
                containerHeight = constraints.maxHeight.toFloat(),
                insetLeft = insetLeft,
                insetTop = insetTop,
                insetRight = insetRight,
                insetBottom = insetBottom,
                gap = cardGap,
                position = step.cardPosition
            )
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeable.place(x.toInt(), y.toInt())
            }
        }
    }
}

private fun List<Rect>.union(): Rect? = reduceOrNull { acc, rect ->
    Rect(
        left = minOf(acc.left, rect.left),
        top = minOf(acc.top, rect.top),
        right = maxOf(acc.right, rect.right),
        bottom = maxOf(acc.bottom, rect.bottom)
    )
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

/**
 * Consumes every pointer event so it never reaches the content behind the overlay.
 * A pointer already consumed elsewhere, such as by a nested draggable, is left alone until it is released.
 */
private fun Modifier.consumeAllPointerInput(key: Any?): Modifier = pointerInput(key) {
    val claimedElsewhere = mutableSetOf<Long>()
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Main)
            event.changes.forEach {
                if (!it.pressed) {
                    claimedElsewhere.remove(it.id.value)
                }
                if (it.isConsumed) {
                    claimedElsewhere.add(it.id.value)
                }
                if (it.id.value !in claimedElsewhere) {
                    it.consume()
                }
            }
        }
    }
}

private const val ANCHOR_SETTLE_MILLIS = 350L
private const val ENTER_FADE_MILLIS = 300
private val CARD_HORIZONTAL_MARGIN: Dp = 16.dp
