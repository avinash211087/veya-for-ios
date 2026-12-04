# Veya (Android)

Private money tracker for India — Kotlin, Jetpack Compose, Hilt.  
(The GitHub repo is named `veya-for-ios`; this tree is the Android app from the product brief.)

## Requirements

- JDK **17** (toolchain)
- Android SDK Platform **37.2** (`platforms;android-37.2`) and Build-Tools **37.0.0**
- Set `sdk.dir` in `local.properties` (Android Studio does this automatically)

## Build & run

```bash
./gradlew :app:assembleDebug
./gradlew :app:installDebug   # device/emulator attached
```

Open the project in Android Studio (Rabbit / current stable), sync Gradle, run the `app` configuration.

## Tests

```bash
./gradlew :app:testDebugUnitTest
```

## Layout

| Path | What |
| --- | --- |
| `app/src/main/java/com/veya/app/` | Application, single Activity |
| `…/ui/theme/` | `Tokens.kt`, `VeyaTheme` (dark only) |
| `…/ui/components/` | Shared Compose components (§4.3) + previews |
| `…/ui/money/` | INR formatting helpers for `AmountText` |
| `…/di/` | Hilt modules |
| `assets/brand/` | Logo pack (SVG/PNG) for reference — not packaged into the APK |
| `DECISIONS.md` | Defaults chosen when the brief left room |

Launcher / splash use the **dark** icon from the logo pack (`veya-icon-dark`).

## Phases

Phase 1 (this): Gradle, Hilt, tokens, shared components, brand icon/splash.  
Next — Phase 2: Room, DataStore, FinanceMath, sample data.
