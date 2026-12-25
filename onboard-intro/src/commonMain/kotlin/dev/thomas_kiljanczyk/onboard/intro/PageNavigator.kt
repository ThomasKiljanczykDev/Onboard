package dev.thomas_kiljanczyk.onboard.intro

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Animates a pager one page at a time. */
@Stable
internal class PageNavigator(private val pagerState: PagerState, private val coroutineScope: CoroutineScope) {
    fun previous() = scrollBy(-1)

    fun next() = scrollBy(1)

    private fun scrollBy(pages: Int) {
        coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + pages) }
    }
}

@Composable
internal fun rememberPageNavigator(pagerState: PagerState): PageNavigator {
    val coroutineScope = rememberCoroutineScope()
    return remember(pagerState, coroutineScope) { PageNavigator(pagerState, coroutineScope) }
}
