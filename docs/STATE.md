# Project State

**Last updated:** 2026-12-09
**Version:** 1.01 (versionCode 2) — **signed release built & verified** (2026-12-09); tagged `v1.01` and pushed to `origin`.

This is the "where are we right now" file. Update it whenever you finish a meaningful chunk
of work. New agents: read this second, after [`AGENTS.md`](AGENTS.md).

---

## Status summary

| Area | State |
|---|---|
| Core sleep math (need, debt, melatonin) | Done, documented, **unit-tested** |
| Energy model + interactive curve | Done, documented, **unit-tested** |
| Science framing & model | **v2 core shipped** — TPMA **`A = S + C`**; debt→**homeostatic alertness**, energy%→**energy index**, need→**range**. Shipped in [`SCIENCE.md`](SCIENCE.md) (D-020–D-038) |
| **Honesty UI (confidence, nuances)** | **Shipped (Phase 3)** — confidence tags + `NuanceNote` on Today; peak as an approximate window; caffeine spread; circadian copy corrected to the shipped model (D-021) |
| **Gap handling (un-logged nights)** | **Shipped (Phase 5)** — wake gaps beyond 20 h are capped so S is carried, and the reading is flagged **estimated** (derived, not stored) (D-038) |
| Purpose & philosophy | **Plan written** — acceptance reframe (mirror, not scoreboard); guardrails + anti-features. See [`PURPOSE.md`](PURPOSE.md) (D-024–D-027) |
| Logging (add / **edit** / delete, with date) | Done |
| History (grouped by date, edit/delete) | Done |
| Learn tab + inline "Why?" snippets | Done |
| Settings (need, target wake, export/import, erase) | Done |
| Persistence (JSON, local-only) | Done |
| Zero permissions / offline | Done, verified via `apkanalyzer manifest print` (no INTERNET; only a self-scoped AndroidX receiver perm) |
| No silent backup (`allowBackup="false"`) | Done |
| **Debug build** | **Verified working** — assembles clean; user-installed earlier |
| **Unit tests** | **Passing** — 47 JVM tests (SleepMath 11, EnergyModel 14, Homeostat 7, SafetyContent 6, HonestyContent 4, SessionFactory 5) |
| **Release build (signed)** | **Built & verified** — `app-release.apk` (1.4 MB), v2-signed (D-018); cert SHA-256 `85da1fc6…a069e0` |
| **CI** | **GitHub Actions — green** — debug APK + 47 JVM tests + offline-posture check on push/PR (D-019) |
| F-Droid | Not started — see [`FDROID.md`](FDROID.md) |
| GitHub repo | **Live** — `github.com/gh-mmq37/sleep-ledger` |

## Next task

