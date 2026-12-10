# Changelog

All notable changes to this project are documented here.
Format follows [Keep a Changelog](https://keepachangelog.com/); this project uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.01] - 2026-12-09

### Added

- **Gap handling (Phase 5).** Un-logged nights no longer silently vanish: a wake gap longer than
  **20 h** is treated as implausible, so the homeostatic level **S is carried at that cap** (not
  decayed toward the floor) and the reading is flagged **estimated** on Today. Removes the bias that
  made a forgotten log look like exhaustion. Derived flag only — no stored state. (D-038)
- **Chronotype (Phase 4).** A coarse 3-way **Early / Intermediate / Late** body-clock setting that
  **phase-shifts the circadian acrophase by ±1 h** (≈2 h between extremes; Mongrain et al. 2004 —
  exact value a design choice). Additive to the stored schema (stays v1). Settings gets a 3-way
  toggle plus the existing `NuanceNote("chronotype")` caveat. 3 new shift-math tests. (D-022)
- **Honesty UI (Phase 3).** Visible **confidence tags** (timing *high*, alertness *medium*,
  personal need *low*) and a reusable **`NuanceNote`** component — a tappable definition +
  limitation for contested terms ("energy index", "peak", "sleep need", "chronotype") —
  single-sourced in `ScienceContent.kt` (`Honesty` object) and shown on Today. Peak time is now
  an **approximate window**, and the caffeine cutoff carries its **real spread** (~5–6 h mean;
  1.5–9.5 h). (D-021)
- **Safety & transparency (Phase 0).** A non-diagnostic disclaimer + a **CBT-I signpost**,
  single-sourced in `ScienceContent.kt` (`Safety` object) and shown in Settings → About, on the
  Learn screen, and as a short line on Today; a new *"When sleep problems persist"* Learn topic;
  and a **provenance table** in `SCIENCE.md`. No new permissions/deps; no model changes.
  (D-026, D-032)
- **CI:** a GitHub Actions workflow (`.github/workflows/ci.yml`) that builds the debug APK,
  runs the 25 JVM unit tests, and verifies the offline posture on the built artifact (no
  `INTERNET`; `allowBackup="false"`). Dependency-light and secret-free, so forks and pull
  requests run it unchanged. (D-019)
- **Docs:** `docs/PURPOSE.md` — purpose, philosophy (acceptance/presence/letting go), guardrails,
  anti-features, and the evidence base (studies + confidence + caveats). (D-024–D-027)

### Changed

- **Docs hygiene (Phase H).** `AGENTS.md` was materially stale (it still claimed the model was
  "planned, not yet implemented" and locked "D-020–D-031"); it now reflects the shipped model and
  carries a **documentation map + precedence block** (which doc wins on conflict). Refreshed
  `README.md` (test count **36 → 47**; status through Phase 5), `ROADMAP.md`, and the `SCIENCE.md`
  banner. Provenance stays single-sourced in `CITATIONS.md`; a **de-dup pass** collapsed the
  repeated bibliographies in `SCIENCE.md`, `SCIENCE_PLAN.md`, and `PURPOSE.md` to links to the
  ledger.
- **Folded `SCIENCE_PLAN.md` into `SCIENCE.md`.** With every phase shipped, the plan's constants
  table + verbatim equation extract moved into `SCIENCE.md`, its values scorecard into `PURPOSE.md`
  §4.3, and the file was **removed**; all references rewired.
- **Value echoes collapsed.** The **no-scoreboard** rule is single-sourced to
  `PURPOSE.md` §4 (guardrails G1–G10): `AGENTS.md`'s status bullet (which duplicated its own ground
  rule 9) and `README.md`'s values intro now **link** the canonical list instead of restating it,
  and rule 9 points at the same canonical list.
- **Fixed the circadian Learn copy.** The topics no longer claim a "late-morning peak" / "second
  wind" (the shipped C peaks mid-afternoon, D-037) or present the post-lunch dip as modelled.
- **Citation verification pass 2.** New `docs/CITATIONS.md` provenance ledger; fixed the
  recovery-sleep review to **Guzzetti & Banks (2023)**, named the wrist-worn validation study,
  removed the vague "Burgess 2019" entry, and pinned several `[verify]` items. All outstanding
  `[verify]` items now closed (Barroso 2026, Carney 2012, chronotype offset). (D-030)
- **Synced the entry docs to the reframe.** `docs/AGENTS.md` now lists the plan docs in its
  read order, states that **D-020–D-030 are locked**, and warns that v1.0 still ships the old
  debt model; `README.md` carries a "being reframed" status banner. (D-030)
- **Entry-doc alignment audit.** Added a **"Next task"** section to `docs/STATE.md` (which
  `AGENTS.md` already promised it had); `AGENTS.md` gained a **"no scoreboard" ground rule**
  (safety, D-024–D-026), a planned-domain annotation, and a CITATIONS.md pointer. (D-030)
