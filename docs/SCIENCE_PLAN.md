# Science Plan — Framing, Model, and Implementation

**Status:** Shipped (Phase 1+2 merged to `main`); this file is now the **forward-looking plan** for
Phases 3–5 and H. Decisions **D-020…D-037** locked; TPM constants re-verified vs Ingre et al. 2014
— **D-033**.
**Shipped model:** documented in [`SCIENCE.md`](SCIENCE.md), rewritten in Phase 1+2 (**`A = S + C`**).
**Companion docs:** [`PURPOSE.md`](PURPOSE.md) (**why — problem, philosophy, guardrails; authoritative on framing**), [`SCIENCE.md`](SCIENCE.md) (model detail), [`DECISIONS.md`](DECISIONS.md) (rationale), [`ARCHITECTURE.md`](ARCHITECTURE.md) (values).

> **Premise.** Make Sleep Ledger *accurate to the science* and *honest about its limits*, while
> keeping the **end-user experience** simple. KISS applies to the **interface**, not the
> **science**: implement the best-supported model fully in `domain/`, then present it plainly.

**Guardrails honoured:** no new shipped deps · `domain/` stays pure (no Android imports) ·
zero-permission / offline / `allowBackup=false` intact · `SCIENCE.md` + `ScienceContent.kt` +
tests updated together · every decision logged.

---

## 0. Purpose

The app used to compute a **sleep-debt ledger** and justify it with the **two-process model**.
This plan replaces both with the **three-process model of alertness (TPMA)** and reframes the
whole app around **energy**, not obligation.

**But the model is only half the fix.** A research review (2026-12-09) found the larger risk is the
**frame**, not the math: sleep tracking has a documented anxiety/effort failure mode that a correct
model does not cure. So this plan is now *constrained* by [`PURPOSE.md`](PURPOSE.md), which is
**authoritative on framing** (problem, philosophy, guardrails, anti-features).

### 0.1 The stance this plan must serve — mirror, not scoreboard

Self-monitoring helps as **behavioural support** (sleep diaries are core to CBT-I) and harms as a
**score to optimise** (orthosomnia; sleep effort; lost intrinsic motivation). We choose the first.
The app **reflects** a pattern; it never **grades** it. Consequences throughout this plan:

- **No scores, streaks, grades, badges, or social comparison** (guardrails G1–G10, `PURPOSE.md` §4).
- **Ranges and neutral readings, never targets-as-obligations** (reinforces D-021).
- **Guidance, not verdicts.**

### 0.2 North star (revised)

> *"Meet your sleep with curiosity, not control — notice your rhythms, accept the night you had,
> and change only what helps."*

(Was: *"See your sleep pressure and your body clock — and how they shape your energy."* The old
star was observational, which is good; the new one adds **acceptance** and **restraint**.)

### 0.3 Safety & transparency (new)

- **Not a medical device.** A visible, honest disclaimer + a **CBT-I signpost** (D-026). No
  diagnosis, no treatment claim.
- **Every number is an estimate.** Claims trace to a provenance ledger; app-invented constants are
  tagged *"design choice, not literature"* (D-027).

---

## 1. Why the old framing was wrong

| The app said | The literature says | Source |
|---|---|---|
| Sleep "need" is a knowable personal target you meet or miss | Need is **individual, flexible, dynamic, and not directly measurable** | Fjell & Walhovd 2024 (*Nat Hum Behav* 8(3):422–430); SONA theory 2025 (*J Sleep Res*) |
| "Sleep debt" is a ledger of owed hours you repay | The construct is **"poorly defined"**; "basal sleep need" lacks strong empirical basis | Van Dongen et al. 2003 (*Sleep & Biol Rhythms*) |
| The two-process model predicts alertness | Two-process models **sleep *regulation***; alertness needs the **three-process model** | Åkerstedt & Folkard (TPMA) |

