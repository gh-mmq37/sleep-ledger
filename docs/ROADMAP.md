# Roadmap

A living list of what's next. Nothing here is committed; it's a menu. Items are roughly
grouped by theme and marked with a rough effort/impact sense.

Legend: **[S]** small, **[M]** medium, **[L]** large.

---

## Engineering health (do these first)

- **[S] Unit tests for `domain/`.** `SleepMath` and `EnergyModel` are pure and untested. Add
  `app/src/test/` (JVM) with cases for debt weighting, need estimation, melatonin circular
  mean, and curve shape. Highest-value task.
- **[S] CI.** GitHub Actions: build debug + run tests on push. (Keep it dependency-light.)
- **[S] Release signing.** Wire `signingConfigs` + keystore so `assembleRelease` produces a
  shippable APK. See [`BUILD.md`](BUILD.md).
- **[S] Screenshots** in `docs/screenshots/` for the README.

## Near-term features (fit the current architecture)

- **[S] Edit/delete polish.** Currently edit is reachable from Home ("Last night") and History.
  Consider swipe-to-delete and an undo snackbar.
- **[M] Naps that count.** Naps are stored but not modeled. Decide a policy: do naps reduce
  debt? Boost the energy curve? (Likely: a small debt credit + a short energy bump.)
- **[M] Weekly trends.** A simple chart of debt and average sleep over the last 7/30 days.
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
  This is where the two-process model gets genuinely interesting.
- **[M] Social jetlag score.** Quantify weekday-vs-weekend bedtime drift (a real, published
  metric) and show it as a single number.
- **[M] Chronotype personalization.** Shift the fixed circadian template by the user's habitual
  bedtime, so larks and owls get different curves. Directly addresses SCIENCE.md caveat #1.
- **[M] Widgets.** Home-screen widget for "energy now" and "sleep debt."
- **[L] Sleep staging.** Deliberately out of scope so far (needs sensors + validated models);
  only revisit with a clear, honest method.

## Ideas that could be *better* than the commercial baseline

- **Explainability as a feature.** Every number has a tap-to-explain. Most competitors hide
  their math; make ours a selling point.
- **"What-if" simulator.** Let the user drag a hypothetical bedtime and see tomorrow's debt and
  energy curve update live. Great teaching tool, cheap to build on the existing model.
- **Debt repayment planner.** "To clear your debt by Friday, sleep X tonight and Y tomorrow."
- **Honest uncertainty.** Show ranges or confidence, not false precision.
- **No dark patterns.** No streaks that shame you, no paywall, no engagement metrics.

## Distribution

- **[S] GitHub repo + Releases.** Public repo, tagged releases with signed APKs.
- **[M] F-Droid.** See [`FDROID.md`](FDROID.md) for requirements and checklist.
- **[S] A simple project website / README badges** (license, build status, F-Droid).
