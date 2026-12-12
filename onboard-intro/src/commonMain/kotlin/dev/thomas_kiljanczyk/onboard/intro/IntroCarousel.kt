package dev.thomas_kiljanczyk.onboard.intro

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch

private val ExpandedWidth = 840.dp
private val MediumHeight = 480.dp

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
    val coroutineScope = rememberCoroutineScope()

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = pagerState.currentPage > 0
    ) {
        coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
    }

    Surface(modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val scope = remember(maxWidth, maxHeight) { layoutScope(maxWidth, maxHeight) }
            Column(
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onSkip, modifier = Modifier.testTag(IntroTestTags.SKIP)) {
                        Text(strings.skip)
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { index ->
                    scope.page(index)
                }

                Row(
                    modifier = Modifier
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
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            modifier = Modifier.testTag(IntroTestTags.BACK),
                            enabled = pagerState.currentPage > 0
                        ) {
                            Text(strings.previous)
                        }

                        val isLast = pagerState.currentPage >= pageCount - 1
                        NextButton(
                            isLast = isLast,
                            strings = strings,
                            onClick = {
                                if (isLast) {
                                    onComplete()
                                } else {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            }
                        )
                    }
                }
            }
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

private fun layoutScope(width: Dp, height: Dp): IntroPageScope {
    val isHeightCompact = height < MediumHeight
    val isSideBySide = width >= ExpandedWidth || isHeightCompact
    return LayoutScope(
        isSideBySide = isSideBySide,
        illustrationSize = when {
            isHeightCompact -> 96.dp
            isSideBySide -> 180.dp
            else -> 128.dp
        }
    )
}

@Immutable
private data class LayoutScope(override val isSideBySide: Boolean, override val illustrationSize: Dp) : IntroPageScope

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
