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
| `…/data/db/` | Room database, entities, DAOs |
| `…/data/settings/` | DataStore user settings |
| `…/data/math/` | `FinanceMath` |
| `…/data/money/` | INR format/parse (`BigDecimal` only) |
| `…/data/dates/` | Statement date parsing (calendar days) |
| `…/data/sample/` | §12 sample data loader |
| `…/data/seed/` | Default category seed |
| `…/ui/theme/` | `Tokens.kt`, `VeyaTheme` (dark only) |
| `…/ui/components/` | Shared Compose components (§4.3) + previews |
| `…/ui/money/` | Thin UI wrappers over `data/money` |
| `…/di/` | Hilt modules |
| `assets/brand/` | Logo pack (SVG/PNG) for reference — not packaged into the APK |
| `DECISIONS.md` | Defaults chosen when the brief left room |

Launcher / splash use the **dark** icon from the logo pack (`veya-icon-dark`).

## Phases

Phase 1: Gradle, Hilt, tokens, shared components, brand icon/splash.  
Phase 2: Room, DataStore, FinanceMath, money/date parsers, sample data loader.  
Phase 3: navigation shell, bottom bar + Search, FAB, app lock, onboarding.  
Phase 4: Home with hero / week / subscriptions / where-it-went / recent from stored data.  
Phase 5: Activity (+ filters), Transaction detail, Quick add, Search.  
Phase 6: Import engine (§7 pipeline, synthetic fixtures, §13 engine tests).  
Phase 7: Import screens S07a–e wired to the engine.  
Phase 8: Insights, Category detail, Monthly recap (Canvas charts).  
Phase 9: Plan — Budgets, Bills, Goals, Splits.  
Phase 10: Gemini — AI settings, voice entry, Ask Veya.  
Phase 11 (this): Profile, Accounts, Settings, UPI share, CSV export.  
Next — Phase 12: Polish — a11y, performance, full test run.
