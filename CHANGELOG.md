# Changelog

All notable changes to this project are documented here.
Format follows [Keep a Changelog](https://keepachangelog.com/); this project uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added
- JVM unit tests for the pure `domain/` layer (`SleepMath`, `EnergyModel`, `SessionFactory`),
  locking the behaviour documented in `docs/SCIENCE.md`. (D-016)
- A "Values & design principles" section in `docs/ARCHITECTURE.md` and a guardrail list in
  `docs/ROADMAP.md`, formalising progressive disclosure / minimalism. (D-015)
- A References section in `docs/SCIENCE.md` with canonical sources. (D-017)
- A "Value alignment" audit table in `docs/STATE.md` tracking project values vs. reality.
- Release signing wired to a git-ignored `keystore.properties` (template:
  `keystore.properties.example`); a missing file leaves the build **unsigned** instead of
  silently using the debug key. End-to-end release checklist in `docs/RELEASE.md`. (D-018)

### Changed
- **Privacy:** set `android:allowBackup="false"` and removed the cloud-backup rules XML.
  Sleep data is no longer eligible for Android Auto Backup; the README's "data only moves
  when you export it" claim is now literally true. (D-014)
- Test-only dependency (`junit`) added; it is not shipped in the APK, so the runtime
  third-party dependency count remains zero.

### Removed
- `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml` (dead once backup is off).

### Fixed
- `EnergyModel.dayCurve` no longer applies a homeostatic ("hours awake") penalty to hours
  **before** the day's wake time; early-morning hours now reflect only the circadian shape.
  Earlier docs described this behaviour but the code did not actually implement it — it does
  now, and a unit test guards it. (D-016)
- Test helper corrected so an early-morning bedtime (e.g. 01:00) is dated on the same morning
  as the wake time, not the previous day.

## [1.0] - 2026-12-08 (unreleased)

### Added
- Initial implementation: manual sleep logging, personal sleep need, recency-weighted
  14-night sleep debt, two-process energy curve (0–100), melatonin window, recommended
  bedtime, and caffeine cutoff.
- Interactive (thumb-scrub) 24-hour energy chart.
- Edit/delete for logged nights; dates shown in history.
- Learn tab and inline "Why?" science snippets.
- JSON export/import via the Storage Access Framework; erase-all.
- Offline, zero-permission design (`aapt2 dump permissions` -> empty).

### Fixed
- Removed `material-icons-extended` usage (emoji/text instead) to preserve zero-dependency build.
- `compileSdk 37.2` (AGP 9 split-version DSL) to satisfy Compose BOM 2026.12.00.
