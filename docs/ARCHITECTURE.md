# Architecture

Sleep Ledger is a single-module Android app written in **Kotlin + Jetpack Compose**. It is
deliberately small and dependency-light so that any agent or developer can hold the whole
thing in their head.

## Design goals

1. **Offline and private by default.** No network code exists. No permissions are requested.
2. **Explainable.** Every derived number traces to a documented formula in `domain/`.
3. **Zero third-party dependencies** beyond AndroidX + Compose. (Tiny supply chain; makes
   F-Droid inclusion straightforward.)
4. **Boring, obvious code.** No DI framework, no database, no coroutines, no reactive streams
   beyond Compose state. A new reader should understand it in an afternoon.

## Module layout

```
app/
  src/main/
    AndroidManifest.xml          # no <uses-permission> of any kind
    java/com/sleepledger/app/
      MainActivity.kt            # entry point; builds repo, sets Compose content
      data/                      # persistence + state
        SleepSession.kt          # one sleep interval (night or nap)
        AppSettings.kt           # user settings (need override, target wake, chronotype)
        AppState.kt              # root state = sessions + settings
        JsonStore.kt             # JSON (de)serialization to app-private storage
        SleepRepository.kt       # single source of truth; Compose-observable
      domain/                    # pure logic, no Android imports (testable)
        SleepMath.kt             # need range, bedtime, melatonin window, labels
        Homeostat.kt             # Process S: homeostatic alertness (recomputed from history)
        EnergyModel.kt           # TPMA core A = S + C; energy index curve + peak
        SessionFactory.kt        # build sessions from times-of-day + a date
        Format.kt                # duration/clock formatting helpers
        ScienceContent.kt        # the Learn-tab content + inline snippets
      ui/                        # Compose screens + components
        AppRoot.kt               # Scaffold + bottom navigation (4 tabs)
        HomeScreen.kt            # Today: debt, energy, tonight, last night
        HistoryScreen.kt         # grouped-by-date list, edit/delete
        LearnScreen.kt           # expandable science topics
        SettingsScreen.kt        # need, target wake, export/import, erase
        LogSleepDialog.kt        # add/edit a session (M3 time + date pickers)
        EnergyChart.kt           # interactive 24h curve (thumb-scrub)
        InfoSnippet.kt           # inline "Why?" expandable snippet
        theme/                   # Color, Theme (light/dark), Type
    res/                         # strings, themes, launcher icon
```

## Layering (strict, one direction)

```
ui/  --reads-->  data/ (SleepRepository.state)
 |                    |
 |                    +--writes--> JsonStore --> sleep_ledger.json
 |
 +--calls-->  domain/ (SleepMath, Homeostat, EnergyModel, SessionFactory)  [pure functions]
```

- **`domain/`** imports nothing from `data/` except the plain data classes
  (`SleepSession`, `AppSettings`). It has **no Android imports** and is pure Kotlin — easy to
  unit test.
- **`data/`** owns persistence and the observable state. It does not know about Compose UI.
- **`ui/`** reads `repo.state` (a Compose `mutableStateOf`) and calls domain functions to
  derive everything it shows. UI never writes to disk directly — it calls repository methods.

## State & data flow

1. `MainActivity` obtains the singleton `SleepRepository` and calls `AppRoot(repo)`.
2. `SleepRepository` loads `AppState` from `JsonStore` on construction and exposes it as
   `var state by mutableStateOf(...)`. Any read of `repo.state` inside a `@Composable`
   subscribes that composable to changes.
3. A mutation (`addSession`, `updateSession`, `deleteSession`, `updateSettings`, `eraseAll`,
   `importJson`) computes a new immutable `AppState`, assigns it, and **writes through** to
   disk via `JsonStore.save`.
4. Screens recompose automatically because they read `repo.state`.

There is no ViewModel layer. The repository *is* the state holder. This is intentional — see
[`DECISIONS.md`](DECISIONS.md).

## Persistence format

A single file: `filesDir/sleep_ledger.json`.

```json
{
  "version": 1,
  "sessions": [
    { "id": 1700000000000, "start": 1699990000000, "end": 1700020000000, "nap": false }
  ],
  "settings": { "targetWakeMinutes": 420, "sleepNeedOverrideMinutes": 480, "chronotype": "intermediate" }
}
```

- `start` / `end` are **epoch milliseconds**.
- `nap` marks short sleeps (excluded from sleep-need estimation).
- `sleepNeedOverrideMinutes` is **omitted** when null (auto-estimate mode).
- `chronotype` is `early` / `intermediate` / `late` (default `intermediate`); unknown values fall back.
- `version` exists for future migrations; there is currently only v1.

