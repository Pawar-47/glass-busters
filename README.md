# Glass Blast

A luminous stained-glass block puzzle for Android, written in Kotlin with Jetpack Compose.

Place glowing glass shapes on an 8x8 crystal grid, shatter full rows and columns, harvest
ornate elixir bottles and chain combos across five distinct rulesets. Every surface, gradient,
bevel, bloom and motion is drawn natively — there is no WebView, no web build and no network
access of any kind.

## Game modes

| Mode | Rules |
| --- | --- |
| **Elixir Quest** | Harvest bottles to trigger plus-shaped elixir splashes, thaw frozen bottle cases and smash blockers with the Prism Hammer. |
| **Prism Cascade** | True gravity: dropped pieces tumble and stack. Link 4+ matching colours to shatter clusters and chain multi-wave cascades; 6+ blasts a 3x3 Prismatic Nova. |
| **Fever Rush 60** | Beat the 60-second clock. `+8s` stopwatch crystals, Cross-Laser prisms and a Fever gauge that ignites 3x stamina with rapid-fit power shapes. |
| **Vault Siege** | Crack two-hit armoured seals and collect relics inside a strict move limit, routing Cross-Lasers through obsidian pillars. |
| **Prism Zenith** | Endless survival with 10x streaks, earned Prism Hammers and Wild Rainbow Bombs that clear a 3x3 plus a full row and column. |

## Features

- Six hand-tuned glass materials (ruby, sapphire, emerald, gold, amethyst, turquoise) with
  layered gradients, bevel facets, specular slashes and glow bloom.
- Dark *Obsidian Sanctum* and light *Sunlit Conservatory* themes, including the two key-art
  stage backdrops and the title artwork.
- Tap-to-place or drag-to-place pieces with a live ghost preview, row/column clear beams and
  invalid-placement feedback inside the tray.
- Gravity cascade animations, an animated shard and shockwave overlay, board shake, combo
  banners and a hammer-armed board glow.
- Procedurally synthesised crystal sound effects (no audio assets), haptic pulse feedback and a
  local text-to-speech celebration voice with a test button — all generated on device.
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
harvests, pillar and ice blocking, gravity settling, cascade chain waves, Cross-Laser prisms,
Rainbow Bombs, Quest bottle goals and frozen cases, Fever stopwatches, Vault seals and the
Prism Hammer, plus tray dealing:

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
