package dev.thomas_kiljanczyk.onboard.intro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val ExpandedWidth = 840.dp
private val MediumHeight = 480.dp

/** Receiver of the [IntroCarousel] page slot. */
@Stable
public interface IntroPageScope {
    /**
     * Whether a page places its illustration beside the text instead of above it.
     * True when the carousel is at least 840dp wide or less than 480dp tall,
     * the Expanded width and Medium height breakpoints of the M3 window size classes.
     */
    public val isSideBySide: Boolean

    /** The size [IntroPage] gives its illustration. */
    public val illustrationSize: Dp
}

@Composable
internal fun rememberIntroPageScope(width: Dp, height: Dp): IntroPageScope =
    remember(width, height) { layoutScope(width, height) }

private fun layoutScope(width: Dp, height: Dp): IntroPageScope {
    val isHeightCompact = height < MediumHeight
    val isSideBySide = width >= ExpandedWidth || isHeightCompact
    return LayoutScope(
        isSideBySide = isSideBySide,
        illustrationSize = when {
            isHeightCompact -> 96.dp
            isSideBySide -> 180.dp
            else -> 128.dp
        }
    )
}

@Immutable
private data class LayoutScope(override val isSideBySide: Boolean, override val illustrationSize: Dp) : IntroPageScope

/**
 * The default page layout: an illustration, a title, and a body.
 *
 * The illustration gets the primary color as its content color, so an `Icon` with `Modifier.fillMaxSize()` fills
 * [IntroPageScope.illustrationSize] in the theme color.
 * The title is a heading for screen readers.
 * The text scrolls when it does not fit.
 */
@Composable
public fun IntroPageScope.IntroPage(
    illustration: @Composable () -> Unit,
    title: @Composable () -> Unit,
    body: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isSideBySide) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally)
        ) {
            Illustration(illustrationSize, illustration)
            PageText(
                title = title,
                body = body,
                alignStart = true,
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
            )
        }
    } else {
        BoxWithConstraints(modifier.fillMaxSize()) {
            // The minimum height keeps short content centered inside the scroll container.
            val viewportHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(horizontal = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Illustration(illustrationSize, illustration)
                Spacer(Modifier.height(40.dp))
                PageText(title = title, body = body, alignStart = false)
            }
        }
    }
}

@Composable
private fun Illustration(size: Dp, content: @Composable () -> Unit) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.primary, content = content)
    }
}

@Composable
private fun PageText(
    title: @Composable () -> Unit,
    body: @Composable () -> Unit,
    alignStart: Boolean,
    modifier: Modifier = Modifier
) {
    val textAlign = if (alignStart) TextAlign.Start else TextAlign.Center
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignStart) Alignment.Start else Alignment.CenterHorizontally
    ) {
        Box(Modifier.semantics { heading() }) {
            ProvideText(
                MaterialTheme.typography.headlineSmall.copy(textAlign = textAlign),
                MaterialTheme.colorScheme.onSurface,
                title
            )
        }
        Spacer(Modifier.height(12.dp))
        ProvideText(
            MaterialTheme.typography.bodyLarge.copy(textAlign = textAlign),
            MaterialTheme.colorScheme.onSurfaceVariant,
            body
        )
    }
}

@Composable
private fun ProvideText(style: TextStyle, color: Color, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalTextStyle provides style, LocalContentColor provides color, content = content)
}
