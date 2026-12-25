package dev.thomas_kiljanczyk.onboard.tour

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocal
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Progress through a guided tour.
 *
 * Create it with [rememberTourState], or construct it in a longer-lived holder such as a `ViewModel`.
 * Pass it to [TourHost].
 */
@Stable
public class TourState(steps: List<TourStep> = emptyList()) {

    /**
     * The tour. Replacing it keeps [currentIndex].
     *
     * If the new list is too short to hold the current step, [TourHost] ends the tour as not completed.
     * An empty list only hides the tour, which shows again when the steps arrive.
     * The same applies to a step index restored after process death.
     */
    public var steps: List<TourStep> by mutableStateOf(steps)

    /** Index into [steps] of the current step, or -1 when the tour is not running. */
    public var currentIndex: Int by mutableIntStateOf(NOT_RUNNING)
        private set

    /** Whether a step is on screen. */
    public val isRunning: Boolean get() = currentIndex in steps.indices

    /** The step on screen, or `null` when the tour is not running. */
    public val currentStep: TourStep? get() = steps.getOrNull(currentIndex)

    internal val anchors = TourAnchorRegistry()

    internal var onFinish: (completed: Boolean) -> Unit = {}

    /** Shows the step at [index]. */
    public fun start(index: Int = 0) {
        require(index in steps.indices) { "index $index is outside 0..${steps.lastIndex}" }
        currentIndex = index
    }

    /** Advances to the next step. On the last step, finishes the tour as completed. */
    public fun next() {
        if (!isRunning) {
            return
        }
        if (currentIndex >= steps.lastIndex) {
            finish(completed = true)
        } else {
            currentIndex++
        }
    }

    /** Finishes the tour early. */
    public fun skip() {
        if (isRunning) {
            finish(completed = false)
        }
    }

    internal val isPastLastStep: Boolean get() = steps.isNotEmpty() && currentIndex > steps.lastIndex

    internal fun endIfPastLastStep() {
        if (isPastLastStep) {
            finish(completed = false)
        }
    }

    private fun finish(completed: Boolean) {
        currentIndex = NOT_RUNNING
        onFinish(completed)
    }

    internal fun restore(index: Int) {
        currentIndex = index
    }
}

private const val NOT_RUNNING = -1

/**
 * Creates a [TourState] for [steps] that survives configuration changes and process death.
 * Call [TourState.start] to begin.
 */
@Composable
public fun rememberTourState(steps: List<TourStep>): TourState {
    val state = rememberSaveable(
        saver = Saver(
            save = { it.currentIndex },
            restore = { index -> TourState(steps).also { state -> state.restore(index) } }
        )
    ) { TourState(steps) }
    SideEffect { state.steps = steps }
    return state
}

/**
 * The [TourState] of the nearest [TourHost], or `null` outside one.
 *
 * Read [TourState.currentStep] from it to force a menu open while the tour points inside it:
 *
 * ```
 * val tourStep = LocalTourState.current?.currentStep
 * val expanded = userExpanded || tourStep?.anchors.orEmpty().any { it in menuItemAnchors }
 * ```
 */
public val LocalTourState: CompositionLocal<TourState?> get() = LocalTourStateProvider

internal val LocalTourStateProvider = staticCompositionLocalOf<TourState?> { null }
