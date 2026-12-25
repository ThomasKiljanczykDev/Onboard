package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/** Calls [action] when Escape is released, before any focused child sees the key. */
internal fun Modifier.onEscape(action: () -> Unit): Modifier = onPreviewKeyEvent {
    if (it.key == Key.Escape && it.type == KeyEventType.KeyUp) {
        action()
        true
    } else {
        false
    }
}

/**
 * Consumes every pointer event so it never reaches the content behind the overlay.
 * A pointer already consumed elsewhere, such as by a nested draggable, is left alone until it is released.
 */
internal fun Modifier.consumeAllPointerInput(key: Any?): Modifier = pointerInput(key) {
    val claimedElsewhere = mutableSetOf<Long>()
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Main)
            event.changes.forEach {
                if (!it.pressed) {
                    claimedElsewhere.remove(it.id.value)
                }
                if (it.isConsumed) {
                    claimedElsewhere.add(it.id.value)
                }
                if (it.id.value !in claimedElsewhere) {
                    it.consume()
                }
            }
        }
    }
}
