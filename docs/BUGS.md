# Defect & Improvement Tracker — 2026-12-09 audit (frozen report)

Point-in-time record of the bugs and improvements found by the **2026-12-09 functionality /
feature / UX audit**. This file is the **frozen source report** that was used to file the issues;
the **live tracker is GitHub** — status, assignment and discussion live on each issue, not here.

- **IDs** are stable: `SL-Bxx` (Sleep Ledger – Bug). Each ID is the prefix of its GitHub issue
  title, so the IDs below map 1:1 to the filed issues.
- **GitHub issues:** [#12–#27](https://github.com/gh-mmq37/sleep-ledger/issues) — `SL-B01` → #12
  … `SL-B16` → #27. [`ROADMAP.md`](ROADMAP.md) links to each issue directly.
- **Filing is reproducible:** run [`tools/file_issues.py`](../tools/file_issues.py)
  (`gh auth login` first). It parses this file, creates the label taxonomy and opens one issue
  per item below.

### Tag legend

| Tag | Values |
|---|---|
| **Type** | `bug` (behaviour is wrong) · `improvement` (works, could be better) |
| **Area** | `area:functionality` · `area:ux` · `area:accessibility` · `area:feature` · `area:code-health` · `area:i18n` |
| **Severity** | `severity:high` · `severity:medium` · `severity:low` |
| **Status** | ultimately `open`; **GitHub is authoritative** (this is a "later" list) |

### Index

| ID | Type | Area | Sev | Title |
|---|---|---|---|---|
| SL-B01 | bug | functionality | high | Destructive actions unguarded (erase / import-replace / delete) |
| SL-B02 | bug | functionality | medium | "Estimated from your history" shown before 7 nights logged |
| SL-B03 | improvement | accessibility | medium | Energy chart is invisible to screen readers |
| SL-B04 | improvement | ux | medium | Today screen density vs. progressive-disclosure value |
| SL-B05 | improvement | ux | medium | Scrub bubble shows a raw 0–100 number (score-adjacent) |
| SL-B06 | improvement | feature | medium | Logged naps are inert (stored but unused) |
| SL-B07 | improvement | ux | low | Two sleep ranges shown side by side, unexplained |
| SL-B08 | bug | functionality | low | Implausible sleep durations accepted |
| SL-B09 | bug | ux | low | Invalid target-wake input fails silently |
| SL-B10 | improvement | ux / i18n | low | Time forced to 12-hour regardless of locale |
| SL-B11 | improvement | ux | low | "Now" energy reading does not refresh over time |
| SL-B12 | improvement | ux | low | Duplicate "Why?" snippet for sleep need on Today |
| SL-B13 | improvement | i18n | low | English-only; UI copy hardcoded, build restricted to `en` |
| SL-B14 | improvement | code-health | low | Dead code (`hoursAwake`, `formatHours`, `buildSession`) |
| SL-B15 | improvement | code-health | low | Two build warnings (unused `runCatching`; deprecated Slider) |
| SL-B16 | improvement | feature | medium | No first-run onboarding |

---

## SL-B01 — Destructive actions unguarded (erase / import-replace / delete)

- **Type:** bug · **Area:** functionality (data safety) · **Severity:** high · **Status:** open
- **Components:** `ui/SettingsScreen.kt`, `ui/LogSleepDialog.kt`, `data/SleepRepository.kt`, `data/JsonStore.kt`

**Summary.** Three destructive actions fire on a single tap with no confirmation, validation, or
undo. Import is the worst: it *replaces* the entire state and will silently accept any parseable
JSON, wiping the user's history.

**Evidence.**
- Erase — `SettingsScreen.kt:162` runs `repo.eraseAll()` immediately; no dialog.
- Import — `SettingsScreen.kt:70-76` → `SleepRepository.importJson` → `JsonStore.fromJson`
  **replaces** `AppState`. A file that parses but isn't a Ledger export (e.g. `{}` or another
  app's JSON) yields an *empty* state, then the UI reports `"Imported."` There is no
  `version`/`sessions` shape check before applying.
- Delete — `LogSleepDialog.kt` "Delete" is a single tap with no confirm/undo.

**Impact.** Silent, irreversible loss of the user's entire history — the worst-case outcome for an
app whose pitch is "your data, on your device."

**Proposed fix.** Confirm before erase and before import-replace; validate the parsed file
(require a recognisable shape) and refuse with a message otherwise; add an **undo** Snackbar for
delete; optionally offer merge-import (see ROADMAP).

**Acceptance.** Erase and import-replace both require explicit confirmation; importing a
non-Ledger/malformed file changes nothing and shows an error; a deleted session is undoable.

**Refs.** `docs/STATE.md` ("Import has no merge"); ROADMAP "Edit/delete polish".

---

## SL-B02 — "Estimated from your history" shown before 7 nights logged

- **Type:** bug · **Area:** functionality (honesty / copy) · **Severity:** medium · **Status:** open
- **Components:** `domain/SleepMath.kt:63`, `ui/HomeScreen.kt:87`, `ui/SettingsScreen.kt`

**Summary.** The Today card labels sleep need `"estimated from your history"` even when the value
is the fixed 8 h fallback.

**Evidence.** `SleepMath.estimateSleepNeedMinutes` returns `DEFAULT_NEED_MIN` (8 h, a constant)
when fewer than 7 nightly durations exist. The UI prints `"estimated from your history"` whenever
there is no manual override — regardless of history size.

**Impact.** A first-week user is shown a value presented as derived from their data that is not.
Contradicts guardrail **G9** ("every number labelled an estimate, with its limits") and the
project's honesty positioning.

**Proposed fix.** Distinguish "a default until you've logged ~a week" from "estimated from your
history".

**Acceptance.** With <7 nights the copy states the value is a temporary default, not history-derived.

---

## SL-B03 — Energy chart is invisible to screen readers

- **Type:** improvement · **Area:** accessibility · **Severity:** medium · **Status:** open
- **Component:** `ui/EnergyChart.kt`

**Summary.** The 24-hour energy chart is a `Canvas` with pointer-only interaction and **no
accessibility semantics**.

**Evidence.** `EnergyChart` sets no `contentDescription`/`semantics`; scrubbing is drag-only
(`pointerInput`). Contrast with `InfoSnippet.kt`, where `WhySnippet`/`NuanceNote` *do* set
`contentDescription` — the pattern exists in the codebase but wasn't applied here.

**Impact.** The app's headline visual, its "now" point, and its peak are unusable with TalkBack.

**Proposed fix.** Provide a text alternative (e.g. *"Energy index now: Steady; peak near 5 PM"*)
and, ideally, make the curve's key values navigable via semantics.

**Acceptance.** A screen reader announces a meaningful summary of the chart and the current reading.

---

## SL-B04 — Today screen density vs. progressive-disclosure value

- **Type:** improvement · **Area:** ux · **Severity:** medium · **Status:** open
- **Component:** `ui/HomeScreen.kt`

**Summary.** Today packs ~9 disclosure widgets into one scroll, at odds with the stated
"simple by default; depth only when you ask" value.

**Evidence.** Two `ConfidenceTag`s + three `NuanceNote`s + three `WhySnippet`s + two disclaimers +
the chart — all label-visible even when collapsed (see `HomeScreen.kt` throughout).

**Impact.** Cognitive load contradicts the design value and the ROADMAP rule of thumb ("if a new
user can't understand the app in two minutes, something is too eager").

**Proposed fix.** Consolidate per card behind a single "About these numbers" disclosure, or fold
confidence/nuance into the existing `Why?` popover.

**Acceptance.** The default Today surface exposes at most one info affordance per card.

---

## SL-B05 — Scrub bubble shows a raw 0–100 number (score-adjacent)

- **Type:** improvement · **Area:** ux (values compliance) · **Severity:** medium · **Status:** open
- **Components:** `ui/EnergyChart.kt`, `ui/HomeScreen.kt`

**Summary.** When scrubbing, the chart bubble displays a raw integer index — the app's only "score".

**Evidence.** `EnergyChart` draws `"${curve[hr]}"` in the bubble; `HomeScreen` shows
`"relative index $displayEnergy — simplified estimate"`.

**Impact.** Brushes guardrail **G2** ("no scores… bands, not bull's-eyes"). The band word is the
intended headline.

**Proposed fix.** Put the band word (`Lower`/`Steady`/`Higher`) in the bubble instead of the integer.

**Acceptance.** No raw numeric index is surfaced as a headline or primary value.

---

## SL-B06 — Logged naps are inert (stored but unused)

- **Type:** improvement · **Area:** feature / functionality · **Severity:** medium · **Status:** open
- **Components:** `data/SleepSession.kt`, `domain/SleepMath.kt`, `domain/EnergyModel.kt`, `ui/HistoryScreen.kt`

**Summary.** Naps are persisted and labelled but influence no computation.

**Evidence.** `SleepSession.isNap` is saved and rendered as "• nap" in History, but naps are
excluded from sleep need, the energy curve, and the homeostat (`filter { !it.isNap }` in
`SleepMath`/`Homeostat`).

**Impact.** Users who log a nap reasonably expect *some* effect; today logging one does nothing.

**Proposed fix.** Implement a nap policy (small alertness credit / brief energy bump) with tests, or
state plainly in-app that naps are journaling-only. See ROADMAP "Naps that count".

**Acceptance.** Either naps affect the model with documented, tested behaviour, or the UI clearly
says they do not.

---

## SL-B07 — Two sleep ranges shown side by side, unexplained

- **Type:** improvement · **Area:** ux · **Severity:** low · **Status:** open
- **Component:** `ui/HomeScreen.kt:83-90`

**Summary.** The Sleep-need card shows the personal range **and** the population range with no
explanation of why they differ.

**Evidence.** Headline band = estimate ±30 min (e.g. 7 h 30–8 h 30); subtitle =
`"typical adults 7–9 h • …"`.

**Impact.** Users can't tell which range is "theirs".

**Proposed fix.** Show one headline range; move the population range into the `Why?`/Learn content.

**Acceptance.** The card presents one headline range; the population range is explained in context.

---

## SL-B08 — Implausible sleep durations accepted

- **Type:** bug · **Area:** functionality (validation) · **Severity:** low · **Status:** open
- **Component:** `ui/LogSleepDialog.kt`

**Summary.** The dialog only rejects identical bed/wake times; there is no upper bound.

**Evidence.** Confirm logic returns an error only when `bedTod == wakeTod`. bed 07:01 / wake 07:00
round-trips to a 23 h 59 m "night" (duration = `((wake-bed) % 1440 + 1440) % 1440`).

**Impact.** Obvious data-entry mistakes are stored silently and skew the model.

**Proposed fix.** Flag implausible durations (e.g. warn above ~16 h for a main sleep) before saving.

**Acceptance.** Implausible durations are flagged (confirm or error) before saving.

---

## SL-B09 — Invalid target-wake input fails silently

- **Type:** bug · **Area:** ux · **Severity:** low · **Status:** open
- **Component:** `ui/SettingsScreen.kt:100-113`

**Summary.** Saving a malformed target-wake time does nothing, with no feedback.

**Evidence.** `parseHHMM(wakeText)?.let { repo.updateSettings(...) }` — a null parse is a no-op.
The log dialog, by contrast, shows inline errors.

**Impact.** Inconsistent feedback; the user doesn't know why "Save" did nothing.

**Proposed fix.** Inline validation message (mirror `LogSleepDialog`).

**Acceptance.** Invalid input shows an error and the field is not silently ignored.

---

## SL-B10 — Time forced to 12-hour regardless of locale

- **Type:** improvement · **Area:** ux / i18n · **Severity:** low · **Status:** open
- **Components:** `ui/LogSleepDialog.kt:69-70`, `domain/Format.kt`

**Summary.** Time pickers are forced to 12-hour and formatters hardcode AM/PM.

**Evidence.** `rememberTimePickerState(..., is24Hour = false)`; `formatClock` builds "h:mm AM/PM".

**Impact.** Users in 24-hour locales are shown 12-hour times throughout.

**Proposed fix.** Respect the system setting (`DateFormat.is24HourFormat`).

**Acceptance.** 24-hour locales see 24-hour times in pickers and readouts.

---

## SL-B11 — "Now" energy reading does not refresh over time

- **Type:** improvement · **Area:** ux · **Severity:** low · **Status:** open
- **Component:** `ui/HomeScreen.kt`

**Summary.** The current reading is sampled during composition and never advances on its own.

**Evidence.** `val now = System.currentTimeMillis()` is read in composition; there is no ticker or
lifecycle refresh.

**Impact.** The "now" value can be stale until some other state change triggers recomposition.

**Proposed fix.** A lightweight minute ticker, or recompute on resume.

**Acceptance.** The current reading updates at least on resume and at a sane interval.

---

## SL-B12 — Duplicate "Why?" snippet for sleep need on Today

- **Type:** improvement · **Area:** ux · **Severity:** low · **Status:** open
- **Component:** `ui/HomeScreen.kt`

**Summary.** `WhySnippet("sleep_need")` is rendered twice on the Today screen.

**Evidence.** Once in the Sleep-need card, once in the Last-night card.

**Impact.** Redundant affordance; adds to the density noted in SL-B04.

**Proposed fix.** Render it once.

**Acceptance.** No duplicate disclosure widget for the same topic on one screen.

---

## SL-B13 — English-only; UI copy hardcoded, build restricted to `en`

- **Type:** improvement · **Area:** i18n · **Severity:** low · **Status:** open
- **Components:** all `ui/*.kt`, `res/values/strings.xml`, `app/build.gradle.kts`

**Summary.** All UI copy is hardcoded Kotlin; only `app_name` is a string resource, and the build
sets `resourceConfigurations += listOf("en")` — yet the manifest declares `supportsRtl="true"`.

**Impact.** Translation is blocked; the F-Droid/localisation audience loses out; `supportsRtl` is
cosmetic while copy is Kotlin-only.

**Proposed fix.** Either externalise copy to resources if localisation is wanted, or record
"English-only" as an explicit decision (README/CONTRIBUTING).

**Acceptance.** A decision is recorded; strings are externalised **or** the limitation is documented.

---

## SL-B14 — Dead code

- **Type:** improvement · **Area:** code-health · **Severity:** low · **Status:** open
- **Components:** `domain/SleepMath.kt:133`, `domain/Format.kt:14`, `domain/SessionFactory.kt:26`

**Summary.** `SleepMath.hoursAwake`, `Format.formatHours`, and `SessionFactory.buildSession` are
defined but never called.

**Impact.** Small maintenance/readability cost; risks being mistaken for live code.

**Proposed fix.** Remove, or annotate as intentional API.

**Acceptance.** No unused public functions remain (or they are documented as intentional).

---

## SL-B15 — Two build warnings

- **Type:** improvement · **Area:** code-health · **Severity:** low · **Status:** open
- **Components:** `data/JsonStore.kt:19`, `ui/SettingsScreen.kt:92`

**Summary.** Two warnings already noted in `docs/STATE.md`: an unused `runCatching` result in
`JsonStore.save`, and a deprecated Material 3 `Slider(value:…)` overload in Settings.

**Impact.** Non-blocking, but a clean build is a stated KISS value.

**Proposed fix.** Handle/ignore the `runCatching` result explicitly; migrate to the `SliderState`
overload.

**Acceptance.** Release build completes with no warnings.

---

## SL-B16 — No first-run onboarding

- **Type:** improvement · **Area:** feature / ux · **Severity:** medium · **Status:** open
- **Components:** `ui/AppRoot.kt`, `ui/HomeScreen.kt`

**Summary.** A new user lands directly on the dense Today screen with no "start here".

**Evidence.** No onboarding/first-run state anywhere; the only guidance is the "Log sleep" button
and the empty-state line in the Last-night card.

**Impact.** Tension with "understand the app in two minutes"; the primary action isn't framed.

**Proposed fix.** A one-time, dismissible first-run card ("Log last night's sleep to begin").

**Acceptance.** First launch explains the single next action; later launches are unaffected.
