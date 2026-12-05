package dev.thomas_kiljanczyk.onboard.sample

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.thomas_kiljanczyk.onboard.intro.IntroCarousel
import dev.thomas_kiljanczyk.onboard.intro.IntroPage

private class IntroSlide(
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int,
    @param:StringRes val body: Int
)

private val slides = listOf(
    IntroSlide(R.drawable.waving_hand, R.string.intro_welcome_title, R.string.intro_welcome_body),
    IntroSlide(R.drawable.explore, R.string.intro_explore_title, R.string.intro_explore_body),
    IntroSlide(R.drawable.task_alt, R.string.intro_done_title, R.string.intro_done_body)
)

@Composable
fun SampleIntro(onComplete: () -> Unit, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    IntroCarousel(pageCount = slides.size, onComplete = onComplete, onSkip = onSkip, modifier = modifier) { page ->
        val slide = slides[page]
        IntroPage(
            illustration = {
                Icon(painterResource(slide.icon), contentDescription = null, modifier = Modifier.fillMaxSize())
            },
            title = { Text(stringResource(slide.title)) },
            body = { Text(stringResource(slide.body)) }
        )
    }
}
