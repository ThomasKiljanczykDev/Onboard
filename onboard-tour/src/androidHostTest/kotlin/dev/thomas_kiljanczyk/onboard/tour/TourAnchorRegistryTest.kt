package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TourAnchorRegistryTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val state = TourState()
    private val registry = state.anchors

    private fun setAnchor(key: () -> Any?, size: () -> Dp = { ANCHOR_SIZE }) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalTourStateProvider provides state) {
                key()?.let { Box(Modifier.size(size()).tourAnchor(it)) }
            }
        }
    }

    @Test
    fun `a laid-out anchor publishes its bounds`() {
        setAnchor({ A })

        val bounds = registry[A]
        val sizePx = with(composeTestRule.density) { ANCHOR_SIZE.toPx() }
        assertThat(bounds?.width).isEqualTo(sizePx)
        assertThat(bounds?.height).isEqualTo(sizePx)
    }

    @Test
    fun `an anchor outside a host does nothing`() {
        composeTestRule.setContent { Box(Modifier.size(ANCHOR_SIZE).tourAnchor(A)) }

        assertThat(registry[A]).isNull()
    }

    @Test
    fun `an anchor leaving composition is removed`() {
        var key by mutableStateOf<Any?>(A)
        setAnchor({ key })
        assertThat(registry[A]).isNotNull()

        key = null
        composeTestRule.waitForIdle()

        assertThat(registry[A]).isNull()
    }

    @Test
    fun `a shared key keeps the bounds of the element that stays`() {
        var outgoing by mutableStateOf(true)
        composeTestRule.setContent {
            CompositionLocalProvider(LocalTourStateProvider provides state) {
                Row {
                    Box(Modifier.size(ANCHOR_SIZE * 2)) {
                        Box(Modifier.size(ANCHOR_SIZE).tourAnchor(A))
                    }
                    Box(Modifier.size(ANCHOR_SIZE * 2)) {
                        if (outgoing) {
                            Box(Modifier.size(ANCHOR_SIZE * 2).tourAnchor(A))
                        }
                    }
                }
            }
        }

        outgoing = false
        composeTestRule.waitForIdle()

        val sizePx = with(composeTestRule.density) { ANCHOR_SIZE.toPx() }
        assertThat(registry[A]?.width).isEqualTo(sizePx)
    }

    @Test
    fun `a zero-size anchor is treated as absent`() {
        setAnchor({ A }, size = { 0.dp })

        assertThat(registry[A]).isNull()
    }

    @Test
    fun `an anchor shrinking to zero size is removed`() {
        var size by mutableStateOf(ANCHOR_SIZE)
        setAnchor({ A }, size = { size })
        assertThat(registry[A]).isNotNull()

        size = 0.dp
        composeTestRule.waitForIdle()

        assertThat(registry[A]).isNull()
    }

    @Test
    fun `retagging an element moves its bounds to the new key`() {
        var key by mutableStateOf<Any?>(A)
        setAnchor({ key })

        key = B
        composeTestRule.waitForIdle()

        assertThat(registry[A]).isNull()
        assertThat(registry[B]).isNotNull()
    }

    @Test
    fun `updating with an empty rect removes the bounds`() {
        registry.update(A, B, Rect(0f, 0f, 10f, 10f))
        registry.update(A, B, Rect.Zero)

        assertThat(registry[A]).isNull()
    }

    private companion object {
        const val A = "a"
        const val B = "b"
        val ANCHOR_SIZE = 48.dp
    }
}
