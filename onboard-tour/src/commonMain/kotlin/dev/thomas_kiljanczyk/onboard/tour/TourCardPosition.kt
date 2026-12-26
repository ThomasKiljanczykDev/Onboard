package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlin.jvm.JvmInline
import kotlin.math.max
import kotlin.math.min

/** Where the tour card sits relative to its anchor. */
@JvmInline
public value class TourCardPosition private constructor(private val value: Int) {
    override fun toString(): String = when (this) {
        Top -> "Top"
        Bottom -> "Bottom"
        else -> "Auto"
    }

    /** The available positions. */
    public companion object {
        /** Beside the anchor: below it when there is room, otherwise above, to its right or to its left. */
        public val Auto: TourCardPosition = TourCardPosition(0)

        /** Top of the content area, for a popup that expands upward. Yields to [Auto] to keep the anchor uncovered. */
        public val Top: TourCardPosition = TourCardPosition(1)

        /** Bottom of the content area, for a popup that drops down. Yields to [Auto] to keep the anchor uncovered. */
        public val Bottom: TourCardPosition = TourCardPosition(2)
    }
}

internal object TourCardPlacement {

    /**
     * The height to measure the card with, so that [offsetFor] can keep it off the anchor.
     * That is the whole content height when the card fits beside the anchor, otherwise the taller of the spaces
     * above and below it. When both are less than [minHeight], the card gets the whole height and covers the anchor.
     */
    @Suppress("LongParameterList") // Plain numbers keep the rules testable without a Compose rule.
    fun maxHeightFor(
        anchor: Rect?,
        cardWidth: Float,
        containerWidth: Float,
        containerHeight: Float,
        minHeight: Float,
        insetLeft: Float = 0f,
        insetTop: Float = 0f,
        insetRight: Float = 0f,
        insetBottom: Float = 0f,
        gap: Float = 0f
    ): Float {
        val contentHeight = max(0f, containerHeight - insetTop - insetBottom)
        if (anchor == null) {
            return contentHeight
        }
        val fitsBeside = anchor.right + gap + cardWidth <= containerWidth - insetRight ||
            anchor.left - gap - cardWidth >= insetLeft
        val clearHeight = max(anchor.top - gap - insetTop, containerHeight - insetBottom - anchor.bottom - gap)
        return if (fitsBeside || clearHeight < minHeight) contentHeight else min(clearHeight, contentHeight)
    }

    /**
     * Prefers below the anchor, then above, centered horizontally on it, then right and left, centered vertically.
     * A card that fits on no side is clamped into the content area over the anchor.
     */
    @Suppress("LongParameterList") // Plain numbers keep the rules testable without a Compose rule.
    fun offsetFor(
        anchor: Rect?,
        cardWidth: Float,
        cardHeight: Float,
        containerWidth: Float,
        containerHeight: Float,
        insetLeft: Float = 0f,
        insetTop: Float = 0f,
        insetRight: Float = 0f,
        insetBottom: Float = 0f,
        gap: Float = 0f,
        position: TourCardPosition = TourCardPosition.Auto
    ): Pair<Float, Float> {
        val minX = insetLeft
        val maxX = max(minX, containerWidth - insetRight - cardWidth)
        val minY = insetTop
        val maxY = max(minY, containerHeight - insetBottom - cardHeight)
        val centeredX = clamp((containerWidth - cardWidth) / 2f, minX, maxX)
        val centeredY = clamp((containerHeight - cardHeight) / 2f, minY, maxY)
        // A pinned card still centers on the anchor, so it stays associated with what it describes.
        val x = anchor?.let { clamp(it.center.x - cardWidth / 2f, minX, maxX) } ?: centeredX

        val auto = if (anchor == null) {
            x to centeredY
        } else {
            val besideY = clamp(anchor.center.y - cardHeight / 2f, minY, maxY)
            val fitting = listOf(
                (x to anchor.bottom + gap) to (anchor.bottom + gap + cardHeight <= containerHeight - insetBottom),
                (x to anchor.top - gap - cardHeight) to (anchor.top - gap - cardHeight >= insetTop),
                (anchor.right + gap to besideY) to (anchor.right + gap + cardWidth <= containerWidth - insetRight),
                (anchor.left - gap - cardWidth to besideY) to (anchor.left - gap - cardWidth >= insetLeft)
            ).firstOrNull { it.second }?.first ?: (x to centeredY)
            fitting.first to clamp(fitting.second, minY, maxY)
        }
        val pinned = when (position) {
            TourCardPosition.Top -> x to minY
            TourCardPosition.Bottom -> x to maxY
            else -> return auto
        }

        fun covers(offset: Pair<Float, Float>) = anchor != null &&
            anchor.overlaps(Rect(Offset(offset.first, offset.second), Size(cardWidth, cardHeight)))

        return if (covers(pinned) && !covers(auto)) auto else pinned
    }

    private fun clamp(value: Float, minValue: Float, maxValue: Float): Float = min(max(value, minValue), maxValue)
}
