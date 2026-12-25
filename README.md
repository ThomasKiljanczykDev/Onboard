# Onboard

[![Maven Central](https://img.shields.io/maven-central/v/dev.thomas-kiljanczyk/onboard-tour)](https://central.sonatype.com/namespace/dev.thomas-kiljanczyk)
[![CI](https://github.com/ThomasKiljanczykDev/Onboard/actions/workflows/ci.yml/badge.svg)](https://github.com/ThomasKiljanczykDev/Onboard/actions/workflows/ci.yml)
[![API 24+](https://img.shields.io/badge/API-24%2B-brightgreen)](https://developer.android.com/about/versions/nougat)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-support-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/thomas.kiljanczyk.dev)

Guided tours and intro carousels for Compose Multiplatform: Android, iOS, and desktop.

| Guided tour | Intro carousel |
| --- | --- |
| ![A six-step tour of a notes app](docs/images/tour.gif) | ![A three-page intro carousel](docs/images/intro.gif) |

| Artifact | Use |
| --- | --- |
| `onboard-tour` | Dims the screen around one element at a time and explains it in a card. |
| `onboard-intro` | Shows full-screen pages with Skip, Back, and Next buttons. |

The two artifacts are independent. Use either one or both.

- Accessible: focus moves to the card, screen readers announce each step, and Escape and Back skip the tour.
- Translated into 14 languages.
- Material 3 defaults, with slots to replace the card and the pages.

The [documentation](https://thomaskiljanczykdev.github.io/Onboard/) has the guide and the API reference.

> [!NOTE]
> Until `1.0.0`, a minor version can change the public API. The [changelog](https://thomaskiljanczykdev.github.io/Onboard/changelog/) lists every change.

## Installation

```kotlin
dependencies {
    implementation("dev.thomas-kiljanczyk:onboard-tour:0.1.0")
    implementation("dev.thomas-kiljanczyk:onboard-intro:0.1.0")
}
```

In a multiplatform project, add them to `commonMain`:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("dev.thomas-kiljanczyk:onboard-tour:0.1.0")
            implementation("dev.thomas-kiljanczyk:onboard-intro:0.1.0")
        }
    }
}
```

Requirements:

- Targets: Android, desktop (JVM 17), `iosArm64`, and `iosSimulatorArm64`.
- On Android, `minSdk` 24 or higher.
- Compose Multiplatform 1.13 or higher.
  On Android, that is Compose UI 1.13 and Material 3 1.5.
- Kotlin 2.2 or higher on Android and desktop. Kotlin 2.5 or higher when the app targets iOS.

## Guided tour

1. Mark each target with `Modifier.tourAnchor(key)`.
   A key is any value with stable equality, for example an enum entry.
2. Describe the steps.
   Each step body names its target, because a screen reader user cannot see the spotlight.
3. Wrap the screen in `TourHost` and call `start()`.

```kotlin
enum class Anchor { Search, Add }

@Composable
fun NotesApp() {
    val tour = rememberTourState(
        listOf(
            TourStep(
                key = "search",
                anchor = Anchor.Search,
                title = { Text("Search") },
                body = { Text("The search button in the top bar finds notes by any word in them.") }
            ),
            TourStep(
                key = "add",
                anchor = Anchor.Add,
                title = { Text("Add a note") },
                body = { Text("The button in the corner starts a new note.") }
            )
        )
    )
    LaunchedEffect(Unit) { tour.start() }

    TourHost(state = tour, onFinish = { completed -> /* Save that the user saw the tour. */ }) {
        NotesScreen() // Uses Modifier.tourAnchor(Anchor.Search) and Modifier.tourAnchor(Anchor.Add).
    }
}
```

### Steps

| `TourStep` parameter | Effect |
| --- | --- |
| `anchor = null` | Shows the card in the middle of the screen, without a spotlight. |
| `anchors = listOf(a, b)` | Spotlights several elements at once, and places the card against the area that covers them. |
| `keepWhenAnchorMissing = true` | Shows the card when no element has an anchor key of the step. Otherwise the tour skips the step after 350 ms. |
| `cardPosition` | `Auto` places the card below or above the anchor. `Top` and `Bottom` pin it to an edge. |
| `onEnter` | Runs when the step starts, for example to navigate to the screen of the anchor. |

The tour scrolls a composed anchor into view through its scrollable parents.
An item of a lazy list that is not composed has no anchor, so the tour cannot find it.

### Menus and other popups

A popup draws above the scrim, so the tour cannot dim around an element inside it.

1. Set `anchorInPopup = true` on the step.
2. Add `Modifier.tourSpotlight(key, color)` to the element, which fills it with `color` while its step is current.
3. Keep the popup open while the step is current:

```kotlin
val tourStep = LocalTourState.current?.currentStep
DropdownMenu(expanded = menuOpen || tourStep?.anchor == Anchor.Settings, onDismissRequest = { menuOpen = false }) {
    DropdownMenuItem(
        text = { Text("Settings") },
        onClick = { /* ... */ },
        modifier = Modifier
            .tourAnchor(Anchor.Settings)
            .tourSpotlight(Anchor.Settings, MaterialTheme.colorScheme.secondaryContainer)
    )
}
```

### State

- `rememberTourState` keeps the current step through configuration changes and process death.
- To keep the tour in a `ViewModel`, construct `TourState(steps)` there and pass it to `TourHost`.
- `TourState.next()` and `TourState.skip()` drive the tour from code.
- `onFinish` receives `true` when the user finishes the last step, and `false` when the user skips.
  It also receives `false` when a new, shorter list of steps no longer reaches the current one.

### Custom card

`TourHost` takes a `card` slot.
Its receiver, `TourCardScope`, gives the step, its position, the strings, `next()`, and `skip()`.
Call `TourCard()` in the slot for the default card, or draw your own.
Put `Modifier.initialFocus()` on the button that gets keyboard focus.

## Intro carousel

```kotlin
IntroCarousel(pageCount = 3, onComplete = { /* Start the app. */ }, onSkip = { /* Start the app. */ }) { page ->
    IntroPage(
        illustration = { Icon(painterResource(icons[page]), contentDescription = null, Modifier.fillMaxSize()) },
        title = { Text(titles[page]) },
        body = { Text(bodies[page]) }
    )
}
```

- `IntroPage` places the illustration beside the text when the carousel is at least 840dp wide or less than 480dp tall.
- System Back goes to the previous page. On the first page, Back goes to your app.
- The page slot can draw any content instead of `IntroPage`.

## Accessibility

Onboard does these things for you:

- Focus moves to the tour card when a step starts, and Next gets keyboard focus.
- Screen readers announce "Step 2 of 5" and "Page 2 of 5".
- The content behind the tour is hidden from screen readers and cannot take focus.
- Escape and system Back skip the tour.
- The card and the intro pages scroll at large font sizes.
- Buttons have touch targets of at least 48dp.

You do these things:

- Write each step body so that it identifies the target, for example "The search button in the top bar".
- Give illustrations `contentDescription = null` when the page text says the same thing.

## UI tests

`TourTestTags` and `IntroTestTags` hold the test tags of the default controls.
Find the controls by tag rather than by their text, which changes with the language.
The tag values are public API and stay the same across versions.

| Tag | Node |
| --- | --- |
| `TourTestTags.CARD` | The card of the current step, also a custom one. |
| `TourTestTags.STEP_COUNTER` | The step counter of `TourCard`. |
| `TourTestTags.SKIP`, `TourTestTags.NEXT` | The buttons of `TourCard`. Next reads Done on the last step. |
| `IntroTestTags.SKIP`, `IntroTestTags.BACK`, `IntroTestTags.NEXT` | The buttons of `IntroCarousel`. Next reads Get started on the last page. |
| `IntroTestTags.PAGE_INDICATOR` | The page indicator. Its content description is "Page n of m". |

```kotlin
composeTestRule.onNodeWithTag(TourTestTags.STEP_COUNTER).assertTextContains("1", substring = true)
composeTestRule.onNodeWithTag(TourTestTags.NEXT).performClick()
```

## Localization

The buttons and announcements are translated into 14 languages:
Amharic, Chinese (Simplified), English, Filipino, French, German, Indonesian, Italian, Korean, Polish, Portuguese,
Spanish, Swahili, and Vietnamese.
To change the text or add a language, pass your own `TourStrings` to `TourHost` or `IntroStrings` to `IntroCarousel`.

## Why Onboard

Compare Onboard with [Reveal](https://github.com/svenjacobs/reveal) and [Lumen](https://github.com/aldefy/Lumen),
two other Compose spotlight libraries.
The comparison checks Reveal 5.2.3 and Lumen 1.0.0-beta20, against their source code, in December 2026.

| | Onboard | Reveal | Lumen |
| --- | --- | --- | --- |
| Platforms | Android, iOS, desktop | Android, iOS, desktop, web | Android, iOS, JVM, Wasm |
| Multi-step tour state | Yes | No. The caller reveals the next target. | Yes |
| Default card | Material 3 card, replaceable | No. The caller draws it. | Built-in tooltip |
| Translated button text | 14 languages | No text | English, replaceable |
| Focus moves to the card | Yes | No | Yes |
| Content behind the tour hidden from screen readers | Yes | Not found | Not found |
| Targets in menus | `anchorInPopup` and `tourSpotlight` | A sheet or a dialog needs its own `Reveal` host | No. The tour closes while a dialog shows. |
| Scrolls the target into view | Yes, through scrollable parents | No | Through a callback you supply |
| Survives process death | Yes | Yes | No |
| Intro carousel | Yes | No | No |
| License | Apache 2.0 | MIT | Apache 2.0 |

Use Reveal or Lumen if your app targets the web.

## Sample

The [`sample`](sample) app shows the carousel, then a six-step tour of a notes screen.
The animations in this file come from it:

```shell
./gradlew :sample:recordRoborazziDebug --tests '*ReadmeMediaTest*'
```

## Documentation

- [Guide and API reference](https://thomaskiljanczykdev.github.io/Onboard/)
- [Design decisions](DESIGN.md)
- [Changelog](https://thomaskiljanczykdev.github.io/Onboard/changelog/)

## Support

If Onboard helps your app, you can [buy me a coffee](https://buymeacoffee.com/thomas.kiljanczyk.dev).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Maintainers release with [RELEASING.md](RELEASING.md).

## License

```text
Copyright 2026 Thomas Kiljanczyk

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    https://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
