package dev.thomas_kiljanczyk.onboard.intro

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import dev.thomas_kiljanczyk.onboard.intro.resources.Res
import dev.thomas_kiljanczyk.onboard.intro.resources.onboard_intro_get_started
import dev.thomas_kiljanczyk.onboard.intro.resources.onboard_intro_next
import dev.thomas_kiljanczyk.onboard.intro.resources.onboard_intro_page_announcement
import dev.thomas_kiljanczyk.onboard.intro.resources.onboard_intro_previous
import dev.thomas_kiljanczyk.onboard.intro.resources.onboard_intro_skip
import org.jetbrains.compose.resources.stringResource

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
        val previous = stringResource(Res.string.onboard_intro_previous)
        val next = stringResource(Res.string.onboard_intro_next)
        val getStarted = stringResource(Res.string.onboard_intro_get_started)
        val skip = stringResource(Res.string.onboard_intro_skip)
        val announcement = stringResource(Res.string.onboard_intro_page_announcement)
        return remember(previous, next, getStarted, skip, announcement) {
            IntroStrings(
                previous = previous,
                next = next,
                getStarted = getStarted,
                skip = skip,
                pageAnnouncement = { page, count -> announcement.formatPositional(page, count) }
            )
        }
    }
}

private val PositionalArgument = Regex("""%(\d+)\$[ds]""")

/** Fills `%1$d`-style placeholders, the only format the string resources use. */
internal fun String.formatPositional(vararg args: Any): String =
    PositionalArgument.replace(this) { args[it.groupValues[1].toInt() - 1].toString() }
