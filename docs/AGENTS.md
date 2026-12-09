# Orientation for AI Agents & New Maintainers

You are (probably) an AI agent picking up this project with no memory of how it was built.
This file is your map.

**Read in this order:** this file → [`STATE.md`](STATE.md) ("where we are now" + the next task) →
[`ARCHITECTURE.md`](ARCHITECTURE.md) (layers & values) → then the **plan**:
[`SCIENCE_PLAN.md`](SCIENCE_PLAN.md), [`PURPOSE.md`](PURPOSE.md), [`DECISIONS.md`](DECISIONS.md),
[`CITATIONS.md`](CITATIONS.md). That's enough to start making changes safely.

## What this project is

**Sleep Ledger** — an offline, zero-permission Android sleep-debt + circadian-energy tracker.
Kotlin + Jetpack Compose, single module, no third-party deps beyond AndroidX/Compose.

## ✅ Status: the reframe is SHIPPED (the model in code matches the plan)

**The code implements the reframe.** Phases **0, 0.5b, 1+2, 3, 4, 5** have shipped (PRs #1–#7):
the **TPMA core** (`A = S + C`), the **honesty UI**, the **chronotype** phase-shift, and
**gap handling**. What ships now:

- **"Sleep debt" → "homeostatic alertness"** — Process S of the three-process model; *not*
  "sleep pressure", which *rises* during wake. **(D-020, D-036)**
- **"Energy %" → "energy index"**, shown as **bands** (Lower / Steady / Higher), never a score.
  **(D-021, D-034)**
- Model = **TPMA** alertness **`A = S + C`** — S recomputed from history (D-035), C a plain
  24 h cosine (D-037). Processes **W** (sleep inertia) and **U** (ultradian) are **not** modelled
  (D-036, D-037). The **chronotype** setting phase-shifts C by ±1 h (D-022).
- **Un-logged nights are handled**, not skipped: a wake gap is carried and the reading is flagged
  *estimated* (D-038). Naps are stored but not modelled.
- **No scores, streaks, grades, or social comparison; ranges not targets.** **(D-024–D-027)**
- Provenance discipline: every claim = claim → source → confidence; the ledger is
  [`CITATIONS.md`](CITATIONS.md). **(D-027, D-030)**

Do **not** reintroduce the debt/score framing. Model changes must follow
[`SCIENCE_PLAN.md`](SCIENCE_PLAN.md), update [`SCIENCE.md`](SCIENCE.md), and be recorded in
[`DECISIONS.md`](DECISIONS.md).

> **Decisions D-020–D-038 are LOCKED.** Do not reopen them without an explicit instruction.

## The 60-second mental model

- **`data/`** = state + persistence. `SleepRepository` is the single source of truth.
- **`domain/`** = pure math. `SleepMath` (need range, bedtime, melatonin), `Homeostat` (Process S),
  `EnergyModel` (the `A = S + C` curve, index + bands), `ScienceContent` (user-facing copy). No
  Android imports. This is where the "science" lives.
- **`ui/`** = Compose screens. They read `repo.state` and call `domain/` functions.
- Data flows one way: `ui -> data -> (json file)`, and `ui -> domain` for computation.

## Ground rules (do not violate without a documented decision)

1. **No network. No permissions.** The manifest must stay free of `<uses-permission>`. If a
   feature needs a permission (e.g. notifications for reminders), it must be **opt-in** and
   recorded in [`DECISIONS.md`](DECISIONS.md).
2. **No silent data egress.** `allowBackup="false"` stays. Data leaves only when the user
   exports it. (D-014)
3. **No new third-party dependencies** in the shipped app without a strong reason and a
   decision entry. Test-only deps (JUnit) are fine — they don't ship. (D-003, D-016)
4. **Keep it explainable.** Any new derived number needs a formula in
   [`SCIENCE.md`](SCIENCE.md) and, if user-facing, text in `domain/ScienceContent.kt`.
5. **Clean-room.** Do not copy code, text, assets, or algorithm specifics from any commercial
   sleep app. Build only on public science. Cite canonically, never invent sources — record each
   source and its confidence in [`CITATIONS.md`](CITATIONS.md). (D-017, D-027)
6. **`domain/` stays pure.** No `android.*` imports there.
7. **Minimalism / progressive disclosure.** Core value on the main screen; explanations behind
   a tap; advanced/optional features opt-in, off by default. A new feature must earn its
   surface or be hidden. (D-015)
8. **Values win.** If a change conflicts with a value in `ARCHITECTURE.md`, record a decision
   rather than quietly breaking it.
9. **No scoreboard.** Never add scores, streaks, grades, badges, or social comparison, and never
   frame sleep as a target to hit — **ranges, not targets.** This is a *safety* constraint, not a
   style preference (orthosomnia). If a feature would let a user "fail," it's wrong. (D-024–D-026)

## How to build

See [`BUILD.md`](BUILD.md). Short version: JDK 17, Android SDK platform `android-37.2`,
build-tools `37.0.0`, Gradle 9.9.3, then `./gradlew :app:assembleDebug`. Run the tests with
`./gradlew :app:testDebugUnitTest`.

## How to make a change (checklist)

- [ ] Read the relevant file(s) fully before editing.
- [ ] Keep the layering (don't call `JsonStore` from `ui/`; go through `SleepRepository`).
- [ ] If you change the model, update `SCIENCE.md` **and** `ScienceContent.kt`, and update or
      add a unit test in `app/src/test/`. (The reframe itself is governed by `SCIENCE_PLAN.md`.)
- [ ] If you make an architectural choice, add a `D-0xx` entry to [`DECISIONS.md`](DECISIONS.md).
- [ ] Update [`STATE.md`](STATE.md) (status + changelog) and [`CHANGELOG.md`](../CHANGELOG.md).
- [ ] Build **and test** it. If you can't run it, say so honestly — don't claim it works.
- [ ] Prefer small, reviewable commits with clear messages.

## Things that are easy to get wrong

- **Day bucketing.** Sessions are keyed by the local date the sleep **ended** (the "wake
  date"), not started. See `SleepMath.dailyTotalsMinutes`.
- **Cross-midnight times.** Bedtimes after midnight need modular arithmetic
  (`buildSessionOnDate`, `typicalBedtimeMinutes` circular mean).
- **Process S is recomputed, not stored.** `EnergyModel.dayCurve` recomputes S per hour from
  logged history via `Homeostat.snapshotAt` (D-035), with a documented neutral fallback when there
  is no history. Its shape is guarded by a test (alertness rises into the afternoon, no wake peak) —
  don't regress it.
- **compileSdk vs compileSdkMinor.** AGP 9 splits them; they must move together with Compose.
- **`local.properties`, keystores, APKs** are git-ignored. Don't commit them.
- **`allowBackup`.** Keep it `false`. Re-enabling it silently uploads data and breaks a value.

## Where to look for what

| I want to... | Look at |
|---|---|
| Change how **homeostatic alertness** (S) is computed | `domain/Homeostat.kt` + `docs/SCIENCE.md` |
| Change **sleep need / bedtime / melatonin** | `domain/SleepMath.kt` + `docs/SCIENCE.md` |
| Understand the **shipped** model (TPMA: S, C) | `docs/SCIENCE.md` |
| Understand the philosophy / product guardrails | `docs/PURPOSE.md` |
| Check a source or its confidence | `docs/CITATIONS.md` |
| Change the energy curve | `domain/EnergyModel.kt` + `docs/SCIENCE.md` |
| Add a screen | `ui/AppRoot.kt` (nav) + a new `ui/XxxScreen.kt` |
| Change persistence | `data/JsonStore.kt` + `data/SleepRepository.kt` |
| Add user-facing science text | `domain/ScienceContent.kt` |
| See/guard the model's behaviour | `app/src/test/java/.../domain/*Test.kt` |
| Cut a signed release | `docs/RELEASE.md` |
| Understand why something is the way it is | `docs/DECISIONS.md` |
| See what's planned (and what's forbidden) | `docs/ROADMAP.md` |

## Documentation map & precedence

Each doc has **one job**. When two disagree, the higher-precedence one wins and the lower is a
bug — fix it. Precedence, highest first:

1. **`DECISIONS.md`** — the *why*; locked once numbered. Authoritative for **intent**.
2. **`SCIENCE.md`** — the model **as shipped in code**. Authoritative for **formulas/constants**.
3. **`STATE.md`** — current status + next task. Authoritative for **"where we are."**
4. **`SCIENCE_PLAN.md`** — **forward-looking only** (phases that have *not* shipped).
5. **`CITATIONS.md`** — the single **provenance ledger** (claim → source → confidence).
6. **`PURPOSE.md`** — philosophy, guardrails (G1–G10), anti-features.
7. **`ARCHITECTURE.md`** — layers, data flow, values.
8. **`README.md`** / **`CHANGELOG.md`** / **`ROADMAP.md`** — outward-facing summaries.

| Doc | Authoritative for | Do NOT use it for |
|---|---|---|
| `DECISIONS.md` | intent, locked decisions | current status |
| `SCIENCE.md` | shipped formulas & constants | future plans |
| `SCIENCE_PLAN.md` | unshipped phases only | what the code does today |
| `STATE.md` | status, next task, changelog | the model |
| `CITATIONS.md` | sources + confidence | code layout |
| `PURPOSE.md` | philosophy, guardrails | formulas |

**De-duplication rule:** each fact lives in **one** place (per the table) and is **linked**, not
restated. Found the same fact twice? Keep the higher-precedence copy and link from the other.

## Honesty contract

This project values accuracy over optimism. If a build fails, say it failed. If something is
untested, say it's untested. Do not fabricate tool output, file contents, or results. The
maintainer would rather hear "I couldn't verify this" than a confident wrong answer.
