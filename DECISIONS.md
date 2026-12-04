# Decisions

Sensible defaults picked while building. Update when a later phase changes one.

## Phase 1

| Decision | Choice | Why |
| --- | --- | --- |
| Repo vs brief | Android app in `veya-for-ios` root | Brief is Android; remote name is historical |
| Application id | `com.veya.app` | Short, private, no vendor lock-in |
| compile/target SDK | compileSdk **37.2**, targetSdk **37** | Latest stable platform for Compose BOM; target stays major 37 (no minor target) |
| AGP / Gradle / Kotlin | AGP **9.5.0**, Gradle **9.6.0**, Kotlin **2.4.10** (built-in Kotlin — no `kotlin-android` plugin) | Current stable set matching SDK 37.2 |
| Compose BOM | **2026.11.01** | Latest stable BOM at Phase 1 (requires compileSdk ≥ 37.1) |
| Hilt | **2.61** + KSP **2.3.15** | Brief requires Hilt; KSP2 uses standalone versioning |
| Theme | Dark only via `VeyaTheme` | Brief §2 rule 7 |
| System font | `FontFamily.SansSerif` | Brief §4.2 — Roboto / device sans; Inter used only for logo geometry in `assets/brand/` |
| Light text token | `#F5F5F2` | Brief §4.2 (logo pack light fg is `#F5F5F3`; UI follows the brief) |
| Brand assets | Dark icon → launcher + splash; SVGs + PNGs under `assets/brand/` | User logo pack; dark theme only in v1 |
| Splash | `androidx.core:core-splashscreen`, bg `#0A0A0B`, dark icon foreground | Matches brand dark pack |
| GlassBar blur | Translucent surface on API 31+; solid surface below; no Compose `.blur()` on children | Blurring the bar would blur icons/labels; real backdrop blur can land with the Phase 3 shell |
| MainActivity content | Centered `VeyaWordmark` only | Nav controller held for Phase 3; no fake screens |
| INR formatting | `BigDecimal` + Indian grouping in `ui/money/InrFormat.kt` | Needed by `AmountText`; full money/parser tests arrive Phase 2 / §13 |
| Third-party deps beyond brief | None in Phase 1 except splash-screen (AndroidX, needed for branded launch) | Documented here per brief §3 |

## Phase 2

| Decision | Choice | Why |
| --- | --- | --- |
| Room | **2.8.5** (`androidx.room`) + KSP | Brief requires Room; stay on room2 API (room3 is KMP-focused) |
| DataStore | Preferences **1.3.0** | Brief settings store |
| Money canonical API | `data/money/MoneyFormat` | UI `InrFormat` delegates here; parsing covers Dr/Cr/brackets |
| Dates | `LocalDate` ISO strings in Room; `StatementDateParser` with India zone for “today” | Calendar days never become instants |
| Ambiguous dates | Day-first default; month-first only with evidence; mixed → needs correction | Brief §2 / §13 |
| Sample rows | `isSample` flag on account/tx/budget/… | “Remove sample data” deletes only these |
| Synthetic statement fixtures (PDF/CSV) | Deferred to Phase 6 | Phase 2 sample loader is the §12 explore dataset only |
| Schema export | `exportSchema = false` for now | Revisit when migrations matter |
| Destructive migration | Enabled in v1 while schema is young | Avoid blocking installs during early phases |

## Phase 3

| Decision | Choice | Why |
| --- | --- | --- |
| Activity base | `FragmentActivity` | Required by `BiometricPrompt` |
| Biometric | `androidx.biometric` 1.1.0, weak biometrics + device credential | Brief: BiometricPrompt with PIN fallback |
| No enrollable auth | Unlock succeeds | Avoid bricking installs before Settings can guide enrollment |
| App lock gate | Overlay on top of NavHost when `appLock && locked` | Keeps back stack; FLAG_SECURE while lock visible |
| Tab destinations | Empty / title shells with real empty states; no invented amounts | Home sections = Phase 4; lists = Phase 5+ |
| Quick add / Import routes | Title + Back only until Phases 5/7 | FAB and onboarding must navigate somewhere without fake forms |
| Explore sample payday | Sample loader sets payday = 1 | Matches §12 sample month |

## Phase 4

| Decision | Choice | Why |
| --- | --- | --- |
| Home math | `HomeAggregator` pure functions over Room rows + `FinanceMath` | Testable; no invented UI amounts |
| Subscriptions | From `BillEntity` only; sample seeds Netflix/Spotify bills | §12 monthly subs; empty card when no bills |
| Category tap | Callback no-op until Phase 8 detail | Home shows the list; detail screen not in Phase 4 |
| Week window | Rolling last 7 calendar days incl. today | Brief “spent this week” without a week-start setting |

## Phase 5

