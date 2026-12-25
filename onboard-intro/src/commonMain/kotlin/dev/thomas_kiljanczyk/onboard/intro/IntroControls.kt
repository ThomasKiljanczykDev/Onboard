package dev.thomas_kiljanczyk.onboard.intro

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/** The row above the pages. */
@Composable
internal fun SkipBar(label: String, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.End
    ) {
        TextButton(onClick = onSkip, modifier = Modifier.testTag(IntroTestTags.SKIP)) {
            Text(label)
        }
    }
}

/** The row below the pages: the page indicator, Back, and Next. */
@Composable
internal fun PageControls(
    pagerState: PagerState,
    pageCount: Int,
    strings: IntroStrings,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        PageIndicator(
            pageCount = pageCount,
            progress = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
            announcement = strings.pageAnnouncement(pagerState.currentPage + 1, pageCount),
            modifier = Modifier.testTag(IntroTestTags.PAGE_INDICATOR)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                onClick = onPrevious,
                modifier = Modifier.testTag(IntroTestTags.BACK),
                enabled = pagerState.currentPage > 0
            ) {
                Text(strings.previous)
            }

            val isLast = pagerState.currentPage >= pageCount - 1
            NextButton(isLast = isLast, strings = strings, onClick = if (isLast) onComplete else onNext)
        }
    }
}

@Composable
private fun NextButton(isLast: Boolean, strings: IntroStrings, onClick: () -> Unit) {
    val labelFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val labelSizeSpec = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    Button(onClick = onClick, modifier = Modifier.testTag(IntroTestTags.NEXT)) {
        // Animated so the button width does not snap on the last page.
        AnimatedContent(
            targetState = isLast,
            transitionSpec = {
                fadeIn(labelFadeSpec) togetherWith fadeOut(labelFadeSpec) using
                    SizeTransform { _, _ -> labelSizeSpec }
            },
            label = "nextLabel"
        ) { last ->
            Text(if (last) strings.getStarted else strings.next)
        }
    }
}
