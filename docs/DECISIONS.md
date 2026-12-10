# Decision Log (ADR-lite)

Short, dated records of *why* the project is the way it is. New decisions should be appended
here. Format: **Context -> Decision -> Consequences**.

> **Note on `SCIENCE_PLAN.md` references below.** That plan was **folded into `SCIENCE.md`** during
> the docs-hygiene pass; section references to it in these entries are **historical** (the plan as
> it existed at the time). The shipped model is `SCIENCE.md`.

---

## D-001: Clean-room reimplementation of public sleep science
**Context.** The project began as an open-source take on a commercial sleep app (RISE).
**Decision.** Reimplement only *public, documented* science — sleep-debt accounting and the
two-process model (Borbely). No proprietary algorithms, no copied text, no name/branding reuse.
**Consequences.** Numbers will differ from commercial apps (by design). All formulas are
documented in [`SCIENCE.md`](SCIENCE.md). Trademark-safe naming ("Sleep Ledger").

## D-002: Kotlin + Jetpack Compose, single Gradle module
**Context.** Small app, one developer/agent at a time, limited build resources.
**Decision.** One `:app` module, Compose for all UI, no multi-module split.
**Consequences.** Fast to navigate and build; no module-boundary enforcement (discipline is by
convention, documented in [`ARCHITECTURE.md`](ARCHITECTURE.md)).

## D-003: Zero third-party dependencies
**Context.** Supply-chain simplicity and F-Droid friendliness.
**Decision.** Only AndroidX + Compose (via the Compose BOM). No OkHttp, no Room, no DI, no
image loaders, no analytics.
**Consequences.** Tiny APK, trivial audit, easy F-Droid inclusion. Some conveniences must be
hand-rolled (e.g. JSON via `org.json`).

## D-004: No permissions, fully offline
**Context.** Sleep data is sensitive; trust is the product.
**Decision.** Declare **no** `<uses-permission>`, including `INTERNET`. No network code exists.
**Consequences.** The app cannot phone home even if compromised. Export/import must use the
system file picker (SAF) rather than direct storage access. Verify with
`aapt2 dump permissions <apk>` -> empty.

## D-005: JSON file store instead of SQLite/Room
**Context.** Data volume is tiny (a few rows per day); queries are trivial.
**Decision.** Serialize the whole `AppState` to `filesDir/sleep_ledger.json` with `org.json`.
**Consequences.** Dead-simple, human-readable, exportable as-is. Not suitable for large data
or partial updates; a `version` field exists for future migration. Revisit if Health Connect
import lands (D-011).

## D-006: No ViewModel, no DI — the repository is the state holder
**Context.** Single-screen-scoped state; DI frameworks add ceremony for little gain here.
**Decision.** `SleepRepository` (a singleton) holds `var state by mutableStateOf(...)` and
writes through to disk on every mutation. Screens read `repo.state` directly.
**Consequences.** Minimal boilerplate; Compose recomposition handles updates. Slightly less
testable than a ViewModel layer; acceptable given the pure `domain/` layer carries the logic.

## D-007: Manual logging only (no sensors) for v1
**Context.** Sensor-based auto-detection (accelerometer, Health Connect) is complex and
permission-heavy.
**Decision.** MVP requires the user to log bedtime/wake manually.
**Consequences.** Zero permissions, trivial correctness story. Auto-detection is deferred to
the roadmap.

## D-008: Export/import via Storage Access Framework
**Context.** Users want their data out; the app has no storage permission.
**Decision.** Use `ActivityResultContracts.CreateDocument` / `OpenDocument` to read/write a
user-chosen JSON file.
**Consequences.** No permissions needed; user stays in control. Import replaces all state
(no merge yet).

## D-009: compileSdk 37.2 via AGP 9's split version DSL
**Context.** Compose BOM 2026.12.00 / core-ktx 1.19.1 require compileSdk 37; AGP 9 splits the
minor version out.
**Decision.** `compileSdk = 37` + `compileSdkMinor = 2`; keep `targetSdk = 36`.
**Consequences.** Builds against API 37 while targeting 36. If AGP/Compose versions move, this
pair must move together.

## D-010: Emoji/text instead of `material-icons-extended`
**Context.** The icon artifact is large and was not a dependency; adding it bloats the APK.
**Decision.** Use emoji glyphs and text for tab/UI icons.
**Consequences.** Smaller APK, no extra dep. Slightly less "native" looking; revisit with a
small hand-picked vector set if desired.

