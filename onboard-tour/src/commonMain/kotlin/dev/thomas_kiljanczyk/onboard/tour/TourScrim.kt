package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath

/** Fills the area with [color], except for a rounded, padded hole around each of [cutouts]. */
@Composable
internal fun TourScrim(cutouts: List<Rect>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val padding = TourDefaults.SpotlightPadding.toPx()
        val cornerRadius = CornerRadius(TourDefaults.SpotlightCornerRadius.toPx())
        // Non-zero fill unions overlapping spotlights; even-odd would dim where they overlap.
        val spotlights = Path().apply {
            cutouts.forEach { addRoundRect(RoundRect(rect = it.inflate(padding), cornerRadius = cornerRadius)) }
        }
        clipPath(spotlights, ClipOp.Difference) { drawRect(color) }
    }
}
