# Onboard design

This file records the decisions behind the public API and the build.
Read it before you change either.

## Scope

- Onboard has two artifacts, `onboard-tour` and `onboard-intro`, with one shared version.
  Neither depends on the other.
- Persistence stays in the app.
  Onboard reports the outcome through `onFinish`, `onComplete`, and `onSkip`, and stores nothing.
- Onboard is Compose Multiplatform: Android, desktop (JVM), and iOS (`iosArm64`, `iosSimulatorArm64`).
  All code is in `commonMain`. Neither module has platform source sets beyond dependencies.
  Web targets wait for a request.
- On Android, the Compose Multiplatform artifacts resolve to the AndroidX ones,
  so an Android-only app gets the same dependencies as before.

## Tour API

- **Keys are `Any`.**
  An app picks its own key type, usually an enum.
  Keys compare with `equals`.
- **`TourState` is a plain class.**
  A `ViewModel` can own it, and `rememberTourState` saves only the step index.
  Steps hold composable lambdas, so they are never saved: the app passes them again after process death.
- **Title and body are composable slots.**
  The app decides how text is styled, formatted, and localized.
- **Steps that no longer reach the current index end the tour as not completed.**
  This covers replaced steps and a restored index, so `currentIndex` returns to -1 and `onFinish` runs.
  The host ends it, because a `TourState` without a host has no `onFinish`.
  An empty list is the exception: it reads as steps that are not there yet, and the tour waits for them.
- **The host provides `LocalTourState`.**
  Screens read the current step from it, for example to hold a menu open.
  The library has no per-container expansion API.
- **A step can have several anchors.**
  Each gets its own spotlight, and the card is placed against the area that covers them all.
  A control split around other content, such as back and forward buttons on each side of a strip, stays one step.
  `anchor` is a shorthand constructor parameter for a single anchor.
- **A missing anchor skips the step after 350 ms.**
  The delay covers navigation and first layout.
  A step whose anchors are only partly laid out after the delay shows with those that are.
  `keepWhenAnchorMissing` opts out of the skip.
- **The scrim stays up between steps.**
  While a step waits for its anchor, the host keeps the content dimmed and blocked, and hides the spotlight and card.
  Back and Escape still skip the tour.
  Before the first step of a run is ready, nothing is dimmed or blocked,
  so a tour whose anchors are all missing never shows.
- **A popup target uses `anchorInPopup` and `tourSpotlight`.**
  A popup is a separate window above the scrim, so the host cannot cut a hole for it.
  The step fills the target instead, and the card avoids the anchor.
- **The card keeps its anchor uncovered when it can.**
  `Auto` tries below, above, right, then left of the anchor.
  `Top` and `Bottom` are preferences: a pinned card that would cover the anchor uses the `Auto` placement if that one is clear.
- **The card shrinks to stay off its anchor.**
  A card that does not fit beside the anchor is measured with the taller of the heights above and below it,
  and scrolls. Below 200dp it gets the whole height and covers the anchor, because the card would be unusable.
  A custom card therefore has to scroll its text.
- **The card is a slot.**
  `TourCard` is the Material 3 default. `TourCardScope` gives a custom card everything the default uses.

## Intro API

- `IntroCarousel` takes a page count and a page slot, not a list of models.
- `IntroPage` is the default page layout and is optional.
- The carousel picks its layout from its own size, not from `currentWindowAdaptiveInfo()`.
  An activity that handles configuration changes itself gets the window size a rotation late from that API.

## Test tags

- `TourTestTags` and `IntroTestTags` tag the default controls, so app tests do not match on translated text.
  The string resources are internal, so an app cannot look the text up.
- The tag values are public API: renaming one is a breaking change.
- `TourTestTags.CARD` is on the host's wrapper around the `card` slot, so a custom card has it too.
  The control tags are only in the default `TourCard`.

## Accessibility

- A new step moves focus to the card and sets a pane title, "Step n of m".
  A pane title is announced once, without the repetition of a live region.
- While a step is active, the content behind the overlay is hidden from accessibility services and cannot take focus.
- Escape and system Back skip the tour. Back goes through `androidx.navigationevent`,
  which covers the Android back gesture, the iOS back swipe, and nothing on desktop.
- The page indicator has a polite live region, "Page n of m".
- The sample app runs the Accessibility Test Framework on every page and every step, on a device.
  Robolectric does not run those checks.
- Before each minor release, test the sample with TalkBack and with a keyboard.
  Accessibility on iOS and desktop depends on Compose Multiplatform's VoiceOver and desktop semantics,
  and no automated check covers it.

## Compatibility

- `explicitApi()` is on, and Kotlin's ABI validation writes the public API to `api/` in each module:
  a JVM dump for Android and desktop, and a KLib dump for iOS.
  CI fails when a dump is out of date.
- The artifacts use no experimental APIs of other libraries.
  detekt's `ForbiddenImport` rule enforces this in `commonMain`.
- The dependency versions are the lowest that work: Compose Multiplatform 1.13.0, which is Compose 1.13 and
  Material 3 1.5 on Android, navigationevent 1.1, and activity 1.13.
  Apps resolve them upward.
- The Kotlin API and language version is 2.3, and `coreLibrariesVersion` is 2.3.0.
  Kotlin 2.5 deprecates version 2.2.
  A Kotlin compiler reads metadata one version ahead, so an app on Kotlin 2.2 can consume the JVM and Android artifacts.
  iOS klibs carry the ABI version of the compiler that built them, so an app that targets iOS needs that Kotlin version or newer.
- Until `1.0.0`, a minor version can change the public API.

## Resources

- Strings are Compose Multiplatform resources in `src/commonMain/composeResources`, with an internal `Res` class
  per module, so they cannot collide with an app's resources. Names keep the `onboard_tour_` and `onboard_intro_`
  prefixes.
- Every string exists in the 14 languages that the README lists.
- Compose resources match only language and region, so Chinese is `values-zh` (Simplified),
  and Indonesian is in both `values-in` and `values-id`: Android and older JDKs report `in`, iOS reports `id`.
- Strings with arguments use `%1$d` placeholders. The `strings()` lambdas fill them with `formatPositional`,
  because `stringResource` with arguments needs a composable context.

## Build and release

- The library is a standalone Gradle build.
  To test an unreleased change in an app, include it with `includeBuild` and substitute the two modules
  for the Maven coordinates.
- A person starts each release by hand, so changes are released in batches.
  Everything after the start is automatic: [RELEASING.md](RELEASING.md) lists the steps.
- git-cliff computes the version from the Conventional Commits since the last `v*` tag.
  No file in the repository stores the version. Local builds use `0.0.0-SNAPSHOT`.
- The GitHub releases are the changelog. The documentation site builds its changelog page from them.
- `com.vanniktech.maven.publish` publishes to Maven Central through the Central Portal,
  and the workflow publishes the deployment without a manual step.
- The release secrets are in the `release` environment, which only `main` can use.
- Tests that need Android run as Android host tests under Robolectric.
  Pure logic tests are in `commonTest`, so they also run on desktop and the iOS simulator.
  Compose UI tests for desktop and iOS are in `skikoTest`, a source set shared by the `jvm` and `ios` targets.
  On Android those flows are covered by the host tests, because a Compose UI test there needs Robolectric.
- Roborazzi screenshot tests run under Robolectric.
  The references are recorded on macOS.
  Linux renders curved edges slightly differently, so the comparison accepts changes in up to 0.05% of pixels.

## Deferred

- A baseline profile, in 0.2.
- Web targets (`wasmJs`, `js`).
