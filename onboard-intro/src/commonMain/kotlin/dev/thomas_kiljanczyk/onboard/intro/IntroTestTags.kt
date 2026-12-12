package dev.thomas_kiljanczyk.onboard.intro

/**
 * Test tags of [IntroCarousel], for `onNodeWithTag` in UI tests.
 * The values are stable across versions and do not depend on the language.
 */
public object IntroTestTags {
    /** The Skip button. */
    public const val SKIP: String = "onboard_intro_skip"

    /** The Back button. */
    public const val BACK: String = "onboard_intro_back"

    /** The Next button. It reads Get started on the last page. */
    public const val NEXT: String = "onboard_intro_next"

    /** The page indicator. Its content description is the position, for example "Page 2 of 5". */
    public const val PAGE_INDICATOR: String = "onboard_intro_page_indicator"
}