## D-011 (proposed): Health Connect import
**Context.** Users may already have sleep data in wearables.
**Decision.** *Not yet made.* If pursued, it would add a permission and a dependency, and would
likely force the storage layer off the single-JSON design.
**Consequences.** Deferred; see [`ROADMAP.md`](ROADMAP.md).

## D-012: License = MIT
**Context.** Want maximum reuse and contribution.
**Decision.** MIT.
**Consequences.** Permissive; compatible with F-Droid. (Note: F-Droid requires the *app* be
FOSS, which it is.)

## D-013: Naming — "Sleep Ledger"
**Context.** Need a name that is descriptive and trademark-safe.
**Decision.** "Sleep Ledger" (package `com.sleepledger.app`).
**Consequences.** Avoids implying affiliation with any commercial product. Package id is
stable; changing it later is disruptive, so treat it as fixed unless there's a strong reason.

## D-014: Disable Android Auto Backup (`allowBackup=false`)
**Context.** The app previously set `allowBackup="true"` and included `sleep_ledger.json`
in cloud-backup rules. That let Android's Auto Backup upload sleep data to the **user's
Google Drive** without any explicit action — contradicting the README claim that data
"is only ever moved when you export it."
**Decision.** Set `android:allowBackup="false"` and remove the backup-rules XML. Sleep data is
never silently uploaded. Transportability is **explicit and user-controlled only**, via the
JSON export/import feature.
**Consequences.** No automatic cloud or device-transfer backup; a lost device means lost data
unless the user has exported. This is a deliberate trade in favour of the privacy value. Users
who want a backup should export. A future *opt-in, user-initiated* encrypted export could
address the convenience without reintroducing silent upload — see [`ROADMAP.md`](ROADMAP.md).

## D-015: Progressive disclosure is a design principle (simple by default)
**Context.** A stated project value is minimalism: don't bloat the app, don't show everything
at once, and let users be as simple or complex as *they* choose. This was true in spirit but
never written down, so nothing constrained future feature creep.
**Decision.** Formalise progressive disclosure as a first-class principle. Core value
(debt, energy, logging) is always visible; explanatory and advanced material lives behind a
tap (Learn tab, inline "Why?" snippets, Settings overrides). New features must justify their
place on the primary surface or be hidden by default.
**Consequences.** A test for every proposed feature: *"Does this deserve to be on the main
screen, or can it be opt-in / collapsed?"* See ARCHITECTURE.md ("Values & design principles")
and the guardrail list in [`ROADMAP.md`](ROADMAP.md).

## D-016: Test strategy — JVM unit tests for the pure `domain/` layer
**Context.** The `domain/` layer was written to be trivially testable but had zero coverage,
the biggest timelessness gap.
**Decision.** Add a JVM unit-test source set (`app/src/test/`) covering `SleepMath`,
`EnergyModel`, and `SessionFactory`. Use **JUnit 4** via `testImplementation` (test-only; it
is **not** packaged in the APK, so the shipped dependency footprint stays at zero third-party
libs). Tests lock the behaviour documented in [`SCIENCE.md`](SCIENCE.md).
**Consequences.** Regressions in the model become visible. UI is still untested — that is a
known gap (see [`STATE.md`](STATE.md)). CI is still absent.

## D-017: Research & citation policy
**Context.** A project value is to prefer *researched* alignment over defaulting to training
data. In practice, live web access was unavailable during some working sessions.
**Decision.** Cite only **canonical, publicly documented** sources (two-process model,
duration guidance, DLMO timing, caffeine half-life). Where a value is this app's own design,
label it **explicitly** as such rather than implying research backing. Do **not** invent
citations. If live verification was not possible, say so.
**Consequences.** [`SCIENCE.md`](SCIENCE.md) carries a References section with canonical
works; some are marked *to verify* because they could not be confirmed live from the build
sandbox. UX decisions made without live research are recorded here (D-015) rather than
presented as evidence-based.

