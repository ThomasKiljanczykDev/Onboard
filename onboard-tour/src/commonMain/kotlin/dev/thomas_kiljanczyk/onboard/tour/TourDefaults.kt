package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.thomas_kiljanczyk.onboard.tour.resources.Res
import dev.thomas_kiljanczyk.onboard.tour.resources.onboard_tour_done
import dev.thomas_kiljanczyk.onboard.tour.resources.onboard_tour_next
import dev.thomas_kiljanczyk.onboard.tour.resources.onboard_tour_skip
import dev.thomas_kiljanczyk.onboard.tour.resources.onboard_tour_step_announcement
import dev.thomas_kiljanczyk.onboard.tour.resources.onboard_tour_step_counter
import org.jetbrains.compose.resources.stringResource

/** Text of the tour chrome. [TourDefaults.strings] provides it in 14 languages. */
@Immutable
public class TourStrings(
    /** The label of the button that advances the tour. */
    public val next: String,
    /** The label of that button on the last step. */
    public val done: String,
    /** The label of the button that ends the tour early. */
    public val skip: String,
    /** The visible counter on the card, for example "2 of 5". */
    public val stepCounter: (step: Int, stepCount: Int) -> String,
    /** The screen reader announcement for a new step, for example "Step 2 of 5". */
    public val stepAnnouncement: (step: Int, stepCount: Int) -> String
)

/** Default values for [TourHost] and [TourCard]. */
public object TourDefaults {
    /** Extra space around the anchor in the spotlight cutout. */
    public val SpotlightPadding: Dp = 8.dp

    /** The corner radius of the spotlight cutout. */
    public val SpotlightCornerRadius: Dp = 16.dp

    /** Space between the anchor and the card. */
    public val CardGap: Dp = 16.dp

    /** The maximum width of the card. */
    public val CardMaxWidth: Dp = 400.dp

    /** The theme's scrim color at 72% opacity. */
    @Composable
    public fun scrimColor(): Color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.72f)

    /** The text in the current locale, from the library's string resources. */
    @Composable
    public fun strings(): TourStrings {
        val next = stringResource(Res.string.onboard_tour_next)
        val done = stringResource(Res.string.onboard_tour_done)
        val skip = stringResource(Res.string.onboard_tour_skip)
        val counter = stringResource(Res.string.onboard_tour_step_counter)
        val announcement = stringResource(Res.string.onboard_tour_step_announcement)
        return remember(next, done, skip, counter, announcement) {
            TourStrings(
                next = next,
                done = done,
                skip = skip,
                stepCounter = { step, count -> counter.formatPositional(step, count) },
                stepAnnouncement = { step, count -> announcement.formatPositional(step, count) }
            )
        }
    }
}

private val PositionalArgument = Regex("""%(\d+)\$[ds]""")

/** Fills `%1$d`-style placeholders, the only format the string resources use. */
internal fun String.formatPositional(vararg args: Any): String =
    PositionalArgument.replace(this) { args[it.groupValues[1].toInt() - 1].toString() }
