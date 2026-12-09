# Sleep Ledger

An open-source, offline, **zero-permission** sleep-debt and energy tracker for Android.

Sleep Ledger helps you understand two things about your sleep that most trackers ignore:
**how much sleep you owe yourself** (sleep debt) and **when your energy will peak and dip
today** (a circadian energy forecast). It is built on published sleep science, runs entirely
on your device, and asks for no permissions at all.

> **⚠ Status — the model is being reframed (planned, not yet shipped).** The v1.0 app implements a
> *sleep-debt* ledger + *Energy Potential*. We've locked a reframe toward **acceptance and
> physiology** — *"mirror, not scoreboard"* (no scores, streaks, or grades; **ranges, not
> targets**). Watch for **debt → homeostatic alertness** and **Energy % → energy index**, and a
> three-process (TPMA) model. The plan lives in [`docs/SCIENCE_PLAN.md`](docs/SCIENCE_PLAN.md) and
> [`docs/PURPOSE.md`](docs/PURPOSE.md); decisions **D-020–D-031 are locked**. The description below
> still reflects **v1.0**.

> **Clean-room & honest by design.** Sleep Ledger reimplements *public, documented* sleep
> science — sleep-debt accounting and the two-process model of alertness (Borbely). It is
> **not** a clone of any commercial app: no proprietary algorithms, no copied text, no
> network calls. Its numbers are a transparent, open model, so they will differ from other
> products. It is a guide to your patterns, **not a medical device**.

---

## Why this exists

Most sleep apps try to *stage* your sleep or hand you an opaque "sleep score." Sleep Ledger
takes a different, simpler, and more explainable angle:

- **Sleep debt** — the running total of sleep you've missed versus what you need, weighted
  toward recent nights.
- **Energy Potential** — a 0-100 forecast of your alertness across the day, combining your
  body clock, time awake, and sleep debt.

Every number is explained in-app (the **Learn** tab and inline "Why?" snippets), so you can
see the reasoning rather than trust a black box.

## Project values

These shape every decision — see [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) and
[`docs/DECISIONS.md`](docs/DECISIONS.md).

- **Offline & private by construction** — no network, no permissions, no silent backup.
- **Progressive disclosure** — simple by default; depth only when you ask for it.
- **Explainability** — no black-box numbers; every value has a formula and a plain-language why.
- **Data transportability** — your data is one readable JSON file you can export/import.
- **KISS & timelessness** — boring, obvious code; zero shipped third-party dependencies.
- **Research over assumption** — canonical sources, honestly labelled ([`docs/SCIENCE.md`](docs/SCIENCE.md)).

## Features

- **Manual sleep logging** — bedtime + wake time, with a date, and full **edit/delete**.
- **Personal sleep need** — estimated from your own history, or set manually.
- **Rolling, recency-weighted 14-night sleep debt.**
- **Energy Potential (0-100)** with an interactive **24-hour curve** — drag your thumb across
  it to read the value at any hour.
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

The pure `domain/` layer (`SleepMath`, `EnergyModel`, `SessionFactory`) is covered by JVM
unit tests under `app/src/test/`. Run them with `./gradlew :app:testDebugUnitTest`. The UI is
not yet covered — see [`docs/STATE.md`](docs/STATE.md).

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
| [`docs/SCIENCE.md`](docs/SCIENCE.md) | The **shipped v1.0** model, formulas, constants, sources, caveats |
| [`docs/SCIENCE_PLAN.md`](docs/SCIENCE_PLAN.md) | **Model reframe (TPMA):** homeostatic alertness, energy index, phases, honesty policy |
| [`docs/PURPOSE.md`](docs/PURPOSE.md) | **Why the app exists** — acceptance philosophy, guardrails, anti-features |
| [`docs/CITATIONS.md`](docs/CITATIONS.md) | **Master provenance ledger** — every source, claim → citation → confidence |
| [`docs/DECISIONS.md`](docs/DECISIONS.md) | Why things are the way they are (decision log) |
| [`docs/ROADMAP.md`](docs/ROADMAP.md) | Planned features, guardrails, ideas beyond the baseline |
| [`docs/BUILD.md`](docs/BUILD.md) | Exact toolchain + build/release instructions |
| [`docs/RELEASE.md`](docs/RELEASE.md) | Step-by-step signed-release checklist |
| [`docs/STATE.md`](docs/STATE.md) | Current status, value alignment, known issues, changelog |
| [`docs/AGENTS.md`](docs/AGENTS.md) | Orientation guide for AI agents / new maintainers |
| [`docs/FDROID.md`](docs/FDROID.md) | F-Droid submission requirements + checklist |

## License

MIT — see [`LICENSE`](LICENSE).
