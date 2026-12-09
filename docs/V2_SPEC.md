# Sleep Ledger v2 — Target-State Spec (DRAFT)

> **Transient / planned — not shipped.** This describes the *intended* v2 result. `app/` still
> computes v1.0 (debt / two-process). At **Phase 1+2** this spec folds into `README.md` (features),
> `ARCHITECTURE.md` (data & state) and `ROADMAP.md` (delivery), then is **deleted** — mirroring how
> `SCIENCE_PLAN.md` collapses into `SCIENCE.md`. Decisions: **D-033** (constants), **D-034** (energy
> output), **D-035** (Process-S). Phase plan: `SCIENCE_PLAN.md` §9.

## 0. How to read this

- Every numeric constant is tagged **[verified]** (sourced — `CITATIONS.md`) or **[design]** (our
  choice, logged, D-027).
- Every screen element is checked against guardrails **G1–G10** (`PURPOSE.md` §4); the map is §6.
- Nothing here may introduce scores, targets-as-obligations, colour-grading, or comparison (G1–G3).

---

## 1. Model

### 1.1 The three processes
Alertness **A = S + C** (Process W dropped — **D-036**).

- **S — homeostatic alertness level (Process S).** High after sleep, easing while awake.
  - wake: `S = L + (Sa − L)·e^(−0.0353·t_wake)` — `L = 2.4`, `Sa = 14` (level at awakening),
    `t_wake` = h since waking. **[verified]**
  - sleep: `S = ha − (ha − Sr)·e^(−0.381·t_sleep)` — `ha = 14.3`, `Sr = 7.96`, `t_sleep` = h since
    sleep onset. **[verified]**
- **C — circadian.** `C = M·cos((t − p)·2π/24)`, `M = 2.5`, `p = 16.8` default acrophase.
  **[verified]** **No 12 h harmonic (D-037):** Ingre 2014 found the 12 h ultradian term only patched
  *default-phase* C misfit and dropped out under an adjusted C; C is a plain 24 h cosine and the
  post-lunch dip is not separately modelled.
- ~~**W — sleep inertia.**~~ **Not applied (D-036).** Ingre 2014 could not validate that W adds
  to the model, and on an alertness scale (higher = more alert) a decaying *positive* term peaks
  alertness at waking. Kept here for reference only (`W = WInit·e^(−WDecay·t)`, WInit = 5.7,
  WDecay = 0.65692; Åkerstedt 2004, D-033). If ever reinstated it must be **subtracted**.

### 1.2 Process-S representation — recompute from history (D-035)
**No persisted state.** On load, replay sessions in time order:

1. Seed `S` at the earliest main sleep onset = `Sr` (7.96).
2. Run the **sleep** branch to that session's wake time → `S_wake`.
3. Run the **wake** branch forward through the day → `S` at any instant.
4. Continue session by session; **gaps** (§1.4) are imputed, not skipped.

Deterministic; the JSON store is unchanged by this choice. "S carries across nights" is true without
storage.

### 1.3 Data model & schema
- `AppState(sessions, settings)` — unchanged.
- `SleepSession(id, start, end, nap)` — unchanged.
- `AppSettings` **adds** `chronotype: Chronotype = INTERMEDIATE` (`EARLY` / `INTERMEDIATE` / `LATE`),
  which phase-shifts C (§1.1) by a population-typical offset (**≈2 h between extremes**, Mongrain
  2004; exact per-step value **[design]**, D-022).
- **Schema stays v1.** The new setting is an *additive optional key*; absent → default on read. **No
  migration, no version bump.**

### 1.4 Gap handling (Phase 5)
Un-logged nights are **not** dropped (v1's bias). Impute a **habitual** night (circular-mean bedtime
+ typical recent duration) and mark the affected readouts **"estimated"**. This flag is a **derived
display attribute** — never stored state (§8).

### 1.5 Constants table
| Constant | Value | Tag |
|---|---|---|
| S wake rate | 0.0353 | [verified] |
| S lower asymptote `L` | 2.4 | [verified] |
| S upper asymptote `ha` | 14.3 | [verified] |
| S level at awakening `Sa` | 14 | [verified] |
| S recovery const | 0.381 | [verified] |
| S value at retiring `Sr` | 7.96 | [verified] |
| C amplitude `M` | 2.5 | [verified] |
| C acrophase `p` (default) | 16.8 | [verified] |
| ~~C 12 h harmonic `M₁₂`~~ | dropped | [design] — harmonic dropped (D-037) |
| ~~W init `WInit`~~ | 5.7 | [verified] — W dropped (D-036) |
| ~~W decay `WDecay`~~ | 0.65692 | [verified] — W dropped (D-036) |
| Chronotype step | ≈2 h between extremes | [design] (Mongrain 2004) |
| Index transform | `(A−1)/20·100`, clamp 0–100 | [design] |
| Band cuts | Lower 0–33 / Steady 34–66 / Higher 67–100 | [design] |
| Brake split `bl` (not shipped) | 12.2 | [verified; simplification — single exponential] |

---