| Decision | Choice | Why |
| --- | --- | --- |
| List math | `TxListAggregator` pure filter/group/search | Same testable pattern as Home; no invented amounts |
| Day net | Credits − debits for that day’s visible rows | Matches Activity header “net for the day” |
| Search history | Separate DataStore `veya_search` | Keeps recent queries out of user settings |
| Voice mic on Quick add | Hidden | Gemini key lands in Phase 10; brief: hide without key |
| Date inputs on filter sheet | ISO `YYYY-MM-DD` text fields | No date-picker dependency in Phase 5 |
| FLAG_SECURE | Home, Activity, detail, Quick add (plus lock) | Brief §2 privacy surfaces |

## Phase 6

| Decision | Choice | Why |
| --- | --- | --- |
| PDF library | Apache PDFBox **2.0.37** | Text extract + create password fixtures on JVM/Android |
| Scanned PDF OCR | Fixture `ExtractedDocument` (same lines as bank text) | ML Kit/PdfRenderer are device-only; parsers covered via identical structure |
| Import persistence in tests | `InMemoryImportStore` | Room needs instrumented/Robolectric; §13 save/undo/fail covered in-memory |
| Password fixture layout | Text-table PDF | Reliable unlock + row parse; bank-column covered via extracted + open PDF fixtures |
| Package name | `data.importing` | `import` is a Kotlin keyword |

## Phase 7

| Decision | Choice | Why |
| --- | --- | --- |
| Import UI package | `ui.importflow` | Avoids Kotlin `import` keyword clash |
| Flow hosting | Single `Routes.IMPORT` + step state machine | Pick→Locked→Reading→Review→Done without nested nav graph |
| File picker | `OpenDocument` PDF/CSV MIME types | System picker; bytes read via ContentResolver |
| Account on Review | Reclassify via `ImportEngine.reclassify` | Duplicates are account-scoped (§7.6) |

## Phase 12

| Decision | Choice | Why |
| --- | --- | --- |
| Home at ~10k rows | Room `observeBetween` (budget period ∪ 14-day week lookback) + `observeRecent(5)` + `observeHasAny`; aggregate on `Dispatchers.Default` | Amounts are BigDecimal→TEXT so SQL `SUM` is unsafe; date windows avoid loading the lifetime table. Unit `HomeAggregatorPerfTest` times pure aggregation under 300 ms |
| Motion off | `Settings.Global.ANIMATOR_DURATION_SCALE` via `rememberSystemAnimationsEnabled` | Matches system “Remove animations” |
| §13 UI tests | Compose + Robolectric in `testDebugUnitTest` (`MainFlowUiTest`) | Emulator needs KVM; this VM has no `/dev/kvm` access, so instrumented `connectedAndroidTest` cannot run here |
| Screen sizes | `VeyaSizes` tokens for hairlines / touch / rings | §15 no hard-coded colours or sizes in screens |

## Premium polish (user override, Dec 2026)

User feedback: app felt too normal. Overrides brief §4.2 system-sans and §10 “subtle/quick” motion for this pass. **Kept:** dark `#0A0A0B`, scarce lime `#C5F27A`, money exactness, privacy (no analytics; Gemini-only network), wordmark period accent.

| Decision | Choice | Why |
| --- | --- | --- |
| Typeface | Bundled **Plus Jakarta Sans** (`res/font/plus_jakarta_sans_*`, OFL) via `VeyaFontFamily` | User override of “system sans”; refined iOS-like hierarchy without Inter/Roboto defaults |
| Motion | `VeyaMotion` springs + stagger + nav/tab transitions + FAB morph + press scale; hero count-up / progress spring | High-end feel; still fully off when system animator scale is 0 |
| Glass UI | Translucent `glass` / `glassRaised` fills, specular veils on `GlassSurface` / `VCard` / `GlassBar`; sheet `WindowBlurEffect` (API 31+ `FLAG_BLUR_BEHIND` / API 33 `setBackgroundBlurRadius`) | Liquid-glass without purple AI-slop; Compose cannot sample true backdrop for in-tree layers |
| Gemini model | No picker; `GeminiModelResolver` + optional `listModels` on save/test; default `gemini-2.0-flash` | User should not choose; best available auto-selected; key stays encrypted |
| Lime scarcity | Unchanged — accent only for progress, income, FAB glow, active toggles/tabs | Brand constraint |

## Core flows + motion QA (post PR #15)

| Decision | Choice | Why |
| --- | --- | --- |
| Gemini HTTP tests | OkHttp **MockWebServer** (`testImplementation`); `GeminiClient` test ctor takes `readKey` + `baseUrl` | Live Gemini needs a real key; mocked OkHttp covers header-not-URL, no-key, listModels, errors |
| Key masking | `GeminiKeyStore.maskApiKey` pure helper | Unit-testable without EncryptedSharedPreferences / Keystore on JVM |
| Remaining static motion | Import step `AnimatedContent` + stagger; onboarding step slide; settings/empty/sheets/dialogs stagger via `veyaStaggerEnter` | Same glass motion language; still gated by system Remove animations |
