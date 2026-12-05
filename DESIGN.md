# Onboard design

This file records the decisions behind the public API and the build.
Read it before you change either.

## Scope

- Onboard has two artifacts, `onboard-tour` and `onboard-intro`, with one shared version.
  Neither depends on the other.
- Persistence stays in the app.
  Onboard reports the outcome through `onFinish`, `onComplete`, and `onSkip`, and stores nothing.
- Onboard targets Android only.
  The source sets and the dependencies stay free of Android-only types where Compose Multiplatform has an equivalent,
  so a later multiplatform port needs no API change.

## Tour API

- **Keys are `Any`.**
  An app picks its own key type, usually an enum.
  Keys compare with `equals`.
- **`TourState` is a plain class.**
  A `ViewModel` can own it, and `rememberTourState` saves only the step index.
  Steps hold composable lambdas, so they are never saved: the app passes them again after process death.
- **Title and body are composable slots.**
  The app decides how text is styled, formatted, and localized.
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
- **A popup target uses `anchorInPopup` and `tourSpotlight`.**
  A popup is a separate window above the scrim, so the host cannot cut a hole for it.
  The step fills the target instead, and the card avoids the anchor.
- **The card is a slot.**
  `TourCard` is the Material 3 default. `TourCardScope` gives a custom card everything the default uses.

## Intro API

- `IntroCarousel` takes a page count and a page slot, not a list of models.
- `IntroPage` is the default page layout and is optional.
- The carousel picks its layout from its own size, not from `currentWindowAdaptiveInfo()`.
  An activity that handles configuration changes itself gets the window size a rotation late from that API.

## Accessibility

- A new step moves focus to the card and sets a pane title, "Step n of m".
  A pane title is announced once, without the repetition of a live region.
- While a step is active, the content behind the overlay is hidden from accessibility services and cannot take focus.
- Escape and system Back skip the tour.
- The page indicator has a polite live region, "Page n of m".
- The sample app runs the Accessibility Test Framework on every page and every step, on a device.
  Robolectric does not run those checks.
- Before each minor release, test the sample with TalkBack and with a keyboard.

## Compatibility

- `explicitApi()` is on, and Metalava writes the public API to `api.txt` in each module.
  CI fails when `api.txt` is out of date.
  Kotlin's ABI validation and binary-compatibility-validator do not run with AGP 9's built-in Kotlin.
- The artifacts use no experimental APIs of other libraries.
  detekt's `ForbiddenImport` rule enforces this in `src/main`.
- The dependency versions are the lowest that work: Compose 1.13.1, Material 3 1.5, and activity 1.13.
  Apps resolve them upward.
- The Kotlin API and language version is 2.3, and `coreLibrariesVersion` is 2.3.0.
  Kotlin 2.5 deprecates version 2.2.
  A Kotlin compiler reads metadata one version ahead, so an app on Kotlin 2.2 can consume the artifacts.
- Until `1.0.0`, a minor version can change the public API.

## Resources

- Resource names start with `onboard_tour_` or `onboard_intro_`. The build enforces the prefix.
- Every string exists in the 14 languages that the README lists.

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
- Roborazzi screenshot tests run under Robolectric.
  The references are recorded on macOS.
  Linux renders curved edges slightly differently, so the comparison accepts changes in up to 0.05% of pixels.

## Deferred

- A baseline profile, in 0.2.
- Compose Multiplatform targets.
