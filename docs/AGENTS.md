# Orientation for AI Agents & New Maintainers

You are (probably) an AI agent picking up this project with no memory of how it was built.
This file is your map. Read it, then [`STATE.md`](STATE.md), then
[`ARCHITECTURE.md`](ARCHITECTURE.md). That's enough to start making changes safely.

## What this project is

**Sleep Ledger** — an offline, zero-permission Android sleep-debt + circadian-energy tracker.
Kotlin + Jetpack Compose, single module, no third-party deps beyond AndroidX/Compose.

## The 60-second mental model

- **`data/`** = state + persistence. `SleepRepository` is the single source of truth.
- **`domain/`** = pure math. `SleepMath` (need/debt/bedtime/melatonin), `EnergyModel`
  (the 0-100 curve). No Android imports. This is where the "science" lives.
- **`ui/`** = Compose screens. They read `repo.state` and call `domain/` functions.
- Data flows one way: `ui -> data -> (json file)`, and `ui -> domain` for computation.

## Ground rules (do not violate without a documented decision)

1. **No network. No permissions.** The manifest must stay free of `<uses-permission>`. If a
   feature needs a permission (e.g. notifications for reminders), it must be **opt-in** and
   recorded in [`DECISIONS.md`](DECISIONS.md).
2. **No new third-party dependencies** without a strong reason and a decision entry.
3. **Keep it explainable.** Any new derived number needs a formula documented in
   [`SCIENCE.md`](SCIENCE.md) and, if user-facing, text in `domain/ScienceContent.kt`.
4. **Clean-room.** Do not copy code, text, assets, or algorithm specifics from any commercial
   sleep app. Build only on public science.
5. **`domain/` stays pure.** No `android.*` imports there.

## How to build

See [`BUILD.md`](BUILD.md). Short version: JDK 17, Android SDK platform `android-37.2`,
build-tools `37.0.0`, Gradle 9.9.3, then `./gradlew :app:assembleDebug`.

## How to make a change (checklist)

- [ ] Read the relevant file(s) fully before editing.
- [ ] Keep the layering (don't call `JsonStore` from `ui/`; go through `SleepRepository`).
- [ ] If you change the model, update `SCIENCE.md` **and** `ScienceContent.kt`.
- [ ] If you make an architectural choice, add a `D-0xx` entry to [`DECISIONS.md`](DECISIONS.md).
- [ ] Update [`STATE.md`](STATE.md) (status + changelog).
- [ ] Build it. If you can't run it, say so honestly — don't claim it works.
- [ ] Prefer small, reviewable commits with clear messages.

## Things that are easy to get wrong

- **Day bucketing.** Sessions are keyed by the local date the sleep **ended** (the "wake
  date"), not started. See `SleepMath.dailyTotalsMinutes`.
- **Cross-midnight times.** Bedtimes after midnight must be handled with modular arithmetic
  (`buildSessionOnDate`, `typicalBedtimeMinutes` circular mean).
- **The energy curve's "hours awake".** `dayCurve` infers wake time from `now - hoursAwake`;
  hours before wake should get *small* awake values. Don't regress this (see SCIENCE.md).
- **compileSdk vs compileSdkMinor.** AGP 9 splits them; they must move together with Compose.
- **`local.properties`, keystores, APKs** are git-ignored. Don't commit them.

## Where to look for what

| I want to... | Look at |
|---|---|
| Change how debt is computed | `domain/SleepMath.kt` + `docs/SCIENCE.md` |
| Change the energy curve | `domain/EnergyModel.kt` + `docs/SCIENCE.md` |
| Add a screen | `ui/AppRoot.kt` (nav) + a new `ui/XxxScreen.kt` |
| Change persistence | `data/JsonStore.kt` + `data/SleepRepository.kt` |
| Add user-facing science text | `domain/ScienceContent.kt` |
| Understand why something is the way it is | `docs/DECISIONS.md` |
| See what's planned | `docs/ROADMAP.md` |

## Honesty contract

This project values accuracy over optimism. If a build fails, say it failed. If something is
untested, say it's untested. Do not fabricate tool output, file contents, or results. The
maintainer would rather hear "I couldn't verify this" than a confident wrong answer.