- **Retired the separate Ultradian (U) process.** U is not modelled as a standalone oscillator.
  (D-029 — see the harmonic note below.)
- **Homeostatic alertness; dropped Process W (D-036).** Process S is described as a **homeostatic
  alertness level** (high after sleep, easing while awake) — not "sleep pressure." Process **W
  (sleep inertia) is dropped**: Ingre 2014 could not validate it, and it is wrong-signed on an
  alertness scale. Model is **A = S + C**; added a shape test (alertness must not peak at waking).
- **Dropped the 12 h harmonic (D-037).** C is a plain **24 h cosine** — Ingre 2014 found the 12 h
  ultradian term only patched default-C misfit and "questioned the validity of a 12 h-ultradian
  component." The post-lunch dip is no longer separately modelled; the Today line shows "Peak near
  <time>" only.
- **Reframed the product around acceptance** — a mirror, not a scoreboard. New value 8 +
  guardrails G1–G10 (no scores/streaks/grades/social comparison; ranges not targets). (D-024)
- **Revised problem statement & north star** to *"curiosity, not control"*; defaults audit so the
  first-run experience implies no "fail." (D-025)
- **`SCIENCE_PLAN.md`** gained §0 (mirror-not-scoreboard stance, revised north star, safety) and
  §3.1 (defaults audit), and now defers to `PURPOSE.md` on framing. (D-020–D-027)
- **Full documentation alignment pass.** Gave `SCIENCE.md` a "shipped v1.0" banner pointing to
  `SCIENCE_PLAN.md`; added the plan/purpose/ledger docs to the README table; **re-baselined
  `ROADMAP.md`** (score→range, debt→pressure, cut the "debt repayment planner", chronotype now
  Phase 4) and added provenance + no-scoreboard rules to `CONTRIBUTING.md`. (D-031)

### Fixed

- **Citations verified and corrected** against primary sources: Etkin 2016 pages (967–984),
  Fjell & Walhovd 2024 (8(3):422–430), and the DLMO-marker misattribution (now Lewy & Sack 1989).
  Added Jahrami 2024 + Ingre 2014. Verification log in `docs/PURPOSE.md` §6.4. (D-028)
- CI: `android-actions/setup-android`'s `packages` input is now space-separated on a single
  line. A YAML block scalar (`|`) had injected newlines, collapsing the three SDK packages
  into one invalid argument and failing the "Set up Android SDK" step.

## [1.0] - 2026-12-08

First signed release.

### Added
- Manual sleep logging; personal sleep need; recency-weighted 14-night sleep debt;
  two-process energy curve (0-100); melatonin window; recommended bedtime; caffeine cutoff.
- Interactive (thumb-scrub) 24-hour energy chart.
- Edit/delete for logged nights; dates shown in history.
- Learn tab and inline "Why?" science snippets.
- JSON export/import via the Storage Access Framework; erase-all.
- Offline, zero-permission design (no `INTERNET`; manifest permission list empty).
- JVM unit tests for the pure `domain/` layer (`SleepMath`, `EnergyModel`, `SessionFactory`),
  locking the behaviour documented in `docs/SCIENCE.md`. (D-016)
- A "Values & design principles" section in `docs/ARCHITECTURE.md` and a guardrail list in
  `docs/ROADMAP.md`, formalising progressive disclosure / minimalism. (D-015)
- A References section in `docs/SCIENCE.md` with canonical sources. (D-017)
- A "Value alignment" audit table in `docs/STATE.md`.
- Release signing wired to a git-ignored `keystore.properties` (template:
  `keystore.properties.example`); a missing file leaves the build **unsigned** instead of
  silently using the debug key. Release checklist in `docs/RELEASE.md`. (D-018)

### Changed
- **Privacy:** set `android:allowBackup="false"` and removed the cloud-backup rules XML.
  Sleep data is no longer eligible for Android Auto Backup; the README's "data only moves
  when you export it" claim is now literally true. (D-014)
- Test-only dependency (`junit`) added; it is not shipped in the APK, so the runtime
  third-party dependency count remains zero.
- Removed `material-icons-extended` usage (emoji/text instead) to preserve zero-dependency build.
- `compileSdk 37.2` (AGP 9 split-version DSL) to satisfy Compose BOM 2026.12.00.

### Removed
- `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml` (dead once backup is off).

### Fixed
- `EnergyModel.dayCurve` no longer applies a homeostatic ("hours awake") penalty to hours
  **before** the day's wake time; early-morning hours now reflect only the circadian shape.
  Earlier docs described this behaviour but the code did not implement it - it does now,
  and a unit test guards it. (D-016)
- Test helper corrected so an early-morning bedtime (e.g. 01:00) is dated on the same morning
  as the wake time, not the previous day.