## 2. Energy readout (D-034)

- **Index** = `clamp((A − 1)/20 · 100, 0, 100)` **[design transform]**.
- **Band** = *Lower* / *Steady* / *Higher* — headline form on Today. **No bare integer, no colour.**
- **Scrub** reveals the index, labelled **"relative index — simplified TPMA estimate"** (an integer is
  allowed only when labelled — D-021).
- **Confidence tags** (visible): timing **high**, pressure **medium**, personal need **low**.
- **Trend** = current band vs the same time-of-day median over the last 7 logged days **[design]** —
  shown as a neutral word, never an arrow-coloured judgement.

---

## 3. Screens (target IA)

Tabs unchanged: **Today · History · Learn · Settings**.

### 3.1 Today
- **Energy card (primary).** Band + trend + confidence tag; the 24 h curve (a *pattern* — allowed);
  scrub → labelled index; peak/dip shown as **ranges**; `NuanceNote` on "energy index" and "peak."
- **Sleep / need card.** Need shown as a **range** (population 7–9 h **and** a personal band, each
  labelled); last night positioned *within* the range. **No debt number, no "aim under X h," no
  red/green.** (Replaces v1's "Sleep debt" card.)
- **Tonight card.** "Protect tonight" framing (guidance, not arithmetic — D-020): wind-down window,
  caffeine cutoff *with its real spread*, target wake as a **gentle intention**.
- **Last night card.** Bed→wake, duration vs range.
- **Log sleep** button; **disclaimer footer** (`Safety.DISCLAIMER_SHORT`).
- Removes: `GoodGreen`/`BadRed` on the headline, `"Sleep debt"`, `"aim under 5h"`, `"Energy potential x/100"`.

### 3.2 History
Per-night rows: duration vs personal **range** (band, no grade); a pattern sparkline (trend, not a
score). Edit/delete retained. No streaks (`<none>` shown, not zero-filled).

### 3.3 Learn
Topics rewritten in **pressure** framing (`SCIENCE_PLAN` §4 nuance policy): "sleep debt" → "sleep
pressure"; "energy potential" → "energy index"; "paying back sleep debt" → recovery **asymmetry**.
Each topic carries source + confidence + `NuanceNote`. `Safety` copy retained (already clean, D-032).

### 3.4 Settings
**Chronotype** selector (Early / Intermediate / Late). Need override (framed as an optional band).
Target wake. Export/Import (unchanged). Erase all. **About**: full disclaimer + CBT-I signpost.

---

## 4. Feature set — in / out

**IN (v2):** TPMA core (S/C/W) · energy **index** as bands + labelled scrub · chronotype setting ·
confidence tags · `NuanceNote` · melatonin window (DLMO-anchored) · caffeine cutoff (with spread) ·
"protect tonight" guidance · manual need as a range · gap imputation + "estimated" flag · rewritten
Learn topics · disclaimer + CBT-I signpost.

**OUT (banned — G1–G3, §4.1):** sleep-**debt** number/ledger · "aim under X h" targets · red/green
scoring · streaks/badges/grades · social comparison/leaderboards · any single "sleep score" ·
"debt repayment planner" · deficit-shaming copy · precision/diagnostic claims.

---

## 5. Screens × guardrail map
| Guardrail (G1–G10) | Where honoured |
|---|---|
| G1 no scores/streaks/badges | Today headline = band; History has no streaks |
| G2 ranges, not targets | need = range; peak/dip = ranges; dentist "guardrails" |
| G3 neutral voice/colour | `GoodGreen`/`BadRed` removed from headlines; neutral copy |
| G4 opt-in, non-anxiety notifications | none by default (v2 ships no notifications) |
| G5 normalise variability | gaps imputed + explained, not flagged |
| G6 guidance not verdict | "you might / protect tonight," never "you failed" |
| G7 no social comparison | nothing shareable/ranked |
| G8 not diagnostic | persistent disclaimer + CBT-I signpost |
| G9 every number labelled an estimate | index labelled "relative index"; confidence tags |
| G10 data is the user's | on-device JSON, zero-permission, easy erase (unchanged) |

---

## 6. Open items (must close before/within Phase 1+2)
1. ~~W-decay~~ — **resolved:** `0.65692` per Åkerstedt 2004 caption (D-033). No longer blocking.
2. ~~**12 h harmonic amplitude**~~ — **resolved:** harmonic **dropped** (D-037); C is a plain
   24 h cosine. No longer blocking.
3. **Band cuts** (33/66) and **trend baseline** (7-day, same time-of-day) — confirm as design choices.
4. **Personal need-range algorithm** — v1's 75th-percentile rule is suspect; define a band + label.

## 7. Test plan
- **Re-baseline** the 25 existing JVM tests to v2 behaviour.
- New unit tests: S carry-over across nights; C pure 24 h cosine (D-037); shape test (no wake peak,
  D-036); band thresholds; chronotype phase-shift math; gap imputation.
- New guard test: **app-wide** scoreboard-word ban (not just 3 `Safety` strings) — the Phase 0.5 fix.
