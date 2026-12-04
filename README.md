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
| `…/data/importing/` | PDF/CSV import engine |
| `…/data/gemini/` | Optional Gemini client (only network) |
| `…/data/export/` | CSV export / clear-all helpers |
| `…/ui/theme/` | Tokens (`VeyaColors`, `VeyaSizes`, …), theme, system motion |
| `…/ui/components/` | Shared Compose components (§4.3) + previews |
| `…/ui/money/` | Thin UI wrappers over `data/money` |
| `…/ui/home/` … `…/ui/share/` | Screens by feature |
| `…/di/` | Hilt modules |
| `assets/brand/` | Logo pack (SVG/PNG) for reference — not packaged into the APK |
| `DECISIONS.md` | Defaults chosen when the brief left room |

Launcher / splash use the **dark** icon from the logo pack (`veya-icon-dark`).

## Privacy & money rules

- Network: only `generativelanguage.googleapis.com` (Gemini). Key stays in a header, never in the URL.
- Money: `BigDecimal` only in `data/money` and `data/math` — no `Double`/`Float`.
- Screens use theme tokens (`VeyaColors`, `VeyaSpacing`, `VeyaSizes`) rather than raw colours/sizes.
- Motions respect the system **Remove animations** setting (`ANIMATOR_DURATION_SCALE`).
- Home / Activity / Insights aggregates run on `Dispatchers.Default` (not in composition).

## Phases

1. Project & design system  
2. Data layer  
3. Shell (nav, lock, onboarding)  
4. Home  
5. Activity, detail, quick add, search  
6. Import engine  
7. Import UI  
8. Insights / recap  
9. Plan (budgets, bills, goals, splits)  
10. Gemini  
11. Profile, accounts, settings, share, export  
12. **Polish (this)** — a11y, large text, motion off, ~10k Home aggregates, §15 checklist, README  
