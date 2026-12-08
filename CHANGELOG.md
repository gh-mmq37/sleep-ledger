# Changelog

All notable changes to Sleep Ledger are documented here.
Format loosely follows [Keep a Changelog](https://keepachangelog.com/); the project uses
semantic-ish versioning.

## [Unreleased]

### Added
- Nothing yet.

## [1.0] - 2026-12-08
Initial pre-release. Not yet published to any store.

### Added
- Manual sleep logging: bedtime + wake time, anchored to a chosen night (date).
- **Edit and delete** for any logged night.
- Personalized **sleep need** (75th-percentile estimate from up to 30 nights; manual override).
- Recency-weighted **14-night sleep debt** with status labels.
- **Energy Potential (0-100)** using a simplified two-process model (Process S + Process C).
- Interactive **24-hour energy curve** — drag to read the value at any hour.
- **Melatonin window** (DLMO proxy), **recommended bedtime**, and **caffeine cutoff**.
- **Learn** tab (expandable science topics) and inline **"Why?"** snippets.
- **History** grouped by date.
- **Settings**: sleep need, target wake, JSON **export/import** (SAF), **erase all**.
- Local-only JSON persistence in app-private storage. **No permissions, no network.**

### Fixed
- Energy curve no longer applies a homeostatic penalty to hours before the day's wake time.
- Removed reliance on `material-icons-extended` (uses emoji/text) to keep the dependency
  count at AndroidX + Compose only.
- Switched to `compileSdk 37` + `compileSdkMinor 2` (AGP 9 split-version DSL) so Compose BOM
  2026.12.00 builds cleanly.

### Notes
- Debug build only; release signing is not yet configured.
- No unit tests yet.
