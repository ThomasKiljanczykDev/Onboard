package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo

/**
 * Fills this element with [color] while the current step's [TourStep.anchors] contain [key].
 *
 * Use it on targets inside a popup, together with [TourStep.anchorInPopup]:
 * a popup draws above the scrim, so the host cannot dim around it.
 */
public fun Modifier.tourSpotlight(key: Any, color: Color, shape: Shape = RectangleShape): Modifier =
    this then TourSpotlightElement(key, color, shape)

private data class TourSpotlightElement(
    private val key: Any,
    private val color: Color,
    private val shape: Shape
) : ModifierNodeElement<TourSpotlightNode>() {
    override fun create(): TourSpotlightNode = TourSpotlightNode(key, color, shape)

    override fun update(node: TourSpotlightNode) {
        node.key = key
        node.color = color
        node.shape = shape
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "tourSpotlight"
        properties["key"] = key
        properties["color"] = color
        properties["shape"] = shape
    }
}

private class TourSpotlightNode(var key: Any, var color: Color, var shape: Shape) :
    Modifier.Node(),
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {

    override fun ContentDrawScope.draw() {
        // Reading the step here subscribes the draw pass to it.
        if (currentValueOf(LocalTourStateProvider)?.currentStep?.anchors?.contains(key) == true) {
            drawOutline(shape.createOutline(size, layoutDirection, this), color)
        }
        drawContent()
    }
}
