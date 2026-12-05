package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
        val resources = LocalContext.current.resources
        val configuration = LocalConfiguration.current
        return remember(resources, configuration) {
            TourStrings(
                next = resources.getString(R.string.onboard_tour_next),
                done = resources.getString(R.string.onboard_tour_done),
                skip = resources.getString(R.string.onboard_tour_skip),
                stepCounter = { step, count -> resources.getString(R.string.onboard_tour_step_counter, step, count) },
                stepAnnouncement = { step, count ->
                    resources.getString(R.string.onboard_tour_step_announcement, step, count)
                }
            )
        }
    }
}