Export uses the same JSON (pretty-printed, indent=2). Import replaces the entire state.

## Derived state (not persisted)

Nothing the model computes is stored. **Homeostatic alertness (Process S)** is replayed
deterministically from the logged `sessions` on demand (D-035): seed at the earliest main sleep
onset, run the sleep branch to wake, run the wake branch forward, continue session by session. The
**energy index** and its 24 h curve derive from S and the circadian term. Because none of this is
persisted, the JSON schema is unaffected by model changes (it stays **v1**).

## Privacy model

- `AndroidManifest.xml` declares **no permissions** — not even `INTERNET`.
- The only `<uses-permission>` in a built APK is
  `com.sleepledger.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, a **self-scoped signature
  permission** auto-added by AndroidX Core for its receiver registration. It grants nothing
  outside the app. Verify with `aapt2 dump permissions <apk>` -> empty.
- Export/import go through the **system Storage Access Framework** file picker, so the app
  never needs storage permissions.

## Key files at a glance

| File | Responsibility |
|---|---|
| `data/SleepRepository.kt` | The single source of truth; all mutations go through here |
| `domain/SleepMath.kt` | Sleep-need range, bedtime, melatonin window, caffeine cutoff |
| `domain/Homeostat.kt` | Process S (homeostatic alertness), recomputed from history |
| `domain/EnergyModel.kt` | TPMA core `A = S + C`; the energy index curve and its peak |
| `domain/SessionFactory.kt` | Turn "bedtime + waketime + date" into a `SleepSession` |
| `ui/EnergyChart.kt` | The interactive scrub-to-read chart |
| `ui/LogSleepDialog.kt` | The add/edit form (shared by Home and History) |

## Testing

The pure `domain/` layer is covered by JVM unit tests under `app/src/test/` (JUnit 4,
test-only — it is **not** packaged in the APK). Run them with:

```bash
./gradlew :app:testDebugUnitTest
```

Coverage today: `SleepMath` (need range, melatonin circular mean, labels), `Homeostat` (Process S
branches + carry-over), `EnergyModel` (bounds, bands, curve shape, no wake spike — D-036), and
`SessionFactory` (time parsing, cross-midnight sessions) — **36 tests**, run in **CI** on every
push/PR (D-019). The **UI / Compose layer is not yet covered** — a known gap tracked in
[`STATE.md`](STATE.md).

## Values & design principles (the non-negotiables)

These are the project's stated values, made concrete. Changes that conflict with them need a
documented decision in [`DECISIONS.md`](DECISIONS.md).

1. **Offline & private by construction.** No network code exists; the manifest has zero
   permissions; `allowBackup="false"` so data is never silently uploaded. The app *cannot*
   leak data, even if compromised. (D-004, D-014)
2. **Progressive disclosure / minimalism.** Core value first (alertness, energy, logging);
   explanations and advanced controls live behind a tap (Learn tab, inline "Why?" snippets,
   Settings overrides). Every new feature must justify a place on the primary surface or be
   hidden/opt-in by default. (D-015)
3. **Explainability.** Every derived number traces to a documented formula in `domain/` and a
   plain-language entry in `ScienceContent.kt`. No black-box scores.
4. **Data transportability, user-controlled.** One human-readable JSON file; export/import via
   the system file picker. The user owns and can move their data — on their terms, explicitly.
5. **KISS / timelessness.** No DI, no database, no coroutines, no reactive framework beyond
   Compose state. Boring, obvious, readable code that a new reader understands in an afternoon.
6. **Zero shipped third-party dependencies.** Only AndroidX + Compose in the APK. Test-only
   deps (JUnit) are allowed because they never ship. (D-003, D-016)
7. **Research over assumption.** Prefer canonical, cited sources to defaulting to habit; label
   anything that is our own design honestly. (D-017)
8. **Acceptance over optimisation — a mirror, not a scoreboard.** The app reflects; it never
   grades. No scores, streaks, badges, or social comparison; ranges and neutral readings, never
   targets-as-obligations; guidance, not verdicts. Nothing should make a person feel they *failed
   at sleep*. Binds to guardrails G1–G10. (D-024, [`PURPOSE.md`](PURPOSE.md) §4)

### How to apply the minimalism principle (D-015)

When adding a feature, ask, in order:

- Is this **core** (runs the loop: log sleep → see pressure/energy)? → may live on the main screen.
- Does it imply a **score, streak, or "fail"**? → it does **not** ship (value 8, D-024).
- Is it **explanatory**? → put it behind a tap (snippet or Learn), not in the user's face.
- Is it **advanced/optional**? → hide behind an opt-in, off by default.
- None of the above? → it probably shouldn't ship. Keep the roadmap as a *menu*, not a queue.
