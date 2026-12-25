package dev.thomas_kiljanczyk.onboard.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.thomas_kiljanczyk.onboard.tour.tourAnchor

private val notes = listOf(
    "Groceries" to "Milk, eggs, bread, and coffee beans.",
    "Book club" to "Finish chapter 7 before Thursday.",
    "Gift ideas" to "A plant for Sam, a puzzle for Alex.",
    "Bike" to "Check the tyre pressure and oil the chain.",
    "Trip" to "Book the train and pack the charger.",
    "Recipes" to "Try the lentil soup from last week."
)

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
                NoteCard(title, body, anchor.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun NoteCard(title: String, body: String, modifier: Modifier = Modifier) {
    Card(onClick = {}, modifier = modifier) {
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
