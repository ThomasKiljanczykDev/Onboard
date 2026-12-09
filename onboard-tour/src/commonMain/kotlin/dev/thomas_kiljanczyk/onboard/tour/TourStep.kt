package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/**
 * One card of a guided tour.
 *
 * @param key identifies the step. Steps compare by identity, so [key] is for your own bookkeeping.
 * @param anchors the keys passed to [tourAnchor] on the elements to spotlight. Each gets its own spotlight,
 *   and the card is placed against the area that covers all of them.
 *   An empty list shows a centered card with no spotlight.
 * @param keepWhenAnchorMissing what happens when none of [anchors] publishes bounds within a short settle delay:
 *   `false` skips the step, `true` shows it as a centered card with no spotlight.
 *   When only some anchors publish bounds, the step shows with those.
 * @param anchorInPopup set for anchors inside a popup, such as dropdown menu items.
 *   A popup draws above the scrim, so the host does not cut it out.
 *   Mark the items with [tourSpotlight] instead.
 * @param cardPosition where the card goes. Pin it away from an open popup, which would cover it.
 * @param onEnter called when the step becomes current, before the host looks for [anchors].
 *   Navigate to the anchors' screen here.
 * @param title the card title. The card applies the title text style.
 * @param body the card body. Describe the spotlit elements in it:
 *   screen reader users cannot explore the content behind the overlay.
 */
@Immutable
public class TourStep(
    public val key: Any,
    public val anchors: List<Any>,
    public val keepWhenAnchorMissing: Boolean = false,
    public val anchorInPopup: Boolean = false,
    public val cardPosition: TourCardPosition = TourCardPosition.Auto,
    public val onEnter: () -> Unit = {},
    public val title: @Composable () -> Unit,
    public val body: @Composable () -> Unit
) {
    /**
     * A step with at most one anchor.
     *
     * @param anchor the key passed to [tourAnchor] on the element to spotlight.
     *   `null` shows a centered card with no spotlight.
     */
    public constructor(
        key: Any,
        anchor: Any? = null,
        keepWhenAnchorMissing: Boolean = false,
        anchorInPopup: Boolean = false,
        cardPosition: TourCardPosition = TourCardPosition.Auto,
        onEnter: () -> Unit = {},
        title: @Composable () -> Unit,
        body: @Composable () -> Unit
    ) : this(
        key = key,
        anchors = listOfNotNull(anchor),
        keepWhenAnchorMissing = keepWhenAnchorMissing,
        anchorInPopup = anchorInPopup,
        cardPosition = cardPosition,
        onEnter = onEnter,
        title = title,
        body = body
    )

    /** The first of [anchors], or `null` when the step has none. */
    public val anchor: Any? get() = anchors.firstOrNull()

    override fun toString(): String = "TourStep(key=$key, anchors=$anchors)"
}
