package dev.thomas_kiljanczyk.onboard.intro

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/** Text of the carousel chrome. [IntroDefaults.strings] provides it in 14 languages. */
@Immutable
public class IntroStrings(
    /** The label of the button that goes to the previous page. */
    public val previous: String,
    /** The label of the button that goes to the next page. */
    public val next: String,
    /** The label of the forward button on the last page. */
    public val getStarted: String,
    /** The label of the button that leaves the carousel. */
    public val skip: String,
    /** The screen reader announcement for a new page, for example "Page 2 of 5". */
    public val pageAnnouncement: (page: Int, pageCount: Int) -> String
)

/** Default values for [IntroCarousel]. */
public object IntroDefaults {
    /** The text in the current locale, from the library's string resources. */
    @Composable
    public fun strings(): IntroStrings {
        val resources = LocalContext.current.resources
        val configuration = LocalConfiguration.current
        return remember(resources, configuration) {
            IntroStrings(
                previous = resources.getString(R.string.onboard_intro_previous),
                next = resources.getString(R.string.onboard_intro_next),
                getStarted = resources.getString(R.string.onboard_intro_get_started),
                skip = resources.getString(R.string.onboard_intro_skip),
                pageAnnouncement = { page, count ->
                    resources.getString(R.string.onboard_intro_page_announcement, page, count)
                }
            )
        }
    }
}
