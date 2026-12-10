# The Science (and the Model)

> **Documents the *shipped* model (v2 core).** This file describes **exactly what the app computes
> today**: the **three-process model of alertness (TPMA)**, reduced to its two-process core
> **`A = S + C`**. The v1.0 **sleep-debt ledger** and the old two-process energy curve are **gone**
> — replaced in Phase 1+2. The **honesty UI** (Phase 3, D-021), the **chronotype** phase-shift
> (Phase 4, D-022), and **gap handling** (Phase 5, D-038) have since shipped on top (decisions
> **D-020–D-038**). The former forward-looking plan (`SCIENCE_PLAN.md`) has been **folded into
> this document** — every planned phase has shipped.

This document describes **exactly** what Sleep Ledger computes, so the numbers are never a black
box. Everything here is implemented in `domain/Homeostat.kt`, `domain/EnergyModel.kt` and
`domain/SleepMath.kt`. Constants are named in code and are meant to be tuned.

> **Clean-room note.** This is a transparent model built on *public, documented* sleep science. It
> is **not** any commercial product's algorithm, and it will produce **different numbers** than
> other apps. It is an educational guide, **not a medical device**.

---

## 1. Sleep need — shown as a range

Your personal nightly target, presented as a **range**, never a single target.

- **Auto (default):** take the nightly durations of up to the **30 most recent** main (non-nap)
  sleeps, sort them, and pick the **75th percentile**. Rationale: on unrestricted nights people
  drift toward their true need, so the upper end approximates it.
- Requires **at least 7 nights** of history; otherwise falls back to **8 h**.
- Clamped to **6.5 h – 10 h** (`MIN_NEED_MIN` .. `MAX_NEED_MIN`).
- **Manual override:** the user can set any value; this wins over the estimate.
- **Displayed range:** the estimate ± **30 min** (`NEED_BAND_HALF_WIDTH_MIN`), clamped — a
  *personal band*, shown alongside the population range **7–9 h** (`POPULATION_NEED_MIN/MAX`).

Constants: `DEFAULT_NEED_MIN = 480`, `MIN_NEED_MIN = 390`, `MAX_NEED_MIN = 600`.

Source: duration guidance from the National Sleep Foundation / AASM (roughly 7–9 h for adults).
The *estimation method* and the ± 30 min band are this app's own design.

## 2. Homeostatic alertness (Process S)

The homeostatic half of the model. **Convention (D-036):** S is a homeostatic **alertness level** —
*high* after sleep, **easing while awake**. It is therefore **not "sleep pressure"** in the Borbély
sense: Borbély's Process S *rises* during wakefulness; on an *alertness* scale the wake-dependence
runs the other way. Ingre et al. (2014) call it "the decline of alertness with time awake."

```
wake  (eases):  S = L + (SA - L) * e^(-S_WAKE_RATE * t_wake)      # t_wake = h since waking
sleep (repairs): S = HA - (HA - SR) * e^(-S_SLEEP_RATE * t_onset) # t_onset = h since sleep onset
```

- `S_WAKE_RATE = 0.0353`, `L = 2.4` (lower asymptote), `SA = 14.0` (level at awakening).
- `S_SLEEP_RATE = 0.381`, `HA = 14.3` (upper asymptote), `SR = 7.96` (level at retiring).

**Recomputed from history, never stored (D-035).** S is replayed deterministically from the logged
sessions on demand: seed at the earliest main sleep onset (`SR`), run the sleep branch to its wake,
run the wake branch forward, continue session by session. Because S resets at each sleep/wake
transition, its value at any instant depends only on the most recent transition. The JSON store is
unchanged by this choice.

**Cumulative effect emerges for free.** A short night means S does not fully recover, so the next
day starts lower. "Sleep pressure across nights" is thus a *property of the model*, not a separate
14-night ledger — which is how the v1.0 **debt ledger was deleted** (and with it the old
homeo/debt double-count). Naps are stored but **not** modelled here.

Source: Åkerstedt, Folkard & Portin (2004) constants; Ingre et al. (2014) validation. See
[`CITATIONS.md`](CITATIONS.md) group A.

## 3. Circadian alertness (Process C)

A plain **24 h cosine** — one peak per day.

```
C = C_AMP * cos((t - C_ACROPHASE) * 2π/24)     # t = time of day, decimal hours
```

- `C_AMP = 2.5` (amplitude), `C_ACROPHASE = 16.8` (default peak, decimal hours).
- So the modelled circadian **peak is mid-afternoon** (~16:48), the trough pre-dawn (~04:48).

