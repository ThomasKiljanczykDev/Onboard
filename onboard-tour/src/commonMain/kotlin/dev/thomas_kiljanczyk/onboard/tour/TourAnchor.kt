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

    // Elements can share a key while both are composed. The last positioned one is last.
    private val anchors = mutableMapOf<Any, LinkedHashMap<Any, Anchor>>()

    operator fun get(key: Any): Rect? = bounds[key]

    operator fun contains(key: Any): Boolean = key in bounds

    fun update(key: Any, owner: Any, rect: Rect, scroller: suspend () -> Unit = {}) {
        // An attached but unmeasured element would put the spotlight in the top-left corner.
        if (rect.width <= 0f || rect.height <= 0f) {
            remove(key, owner)
            return
        }
        val owners = anchors.getOrPut(key) { LinkedHashMap() }
        owners.remove(owner)
        owners[owner] = Anchor(rect, scroller)
        bounds[key] = rect
    }

    fun remove(key: Any, owner: Any) {
        val owners = anchors[key] ?: return
        owners.remove(owner)
        val remaining = owners.values.lastOrNull()
        if (remaining == null) {
            anchors.remove(key)
            bounds.remove(key)
        } else {
            bounds[key] = remaining.rect
        }
    }

    suspend fun bringIntoView(key: Any) {
        anchors[key]?.values?.lastOrNull()?.scroller?.invoke()
    }

    private class Anchor(val rect: Rect, val scroller: suspend () -> Unit)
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
            registry?.remove(key, this)
            registry = current
        }
        current ?: return
        current.update(key, this, coordinates.boundsOnScreen()) { if (isAttached) bringIntoView() }
    }

    override fun onDetach() {
        registry?.remove(key, this)
        registry = null
    }

    fun updateKey(newKey: Any) {
        if (newKey == key) {
            return
        }
        registry?.remove(key, this)
        key = newKey
    }
}

private fun LayoutCoordinates.boundsOnScreen(): Rect =
    Rect(positionOnScreen(), Size(size.width.toFloat(), size.height.toFloat()))
