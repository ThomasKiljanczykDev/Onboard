package dev.thomas_kiljanczyk.onboard.sample

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.thomas_kiljanczyk.onboard.tour.LocalTourState
import dev.thomas_kiljanczyk.onboard.tour.tourAnchor
import dev.thomas_kiljanczyk.onboard.tour.tourSpotlight

/** The tour holds the menu open while a step points inside it. */
private val menuAnchors = setOf(SampleAnchor.Settings)

@Composable
fun NotesTopBar(onReplayTour: () -> Unit, onReplayIntro: () -> Unit, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
                .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.notes),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            TopBarButton(R.drawable.search, R.string.search, onClick = {}, Modifier.tourAnchor(SampleAnchor.Search))
            NotesMenu(onReplayTour = onReplayTour, onReplayIntro = onReplayIntro)
        }
    }
}

@Composable
private fun NotesMenu(onReplayTour: () -> Unit, onReplayIntro: () -> Unit, modifier: Modifier = Modifier) {
    var menuOpen by remember { mutableStateOf(false) }
    val tourHoldsMenu = LocalTourState.current?.currentStep?.anchor in menuAnchors
    val spotlightColor = MaterialTheme.colorScheme.secondaryContainer

    Box(modifier) {
        TopBarButton(
            icon = R.drawable.more_vert,
            label = R.string.more_options,
            onClick = { menuOpen = true },
            modifier = Modifier.tourAnchor(SampleAnchor.Menu)
        )
        DropdownMenu(expanded = menuOpen || tourHoldsMenu, onDismissRequest = { menuOpen = false }) {
            // Items ignore taps while the tour holds the menu open: the popup draws above the overlay.
            fun select(action: () -> Unit) {
                if (!tourHoldsMenu) {
                    menuOpen = false
                    action()
                }
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.settings)) },
                onClick = { select {} },
                modifier = Modifier
                    .tourAnchor(SampleAnchor.Settings)
                    .tourSpotlight(SampleAnchor.Settings, spotlightColor)
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.replay_tour)) },
                onClick = { select(onReplayTour) }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.replay_intro)) },
                onClick = { select(onReplayIntro) }
            )
        }
    }
}

@Composable
private fun TopBarButton(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(painterResource(icon), contentDescription = stringResource(label))
    }
}
