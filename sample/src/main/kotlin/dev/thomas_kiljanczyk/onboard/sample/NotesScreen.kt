package dev.thomas_kiljanczyk.onboard.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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

private val notes = listOf(
    "Groceries" to "Milk, eggs, bread, and coffee beans.",
    "Book club" to "Finish chapter 7 before Thursday.",
    "Gift ideas" to "A plant for Sam, a puzzle for Alex.",
    "Bike" to "Check the tyre pressure and oil the chain.",
    "Trip" to "Book the train and pack the charger.",
    "Recipes" to "Try the lentil soup from last week."
)

/** The tour holds the menu open while a step points inside it. */
private val menuAnchors = setOf(SampleAnchor.Settings)

@Composable
fun NotesScreen(onReplayTour: () -> Unit, onReplayIntro: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = { NotesTopBar(onReplayTour = onReplayTour, onReplayIntro = onReplayIntro) },
        floatingActionButton = {
            FloatingActionButton(onClick = {}, modifier = Modifier.tourAnchor(SampleAnchor.Add)) {
                Icon(painterResource(R.drawable.add), contentDescription = stringResource(R.string.new_note))
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding)
        ) {
            itemsIndexed(notes) { index, (title, body) ->
                val anchor = if (index == 0) Modifier.tourAnchor(SampleAnchor.Notes) else Modifier
                Card(onClick = {}, modifier = anchor.fillMaxWidth()) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)
                    )
                    Text(
                        body,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NotesTopBar(onReplayTour: () -> Unit, onReplayIntro: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val tourHoldsMenu = LocalTourState.current?.currentStep?.anchor in menuAnchors
    val spotlightColor = MaterialTheme.colorScheme.secondaryContainer

    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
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
            IconButton(onClick = {}, modifier = Modifier.tourAnchor(SampleAnchor.Search)) {
                Icon(painterResource(R.drawable.search), contentDescription = stringResource(R.string.search))
            }
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.tourAnchor(SampleAnchor.Menu)) {
                    Icon(
                        painterResource(R.drawable.more_vert),
                        contentDescription = stringResource(R.string.more_options)
                    )
                }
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
    }
}
