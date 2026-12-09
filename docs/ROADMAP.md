# Roadmap

A living list of what's next. Nothing here is committed; it's a menu. Items are roughly
grouped by theme and marked with a rough effort/impact sense.

Legend: **[S]** small, **[M]** medium, **[L]** large.

> **⚠ Re-baselined to the reframe (D-020–D-038).** The TPMA model is **shipped** (`A = S + C` —
> [`SCIENCE.md`](SCIENCE.md)), along with the **honesty UI** (Phase 3), **chronotype** (Phase 4),
> and **gap handling** (Phase 5). Anything that implies a **score, streak, grade, or target** is
> **out of scope** (guardrails G1–G10, [`PURPOSE.md`](PURPOSE.md) §4). Only the ongoing **docs
> hygiene** pass remains — plan in [`SCIENCE_PLAN.md`](SCIENCE_PLAN.md).

---

## Engineering health (do these first)

- **[S] Screenshots** in `docs/screenshots/` for the README. *(Directory exists; still empty.)*

## Near-term features (fit the current architecture)

- **[S] Edit/delete polish.** Currently edit is reachable from Home ("Last night") and History.
  Consider swipe-to-delete and an undo snackbar.
- **[M] Naps that count.** Naps are stored but not modeled. Decide a policy: do naps reduce
  **homeostatic alertness**? Boost the energy curve? (Likely: a small alertness credit + a short energy bump.)
- **[M] Weekly trends.** A simple chart of **homeostatic alertness** and average sleep over the last 7/30 days.
- **[M] Wind-down reminder.** A local notification before the melatonin window opens.
  *Requires* `POST_NOTIFICATIONS` (API 33+) — a deliberate departure from "zero permissions";
  make it opt-in and document it.
- **[M] Smart alarm.** Wake within a target window at a target energy level. *Requires* alarm
  permissions + exact-alarm scheduling. Opt-in.
- **[S] Caffeine & alcohol logging.** Both measurably shift sleep onset/quality. A simple log
  that feeds the caffeine-cutoff guidance and a note on alcohol's effect on sleep.
- **[S] CSV export** alongside JSON, for spreadsheet users / clinicians.

## Bigger swings (may change architecture)

- **[L] Health Connect import.** Pull real sleep from wearables. Adds a permission + a
  dependency, and likely forces the storage layer off the single-JSON design. See D-011.
- **[L] Phone-motion auto-detect.** Infer sleep/wake from accelerometer stillness. Big UX win
  (no manual logging) but complex and battery-sensitive.
- **[L] Travel / jet-lag mode.** Model circadian *shifting* to pre-adapt to a new timezone.
  This is where the **three-process (TPMA)** model gets genuinely interesting.
- **[M] Social jetlag.** Quantify weekday-vs-weekend bedtime drift (a real, published metric,
  Roenneberg/Wittmann) and show it as a **pattern/range — not a score** (guardrail G8).
- **[M] Chronotype personalization (finer-grained).** A **3-way** chronotype shipped (Phase 4,
  D-022; addresses SCIENCE.md caveat #1). Future: a *measured* chronotype (DLMO/MEQ) instead of the
  coarse 3-step nudge.
- **[M] Widgets.** Home-screen widget for "energy now" and **homeostatic alertness**.
- **[L] Sleep staging.** Deliberately out of scope so far (needs sensors + validated models);
  only revisit with a clear, honest method.

## Ideas that could be *better* than the commercial baseline

- **Explainability as a feature.** Every number has a tap-to-explain. Most competitors hide
  their math; make ours a selling point.
- **"What-if" simulator.** Let the user drag a hypothetical bedtime and see tomorrow's **homeostatic
  alertness** and energy curve update live. Great teaching tool, cheap to build on the existing model.
- ~~**Debt repayment planner.**~~ *(Cut — framing sleep as a debt to "repay" against a deadline is a target, against guardrails G1/G5, D-024. See [`PURPOSE.md`](PURPOSE.md) §5.)*
- **Honest uncertainty.** Show ranges or confidence, not false precision.
- **No dark patterns.** No streaks that shame you, no paywall, no engagement metrics.

## Distribution

- **[S] GitHub repo + Releases.** Public repo, tagged releases with signed APKs.
- **[M] F-Droid.** See [`FDROID.md`](FDROID.md) for requirements and checklist.
- **[S] A simple project website / README badges** (license, build status, F-Droid).

## Guardrails — what stays out, or hidden by default (D-015)

Minimalism is a stated value, so this list is a check against bloat. Anything here is
**deliberately excluded from the primary surface** unless it earns its place.

- **Advanced maths** (percentiles, weights, formulas) → Learn tab only, never on Home.
- **Sensor / auto-detect / Health Connect** → opt-in only; they break the zero-permission
  guarantee and must be off by default with an explicit decision. (D-011)
- **Reminders & alarms** → opt-in; require a notification/alarm permission. Must degrade
  gracefully to the zero-permission experience. (see feature list above)
- **Social / streaks / gamification** → **out.** No dark patterns, no engagement mechanics.
- **Accounts, cloud, sync, analytics, ads** → **out, permanently.** (D-004)
- **A pile of dashboard widgets** → at most one, only if it can't be guessed from the app.

Rule of thumb: *if a new user can't understand the app in two minutes, something is too eager.*

## Recently completed

- [x] **Gap handling** (Phase 5): an un-logged wake gap is capped and the reading flagged
      *estimated* — no silent skew toward only-logged nights (D-038).
- [x] **Chronotype** (Phase 4): a coarse 3-way Early / Intermediate / Late setting that
      phase-shifts C by ±1 h (D-022).
- [x] **Honesty UI** (Phase 3): confidence tags, the `NuanceNote` component, an approximate peak
      window, and the caffeine spread (D-021).
- [x] **TPMA core** (Phase 1+2): `A = S + C` — homeostatic alertness replaces the debt ledger;
      energy index shown as bands; Process W and the 12 h harmonic dropped (D-020, D-034, D-036, D-037).
- [x] CI: GitHub Actions builds the debug APK + runs the domain unit tests on push/PR, and
      asserts the offline posture (no `INTERNET`, `allowBackup="false"`) on the built APK. (D-019)
- [x] Release signing wired via a git-ignored `keystore.properties`; a missing file leaves the
      build **unsigned** rather than using the debug key. (D-018)
- [x] Unit tests for `domain/` (JVM, JUnit 4) — `SleepMath`, `EnergyModel`,
      `SessionFactory`. (D-016)
- [x] Formalised progressive disclosure / minimalism as a design principle. (D-015)
- [x] Disabled Android Auto Backup; removed backup-rules XML. (D-014)
- [x] References section added to `docs/SCIENCE.md`. (D-017)
