# Glass Blast

A luminous stained-glass block puzzle for Android, written in Kotlin with Jetpack Compose.

Place glowing glass shapes on an 8x8 crystal grid, shatter full rows and columns, harvest
ornate elixir bottles and chain combos across five distinct rulesets. Every surface, gradient,
bevel, bloom and motion is drawn natively — there is no WebView, no web build and no network
access of any kind.

## Game modes

| Mode | Rules |
| --- | --- |
| **Bottle Quest** | Shatter rows or columns across crystal bottles to harvest them and clear each level. |
| **Time Blitz** | Race a 60-second clock. Cleared lines add bonus seconds, `+8s` stopwatch crystals refill the timer, and multi-line clears ignite 2x Prism Fever. |
| **Color Alchemy** | No line clears — connect 4+ touching same-colour blocks to shatter clusters and fulfil colour quotas. Clusters of 6+ trigger a 3x3 Prismatic Nova. |
| **Vault Breaker** | Crack two-hit armoured seals and collect chamber relics inside a strict move limit, routing around obsidian pillars. |
| **Classic Endless** | Untimed survival with streak chaining and an all-time high score to chase. |

## Features

- Six hand-tuned glass materials (ruby, sapphire, emerald, gold, amethyst, turquoise) with
  layered gradients, bevel facets, specular slashes and glow bloom.
- Dark *Obsidian Sanctum* and light *Sunlit Conservatory* themes, including the two key-art
  stage backdrops and the title artwork.
- Tap-to-place or drag-to-place pieces with a live ghost preview, row/column clear beams and
  invalid-placement feedback inside the tray.
- Procedurally synthesised crystal sound effects (no audio assets), haptic pulse feedback and a
  local text-to-speech celebration voice — all generated on device.
- Animated shard bursts, shockwave rings, board shake, combo banners and level transitions.
- Progress saved locally: settings, best score per mode, highest level reached and lifetime
  line/bottle totals.

## Technology

- **Kotlin** 2.0, **Jetpack Compose** (Material 3) with the Compose compiler plugin
- **Android Gradle Plugin** 8.7, **Gradle** 8.11, JDK 17, `minSdk` 26 / `targetSdk` 35
- `AudioTrack` for procedural PCM synthesis and `TextToSpeech` for voice celebrations
- Custom `Canvas` drawing for the glass tiles, bottles, obstacles, board and brand mark
- `SharedPreferences` for local persistence

## Project structure

```
.
├── app
│   ├── build.gradle.kts
│   └── src/main
│       ├── AndroidManifest.xml
│       ├── java/com/glassblast/app
│       │   ├── MainActivity.kt          # edge-to-edge entry point
│       │   ├── GlassBlastApp.kt          # screen state machine + sound wiring
│       │   ├── GameController.kt         # all run state, scoring and rules
│       │   ├── model                     # types, glass palette, mode metadata
│       │   ├── engine                    # grid logic and tray generation
│       │   ├── audio                     # procedural SFX + voice celebrations
│       │   ├── data                      # local settings/stats persistence
│       │   ├── ui                        # design system, icons, glass drawing
│       │   └── screens                   # splash, title, modes, board, dialogs
│       └── res
│           ├── drawable-nodpi             # stage key art
│           ├── font                      # Bricolage Grotesque, Plus Jakarta Sans, JetBrains Mono
│           └── values                    # colours, strings, theme
├── gradle                                # Gradle wrapper
├── licenses                              # SIL OFL licences for the bundled fonts
└── .github/workflows/android.yml         # debug APK build
```

## Prerequisites

- Android Studio (Ladybug or newer) with the Android SDK Platform 35 and Build Tools installed
- JDK 17
- A device or emulator running Android 8.0 (API 26) or newer

## Build and run

With Android Studio, open the project folder and press **Run**.

From the command line:

```bash
# debug APK
./gradlew assembleDebug        # or: gradle assembleDebug

# install on a connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# release build
./gradlew assembleRelease
```

If the wrapper loses its executable bit after a fresh clone, run `chmod +x gradlew` first, or
use the `gradle` command with Gradle 8.11.

Every push that touches the app or Gradle files builds a debug APK in the **Android APK**
GitHub Actions workflow and uploads it as the `glass-blast-debug-apk` artifact.

## Tests

The grid engine is covered by JVM unit tests for every mode rule — line clears and bottle
harvests, pillar blocking, clear prediction, Quest bottle goals, Blitz stopwatches, Vault seals,
Alchemy quotas and the Prismatic Nova, plus tray dealing:

```bash
./gradlew testDebugUnitTest
```

CI runs these tests before it uploads the debug APK, so the `glass-blast-debug-apk` artifact on
the run page only appears when the rules still pass.

## Notes

- The app is fully offline: no API keys, accounts, analytics or network permissions.
- `minSdk` 26 is required for variable font weights, `AudioTrack` static buffers and
  `VibrationEffect` haptics.
- The Android back gesture pauses a run, closes a dialog or steps back a screen before it leaves
  the game.
