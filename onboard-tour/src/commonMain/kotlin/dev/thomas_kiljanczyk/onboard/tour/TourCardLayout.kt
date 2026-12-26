package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Places [card] against the area that covers all of [anchors], inside the safe drawing insets. */
@Composable
internal fun TourCardLayout(
    anchors: List<Rect>,
    position: TourCardPosition,
    modifier: Modifier = Modifier,
    card: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safeInsets = WindowInsets.safeDrawing.asPaddingValues()
    val insetLeft = with(density) { safeInsets.calculateLeftPadding(layoutDirection).toPx() }
    val insetRight = with(density) { safeInsets.calculateRightPadding(layoutDirection).toPx() }
    val insetTop = with(density) { safeInsets.calculateTopPadding().toPx() }
    val insetBottom = with(density) { safeInsets.calculateBottomPadding().toPx() }

    Layout(
        content = {
            Box(
                Modifier
                    .padding(horizontal = CARD_HORIZONTAL_MARGIN)
                    .testTag(TourTestTags.CARD)
            ) {
                card()
            }
        },
        modifier = modifier
    ) { measurables, constraints ->
        val anchor = anchors.union()
        val gap = TourDefaults.CardGap.toPx()
        val maxWidth = (constraints.maxWidth - insetLeft - insetRight).toInt()
            .coerceIn(0, TourDefaults.CardMaxWidth.roundToPx())
        val maxHeight = TourCardPlacement.maxHeightFor(
            anchor = anchor,
            cardWidth = maxWidth.toFloat(),
            containerWidth = constraints.maxWidth.toFloat(),
            containerHeight = constraints.maxHeight.toFloat(),
            minHeight = CARD_MIN_HEIGHT.toPx(),
            insetLeft = insetLeft,
            insetTop = insetTop,
            insetRight = insetRight,
            insetBottom = insetBottom,
            gap = gap
        )
        val placeable = measurables.first().measure(Constraints(maxWidth = maxWidth, maxHeight = maxHeight.toInt()))
        val (x, y) = TourCardPlacement.offsetFor(
            anchor = anchor,
            cardWidth = placeable.width.toFloat(),
            cardHeight = placeable.height.toFloat(),
            containerWidth = constraints.maxWidth.toFloat(),
            containerHeight = constraints.maxHeight.toFloat(),
            insetLeft = insetLeft,
            insetTop = insetTop,
            insetRight = insetRight,
            insetBottom = insetBottom,
            gap = gap,
            position = position
        )
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.place(x.toInt(), y.toInt())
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

private val CARD_HORIZONTAL_MARGIN: Dp = 16.dp

// The buttons of TourCard and a few lines of scrolling text at a large font scale.
private val CARD_MIN_HEIGHT: Dp = 200.dp