## D-018: Release signing via a git-ignored `keystore.properties`
**Context.** There was no `signingConfigs`, so `assembleRelease` produced an unsigned APK —
blocking GitHub Releases and F-Droid. Signing secrets must never be committed.
**Decision.** Read release credentials from a git-ignored `keystore.properties` at the repo
root (a template, `keystore.properties.example`, is committed). When the file is absent the
release build is left **unsigned** rather than falling back to the debug key.
**Consequences.** A missing secret fails **safe**: no accidental build that is labelled
"release" but signed with a debug key, and fresh checkouts / forks / CI still build.
`assembleRelease` yields `app-release.apk` when configured, else `app-release-unsigned.apk`.
The maintainer owns the keystore; losing it forfeits the ability to update the same
`applicationId`. Documented end-to-end in [`RELEASE.md`](RELEASE.md).

## D-019: Continuous integration via GitHub Actions
**Context.** Tests existed (D-016) but nothing ran them automatically, so a regression could
reach `main` unnoticed; the zero-permission / `allowBackup=false` posture (D-004, D-014) was
only ever checked by hand.
**Decision.** Add a dependency-light, secret-free GitHub Actions workflow
(`.github/workflows/ci.yml`) that, on every push to `main` and every pull request, builds the
**debug** APK, runs the JVM unit tests, and asserts the offline posture on the built artifact
(fails if `INTERNET` appears or `allowBackup` is not `false`).
**Consequences.** Model and privacy regressions now fail CI loudly instead of being noticed
later. CI only ever builds *debug* (+ tests) — a release build would be unsigned here anyway
(D-018), so no signing secret is needed and forks/PRs run the same job. Closes the "no CI" gap
previously recorded in STATE.md / ROADMAP.md.

## D-020: Reframe from "sleep debt" to sleep pressure (adopt the three-process model)
**Context.** v1 modelled a recency-weighted 14-night **sleep-debt ledger** and justified the
energy curve with the **two-process model**. Review (see [`SCIENCE_PLAN.md`](SCIENCE_PLAN.md))
found three problems: (a) the two-process model describes sleep *regulation*, not *alertness*
prediction; (b) "sleep debt" is **"poorly defined"** in the literature (Van Dongen et al. 2003)
and is effectively a duplicate of homeostatic pressure; (c) debt framing invites guilt/anxiety
and feeds **orthosomnia** (Baron et al. 2017).
**Decision.** Drop "debt" as the organizing metaphor and implement the **three-process model of
alertness** (Åkerstedt & Folkard) properly in `domain/`. Process **S** (homeostatic) carries
cumulative sleep pressure across nights as a **state variable**; there is **no separate owed-
hours ledger**. Re-label "sleep debt" → **"sleep pressure"** and "energy %" → **"energy index."**
The word "debt" may appear only behind an explicit `NuanceNote` (Learn/Science screens).
Constants come from the primary literature — Åkerstedt, Folkard & Portin (2004), Aviat Space
Environ Med 75(3 Suppl):A75–A83.
**Consequences.** A more defensible, mental-health-safe model; the homeo/debt double-count is
resolved. `SCIENCE.md`, `ScienceContent.kt`, and the domain unit tests must be updated together
and re-baselined in one release. "Research over assumption" (D-017) moves from *partial* to
*aligned*.

## D-021: Honest uncertainty — ranges, bands, and confidence tags
**Context.** A stated value is honest uncertainty, yet v1 showed debt to the minute, energy to
the integer, and a single "peak at 10:00." The literature is explicitly ranges (need 7–9 h;
caffeine half-life 1.5–9.5 h). This was the clearest value/implementation gap.
**Decision.** Present uncertain quantities as **bands, not points**: sleep need as a **range**
(population anchor 7–9 h *and* a personalised band from logged long nights, each labelled);
sleep pressure as **low / moderate / high + trend** on a **relative index (0–100)**, not hours;
caffeine with its real spread. Add a visible **confidence** concept (high = timing,
medium = pressure, low = personal need). Every ambiguous term gets a tappable `NuanceNote`.
**Consequences.** Bands replace false precision; the "Honest uncertainty" value (ARCHITECTURE)
moves from *weak* to *aligned*. Thresholds are unit-tested.

