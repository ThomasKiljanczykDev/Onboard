package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.relocation.bringIntoView

/**
 * Makes this element a target for [TourStep.anchors] steps with the same [key].
 * Outside a [TourHost], the modifier does nothing.
 *
 * Give an element the same key in every layout it appears in,
 * for example a navigation bar and a navigation rail,
 * and a window size change during the tour keeps the spotlight on it.
 */
public fun Modifier.tourAnchor(key: Any): Modifier = this then TourAnchorElement(key)

/**
 * Screen-space bounds of every composed anchor.
 *
 * Screen space, not window space: a dropdown menu renders in its own window,
 * so window coordinates of a menu item are relative to the popup.
 */
@Stable
internal class TourAnchorRegistry {
    private val bounds = mutableStateMapOf<Any, Rect>()
    private val scrollers = mutableMapOf<Any, suspend () -> Unit>()

    operator fun get(key: Any): Rect? = bounds[key]

    operator fun contains(key: Any): Boolean = key in bounds

    fun update(key: Any, rect: Rect) {
        // An attached but unmeasured element would put the spotlight in the top-left corner.
        if (rect.width <= 0f || rect.height <= 0f) {
            bounds.remove(key)
        } else {
            bounds[key] = rect
        }
    }

    fun remove(key: Any) {
        bounds.remove(key)
        scrollers.remove(key)
    }

    fun registerScroller(key: Any, scroller: suspend () -> Unit) {
        scrollers[key] = scroller
    }

    suspend fun bringIntoView(key: Any) {
        scrollers[key]?.invoke()
    }
}

private data class TourAnchorElement(private val key: Any) : ModifierNodeElement<TourAnchorNode>() {
    override fun create(): TourAnchorNode = TourAnchorNode(key)

    override fun update(node: TourAnchorNode) {
        node.updateKey(key)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "tourAnchor"
        value = key
    }
}

private class TourAnchorNode(private var key: Any) :
    Modifier.Node(),
    GlobalPositionAwareModifierNode,
    CompositionLocalConsumerModifierNode {

    private var registry: TourAnchorRegistry? = null

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val current = currentValueOf(LocalTourStateProvider)?.anchors
        if (current !== registry) {
            registry?.remove(key)
            registry = current
        }
        current ?: return
        current.update(key, coordinates.boundsOnScreen())
        current.registerScroller(key) { if (isAttached) bringIntoView() }
    }

    override fun onDetach() {
        registry?.remove(key)
        registry = null
    }

    fun updateKey(newKey: Any) {
        if (newKey == key) {
            return
        }
        registry?.remove(key)
        key = newKey
    }
}

private fun LayoutCoordinates.boundsOnScreen(): Rect =
    Rect(positionOnScreen(), Size(size.width.toFloat(), size.height.toFloat()))
