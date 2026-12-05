package dev.thomas_kiljanczyk.onboard.sample

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.thomas_kiljanczyk.onboard.tour.TourHost
import dev.thomas_kiljanczyk.onboard.tour.rememberTourState

/** The intro carousel on first launch, then the notes screen with its guided tour. */
@Composable
fun SampleApp(modifier: Modifier = Modifier, showIntroInitially: Boolean = true) {
    var showIntro by rememberSaveable { mutableStateOf(showIntroInitially) }
    val tourState = rememberTourState(rememberSampleTour())

    if (showIntro) {
        SampleIntro(
            onComplete = {
                showIntro = false
                tourState.start()
            },
            onSkip = { showIntro = false },
            modifier = modifier
        )
    } else {
        TourHost(state = tourState, modifier = modifier) {
            NotesScreen(
                onReplayTour = { tourState.start() },
                onReplayIntro = { showIntro = true }
            )
        }
    }
}