## D-022: Chronotype as a user setting that phase-shifts Process C
**Status: shipped** (Phase 4, 2026-12-09) — `Chronotype` enum in `EnergyModel.kt`; Settings toggle.
**Context.** The circadian template was fixed for everyone, so peaks/dips could be wrong by
*hours* for genuine larks/owls (SCIENCE.md caveat #1).
**Decision.** Add an **Early / Intermediate / Late** setting that **phase-shifts the Process C
acrophase by ±1 h** (≈2 h between extremes). *(The original note also tied a U dip 3 h off C; U was
later **retired** — **D-029** — and C's 12 h harmonic dropped — **D-037** — so only the acrophase
shift remains.)* UI states plainly that this is **population-typical, not measured** — real
chronotype needs DLMO or the MEQ.
**Consequences.** Directly addresses the chronotype gap with minimal UX friction. A future MEQ
questionnaire could replace the coarse toggle without changing the model interface.

## D-023: Sleep inertia (Process W) shown contextually
**Context.** TPMA includes a wake-up process **W (sleep inertia)** — a transient post-awakening
alertness dip (default WInit 5.7, WDecay 0.65692 ⇒ τ ≈ 1.5 h). v1 had no way to represent it.
**Decision.** Add Process W to the model, but surface it **contextually** — near/after waking,
where it actually matters — rather than as a permanent headline. Caveat in UI: without sleep-
stage sensing the inertia magnitude is a rough estimate.
**Consequences.** The model gains a real third process; the UI stays simple (per the
progressive-disclosure principle, D-015).

## D-024: Acceptance over optimisation — a mirror, not a scoreboard
**Context.** A research review (2026-12-09) found the bigger risk to the app is not the *model*
(the science plan already fixes that) but the *frame*: sleep tracking has a documented
anxiety/effort failure mode. Fixation on tracker scores can *worsen* sleep (**orthosomnia**, Baron
et al. 2017, *JCSM* 13(2):351–354); *trying* to sleep is a mechanism of psychophysiological
insomnia (**attention–intention–effort**, Espie et al. 2006); and **measurement can undermine
intrinsic motivation** by shifting attention to output (Etkin 2016, *J. Consumer Research*
42(6):967–980 **[pages corrected → 967–984, D-028]**). Meanwhile self-monitoring genuinely helps behaviour (sleep diaries are core to
CBT-I). Same data, opposite effect — the difference is the frame.
**Decision.** Add a **new non-negotiable value** ("Acceptance over optimisation — a mirror, not a
scoreboard") and bind it to **guardrails G1–G10** (`PURPOSE.md` §4): **no scores, streaks, badges,
grades or social comparison; ranges and neutral readings, never targets-as-obligations; neutral
voice/colour; opt-in non-anxiety notifications; normalise variability; guidance not verdicts.**
Carry behavioural support, refuse the scoreboard.
**Consequences.** Some intuitive features are now *banned* (see the anti-features list,
`PURPOSE.md` §4.1) — a deliberate scope reduction for mental-health safety. UI changes are checked
against the guardrails. The "Mental-health safety" value moves from *addressed* to *defended*.

## D-025: Revised problem statement & north star ("curiosity, not control")
**Context.** The app's implicit problem was "help me optimise my sleep." The evidence says sleep
*resists* control — so the defensible problem is helping people stop fighting it: awareness +
behavioural support + normalising variability. The old north star ("see your sleep pressure …")
was already observational but carried no acceptance or restraint.
**Decision.** Restate the problem honestly (`PURPOSE.md` §1) and revise the north star to:
*"Meet your sleep with curiosity, not control — notice your rhythms, accept the night you had, and
change only what helps."* Audit **defaults that silently encode targets** and re-shape them
(sleep "need" → a reference **range**; target wake time → an **intention**; caffeine lead shown with
its real **spread**) — `SCIENCE_PLAN.md` §3.1.
**Consequences.** First-run experience is acceptance-shaped; no default implies the user can "fail."
Aligns purpose with the philosophy the maintainer asked for (presence, letting go, acceptance) and
with ACT's pairing of acceptance + committed action.

## D-026: Product safety — non-diagnostic disclaimer + CBT-I signpost
**Context.** The target user includes the "worried well," and tracking can surface or aggravate
sleep anxiety. Presenting model estimates as measurement, or implying diagnosis, would be both
inaccurate and unsafe. Transparency is a stated ask.
**Decision.** Ship a **visible, honest disclaimer** ("estimated, not measured; not a medical
device; not a substitute for care") and a **CBT-I signpost** for anyone with persistent sleep
problems. Treat the anti-scoreboard guardrails (D-024) as a **safety** requirement, not just taste.
**Consequences.** The app declines to make diagnostic claims; it points users to first-line care
instead of trying to be it. Adds one small, permanent piece of copy; no functionality lost.

## D-027: Evidence provenance & transparency policy
**Context.** "Research over assumption" is a value (D-017), but references were previously listed
without confidence or verification status, and app-invented constants were not always flagged.
**Decision.** Maintain a **provenance discipline**: cite the sciences and studies we derive from
with **what we take + confidence + caveat**; **tag every app-invented constant** (display
coefficients, 0.9 recency decay, 14-night window, 8 h caffeine lead) as *"design choice, not
literature."* Publish the **aspects considered**, including evidence that argues *against* our
direction (`PURPOSE.md` §6). Never invent citations — say "unverified" when it is.
**Consequences.** `PURPOSE.md` becomes the public transparency ledger; `SCIENCE.md` gains a
provenance table; docs are auditable. Slightly more doc overhead, materially more trust.

## D-028: Citation verification pass — primary-source check
**Context.** The purpose/evidence doc (D-027) leans on ~15 sources; several were added from search
snippets without confirming bibliographic details. Trust requires the citations be *real and
correct*, not merely plausible.
**Decision.** Re-verify every load-bearing citation against primary records (PubMed / PMC /
publisher pages) and keep a **verification log** (`PURPOSE.md` §6.4). Outcome:
- **Corrected:** Etkin 2016 is **42(6):967–984** (not 967–980); Fjell & Walhovd 2024 is
  **8(3):422–430** (not 8:1476–1488).
- **Misattribution fixed:** *"The DLMO as a marker for circadian phase position"* is **Lewy & Sack
  1989** (Chronobiol Int 6(1):93–102), **not** Burgess & Eastman 2005 — whose real paper is *"The
  DLMO following fixed and free sleep schedules"* (J Sleep Res 14(3):229–237).
- **Completed:** Chinoy 2021 = Sleep 44(4):zsaa291.
- **Added:** Jahrami et al. 2024 (*Brain Sciences* 14(11):1123) — orthosomnia prevalence ≈3%–8.6%;
  Ingre et al. 2014 (*PLoS ONE* 9(10):e108679) — TPMA validation.
**Consequences.** Citations now survive scrutiny; orthosomnia's prevalence confidence rises from
*unknown* (case series) to *one cross-sectional estimate*. The Ingre finding **reopens the model's
U (12 h ultradian) component** — it dropped out once chronotype was modelled — so U must be
re-evaluated before coding (`SCIENCE_PLAN.md` §2). Remaining unknowns are **named, not guessed**;
no citation was invented.

## D-029: Retire the separate Ultradian (U) process — the dip is the 12 h harmonic of C
**Context.** The science plan (§2) adopted published TPMA, which includes a standalone 12 h
ultradian process **U** (the post-lunch dip). **Correction (2026-12-09):** an earlier note claimed U's **mesor** was "never captured"; it is in
fact **`Um = −0.5`** (Ingre et al. 2014). So retirement rests *not* on a missing constant but on
evidence: **Ingre et al. (2014)** found the standalone U term **drops out** once C is
chronotype-adjusted — which v2 *adds* (D-022).
Follow-up research settled the physiology: the post-lunch dip is **"the 12-hour harmonic of the
circadian clock"** — a *bi-circadian* property of **C** — **not** an independent oscillator and
**not** mainly a meal effect (Monk 2005; corroborated 2015).
**Decision.** **Do not ship U as a separate process.** The model is **A = S + C + W**. The
mid-afternoon dip is rendered by giving **C** a **bi-circadian shape** (24 h fundamental + a small
**12 h harmonic**). The harmonic's amplitude is **our design parameter** (tagged "design choice, not
literature", D-027), and is **validated in Phase 2**: if it adds nothing over a plain
chronotype-adjusted C, it is dropped too.
**Consequences.** One fewer process and no invented constant; the salient dip survives with a
defensible lineage (harmonic of C, per the evidence). `SCIENCE_PLAN.md` §2/§2.1/§2.2a/§9/§11
updated; the constants table now marks U retired. Closes the "U earns its place?" question raised by
the D-028 verification pass.

## D-030: Citation verification pass 2 — full provenance ledger
**Context.** After the framing reframe (D-024–D-027) and the first citation fix (D-028), every
source across the docs was re-checked against primary records (PubMed / Europe PMC / Semantic
Scholar + publisher metadata) and consolidated into a single ledger.
**Decision.** Adopt [`docs/CITATIONS.md`](CITATIONS.md) as the **master provenance ledger**
(claim → source → verified? → confidence), superseding the scattered per-doc reference lists. Name
the exercise a **verification pass**, *not* a PRISMA systematic review (we confirmed the works we
cite; we did not exhaustively search the field).
**Corrections applied.** (1) Recovery-sleep review is **Guzzetti & Banks (2023)**, *Sleep Adv* 4,
zpac044 — was misdated "2022". (2) "PMC12038347" → **Schyvens et al. (2025)**, *Sleep Advances*.
(3) Vague "Burgess et al. 2019" → **Lewy & Sack 1989** + **Burgess & Eastman 2005**. (4) "Standard
circadian alertness literature" → **Åkerstedt & Folkard (1995)** + **Monk (2005)**. (5) Kabat-Zinn
edition resolved (**2013**, rev., Bantam). (6) ACT-I pinned (**El Rafihi-Ferreira 2023**;
**Barroso 2026**). (7) Removed the stale **U-phase** reference in the chronotype section (D-029).
**Consequences.** Remaining open items are explicitly `[verify]` (Barroso journal/DOI; Carney pages;
chronotype offset as design parameter; the OCR caveat in `SCIENCE_PLAN.md` §2.1). `SCIENCE.md`,
`SCIENCE_PLAN.md`, and `PURPOSE.md` reference lists updated to point at the ledger.

## D-031: Documentation alignment + roadmap re-baseline
**Context.** After the reframe (D-020–D-030), every doc was audited for stale framing. Four still
presented the v1.0 debt/score model as *current* with no forward pointer.
**Decision.** (1) `SCIENCE.md` gets a banner marking it the **shipped** v1.0 model and pointing to
`SCIENCE_PLAN.md` (rewritten in Phase 1–2, when the code changes). (2) `README.md`'s doc table
lists the plan/purpose/ledger docs. (3) `ROADMAP.md` is **re-baselined**: *social-jetlag score* →
a **range/pattern** (G8); *debt* → **pressure**; the *"debt repayment planner"* is **cut** (a
deadline target, G1/G5); chronotype moves from maybe → **scheduled (Phase 4, D-022)**.
(4) `CONTRIBUTING.md` gains provenance + no-scoreboard ground rules and pressure wording.
**Rule established.** Any doc describing the *shipped* v1.0 model must carry a forward pointer to
`SCIENCE_PLAN.md`. Docs are "shipped" or "planned" — never silently mixed.
**Consequences.** README/SCIENCE/ROADMAP/CONTRIBUTING aligned; `ARCHITECTURE.md`, `BUILD.md`,
`RELEASE.md`, `FDROID.md` already clean. Locks the pattern for the Phase 1–2 rewrite.

## D-032: Phase 0 shipped — disclaimer + CBT-I signpost + provenance table
**Context.** First implementation step of the reframe (D-026, D-024). **Safety & transparency
only** — no model changes; `app/` still computes the v1.0 debt / two-process model.
**Decision.** (1) Single-source the safety copy in `domain/ScienceContent.kt` (`Safety.DISCLAIMER`,
`DISCLAIMER_SHORT`, `CBTI_SIGNPOST`) so the UI and tests cannot drift; add a *"When sleep problems
persist"* Learn topic. (2) Surface it: full disclaimer + CBT-I signpost in **Settings → About**
and on the **Learn** screen, plus a short always-visible line on **Today**. (3) Add a
**provenance table** to `SCIENCE.md` (claim → source → confidence), deferring detail to `CITATIONS.md`.
**Deliberately not done:** no first-run acknowledgement modal — a persistent, reachable disclaimer
suffices for now; a one-time acknowledgement is optional later polish (would need a persisted flag).
**Consequences.** The app declines to diagnose and signposts first-line care. New JVM tests lock the
copy (key phrases present; no score/streak/grade words). No new permissions, no new deps, `domain/`
stays pure.



## D-033: TPM constants re-verified against Ingre et al. 2014 (closes the §2.1 OCR caveat)
**Context.** `SCIENCE_PLAN.md` §2.1 flagged its constants as machine-extracted from the Åkerstedt 2004
PDF ("OCR caveat"), pending a re-read of the printed table. Search was degraded, so we cross-checked
against **Ingre et al. (2014)**, *PLoS ONE* 9(10):e108679 — an open-access restatement of the
published TPM defaults, co-authored by **Åkerstedt**.
**Findings.** Confirmed `0.0353`, `2.4`, `14.3`, `0.381`, `7.96`, `Ca = 2.5`. Added the default
acrophase **`p = 16.8`** and the ultradian **mesor `Um = −0.5`**. Two corrections: (1) Appendix A's
S-equation (`Sa − L·e^(−…)+L`) was a **transcription error** — it asymptotes to 16.4; the correct
form is `L + (Sa − L)·e^(−0.0353t)`. (2) D-029's "mesor unknowable" rationale is retired (Um = −0.5);
the U-retirement decision stands on Ingre 2014. Recorded the **brake function** (`bl = 12.2`) as a
**named simplification** (app collapses it to one exponential).
**Resolved (follow-up).** The **W-decay** constant is confirmed against the **Åkerstedt 2004** equation
caption: **`WInit = 5.7, WDecay = 0.65692`** — identical to what the app already used. Ingre 2014's
`Wc = −5.72, Wd = −1.51` is a *re-estimate*, not the default. **No model constant remains open.**
**Consequences.** §2.1 updated; Appendix A corrected; `CITATIONS.md` A4/A5 annotated. Ingre 2014 is a
*restatement*; the W-decay constant is now confirmed against the 2004 caption, so no model constant remains open.

## D-034: Energy output = band-primary, numeric secondary (labelled) — no colour grading
**Context.** `PURPOSE.md` §7 left open whether the energy readout stays a number or becomes
qualitative. A bare chase-able integer on the top screen is the orthosomnia trigger (§1.2, D-024).
**Decision.** The **Today headline is a qualitative band + trend** ("relatively lower / steady /
higher"), never a bare score. The **0–100 relative index survives on scrub only**, labelled
"*relative index — simplified TPMA estimate*". **No red/green or percentage-grade colouring**
(guardrails G1–G5). Consistent with D-021 ("an integer is fine *when labelled*").
**Consequences.** Resolves the §7 open question; constrains the Phase 0.5 / Phase 3 UI.

## D-035: Process-S representation = recompute from logged history (no persistence, schema v1)
**Context.** "S carries across nights" could mean persisting per-night S (schema + migration) or
deriving it. The plan never specified which — the biggest structural unknown.
**Decision.** **Recompute S deterministically by replaying logged sessions** on load; **do not
persist S**. The JSON store stays **schema v1** (sessions + settings); the only addition is an optional
**`chronotype`** setting (absent → default). Un-logged nights are **imputed** (habitual sleep) and
carry a *derived* "estimated / unknown" **display** flag — a display attribute, not stored state (§8).
**Consequences.** No migration; KISS preserved (value 5); "carry S" is true without storage. Gap
imputation policy is the only new design detail (Phase 5).

## D-036: Homeostatic term is an alertness level; drop Process W; retire "sleep pressure" as the model label
**Context.** Phase 1+2 implemented TPMA as **A = S + C + W**, with S *easing* while awake and W
(sleep inertia) *added*. Review flagged two counter-intuitive consequences, and checking sources
found a **source/implementation mismatch**:
- Borbély's Process **S is sleep pressure and RISES during wake** (PMC3375033, PMC9540767), so a
  term that *eases* while awake is not "sleep pressure" — it is a homeostatic **alertness level**.
  Ingre et al. (2014) describe the TPM homeostatic process as "the decline of alertness with time
  awake" — the alertness reading is the correct one for this model.
- **W was added on an alertness scale.** A is defined so *higher = more alert* (SCIENCE_PLAN §2.3:
  1 = extreme sleepiness … 14 = high alertness). Sleep inertia is a transient *deficit*, so layering
  a decaying positive term makes alertness **peak at waking**. From the shipped constants, the
  pre-fix curve peaked at ~07:00 (A ≈ 17.9) and declined all day.
- **The app's own cited source contradicts keeping W.** Ingre et al. (2014): *"The best-fitted model
  included processes S_B + C + U … We could not validate that the sleep inertia function (process W)
  adds to the model."* The implementation kept **W** and retired **U** — the inverse of Ingre's
  finding (U's 12 h harmonic is, correctly, folded into C).
**Decision.**
1. **Drop Process W** by default: **A = S + C**. If a "morning fog" cue is ever wanted, reinstate W
   as a **subtraction** near waking (`A = S + C − W`), tagged `[design]` — it is unvalidated.
2. **Rename the term.** Process S is a **homeostatic alertness level**, not "sleep pressure." Code:
   `SleepPressure` → `Homeostat`; copy/docs stop labelling the modelled quantity "sleep pressure."
   The *concept* of sleep pressure remains correct general science and is still mentioned, framed as
   the alertness side of the same homeostatic system.
3. **Add a shape test** (`EnergyModelTest.dayCurve_doesNotPeakAtWaking`): waking is not the day's
   peak, and alertness rises into the afternoon.
**Consequences.** Supersedes **D-023** (W shown contextually) and amends **D-020** (debt →
*homeostatic alertness*, not "sleep pressure"). The day curve now peaks in the afternoon and the
wake spike is gone. **Open item (flagged, not silently changed):** C's 12 h harmonic reuses the
24 h acrophase, placing the in-window minimum near **11:00** rather than post-lunch; the harmonic
likely needs its own phase (published U uses `(p − pU)`). Follow-up decision pending.

## D-037: Drop the 12 h harmonic — C is a plain 24 h cosine
**Context.** The app modelled the post-lunch dip as a **12 h harmonic of C**, folded in with the
*same* acrophase as the 24 h term (D-029). Two problems surfaced on review:
1. Reusing the 24 h acrophase phases the harmonic's trough at ≈10:48/22:48, so the modelled "dip"
   lands ~**11:00**, not post-lunch.
2. The app's **own cited source undercuts the component.** Ingre et al. (2014): with the default C
   phase (16.8 h) the 12 h ultradian term (U) improved fit, *but* with a chronotype-adjusted C,
   "process U is no longer part of the model, **questioning the validity of a 12 h-ultradian
   component**"; U "was part of the model only to adjust some of the misfit from the original
   process C," and the system "could be reduced to the original two processes, S and C."
   `SCIENCE_PLAN` §2.2a had pre-committed: drop the harmonic if it adds nothing over a plain
   (chronotype-adjusted) C.
**Decision.** **Drop the 12 h harmonic.** C = a plain 24 h cosine. The post-lunch dip is real but is
**not separately modelled**, so the app no longer claims a modelled afternoon dip. The Today line
keeps "Peak near <time>" and drops "dip near <time>".
**Consequences.** Supersedes the 12 h-harmonic half of **D-029** (U stays retired — now for the
right reason). The day curve peaks in the afternoon (~15:00) with no wake spike. If a dip feature is
wanted later, the honest path is **chronotype-adjusted C** (Phase 4) or a properly-sourced U phase —
which we could not verify (primary source paywalled).

## D-038: Gap handling — carry S through un-logged nights, flag as estimated
**Context.** S is recomputed from logged sessions (D-035) and, between logs, decayed by the wake
branch from the *last logged wake*. If a user forgets to log a night, the decay simply keeps running
across it, so a missing log reads as prolonged wakefulness and the energy index slumps toward the
floor. That is a silent bias toward only-logged nights — and, worse for the app's anti-orthosomnia
stance, it punishes forgetting to log with a scarier number.
**Decision.** Treat a wake period longer than **`MAX_RELIABLE_WAKE_HOURS` (20 h, a design choice)** as
an **un-logged gap**: humans almost never stay awake that long, so an un-logged sleep is assumed.
S is then **carried at that cap** instead of decaying further, and the snapshot is flagged
**`estimated`**. The flag is **derived on every read and never persisted** (D-035 preserved) and is
surfaced on Today next to a `NuanceNote("estimated_readout")`. No-history reads are flagged estimated
too (nothing logged to anchor them). REFERENCE: SCIENCE_PLAN §8.
**Consequences.** Amends the science plan's Phase 5 ("impute un-logged nights") to a *bounded-decay +
flag* design rather than synthesising fake sleep sessions — simpler, honest, and stateless. `indexAt`
now delegates to a new `EnergyModel.readingAt` returning `Reading(index, band, estimated)`.