**No 12 h harmonic (D-037).** The post-lunch dip is **not** separately modelled. Ingre et al. (2014)
found the 12 h ultradian term (U) was needed only to patch misfit in the *default-phase* C, and that
it "dropped out" under a phase-adjusted C — *"questioning the validity of a 12 h-ultradian
component."* Reusing the 24 h acrophase also mis-phased the dip (~11:00, not post-lunch). The dip
itself is real (Monk 2005); it is simply not claimed by this model.

**Personalised by a coarse chronotype (D-022).** A 3-way **Early / Intermediate / Late** setting
phase-shifts the acrophase: `acrophase = C_ACROPHASE + shift`, `shift ∈ {−1, 0, +1}` h — i.e. ≈2 h
between the extremes (Mongrain et al. 2004; the exact magnitude is a design choice). So an "Early"
user peaks ≈15:48 and a "Late" user ≈17:48. It is a *population-typical nudge*, not a measurement:
true chronotype needs a clinical marker (DLMO) or the MEQ.

## 4. Alertness and the energy index

```
A     = S + C                                     # alertness, published 1–21 scale (higher = more alert)
index = clamp((A - INDEX_MIN_A) / INDEX_SPAN * 100, 0, 100)   # 0–100 "energy index"
```

- `INDEX_MIN_A = 1.0`, `INDEX_SPAN = 20.0` — a linear map of the 1–21 alertness scale. **[design]**
- **Band** (`energyBand`): `≤ 33` "Lower", `≤ 66` "Steady", else "Higher" — neutral words, no colour,
  no grade (G2/G3). The index is a **relative** reading, shown as a band; the bare integer appears
  only when labelled (D-021, D-034).

