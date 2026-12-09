package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.ui.geometry.Rect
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
        /** Beside the anchor: below it when there is room, otherwise above. */
        public val Auto: TourCardPosition = TourCardPosition(0)

        /** Top of the content area, for a popup that expands upward. */
        public val Top: TourCardPosition = TourCardPosition(1)

        /** Bottom of the content area, for a popup that drops down. */
        public val Bottom: TourCardPosition = TourCardPosition(2)
    }
}

internal object TourCardPlacement {

    /**
     * Prefers below the anchor, falls back to above, and centers horizontally on it.
     * A card that fits on neither side is clamped into the content area over the anchor.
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

        val y = when {
            position == TourCardPosition.Top -> minY
            position == TourCardPosition.Bottom -> maxY
            anchor == null -> centeredY
            anchor.bottom + gap + cardHeight <= containerHeight - insetBottom -> anchor.bottom + gap
            anchor.top - gap - cardHeight >= insetTop -> anchor.top - gap - cardHeight
            else -> centeredY
        }
        return x to clamp(y, minY, maxY)
    }

    private fun clamp(value: Float, minValue: Float, maxValue: Float): Float = min(max(value, minValue), maxValue)
}
