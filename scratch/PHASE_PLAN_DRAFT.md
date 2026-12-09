# SleepLedger — Revised Phase Plan (WORKING DRAFT)

**Status:** transient working note, written 2026-12-09. Fold into `docs/SCIENCE_PLAN.md` §9 once finalized — safe to delete afterward. Kept here so the plan survives session summarization.

## A. Locked this session — constants (verified vs Ingre et al. 2014, PLoS ONE 9(10):e108679)
Ingre 2014 restates the published TPM default parameters (co-author: Åkerstedt). Values:

- S (wake): decay `d = -0.0353`; lower asym `la = 2.4`; upper asym `ha = 14.3`; value at retiring `Sr = 7.96`
- S' (sleep recovery): const `g ≈ -0.3813`
- C (circadian): amplitude `Ca = 2.5`; mesor `0`; default acrophase `p = 16.8`
- W (inertia): init `WInit = 5.7`; decay `WDecay = 0.65692` **(RESOLVED — Åkerstedt 2004)**
- U (ultradian): amplitude `Ua = 0.5`; mesor `Um = -0.5`  ← mesor is NOT unknown (contra D-029 rationale)
- Brake: split at `bl = 12.2` (app simplifies to single exponential — name this simplification)
- KSS transfer: `a = 10.6`, `b = -0.6`

### Findings
1. **S-equation:** `SCIENCE_PLAN` §2.1 is correct; **Appendix A is wrong** (its form asymptotes to 16.4). Fix the appendix.
2. **U retirement (D-029):** rationale "we'd have to invent the mesor" is factually off (`Um = -0.5` exists). Decision still stands — on the stronger ground that Ingre's result reduces the model to **S + C** with chronotype-adjusted phase. Reword D-029.
3. **W decay:** RESOLVED — Åkerstedt 2004 caption: `WInit = 5.7, WDecay = 0.65692` (matches the app); Ingre’s −1.51 is a re-estimate.

## B. Locked this session — open product questions
- **Q1 Energy output:** band-primary, numeric secondary & labelled ("relative index — simplified TPMA estimate"); **no colour grading**. Needs a D-0xx entry.
- **Q2 Process-S representation:** **recompute deterministically from logged history** (replay sessions); no persistence; JSON stays **v1** (sessions + settings); add optional `chronotype` setting; un-logged nights imputed + carry a derived "estimated/unknown" **display** flag (§8). Needs a D-0xx entry.

## C. Revised phase plan
| Phase | Goal | Gate / dep | vs prior |
|---|---|---|---|
| −1 Verify constants | Apply verified values; fix App. A S-eqn; W decay RESOLVED (0.65692); add p=16.8, Um=−0.5, brake note; cross-ref Ingre in CITATIONS | — | DONE |
| 0.5a · v2 spec | Transient target-state spec: data model (recompute-S), screen IA, feature in/out list, constants table | −1 + Q1/Q2 | NEW (was implicit) |
| 0.5b De-score surface | Remove red/green + "aim under 5h"; band energy; app-wide scoreboard test | 0 (partial) | NEW |
| 1+2 Rename + TPMA | Rename debt→pressure, energy→index; implement S/C(+12h)/W; delete debt; **merge SCIENCE_PLAN→SCIENCE**; re-baseline 25 tests | 0, 0.5 | as-is + merge |
| 3 Honesty UI | Bands, confidence tags, NuanceNote component | 1+2 | as-is |
| 4 Chronotype | AppSettings.chronotype; phase-shift C (≈2 h, Mongrain 2004) | 1+2 | as-is |
| 5 Gap handling | Impute + unknown display flag | 1+2 | as-is |
| H Hygiene | Fold provenance; dedupe docs; doc-map/precedence block | ongoing | folds old P6 |

**Ordering rule:** 1+2 land together (the numbers change).

## D. Open
- ~~W decay constant~~ RESOLVED (0.65692, Åkerstedt 2004).
- Q1/Q2 require decision-log entries before implementation.
- Constants proof-read against 2004 printed table (Ingre = restatement, not primary).