**Phases −1, 0.5a, 0.5b, 1+2, 3, 4, 5 have shipped** (PRs #1–#7; hygiene pass in review). TPM constants
confirmed (**D-033**); the Today surface de-scored (**D-034**, 0.5b); the **TPMA core** implemented —
debt→**homeostatic alertness**, energy%→**energy index**, need→**range**, model **`A = S + C`**
(**D-036** drops Process W as unvalidated and wrong-signed on an alertness scale; **D-037** drops the
12 h harmonic — C is a plain 24 h cosine). **The plan is fully folded:** `SCIENCE.md` documents the
shipped model; `SCIENCE_PLAN.md` has been **merged in and deleted** (docs hygiene).

**All planned phases have shipped.** Phase 3 shipped confidence tags + `NuanceNote` (D-021);
Phase 4 added the 3-way **chronotype** (±1 h, D-022); Phase 5 handles un-logged gaps by
capping the wake decay and flagging an **estimated** reading (D-038); **Phase H** (this pass)
refreshed the orientation docs and added a doc-map + precedence block to
[`AGENTS.md`](AGENTS.md). The transient `scratch/` draft is gone. Decisions **D-020–D-038 are
locked.** No model phases remain — future work is the menu in [`ROADMAP.md`](ROADMAP.md).

---

## Value alignment (audit of project values vs. reality)

Stated values (full text in [`ARCHITECTURE.md`](ARCHITECTURE.md) → "Values & design principles").
This table records how reality measures up and what remains.

| Value | Alignment | Remaining work |
|---|---|---|
| Offline & private by construction | **Strong** | None. Verified zero-permission + no network + no backup. |
| Progressive disclosure / minimalism | **Good, now explicit** | Principle recorded (D-015); watch for feature creep. |
| Explainability | **Strong** | Formulas + in-app text exist; keep them in sync. |
| Data transportability | **Good** | JSON export/import works. Gaps: import **replaces** (no merge); **no CSV**; only schema v1 exercised. |
| KISS / timelessness | **Good** | Tests guard the model, and CI runs them on every push/PR (D-019). |
| Zero shipped third-party deps | **Strong** | JUnit is test-only and does not ship. |
| Research over assumption | **Improving** | Load-bearing citations **live-verified** (2026-12-09); the audit found the app cited a *regulation* model (two-process) to justify an *alertness* output — corrected by the science plan, which adopts the three-process model (D-020–D-023). Implementation pending. |

## What works today (user-verified)

The maintainer built the debug APK, installed it, and confirmed it runs: logging a night,
editing a logged night, the interactive energy curve, the Learn tab, and export/import.

## Known issues / gaps (labelled to fix or improve)

Do **not** silently fix these without reading the linked decision. Listed honestly.

- **[to improve] Import has no merge.** Import *replaces* all state (D-008). A merge/append
  option is future work.
- **[to improve] No CSV export.** JSON only today; CSV is a roadmap item.
- **[to improve] UI is untested.** Only `domain/` has unit tests, not Compose screens.
- **[done] CI added** (2026-12-09). GitHub Actions builds the debug APK, runs the 43 JVM tests,
  and asserts the offline posture (no `INTERNET`, `allowBackup="false"`) on the built artifact.
  Dependency-light and secret-free. (D-019)
- **[to improve] Two build warnings.** `JsonStore.kt:18` unused `runCatching` result;
  `SettingsScreen.kt:90` deprecated Material 3 `Slider(value:…)` overload — migrate to the
  `SliderState` variant. Non-blocking; surfaced by `:app:assembleRelease`.
- **[done] Release keystore created** (2026-12-08). `release.keystore` + `keystore.properties`
  exist locally and are git-ignored. **Back them up off-device** — irreplaceable for future
  updates to the same `applicationId`. See [`RELEASE.md`](RELEASE.md).
- **[partly done] Research now live-verified (2026-12-09).** Load-bearing citations in
  `SCIENCE.md` were confirmed against live sources; some page ranges still need pinning, and the
  app-invented constants (0.9 recency decay, 14-night window) must be tagged "design choice, not
  literature." See [`CITATIONS.md`](CITATIONS.md). (D-017)
- **[known] Model simplifications.** Naps are stored but not modelled; the day curve assumes you
  stay awake. The fixed circadian template is superseded by the **chronotype** setting (D-022);
  un-logged nights are handled by capping the wake decay + an **estimated** flag (D-038). The TPMA
  core is specified in [`SCIENCE.md`](SCIENCE.md) (D-020–D-023). See also its **known simplifications & caveats**.

## Environment notes (the machine this was built on)

- Debian 12 (proot), arm64, 6 cores, ~3.4 GB RAM.
- JDK 17; Android SDK at `~/android-sdk`; Gradle 9.9.3 at `/opt/gradle/gradle-9.9.3`.
- `gradle.properties` is tuned for low memory (no daemon, `-Xmx1024m`, in-process Kotlin).

---

## Changelog

### 1.01 release — 2026-12-09
- Cut **1.01 (versionCode 2)**: the full post-1.0 reframe now ships — TPMA `A = S + C` (D-036, D-037),
  the honesty UI (D-021), chronotype (D-022), gap handling (D-038), and the docs-hygiene pass
  (D-020–D-038 docs). Signed with the **same keystore** as 1.0; `versionCode` bumped **1 → 2**.

### Phase H — docs hygiene — 2026-12-09
- **`AGENTS.md` was materially stale** (it still said the model was "planned, not yet implemented"
  and locked "D-020–D-031"). Rewrote the status section to the **shipped** reframe; fixed the mental
  model, the "easy to get wrong" S bullet, and the "where to look" table. Added a **documentation
  map & precedence block** (which doc wins on conflict) + a de-duplication rule. **Provenance** is
  single-sourced in `CITATIONS.md` and linked, not restated.
- Refreshed **`README.md`** (test count **36 → 47**; status through Phase 5),
  **`ROADMAP.md`** (header + chronotype item + recently-completed), and the **`SCIENCE.md`** banner.
- **De-duplicated provenance:** the three repeated bibliographies (`SCIENCE.md` §References,
  `SCIENCE_PLAN.md` §12, `PURPOSE.md` §8) and `PURPOSE.md` §6.4's verification log now **link to
  [`CITATIONS.md`](CITATIONS.md)** (the single source) — ~107 lines of restated references removed.
  No verbatim duplicate lines remain across the docs.
- **Folded `SCIENCE_PLAN.md` into `SCIENCE.md`.** With every planned phase shipped: the plan's
  **constants table + verbatim equation extract** moved into `SCIENCE.md` (§ "Model constants &
  equations"), its **values scorecard** into `PURPOSE.md` §4.3, and the file was **deleted** — all
  references rewired.
- **Value echoes collapsed:** the **no-scoreboard** rule is single-sourced to
  [`PURPOSE.md`](PURPOSE.md) §4 (guardrails G1–G10). `AGENTS.md`'s status bullet (which duplicated
  its own ground rule 9) and `README.md`'s values intro now **link** the canonical list instead of
  restating it.

### Phase 5 — gap handling (un-logged nights) — 2026-12-09
- `Homeostat.snapshotAt` treats a wake period longer than **`MAX_RELIABLE_WAKE_HOURS` (20 h, design)**
  as an un-logged gap: **S is carried at the cap** rather than decaying toward the floor, and
  `Snapshot` gains an **`estimated`** flag. Removes the silent-low bias that made a forgotten log
  read as exhaustion. New `EnergyModel.Reading(index, band, estimated)` + `readingAt()` (with
  `indexAt()` delegating); `NuanceNote("estimated_readout")`; Today shows an "Estimated" line when
  set. **No stored state** (D-035 preserved). Tests 43 → 47 (Homeostat +2, EnergyModel +2). (D-038)

### Phase 4 — chronotype (phase-shifted circadian) — 2026-12-09
- New coarse 3-way `Chronotype` (Early / Intermediate / Late) in `EnergyModel.kt` that phase-shifts
  the circadian acrophase C by **±1 h** (≈2 h between extremes — Mongrain et al. 2004; exact value a
  design choice, **D-022**). Threaded through `EnergyModel` via an acrophase offset with
  `INTERMEDIATE` defaults, so existing call sites/tests were unchanged. Persisted in
  `AppSettings`/`JsonStore` as an additive field (**schema stays v1**). New Settings card with a
  3-way toggle + the existing `NuanceNote("chronotype")`. Tests 40 → 43 (3 new shift-math tests).
  Housekeeping: the transient `scratch/` draft was removed.

### Phase 3 — honesty UI (confidence + nuance notes) — 2026-12-09
- New pure `Honesty` layer in `ScienceContent.kt`: `Confidence` tags (timing high, alertness
  medium, need low) and `NuanceNote`s for contested terms (energy index, peak, sleep need,
  chronotype). New `ConfidenceTag` / `NuanceNote` composables; wired into Today. Peak is now an
  approximate window; caffeine shows its real spread. The circadian Learn copy was corrected
  (no "late-morning peak"/"second wind"; the post-lunch dip is stated as *not* modelled).
  Tests 36 → 40 (new `HonestyContentTest`). (D-021)

### Doc merge — `SCIENCE.md` now documents the shipped model — 2026-12-09
- **`SCIENCE.md` rewritten** to describe the shipped TPMA core (**`A = S + C`**): homeostatic
  alertness (S, recomputed from history), circadian (C, plain 24 h cosine), the energy index +
  bands, and the retired terms (debt ledger, Process W, 12 h harmonic). The `SCIENCE_PLAN` →
  `SCIENCE.md` merge is **complete**; `SCIENCE_PLAN.md` was later **folded in and deleted**
  (docs hygiene).

### Phase 0 — safety & transparency shipped — 2026-12-09
- Non-diagnostic **disclaimer** + **CBT-I signpost**, single-sourced in `ScienceContent.kt`
  (`Safety` object); shown in Settings → About, on Learn, and as a short line on Today.
- New Learn topic *"When sleep problems persist"*; new JVM test `SafetyContentTest` (key phrases +
  no scoreboard words). **Provenance table** added to `SCIENCE.md`. (D-026, D-032)
- No new permissions/deps; `domain/` stays pure; **no model changes** (still v1.0 debt/2-process).

### Documentation alignment pass — 2026-12-09
- Audited every doc for stale framing. Aligned `SCIENCE.md` (shipped-v1.0 banner → the shipped model),
  `README.md` (added plan/purpose/ledger to the doc table), `ROADMAP.md` (score→range, debt→pressure,
  cut the "debt repayment planner", chronotype → Phase 4), `CONTRIBUTING.md` (provenance +
  no-scoreboard ground rules). `ARCHITECTURE/BUILD/RELEASE/FDROID` were already clean. (D-031)

### Citation verification pass 2 + provenance ledger — 2026-12-09
- New **`docs/CITATIONS.md`**: master ledger (claim → source → verified → confidence). (D-030)
- Fixed: recovery review is **Guzzetti & Banks 2023** (Sleep Adv 4:zpac044), was "2022";
  "PMC12038347" → **Schyvens et al. 2025**; vague "Burgess 2019" → **Lewy & Sack 1989** +
  **Burgess & Eastman 2005**; pinned "circadian alertness" → **Åkerstedt & Folkard 1995** +
  **Monk 2005**; Kabat-Zinn edition **2013**; ACT-I **El Rafihi-Ferreira 2023** + **Barroso 2026**.
- Removed stale U-phase reference in chronotype section (D-029). Named a **verification pass**,
  not PRISMA. Open items tagged `[verify]` in the ledger.
- ✅ **Stragglers closed:** Barroso 2026 = *JCSM* 22:132 (via Springer, DOI confirmed);
  Carney 2012 = *Sleep* 35(2):287–302; chronotype offset → **Mongrain et al. 2004** (≈2 h).

### Resolved: Ultradian (U) process retired — 2026-12-09 (updated)
- U retired as a separate process (Monk 2005; Ingre 2014: standalone U drops out under
  chronotype-adjusted C). *(D-029)*
- **Update (D-037):** folding the dip into C as a 12 h harmonic was itself **dropped** — Ingre
  questioned the 12 h component and the reused acrophase mis-timed the dip. C is now a plain
  24 h cosine; model is **A = S + C** and the post-lunch dip is **not separately modelled**.

### Citation verification pass — 2026-12-09
- Re-verified every load-bearing citation against primary records (PubMed/PMC/publisher).
- **Corrected:** Etkin 2016 → 42(6):967–984; Fjell & Walhovd 2024 → 8(3):422–430.
- **Fixed misattribution:** DLMO-marker paper is **Lewy & Sack 1989**, not Burgess & Eastman 2005.
- **Added:** Jahrami 2024 (orthosomnia prevalence ≈3–8.6%); Ingre 2014 (TPMA validation —
  also reopens the 12 h **U** component). Verification log in `PURPOSE.md` §6.4. (D-028)

### Purpose & philosophy reframe (acceptance) — 2026-12-09
- **New doc [`PURPOSE.md`](PURPOSE.md).** Fixes *what problem we are solving*, the philosophy
  (presence, letting go, acceptance), the guardrails, the anti-features, and the evidence base.
- **Reframe: mirror, not scoreboard.** Research review found the app's real risk is the *frame*
  (orthosomnia; sleep effort; measurement undermines motivation), not the model. Added value 8
  (acceptance over optimisation) + guardrails G1–G10. (D-024)
- **Revised problem statement & north star** — *"curiosity, not control"*; defaults audit so
  first-run implies no "fail." (D-025)
- **Safety:** non-diagnostic disclaimer + CBT-I signpost. (D-026)
- **Transparency:** provenance discipline (claim → source → confidence); tag invented constants. (D-027)
- **Docs updated in lockstep:** `SCIENCE_PLAN.md` (§0 stance, §3.1 defaults, refs),
  `ARCHITECTURE.md` (value 8), `DECISIONS.md` (D-024–D-027).

### Science plan (reframe + three-process model) — 2026-12-09
- **Premise fix.** Audit found the app cited a sleep-*regulation* model (Borbély two-process) to
  justify an *alertness* output, and presented "sleep need" as a knowable target and "sleep
  debt" as owed hours — neither supported by the literature. Reframe: accounting → physiology.
- **Adopted the three-process model (TPMA):** Processes S (homeostatic) and C (circadian, 24 h cosine); alertness = S + C. Debt ledger removed. **W (sleep inertia) dropped — D-036; S
  renamed to a homeostatic *alertness level* (not "sleep pressure").**
- **TPMA constants pulled from the primary source** (Åkerstedt, Folkard & Portin 2004,
  *Aviat Space Environ Med* 75(3 Suppl):A75–A83) — see `SCIENCE.md` (constants appendix). Machine-extracted;
  re-verify signs/subscripts against the printed table before coding.
- **Decisions logged:** D-020 (reframe + TPMA), D-021 (honest uncertainty: bands + confidence),
  D-022 (chronotype toggle), D-023 (sleep inertia shown contextually).
- **New doc:** `SCIENCE_PLAN.md` (since folded into `SCIENCE.md`) — premise fix, TPMA spec, concept map,
  nuance policy, implementation phases, values scorecard, references.
- **Committed & pushed:** `a41ffda` on `main`.

### CI & docs sync — 2026-12-09
- **CI added:** `.github/workflows/ci.yml` — on push to `main` and on pull requests, GitHub
  Actions builds the debug APK, runs the 25 JVM unit tests, and verifies the offline posture
  on the built artifact (fails if `INTERNET` appears or `allowBackup` is not `false`).
  No signing secret required. (D-019)
- **CI verified green:** the first run exposed a bug — `setup-android`'s `packages` input
  must be **space-separated on one line** (a YAML block scalar `|` injected newlines and
  collapsed the list into one invalid argument, failing "Set up Android SDK"). Fixed in
  `ci.yml`; run #2 passed end-to-end (build + 25 tests + offline-posture check).
- **Docs synced to reality:** STATE (tag pushed, not pending; CI now present) and FDROID
  (signing wired; `allowBackup=false`) and ROADMAP (CI + release signing moved to completed).

### 1.0 (signed release built) — 2026-12-08
- **Signed release built & verified:** `:app:clean :app:testDebugUnitTest :app:assembleRelease`
  → BUILD SUCCESSFUL (9m44s). `app-release.apk` (1.4 MB) v2-signed, `versionCode=1`,
  `versionName=1.0`, `allowBackup="false"`, no `INTERNET`. Cert SHA-256 `85da1fc6…a069e0`.
  See [`RELEASE.md`](RELEASE.md) → Release history.

### Unreleased (values-alignment pass)
- **Release signing wired** to a git-ignored `keystore.properties`; missing file → unsigned
  build (fails safe, no debug-key fallback). Release checklist in `docs/RELEASE.md`. (D-018)
- **Verified 2026-12-08:** `./gradlew :app:testDebugUnitTest` → **BUILD SUCCESSFUL**, 25/25
  tests pass; `:app:assembleDebug` builds clean.
- **Fixed:** `EnergyModel.dayCurve` now genuinely removes the pre-wake homeostatic penalty
  (docs previously claimed this; the code did not implement it). Guarded by a test.
- **Fixed:** test helper dated early-morning bedtimes on the wrong day.
- **Privacy fix:** `allowBackup="false"`; removed cloud-backup XML. Data is never silently
  uploaded; README claim now literally true. (D-014)
- **Tests:** JVM unit tests for `SleepMath`, `EnergyModel`, `SessionFactory` (JUnit 4,
  test-only). (D-016)
- **Principles:** progressive disclosure / minimalism formalised; guardrail list added to
  ROADMAP. (D-015)
- **Docs:** "Values & design principles" in ARCHITECTURE; References in SCIENCE; value-alignment
  table here; README/CONTRIBUTING refreshed. (D-017)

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
