package dev.thomas_kiljanczyk.onboard.tour

/**
 * Test tags of the tour, for `onNodeWithTag` in UI tests.
 * The values are stable across versions and do not depend on the language.
 */
public object TourTestTags {
    /** The card of the current step, the default [TourCard] or a custom one from the `card` slot. */
    public const val CARD: String = "onboard_tour_card"

    /** The step counter of [TourCard], for example "2 of 5". */
    public const val STEP_COUNTER: String = "onboard_tour_step_counter"

    /** The Skip button of [TourCard]. */
    public const val SKIP: String = "onboard_tour_skip"

    /** The Next button of [TourCard]. It reads Done on the last step. */
    public const val NEXT: String = "onboard_tour_next"
}
