package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/** What a tour card can read and do. [TourHost] provides it to its `card` slot. */
@Stable
public interface TourCardScope {
    /** The step on screen. */
    public val step: TourStep

    /** Zero-based index of [step]. */
    public val stepIndex: Int

    /** The number of steps in the tour. */
    public val stepCount: Int

    /** Whether [next] finishes the tour. */
    public val isLastStep: Boolean get() = stepIndex >= stepCount - 1

    /** The text the host received. */
    public val strings: TourStrings

    /** Advances the tour. Finishes it on the last step. */
    public fun next()

    /** Finishes the tour early. */
    public fun skip()

    /** Marks the control that takes keyboard focus when the step appears. Use it on one control. */
    public fun Modifier.initialFocus(): Modifier
}

/**
 * The default tour card: [TourStep.title], [TourStep.body], a step counter, and Skip and Next buttons.
 * Next reads Done on the last step and takes the initial keyboard focus.
 * The title and body scroll when the card is taller than the space available. The counter and buttons stay in place.
 */
@Composable
public fun TourCardScope.TourCard(modifier: Modifier = Modifier) {
    ElevatedCard(modifier) {
        Column(Modifier.padding(20.dp)) {
            CardText(
                step = step,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            )
            Spacer(Modifier.height(16.dp))
            CardControls(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun CardText(step: TourStep, modifier: Modifier = Modifier) {
    Column(modifier) {
        Box(Modifier.semantics { heading() }) {
            ProvideText(MaterialTheme.typography.titleMedium, MaterialTheme.colorScheme.onSurface, step.title)
        }
        Spacer(Modifier.height(8.dp))
        ProvideText(MaterialTheme.typography.bodyMedium, MaterialTheme.colorScheme.onSurfaceVariant, step.body)
    }
}

@Composable
private fun TourCardScope.CardControls(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = strings.stepCounter(stepIndex + 1, stepCount),
            modifier = Modifier.testTag(TourTestTags.STEP_COUNTER),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = ::skip, modifier = Modifier.testTag(TourTestTags.SKIP)) {
                Text(strings.skip)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = ::next,
                modifier = Modifier
                    .testTag(TourTestTags.NEXT)
                    .initialFocus()
            ) {
                Text(if (isLastStep) strings.done else strings.next)
            }
        }
    }
}

@Composable
private fun ProvideText(style: TextStyle, color: Color, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides color) { ProvideTextStyle(style, content) }
}