**Process W (sleep inertia) is not applied (D-036).** A is an alertness scale, so layering a
decaying *positive* term spuriously peaked alertness at waking; Ingre et al. (2014) could not
validate W ("*We could not validate that the sleep inertia function (process W) adds to the
model*"). If ever reinstated, it must be **subtracted**. The brief post-waking fog is real but
short-lived and is **not modelled**.

### The 24-hour curve

`EnergyModel.dayCurve(sessions, nowMillis, zone)` builds a 24-point index curve for the local day:
each hour **recomputes S from history** at that instant, then applies `A = S + C`. Hours inside a
logged sleep run use the sleep branch (S repairing), so the pre-wake hours show the circadian shape
with a recovering S; once awake, S eases and the curve tracks the day. The curve is a **pattern**
(for peak/scrubbing), **not a score**. `peakHour` searches **06:00–21:00** for the maximum.

## 5. Melatonin window, recommended bedtime, caffeine cutoff

- **Melatonin window.** Take the **last 7** main bedtimes and compute their **circular mean** (so
  11:30 pm and 12:30 am average correctly across midnight). Window = `[bedtime − 120 min, bedtime)`.
  Falls back to a **23:00** bedtime with no history. A proxy for **DLMO**.
- **Recommended bedtime** = `targetWake − sleepNeed` (mod 24 h) — arithmetic, no independent source.
- **Caffeine cutoff** = `recommendedBedtime − 8 h` (`CAFFEINE_LEAD_MIN = 480`). Caffeine half-life
  is ~5–6 h, so an 8 h lead keeps most of it out of sleep.

Source: DLMO / melatonin timing research; caffeine pharmacokinetics. Using habitual sleep onset as
a DLMO proxy is a standard simplification.

---

## Known simplifications & caveats (read before trusting a number)

1. **Coarse chronotype only.** C's shape is fixed; only its phase moves, and only in three steps
   (±1 h, D-022). Real chronotypes vary continuously, so the peak can still be off by an hour or
   two. A measured chronotype (DLMO/MEQ) is future work.
2. **Post-lunch dip not modelled.** The 12 h harmonic was dropped (D-037); C carries only the 24 h
   fundamental. The dip is real but unclaimed by this model.
3. **No sleep inertia.** W is dropped (D-036); the app does not model the post-waking fog.
4. **No next-sleep modelling.** The curve assumes you stay awake; it does not show the energy you'd
   have after a nap or a full night.
5. **Gaps are carried, not skipped.** An un-logged wake gap longer than **20 h** is treated as
   implausible: S is held at that cap (not decayed toward the floor) and the reading is flagged
   **estimated** on Today. Derived only — no state is stored. (D-038)
6. **Sleep need is a heuristic.** The 75th-percentile-of-30-nights rule is a reasonable proxy, not a
   measurement; the ± 30 min band is a design choice.
7. **Naps stored but not modelled.** Excluded from need estimation; do not affect S or the curve.
8. **Timezone/DST.** Times are stored as epoch millis; day bucketing uses the device's current zone.
   Travelling across zones can re-bucket old nights.

## Model constants & equations (primary-source extract)

The exact equations and default constants behind the model, extracted from **Åkerstedt, Folkard &
Portin (2004)** (defaults in parentheses). Sources: [`CITATIONS.md`](CITATIONS.md).

| Component | Equation (as published) | Defaults |
|---|---|---|
| **C** (circadian) | `C = M · cos{ (t − p) · 2π/24 }` | M = **2.5**; p = **16.8** (default acrophase, decimal h); t = time of day |
| **S** (wake decay) | `S = L + (Sa − L) · e^(−0.0353·t)` | Sa = **14** (level at awakening); L = **2.4** (lower asymptote); t = h since awakening |
| **S′** (sleep recovery) | `S′ = ha − (ha − Sr) · e^(−0.381·t)` | Sr = **7.96** (at retiring); ha = **14.3** (upper asymptote); t = h since sleep onset |
| **A** (alertness) | `A = S + C` (excluding W) | scale 1–21; 1 = extreme sleepiness, **7** = sleepiness threshold (EOG slow eye movements), 14 = high alertness |

**Retired — shown for reference only:**
- ~~`U = Um − Ua·cos{ 2π/12 · [t − (p − pU)] }`~~ — the 12 h ultradian; **U retired (D-029)** and the
  12 h harmonic **dropped (D-037)** (the dip is not separately modelled). Um = −0.5; Ua = 0.5.
- ~~`W = WInit · e^(−WDecay·t)`~~ — sleep inertia; **not applied (D-036)** (unvalidated, wrong-signed
  on an alertness scale). WInit = 5.7; WDecay = 0.65692.

**Named simplifications.** Åkerstedt's *brake function* (recovery split at `bl = 12.2`) is collapsed
to a single exponential (D-033). The `KSS = a + b·A` transfer (a = 10.6, b = −0.6) is **not shipped**.

> **Constants — verification (2026-12-09).** Cross-checked against **Ingre et al. (2014)**
> (*PLoS ONE* 9(10):e108679) and the Åkerstedt 2004 caption; **all defaults confirmed** (`0.0353`,
> `2.4`, `14.3`, `0.381`, `7.96`, `2.5`, `16.8`, `WInit = 5.7`, `WDecay = 0.65692`, `Um = −0.5`).
> Ingre *re-estimates* the inertia term (`Wc = −5.72`, `Wd = −1.51`) — a different published
> parameterisation, not a contradiction; we follow the **2004 defaults**.

## Provenance (claim → source → confidence)

What each shipped output rests on, and how much to trust it. **Confidence grades our use of the
evidence for *this app*** — not the study quality. The full ledger is
[`CITATIONS.md`](CITATIONS.md).

| Output | Source | Confidence |
|---|---|---|
| Homeostatic alertness S (rates/asymptotes) | Åkerstedt, Folkard & Portin 2004; Ingre 2014 | **High** (published constants) |
| Circadian C (amplitude/acrophase) | Åkerstedt 2004; Mongrain 2004 (chronotype shift) | **High** (published) — phase coarse (3-way, D-022) |
| Alertness `A = S + C` | TPMA (Åkerstedt & Folkard) | **High** (model); index map = **design choice** |
| Energy index & bands | This app's linear transform + cuts | **Design choice, not literature** |
| Sleep-need estimate (75th pct of ~30 nights) + ± 30 min band | Duration guidance: NSF/AASM; *method/band* = this app | **Design choice, not literature** |
| Melatonin window (bedtime − 2 h as a DLMO proxy) | Lewy & Sack 1989; Burgess & Eastman 2005 | Medium |
| Caffeine cutoff (bedtime − 8 h) | Caffeine half-life ≈ 5–6 h | Medium |
| Recommended bedtime (wake − need) | Arithmetic; no independent source | **Design choice** |

## If you change the model

- Keep constants **named** and documented here.
- Prefer transparent, explainable changes over "fitted" ones.
- Update this file and the in-app `ScienceContent.kt` text **together**, so the app and docs agree.

---

## References

All sources — full bibliographic detail, each one's **verification status**, and the corrections
applied — are **single-sourced** in the provenance ledger: [`CITATIONS.md`](CITATIONS.md)
(claim → source → confidence; doc-precedence rule in [`AGENTS.md`](AGENTS.md)).

In one line each: the **constants** are Åkerstedt, Folkard & Portin (2004), validated by Ingre et
al. (2014); the **model** is the three-process model of alertness (Åkerstedt & Folkard, 1995); the
**need range** rests on NSF/AASM duration guidance; **melatonin/DLMO** timing is Lewy & Sack (1989)
+ Burgess & Eastman (2005); the **caffeine** lead-time is Drake et al. (2013). The post-lunch
**dip** (Monk 2005) is real but **not modelled** here (D-037).

> Reminder: the constants that are **not** literature (the ± 30 min need band, the index transform
> and band cuts, the 120-min melatonin window) are **this project's own design**. See "Known
> simplifications & caveats" above.