None of these are citation *errors* — the app cited real papers. The error was **borrowing the
wrong model's authority** for what it computed (a sleep-*regulation* model used to justify an
*alertness* output), and dressing a heuristic ("your need is 8 h") up as a measurement.

**The reframe: accounting → physiology.** Two — now three — **real** physiological processes
drive alertness, and the app shows how they move through the day. It stops presenting a
heuristic as a bill.

**North star:** see §0.2 (revised for acceptance).

---

## 2. The model we adopt: the Three-Process Model of Alertness (TPMA)

We implement TPMA **properly** in `domain/`, and surface it simply. TPMA extends the
two-process model (Borbély 1982; reappraisal Borbély et al. 2016) with a **third process**.

| Process | Meaning | Role in the app |
|---|---|---|
| **C — Circadian** | body-clock modulation of alertness (**24 h sinusoid**) | the daily rhythm (**no 12 h harmonic — D-037**) |
| **S — Homeostatic** | homeostatic **alertness level** (Process S): **eases while awake, repairs while asleep** | replaces the debt ledger; **not** "sleep pressure" — pressure *rises* during wake, so on an alertness scale S *eases* (**D-036**) |
| ~~**W — Sleep inertia**~~ *(dropped — **D-036**)* | post-awakening grogginess (exponential decay) | **not modelled**: Ingre 2014 could not validate W, and adding it on an alertness scale peaks alertness at waking |

*(A separate ultradian **U** process from published TPMA is **retired** — see §2.2a.)*

**Alertness prediction = S + C** (arithmetic sum, as published). *Process W is **not** applied —
**D-036**.* Scale **1–21** (higher = more alert).

### 2.1 Verified constants (primary source)

Extracted from **Åkerstedt T, Folkard S, Portin C. (2004). Predictions from the three-process
model of alertness.** *Aviation, Space, and Environmental Medicine*, 75(3, Suppl.), A75–A83.
Default values shown in parentheses in the paper.

| Component | Equation (as published) | Defaults |
|---|---|---|
| **C** (circadian) | `C = M · cos{ (t − p) · 2π/24 }` | M (amplitude) = **2.5**; p = acrophase = **16.8** (default), decimal h; t = time of day, decimal h |
| **S** (wake decay) | `S = L + (Sa − L) · e^(−0.0353·t)` | Sa = **14** (level at awakening); L (lower asymptote) = **2.4**; upper asymptote `ha` = **14.3**; t = h since awakening |
| **S′** (sleep recovery) | `S′ = ha − (ha − Sr) · e^(−0.381·t)` | Sr = **7.96** (at retiring); ha (upper asymptote) = **14.3**; t = h since sleep onset |
| ~~**U**~~ *(retired — D-029)* | not implemented; the 12 h harmonic of C was **also dropped** (**D-037**) — the dip is not separately modelled | Ampl. = 0.5; **mesor = −0.5** *(known — retirement rests on Ingre 2014, not a missing mesor)* |
| ~~**W** (sleep inertia)~~ *(not applied — **D-036**)* | `W = WInit · e^(−WDecay·t)` *(for reference)* | WInit = **5.7**; WDecay = **0.65692**; **unvalidated** (Ingre 2014) — if ever used, must be **subtracted** |
| **A** (alertness) | `A = S + C` (excluding W) | scale **1–21**; 1 = extreme sleepiness, **7** = sleepiness threshold (EOG slow eye movements), 14 = high alertness |

> **Constants — verification status (2026-12-09).** Cross-checked against **Ingre et al. (2014)**,
> *PLoS ONE* 9(10):e108679, and the **Åkerstedt 2004** equation caption. **All defaults confirmed:**
> `0.0353`, `2.4`, `14.3`, `0.381`, `7.96`, `Ca = 2.5`, `p = 16.8`, `WInit = 5.7`,
> **`WDecay = 0.65692`** (τ ≈ 1.52 h), ultradian `Um = −0.5`. **Note:** Ingre 2014 *re-estimates*
> the inertia term (`Wc = −5.72`, `Wd = −1.51`); we follow the **2004 defaults** — the two are
> different published parameterisations, not a contradiction. **Named simplification:** Åkerstedt's
> *brake function* (recovery split at `bl = 12.2`) is collapsed to a single exponential (D-033).

