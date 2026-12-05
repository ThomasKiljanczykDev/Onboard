package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/**
 * One card of a guided tour.
 *
 * @param key identifies the step. Steps compare by identity, so [key] is for your own bookkeeping.
 * @param anchor the key passed to [tourAnchor] on the element to spotlight.
 *   `null` shows a centered card with no spotlight.
 * @param keepWhenAnchorMissing what happens when [anchor] publishes no bounds within a short settle delay:
 *   `false` skips the step, `true` shows it as a centered card with no spotlight.
 * @param anchorInPopup set for an anchor inside a popup, such as a dropdown menu item.
 *   A popup draws above the scrim, so the host does not cut it out.
 *   Mark the item with [tourSpotlight] instead.
 * @param cardPosition where the card goes. Pin it away from an open popup, which would cover it.
 * @param onEnter called when the step becomes current, before the host looks for [anchor].
 *   Navigate to the anchor's screen here.
 * @param title the card title. The card applies the title text style.
 * @param body the card body. Describe the spotlit element in it:
 *   screen reader users cannot explore the content behind the overlay.
 */
@Immutable
public class TourStep(
    public val key: Any,
    public val anchor: Any? = null,
    public val keepWhenAnchorMissing: Boolean = false,
    public val anchorInPopup: Boolean = false,
    public val cardPosition: TourCardPosition = TourCardPosition.Auto,
    public val onEnter: () -> Unit = {},
    public val title: @Composable () -> Unit,
    public val body: @Composable () -> Unit
) {
    override fun toString(): String = "TourStep(key=$key, anchor=$anchor)"
}
