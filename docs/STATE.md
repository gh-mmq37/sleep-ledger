# Project State

**Last updated:** 2026-12-08
**Version:** 1.0 (versionCode 1) — pre-release, not yet published.

This is the "where are we right now" file. Update it whenever you finish a meaningful chunk
of work. New agents: read this second, after [`AGENTS.md`](AGENTS.md).

---

## Status summary

| Area | State |
|---|---|
| Core sleep math (need, debt, melatonin) | Done, documented, **untested** |
| Energy model + interactive curve | Done, documented, **untested** |
| Logging (add / **edit** / delete, with date) | Done |
| History (grouped by date, edit/delete) | Done |
| Learn tab + inline "Why?" snippets | Done |
| Settings (need, target wake, export/import, erase) | Done |
| Persistence (JSON, local-only) | Done |
| Zero permissions / offline | Done, verified via `aapt2 dump permissions` (empty) |
| **Debug build** | **Verified working** (user installed and tested) |
| **Release build (signed)** | **Not done** — no signing config yet |
| **Unit tests** | **None** |
| **CI** | **None** |
| F-Droid | Not started — see [`FDROID.md`](FDROID.md) |
| GitHub repo | Not yet created |

## What works today (user-verified)

The maintainer built the debug APK, installed it, and confirmed it runs. Confirmed working:
logging a night, editing a logged night, the interactive energy curve, the Learn tab, and
export/import.

## Known issues / caveats

- **No tests.** The `domain/` layer is pure and testable but has zero coverage.
- **Release build unsigned.** `assembleRelease` will produce an unsigned APK; signing is not
  wired up. See [`BUILD.md`](BUILD.md#release-signing).
- **Gradle wrapper is committed** (`./gradlew`, Gradle 9.9.3). It downloads the distribution on first use.
- **Model simplifications.** See the caveats list in [`SCIENCE.md`](SCIENCE.md). Notably: fixed
  circadian template (no chronotype personalization), naps stored but not modeled, gaps in
  logging are skipped rather than imputed.
- **Stray files** in the working tree that should be cleaned/ignored: `build.log`,
  `app/build.gradle.kts.bak`.

## Environment notes (the machine this was built on)

- Debian 12 (proot), arm64, 6 cores, ~3.4 GB RAM.
- JDK 17; Android SDK at `~/android-sdk`; Gradle 9.9.3 at `/opt/gradle/gradle-9.9.3`.
- `gradle.properties` is tuned for low memory (no daemon, `-Xmx1024m`, in-process Kotlin).

---

## Changelog

### 1.0 — 2026-12-08 (unreleased)
- Initial implementation: logging, sleep need, recency-weighted 14-night debt, two-process
  energy curve, melatonin window, recommended bedtime, caffeine cutoff.
- Interactive (thumb-scrub) energy chart.
- Edit/delete for logged nights; dates in history.
- Learn tab and inline "Why?" science snippets.
- JSON export/import via SAF; erase-all.
- Fixed: `dayCurve` no longer applies a homeostatic penalty to hours before waking.
- Fixed: removed `material-icons-extended` usage (emoji/text instead) to keep zero deps.
- Fixed: `compileSdk 37.2` (AGP 9 split-version DSL) to satisfy Compose BOM 2026.12.00.
