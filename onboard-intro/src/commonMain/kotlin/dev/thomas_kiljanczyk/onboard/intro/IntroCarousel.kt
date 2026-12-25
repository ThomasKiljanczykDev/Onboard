package dev.thomas_kiljanczyk.onboard.intro

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/**
 * A full-screen, swipeable intro with Skip, Back, and Next buttons and a page indicator.
 *
 * System Back goes to the previous page. On the first page, Back is left to the caller.
 * Next on the last page reads [IntroStrings.getStarted] and calls [onComplete].
 *
 * @param pageCount the number of pages, at least 1.
 * @param onSkip called when the user taps Skip.
 * @param page the content of one page, usually an [IntroPage].
 */
@Composable
public fun IntroCarousel(
    pageCount: Int,
    onComplete: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    strings: IntroStrings = IntroDefaults.strings(),
    page: @Composable IntroPageScope.(page: Int) -> Unit
) {
    require(pageCount > 0) { "pageCount must be at least 1, was $pageCount" }
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val navigator = rememberPageNavigator(pagerState)

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = pagerState.currentPage > 0,
        onBackCompleted = navigator::previous
    )

    Surface(modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val scope = rememberIntroPageScope(maxWidth, maxHeight)
            Column(
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                SkipBar(label = strings.skip, onSkip = onSkip)

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { index ->
                    scope.page(index)
                }

                PageControls(
                    pagerState = pagerState,
                    pageCount = pageCount,
                    strings = strings,
                    onPrevious = navigator::previous,
                    onNext = navigator::next,
                    onComplete = onComplete
                )
            }
        }
    }
}

@Preview
@Composable
private fun IntroCarouselPreview() {
    MaterialTheme {
        IntroCarousel(pageCount = 3, onComplete = {}, onSkip = {}) { index ->
            IntroPage(
                illustration = {
                    Surface(Modifier.fillMaxSize(), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {}
                },
                title = { Text("Page ${index + 1}") },
                body = { Text("The body text of the page explains one idea.") }
            )
        }
    }
}
