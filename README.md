# Sleep Ledger

An open-source, offline, **zero-permission** sleep tracker for Android.

Sleep Ledger helps you understand two things about your sleep that most trackers ignore:
**where you are in your sleep–wake rhythm** (homeostatic alertness) and **when your energy
will peak and dip today** (a circadian energy forecast). It is built on published sleep science,
runs entirely on your device, and asks for no permissions at all.

> **⚠ Status — model reframe shipped (Phase 1+2).** The app now implements the **three-process
> model of alertness (TPMA)**, reduced to its core **`A = S + C`**: **homeostatic alertness**
> replaces the old "sleep-debt" ledger, and **energy %** is now the **energy index**, shown as
> *bands* (no scores, streaks, or grades; **ranges, not targets** — *"mirror, not scoreboard"*).
> The **honesty UI** (Phase 3), the **chronotype** phase-shift (Phase 4), and **gap handling**
> (Phase 5) have all shipped, and the **docs hygiene** pass is complete. Model:
> [`docs/SCIENCE.md`](docs/SCIENCE.md) (decisions **D-020–D-038**).

> **Clean-room & honest by design.** Sleep Ledger reimplements *public, documented* sleep
> science — the three-process model of alertness (TPMA). It is
> **not** a clone of any commercial app: no proprietary algorithms, no copied text, no
> network calls. Its numbers are a transparent, open model, so they will differ from other
> products. It is a guide to your patterns, **not a medical device**.

---

## Why this exists

Most sleep apps try to *stage* your sleep or hand you an opaque "sleep score." Sleep Ledger
takes a different, simpler, and more explainable angle:

- **Homeostatic alertness** — where you are in your sleep–wake rhythm: high after sleep, easing
  while you're awake, repairing each night.
- **Energy index** — a relative forecast of your alertness across the day, combining your body
  clock with your homeostatic alertness. Shown as a **band** (Lower / Steady / Higher), never a score.

Every number is explained in-app (the **Learn** tab and inline "Why?" snippets), so you can
see the reasoning rather than trust a black box.

## Project values

These shape every decision — see [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) (values),
[`docs/PURPOSE.md`](docs/PURPOSE.md) §4 (guardrails G1–G10), and
[`docs/DECISIONS.md`](docs/DECISIONS.md).

- **Offline & private by construction** — no network, no permissions, no silent backup.
- **Progressive disclosure** — simple by default; depth only when you ask for it.
- **Explainability** — no black-box numbers; every value has a formula and a plain-language why.
- **Data transportability** — your data is one readable JSON file you can export/import.
- **KISS & timelessness** — boring, obvious code; zero shipped third-party dependencies.
- **Research over assumption** — canonical sources, honestly labelled ([`docs/SCIENCE.md`](docs/SCIENCE.md)).

## Features

- **Manual sleep logging** — bedtime + wake time, with a date, and full **edit/delete**.
- **Personal sleep need** — estimated from your own history, shown as a **range**, or set manually.
- **Homeostatic alertness** — derived from your logged nights (no separate "debt" ledger).
- **Energy index** with an interactive **24-hour curve** — drag your thumb across it to read any
  hour. Headline form is a **band**, not a number.
- **Melatonin window** and **recommended bedtime / caffeine cutoff** derived from your habits.
- **Learn tab** — plain-language explanations of the science, with sources.
- **Local-first storage** — a single JSON file in app-private storage.
- **Export / import** — your data as JSON via the system file picker. Nothing else leaves
  your device.
- **No permissions. No accounts. No analytics. No network.**

## Screens

> Add screenshots here once available: `docs/screenshots/` (Today, History, Learn, Settings).

## Install

Sleep Ledger is not yet on an app store. For now, **build it from source** (see below) or
install a release APK from the project's GitHub Releases page.

- **F-Droid:** planned — see [`docs/FDROID.md`](docs/FDROID.md).
- **Requirements:** Android 8.0+ (API 26+).

## Build from source

Full, copy-pasteable instructions (including exact toolchain versions and low-memory flags)
live in [`docs/BUILD.md`](docs/BUILD.md). The short version:

```bash
# JDK 17, Android SDK platform 37 + build-tools 37, Gradle 9.9.3
./gradlew :app:assembleDebug        # debug APK
./gradlew :app:testDebugUnitTest    # run the domain unit tests
./gradlew :app:assembleRelease      # release APK (needs a signing config)
```

## Testing

The pure `domain/` layer (`SleepMath`, `Homeostat`, `EnergyModel`, `SessionFactory`, science-copy
checks) is covered by **47 JVM unit tests** under `app/src/test/`, run in CI on every push/PR.
Run them with `./gradlew :app:testDebugUnitTest`. The UI is not yet covered — see
[`docs/STATE.md`](docs/STATE.md).

## Privacy

Sleep Ledger has **no `INTERNET` permission** and makes **no network requests**. Your sleep
data is stored in app-private storage and is **only ever moved when *you* export it** —
automatic cloud backup is disabled (`android:allowBackup="false"`), so the app never uploads
your data behind your back. See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Contributing

Contributions are welcome — see [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md). If you are an
AI agent or a new maintainer picking this up, start with
[`docs/AGENTS.md`](docs/AGENTS.md) and [`docs/STATE.md`](docs/STATE.md).

## Documentation

| Doc | What's in it |
|---|---|
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Module layout, data flow, layers, values & principles |
| [`docs/SCIENCE.md`](docs/SCIENCE.md) | The **shipped model** (TPMA `A = S + C`), formulas, constants, sources, caveats |
| [`docs/PURPOSE.md`](docs/PURPOSE.md) | **Why the app exists** — acceptance philosophy, guardrails, anti-features |
| [`docs/CITATIONS.md`](docs/CITATIONS.md) | **Master provenance ledger** — every source, claim → citation → confidence |
| [`docs/DECISIONS.md`](docs/DECISIONS.md) | Why things are the way they are (decision log) |
| [`docs/ROADMAP.md`](docs/ROADMAP.md) | Planned features, guardrails, ideas beyond the baseline |
| [`docs/BUGS.md`](docs/BUGS.md) | 2026-12-09 audit — defects & improvements, filed as GitHub issues (frozen report) |
| [`docs/UX-AUDIT.md`](docs/UX-AUDIT.md) | 2026-12-10 UX/UI audit — findings filed as GitHub issues (frozen report) |
| [`docs/BUILD.md`](docs/BUILD.md) | Exact toolchain + build/release instructions |
| [`docs/RELEASE.md`](docs/RELEASE.md) | Step-by-step signed-release checklist |
| [`docs/STATE.md`](docs/STATE.md) | Current status, value alignment, known issues, changelog |
| [`docs/AGENTS.md`](docs/AGENTS.md) | Orientation guide for AI agents / new maintainers |
| [`docs/FDROID.md`](docs/FDROID.md) | F-Droid submission requirements + checklist |

## License

MIT — see [`LICENSE`](LICENSE).
