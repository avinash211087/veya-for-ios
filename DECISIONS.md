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
