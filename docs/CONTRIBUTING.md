# Contributing

Thanks for wanting to help. This is a small, opinionated project — read this before opening a
PR so your change fits.

> **AI agents:** see [`AGENTS.md`](AGENTS.md) first — it has the ground rules and a change
> checklist. Human contributors can read this file and skim AGENTS.md too.

## TL;DR ground rules

1. **No network, no permissions.** Keep the manifest free of `<uses-permission>`.
2. **No new third-party dependencies** without a decision entry in [`DECISIONS.md`](DECISIONS.md).
3. **Keep it explainable.** New derived numbers need a formula in [`SCIENCE.md`](SCIENCE.md)
   and, if user-facing, text in `domain/ScienceContent.kt`.
4. **No scoreboard.** Never add a score, streak, grade, badge, or target — ranges and neutral
   readings only (guardrails G1–G10, [`PURPOSE.md`](PURPOSE.md) §4; D-024).
5. **Provenance.** Any external claim needs a claim → source → confidence row in
   [`CITATIONS.md`](CITATIONS.md); invented constants are tagged *"design choice, not literature."*
6. **Clean-room.** Never copy code, text, assets, or algorithm specifics from a commercial
   sleep app.
7. **`domain/` stays pure.** No `android.*` imports there.

## Dev setup

See [`BUILD.md`](BUILD.md). You need JDK 17, Android SDK platform `android-37.2`,
build-tools `37.0.0`, and Gradle 9.9.3.

```bash
./gradlew :app:assembleDebug     # build
./gradlew :app:testDebugUnitTest # run the domain unit tests
```

## Project conventions

- **Kotlin + Compose**, single module, AndroidX-only.
- **Layering:** `ui/ -> data/ -> (json file)`, and `ui/ -> domain/` for pure computation.
  Don't reach across layers (never call `JsonStore` from a screen).
- **Naming:** `PascalCase` files matching their main type; `camelCase` functions.
- **Comments:** explain *why*, not *what*. The interesting decisions live in code comments and
  in [`DECISIONS.md`](DECISIONS.md).
- **No coroutines/Flows unless clearly needed.** The repo is synchronous by design.

## The change checklist

- [ ] Read the files you're changing fully first.
- [ ] Preserve the layering.
- [ ] Model change? Update `SCIENCE.md` **and** `ScienceContent.kt`, plus the claim in `CITATIONS.md`.
- [ ] No new score/streak/grade/target introduced (guardrails G1–G10).
- [ ] Architectural choice? Add a `D-0xx` entry to [`DECISIONS.md`](DECISIONS.md).
- [ ] Update [`STATE.md`](STATE.md) (status + changelog).
- [ ] Build it. If you can't run it, say so — don't claim it works.
- [ ] Small, well-scoped commits with clear messages.

## Commit messages

Plain imperative, a short subject, and a body when it helps:

```
Add nap support to sleep-pressure calculation

Naps were stored but ignored. A nap now contributes a capped
pressure credit (up to 90 min) so a split-sleep day is accounted for.
Updates SCIENCE.md and the nap "Why?" snippet.
```

## Reporting bugs / proposing features

Open an issue with:
- What you did, what you expected, what happened.
- Android version + device (or emulator) and app version.
- If it's a numbers question, the relevant nights and the expected value.

## Code of conduct

Be kind, be honest, assume good faith. This project's whole point is trust and
explainability — bring that same spirit to the issue tracker.