### 2.2a Why U is retired — and why the 12 h harmonic was dropped (D-037)

The early-afternoon **post-lunch dip** is real and salient. Some accounts attribute it to a
**12 h harmonic of the circadian clock** — a *bi-circadian* feature of **C** — rather than an
independent ultradian oscillator, and **not** mainly to lunch:

- **Monk (2005)**, the canonical review: the dip is "linked to the **size of the 12-hour harmonic
  in the circadian system**."
- A later study: "the post-lunch dip is **not completely explained by meal ingestion**, but rather
  **reflects the 12-hour harmonic of the circadian clock**" (PLoS ONE, 2015).
- **Ingre et al. (2014):** a *standalone* U term **drops out** once C is **chronotype-adjusted** —
  which v2 does (D-022).

So we **retire U as a process** (D-029). The plan first folded the dip into **C** as a small 12 h
harmonic — but on review that harmonic was **dropped** (**D-037**). Ingre's finding above is exactly
the pre-registered test ("*if it adds nothing over a plain chronotype-adjusted C, it is dropped
too*"), and reusing the 24 h acrophase also mis-phased the dip (~11:00, not post-lunch). **The
post-lunch dip is therefore not separately modelled**; C keeps only its 24 h fundamental. The dip
itself is real (Monk 2005) — it is simply not claimed by this model. Decisions: **D-029 → D-037.**

### 2.2 How the debt ledger disappears (elegantly)

Process **S is a state variable that carries across nights.** If a night is short, S does not
fully recover, so the next day starts with lower S (more sleepiness). **Cumulative sleep
pressure is then an emergent property of the model itself** — not a separate 14-night formula.
This is the honest, model-native replacement for "debt," and it removes the homeo/debt
double-count flagged in the critique (debt *was* a duplicate of S).

### 2.3 Display mapping

TPMA outputs a 1–21 alertness value. Present the app's **0–100 "energy index"** as a linear
map of that value (**A = S + C**; W excluded — **D-036**), clamped, and **labelled "relative index — a simplified TPMA estimate,"** not
absolute alertness:

```
energy% = clamp( (A − 1) / (21 − 1) · 100 , 0, 100 )
```

The app keeps its **own transparent coefficients only where TPMA leaves them unspecified**
(e.g. the chain mapping S/C/U/W to a display curve). Every such choice is named and documented
as *"our design,"* never attributed to the literature.

---

## 3. Concept map (old → new)

| Old label | New label | Unit / form | Grounding |
|---|---|---|---|
| Sleep need (point) | **Personal need range** + population anchor | band (≈7–9 h) | NSF/AASM (Hirshkowitz 2015; Watson 2015) |
| Sleep debt | **Homeostatic alertness** | low / moderate / high + trend | Borbély Process S (**D-036**) |
| Energy % | **Energy index** | 0–100 relative curve | TPMA Process C |
| Peak time (point) | **Chronotype-shifted window** | range, user-adjustable | chronotype literature (§6) |
| "Repay debt" | **"Ease pressure / protect tonight"** | guidance, not arithmetic | recovery asymmetry (Guzzetti & Banks 2023) |

The math is largely reused; **labels, units, and framing** change from accounting to physiology.

### 3.1 Defaults audit ("initial values")

Defaults shape first impressions, and some silently encode **targets**. Reassess so first-run is
already acceptance-shaped:

| Default today | Problem | Change to |
|---|---|---|
| Sleep need = a single number | Reads as "your target" | **A range (7–9 h)** as a *reference band*, labelled population-typical |
| Target wake time | Reads as a rule you must hit | **An intention you set**, phrased as an aim ("aiming for ~7:00"), not a constraint |
| Caffeine lead = 8 h | False precision | Present the **real spread** (mean ~5–6 h; range 1.5–9.5 h); keep 8 h only as a conservative *choice* |
| Energy as a bare integer | Implies measured alertness | Keep the **energy index**, but **banded** and labelled "relative estimate" |

Guiding test: *on first launch, does anything imply the user can "fail"?* If yes, reword it.

---

## 4. Removing the debt metaphor — and the nuance policy

**Decision: remove "debt" as the organizing metaphor** from the model, the model code, the
primary UI, and the README/Science copy. (See **D-020**.)

Rationale:
- **Accuracy:** the construct is poorly defined (Van Dongen 2003); recovery is not 1:1
  (Guzzetti & Banks 2023).
- **Mental health:** debt framing invites guilt/anxiety and feeds **orthosomnia** —
  preoccupation with a "perfect" sleep number (Baron et al. 2017, *JCSM* 13(2):351–354).
  Pressure language is deliberately neutral and non-judgmental.

**Where it may still appear** (Learn / Science screens only), always behind a **clarification
callout**. Introduce a reusable **`NuanceNote`** component that extends the existing
`InfoSnippet` / `WhySnippet` pattern, so any contested term carries a consistent, tappable
definition + limitation. Template:

> **"Sleep debt" — what people mean, and what we mean.**
> "Sleep debt" isn't a literal amount you owe. What's real is **homeostatic sleep pressure** — a
> rising drive to sleep that builds while you're awake and eases as you rest. It's *relative*,
> not a bill, and one good night doesn't "pay it back" in full. We show it as pressure, not
> debt, on purpose.

**Terms that must trigger a `NuanceNote`:** "sleep debt," "sleep need," "energy index," "peak
time," "chronotype." One short definition + limitation each.

**No scoreboard.** Per §0.1, none of these terms may be used to build a score, streak, or grade
(`PURPOSE.md` §4.1). The rename must not become *pressure → score*.

---

## 5. Honest uncertainty (weakest value → the spine)

Bands everywhere the science is a range:

- **Need** → a **range**, never a point target.
- **Caffeine** → surface the real spread: "~5–6 h mean, but **1.5–9.5 h** depending on the
  person" (Drake 2013 recommends a **≥6 h** lead — conservative; the app's 8 h is a choice).
- **Energy index** → an integer is fine **only** when labelled "*relative index*," not
  "alertness level."
- **Confidence tags** (visible): **high** (timing), **medium** (pressure), **low** (personal need).

---

## 6. Chronotype (fixes the "peak can be hours wrong" gap)

An **Early / Intermediate / Late** setting that **phase-shifts the Process C acrophase** by a
population-typical offset of **~±1–2 h** (**≈2 h between the extremes** — Mongrain et al. 2004,
*J Biol Rhythms* 19(3):248–257; the exact value is *our design choice* within that range). Honest caveat in UI: population-typical, **not measured** — true chronotype needs DLMO
(canonical marker: **Lewy & Sack 1989**; practical estimation: **Burgess & Eastman 2005**, *J Sleep Res*) or the MEQ. (See **D-022**.)

---

## 7. Reference hygiene

- ✅ Replaced the vague "Burgess et al. 2019" entry with **Burgess & Eastman 2005**.
- ✅ Pinned the "circadian alertness literature" entry to **Åkerstedt & Folkard (1995, 2004)** +
  **Monk (2005)**.
- ✅ Added **page numbers / DOIs**; every app-invented constant is tagged **"design choice, not
  literature."**
- ✅ Added a **provenance ledger**: [`docs/CITATIONS.md`](CITATIONS.md) — claim → source →
  verified? → confidence. *(D-030)*

---

## 8. Data & gap handling

- **Un-logged nights:** don't silently vanish. Carry Process S with a flagged
  "estimated / unknown" state rather than skipping (removes the current bias toward only-logged
  nights).
- **Recovery asymmetry:** TPMA's exponential recovery already encodes non-1:1 recovery; keep the
  0.381 recovery constant, don't invent a separate repayment cap.
- **Import** still *replaces* (no merge) — unchanged, out of scope here.

---

## 9. Implementation phases

**Ordering rule:** Phases **1 + 2 land together** — the model change changes the numbers, so the
rename and the TPMA core ship in one release that re-baselines the tests and updates `SCIENCE.md`
in lockstep. Phases **−1**, **0.5a**, **0.5b** gate everything. *(The shipped safety step is
D-032's "Phase 0"; not repeated here.)*

| Phase | Goal | Files | Gate / tests |
|---|---|---|---|
| **−1 · Verify constants** | ✅ **Done.** Values applied; App. A S-equation fixed; **W-decay confirmed = `0.65692`** (Åkerstedt 2004 caption); `p = 16.8`, `Um = −0.5`, brake simplification recorded; Ingre cross-ref in `CITATIONS.md` | `SCIENCE_PLAN.md`, `CITATIONS.md`, `DECISIONS.md` | constant-by-constant checklist |
| **0.5a · v2 target-state spec** *(transient)* | One spec for the *result*: data model (recompute S; schema v1 + optional `chronotype`), screen-by-screen IA, consolidated v2 feature in/out list, numeric constants table | `docs/V2_SPEC.md` — **folded into README/ARCHITECTURE/ROADMAP and deleted** at Phase 1+2 ship | review sign-off |
| **0.5b · De-score the surface** *(code)* | Remove red/green + "aim under 5 h"; energy readout → **band**; add `NuanceNote`; widen the scoreboard test to be **app-wide** | `HomeScreen`, `Format`, `ScienceContent`, tests | guardrail G1–G10 assertions |
| **1 + 2 · Rename + TPMA core** | Rename debt→**homeostatic alertness**, energy%→index, need→range; implement **S** (wake easing / sleep repair, carried across nights by replay), **C** (24 h cosine, no harmonic — D-037); **no W — D-036**; **delete the debt term**; **merge `SCIENCE_PLAN` → `SCIENCE.md`** | `EnergyModel`, `SleepMath`, `ScienceContent`, `HomeScreen`, `SCIENCE.md` | S/C unit tests; **shape test (no wake peak) — D-036**; C pure-cosine — D-037; S carry-over; **re-baseline the 25 tests** |
| **3 · Honesty UI** | ✅ **Done.** Bands, confidence tags, `NuanceNote` component; approximate peak window; caffeine spread; circadian copy corrected to the shipped model | `ui/*`, `InfoSnippet`, `ScienceContent`, tests | band thresholds; note triggers |
| **4 · Chronotype** | ✅ **Done.** `Chronotype` (Early/Intermediate/Late) phase-shifts C ±1 h; persisted in `AppSettings`/`JsonStore`; Settings toggle + `NuanceNote("chronotype")` | `AppSettings`, `JsonStore`, `SettingsScreen`, `EnergyModel` | shift math (3 tests) |
| **5 · Gap handling** | ✅ **Done.** Un-logged wake gaps capped at `MAX_RELIABLE_WAKE_HOURS` (20 h) so **S is carried** instead of decaying; derives an **`estimated`** display flag (no stored state), shown on Today | `Homeostat`, `EnergyModel`, `ScienceContent`, `HomeScreen` | gap clamp + flag tests (D-038) |
| **H · Hygiene** *(ongoing)* | Fold provenance; de-duplicate docs; add a doc-map + precedence block to `AGENTS.md` | `*.md` | — |

---

## 10. Values scorecard

| Value | Before | After |
|---|---|---|
| Research over assumption | Partial (right papers, wrong model) | ✅ correct model (TPMA), honest lineage |
| Explainability | Strong | ✅ stronger (physiology, not bookkeeping) |
| **Honest uncertainty** | **Weak** | ✅ bands + confidence |
| Mental-health safety | Unaddressed | ✅ pressure framing + nuance notes |
| **Acceptance over optimisation** (new, D-024) | **Absent (debt/score frame)** | ✅ mirror, not scoreboard — guardrails G1–G10 |
| KISS (end user) | ✅ | ✅ preserved — complexity lives in `domain/` |

---

## 11. Locked decisions (see DECISIONS.md)

The four open questions from review were decided in favour of the recommended option; each is
recorded as a numbered decision.

1. **Pressure display unit → relative index (0–100 + band), not hours.** Honest (a bounded
   relative state, not false-precise owed hours). *(D-021)*
2. **Sleep inertia visibility → dropped.** Process W did not validate in the source (Ingre
   2014) and is wrong-signed on an alertness scale, so W is not modelled; S + C only. *(D-036,
   superseding D-023)*
3. **Need range source → both.** Population band (7–9 h) **and** a personalised band from
   logged long nights, each labelled for what it is. *(D-021)*
4. **Chronotype input → 3-way toggle now** (Early / Intermediate / Late), MEQ questionnaire
   later if wanted. *(D-022)*
5. **Ultradian (U) process → retired; 12 h harmonic → dropped.** U is not a separate process,
   and C's 12 h harmonic was dropped too — Ingre questioned it, and C is a plain 24 h cosine; the
   post-lunch dip is not separately modelled. *(D-029, D-037)*

---

## 12. References

**Verified this session** (deep-linked or primary-extracted):
- Borbély, A. A. (1982). *A two process model of sleep regulation.* Human Neurobiology, 1(3), 195–204.
- Borbély, A. A., Daan, S., Wirz-Justice, A., & Deboer, T. (2016). *The two-process model of sleep regulation: a reappraisal.* J Sleep Res, 25(2), 131–143.
- **Åkerstedt, T., Folkard, S., & Portin, C. (2004).** *Predictions from the three-process model of alertness.* Aviat Space Environ Med, 75(3 Suppl), A75–A83. *(constants extracted)*
- Drake, C., et al. (2013). *Caffeine effects on sleep taken 0, 3, or 6 hours before going to bed.* J Clin Sleep Med, 9(11), 1195–1200.
- Hirshkowitz, M., et al. (2015). *NSF sleep time duration recommendations.* Sleep Health, 1(1), 40–43.
- Watson, N. F., et al. (2015). *Recommended Amount of Sleep for a Healthy Adult* (AASM/SRS). Sleep, 38(6), 843–844.
- Van Dongen, H. P. A., et al. (2003). *Sleep debt: Theoretical and empirical issues.* Sleep and Biological Rhythms, 1, 5–13.
- Fjell, A. M., & Walhovd, K. B. (2024). *Individual sleep need is flexible and dynamically related to cognitive function.* Nat Hum Behav, 8(3), 422–430.
- Scott, H., & Perlis, M. (2025). *The Sleep Opportunity, Need and Ability (SONA) Theory.* J Sleep Res, 34. *(need "cannot currently be directly measured")*
- Lewy, A. J., & Sack, R. L. (1989). *The dim light melatonin onset (DLMO) as a marker for circadian phase position.* Chronobiol Int, 6(1), 93–102.
- Burgess, H. J., & Eastman, C. I. (2005). *The dim light melatonin onset following fixed and free sleep schedules.* J Sleep Res, 14(3), 229–237.
- Ingre, M., et al. (2014). *Validating and Extending the Three Process Model of Alertness in Airline Operations.* PLoS ONE, 9(10), e108679. *(U caveat, §2)*
- Guzzetti, J. R., & Banks, S. (2023). *Dynamics of recovery sleep from chronic sleep restriction.* Sleep Advances, 4, zpac044. doi:10.1093/sleepadvances/zpac044 *(recovery not 1:1)*
- Monk, T. H. (2005). *The post-lunch dip in performance.* Clin Sports Med, 24(2), e15–e23. *(dip = 12 h harmonic of the circadian system)*
- PLoS ONE (2015). *Afternoon nap and bright light exposure improve cognitive flexibility post lunch*, 10(5):e0125359. *(corroborates: dip reflects the 12 h harmonic, not meal)* `[verify author]`
- Hilditch, C. J., & McHill, A. W. (2019). *Sleep inertia: current insights.* Nat Sci Sleep, 11, 155–165.
- Kitamura, S., et al. (2016). *Estimating individual optimal sleep duration and potential sleep debt.* Sci Rep, 6, 35812. doi:10.1038/srep35812 *(need-estimation concept)*

**Purpose & framing evidence** (full table with confidence in [`PURPOSE.md`](PURPOSE.md) §6.1):
- Baron, K. G., et al. (2017). *Orthosomnia: Are Some Patients Taking the Quantified Self Too
  Far?* J Clin Sleep Med, 13(2), 351–354. doi:10.5664/jcsm.6472
- Espie, C. A., et al. (2006). *The attention–intention–effort pathway …* Sleep Med Rev, 10(4).
- Etkin, J. (2016). *The Hidden Cost of Personal Quantification.* J Consumer Research, 42(6).
- Chinoy, E. D., et al. (2021). *Performance of seven consumer sleep-tracking devices …* Sleep, 44(4).
- Kabat-Zinn, J. (2013). *Full Catastrophe Living* (rev. ed.; orig. 1990). Bantam. — MBSR
  attitudinal foundations.
- ACT for insomnia: El Rafihi-Ferreira, R., et al. (2023). *… pilot RCT of ACT vs CBT for chronic
  insomnia.* Behav Sleep Med, 21(2), 193–207; Barroso, D., et al. (2026). *… updated meta-analysis
  of RCTs.* J Clin Sleep Med, 22, 132. (CBT-I remains first-line — D-026.)

**Verification status (2026-12-09):** ✅ Åkerstedt & Folkard (1995) = Sleep 18(1):1–6;
✅ Chinoy 2021 = Sleep 44(4):zsaa291; ✅ Kabat-Zinn MBSR = *Full Catastrophe Living* (rev. ed.,
2013, Bantam); ✅ Hirshkowitz 2015 pages confirmed 40–43. **Still open:** the **OCR caveat** in §2.1
(chronotype offset now anchored to Mongrain et al. 2004, ≈2 h between extremes) (re-read the printed
table before coding). Full ledger: [`CITATIONS.md`](CITATIONS.md).

---

## Appendix A — TPMA equations, verbatim extract

From Åkerstedt, Folkard & Portin (2004), "The parameters of the model are as follow (default
values within parentheses)":

- `S = L + (Sa − L)·e^(−0.0353t)` — Sa = value of S at awakening (default 14); L = lower asymptote
  (2.4); t = time since awakening. *(Decays 14 → 2.4. An earlier transcription, `Sa − L·e^(−…)+L`,
  was wrong — it asymptotes to 16.4.)*
- `S′ = ha − (ha − Sr)·e^(−0.381t)` — Sr = value of S at retiring (7.96); ha = upper
  asymptote (14.3); t = time since falling asleep.
- `C = M·cos((t − p) · 2π/24)` — M = amplitude (2.5); p = acrophase (decimal hours);
  t = time of day (decimal hours). **S + C = the alertness prediction (excluding W).**
- ~~`U = Um − Ua·cos{ 2π/12 · [t − (p − pU)] }`~~ — **retired (D-029), shown for reference.**
  Um = −0.5; Ua = 0.5. The plan first folded the dip into **C** as a 12 h harmonic; it was
  **dropped (D-037)**.
- **Brake (recovery split):** `bl = 12.2` — sleep recovery uses S′₁ while S′ < bl, then S′₂.
- **KSS transfer:** `KSS = a + b·A`, a = 10.6, b = −0.6. *(Not shipped by the app.)*
- `W = WInit·e^(−WDecay·t)` — WInit = 5.7; WDecay = 0.65692; t = time since awakening.
- Scale: 1 = extreme sleepiness, 7 = sleepiness threshold (EOG slow eye movements),
  14 = high alertness.
