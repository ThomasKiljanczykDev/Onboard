package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TourCardPlacementTest {

    private val containerWidth = 1000f
    private val containerHeight = 2000f
    private val cardWidth = 400f
    private val cardHeight = 300f

    private fun place(
        anchor: Rect?,
        insetBottom: Float = 0f,
        insetTop: Float = 0f,
        position: TourCardPosition = TourCardPosition.Auto
    ) = TourCardPlacement.offsetFor(
        anchor = anchor,
        cardWidth = cardWidth,
        cardHeight = cardHeight,
        containerWidth = containerWidth,
        containerHeight = containerHeight,
        insetTop = insetTop,
        insetBottom = insetBottom,
        gap = 16f,
        position = position
    )

    @Test
    fun anchorNearTheTopPlacesTheCardBelowIt() {
        val anchor = Rect(Offset(400f, 100f), Size(200f, 100f))

        val (_, y) = place(anchor)

        assertEquals(anchor.bottom + 16f, y)
    }

    @Test
    fun anchorNearTheBottomPlacesTheCardAboveIt() {
        val anchor = Rect(Offset(400f, 1850f), Size(200f, 100f))

        val (_, y) = place(anchor)

        assertEquals(anchor.top - 16f - cardHeight, y)
    }

    @Test
    fun cardIsHorizontallyCentredOnTheAnchor() {
        val anchor = Rect(Offset(400f, 100f), Size(200f, 100f))

        val (x, _) = place(anchor)

        assertEquals(anchor.center.x - cardWidth / 2f, x)
    }

    @Test
    fun cardIsClampedIntoTheContainerWhenTheAnchorSitsAtAnEdge() {
        // A rail item hugging the left edge would otherwise push the card off-screen.
        val anchor = Rect(Offset(0f, 900f), Size(80f, 80f))

        val (x, _) = place(anchor)

        assertTrue(x >= 0f)
        assertTrue(x + cardWidth <= containerWidth)
    }

    @Test
    fun cardNeverLandsUnderTheBottomInset() {
        val anchor = Rect(Offset(400f, 100f), Size(200f, 100f))

        val (_, y) = place(anchor, insetBottom = 1500f)

        assertTrue(y + cardHeight <= containerHeight - 1500f)
    }

    @Test
    fun bottomKeepsTheCardClearOfAMenuDroppingFromTheTopBar() {
        // AUTO would place the card just below the anchor, underneath the open menu.
        val overflowAnchor = Rect(Offset(900f, 40f), Size(80f, 80f))

        val (_, y) = place(overflowAnchor, position = TourCardPosition.Bottom)

        assertEquals(containerHeight - cardHeight, y)
        assertTrue(y > overflowAnchor.bottom)
    }

    @Test
    fun topKeepsTheCardClearOfTheFabMenuExpandingUpwards() {
        val fabAnchor = Rect(Offset(850f, 1850f), Size(100f, 100f))

        val (_, y) = place(fabAnchor, position = TourCardPosition.Top)

        assertEquals(0f, y)
    }

    @Test
    fun aForcedPositionStillRespectsInsets() {
        val anchor = Rect(Offset(900f, 40f), Size(80f, 80f))

        val (_, y) = place(anchor, insetBottom = 200f, position = TourCardPosition.Bottom)

        assertEquals(containerHeight - 200f, y + cardHeight)
    }

    @Test
    fun aForcedPositionStillCentresHorizontallyOnTheAnchor() {
        val anchor = Rect(Offset(300f, 40f), Size(80f, 80f))

        val (x, _) = place(anchor, position = TourCardPosition.Bottom)

        assertEquals(anchor.center.x - cardWidth / 2f, x)
    }

    @Test
    fun anchorlessStepsAreCentred() {
        val (x, y) = place(anchor = null)

        assertEquals((containerWidth - cardWidth) / 2f, x)
        assertEquals((containerHeight - cardHeight) / 2f, y)
    }
}
