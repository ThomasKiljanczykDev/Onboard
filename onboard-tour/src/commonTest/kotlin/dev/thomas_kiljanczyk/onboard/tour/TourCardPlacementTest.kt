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

    private fun maxHeight(anchor: Rect?) = TourCardPlacement.maxHeightFor(
        anchor = anchor,
        cardWidth = cardWidth,
        containerWidth = containerWidth,
        containerHeight = containerHeight,
        minHeight = 200f,
        insetTop = 50f,
        insetBottom = 100f,
        gap = 16f
    )

    @Test
    fun aCardWithoutAnAnchorGetsTheContentHeight() {
        assertEquals(1850f, maxHeight(anchor = null))
    }

    @Test
    fun aCardThatFitsBesideTheAnchorGetsTheContentHeight() {
        assertEquals(1850f, maxHeight(Rect(Offset(0f, 500f), Size(300f, 1000f))))
        assertEquals(1850f, maxHeight(Rect(Offset(700f, 500f), Size(300f, 1000f))))
    }

    @Test
    fun aWideAnchorLimitsTheCardToTheSpaceAboveIt() {
        val anchor = Rect(Offset(0f, 1200f), Size(1000f, 500f))

        assertEquals(1200f - 16f - 50f, maxHeight(anchor))
    }

    @Test
    fun aWideAnchorLimitsTheCardToTheSpaceBelowIt() {
        val anchor = Rect(Offset(0f, 200f), Size(1000f, 500f))

        assertEquals(containerHeight - 100f - 700f - 16f, maxHeight(anchor))
    }

    @Test
    fun aCardKeepsTheContentHeightWhenTheClearSpaceIsTooSmall() {
        val anchor = Rect(Offset(0f, 200f), Size(1000f, 1600f))

        assertEquals(1850f, maxHeight(anchor))
    }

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
    fun aTallAnchorOnTheLeftPlacesTheCardToItsRight() {
        val anchor = Rect(Offset(40f, 200f), Size(300f, 1600f))

        val (x, y) = place(anchor)

        assertEquals(anchor.right + 16f, x)
        assertEquals(anchor.center.y - cardHeight / 2f, y)
    }

    @Test
    fun aTallAnchorOnTheRightPlacesTheCardToItsLeft() {
        val anchor = Rect(Offset(660f, 200f), Size(300f, 1600f))

        val (x, _) = place(anchor)

        assertEquals(anchor.left - 16f - cardWidth, x)
    }

    @Test
    fun anAnchorWithoutRoomOnAnySideGetsACentredCard() {
        val anchor = Rect(Offset(300f, 200f), Size(400f, 1600f))

        val (_, y) = place(anchor)

        assertEquals((containerHeight - cardHeight) / 2f, y)
    }

    @Test
    fun aForcedPositionThatWouldCoverTheAnchorYieldsToAClearOne() {
        val anchor = Rect(Offset(40f, 1800f), Size(300f, 100f))

        val (_, y) = place(anchor, position = TourCardPosition.Bottom)

        assertEquals(anchor.top - 16f - cardHeight, y)
    }

    @Test
    fun aForcedPositionIsKeptWhenEveryPlacementCoversTheAnchor() {
        val anchor = Rect(Offset(0f, 100f), Size(1000f, 1850f))

        val (_, y) = place(anchor, position = TourCardPosition.Bottom)

        assertEquals(containerHeight - cardHeight, y)
    }

    @Test
    fun anchorlessStepsAreCentred() {
        val (x, y) = place(anchor = null)

        assertEquals((containerWidth - cardWidth) / 2f, x)
        assertEquals((containerHeight - cardHeight) / 2f, y)
    }
}
