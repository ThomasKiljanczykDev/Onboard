package dev.thomas_kiljanczyk.onboard.sample

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import dev.thomas_kiljanczyk.onboard.tour.TourCardPosition
import dev.thomas_kiljanczyk.onboard.tour.TourStep

/** Each step body names its target, because a screen reader user cannot see the spotlight. */
@Composable
fun rememberSampleTour(): List<TourStep> = remember {
    listOf(
        step(SampleAnchor.Search, R.string.tour_search_title, R.string.tour_search_body),
        step(SampleAnchor.Notes, R.string.tour_note_title, R.string.tour_note_body),
        step(SampleAnchor.Add, R.string.tour_add_title, R.string.tour_add_body),
        step(
            SampleAnchor.Menu,
            R.string.tour_menu_title,
            R.string.tour_menu_body,
            cardPosition = TourCardPosition.Bottom
        ),
        // The menu item draws in a popup above the scrim, so tourSpotlight marks it instead of the cutout.
        step(
            SampleAnchor.Settings,
            R.string.tour_settings_title,
            R.string.tour_settings_body,
            anchorInPopup = true,
            cardPosition = TourCardPosition.Bottom
        ),
        step(null, R.string.tour_done_title, R.string.tour_done_body)
    )
}

private fun step(
    anchor: SampleAnchor?,
    title: Int,
    body: Int,
    anchorInPopup: Boolean = false,
    cardPosition: TourCardPosition = TourCardPosition.Auto
) = TourStep(
    key = anchor ?: "done",
    anchor = anchor,
    anchorInPopup = anchorInPopup,
    cardPosition = cardPosition,
    title = { Text(stringResource(title)) },
    body = { Text(stringResource(body)) }
)
