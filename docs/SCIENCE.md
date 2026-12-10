# The Science (and the Model)

> **Documents the *shipped* model (v2 core).** This file describes **exactly what the app computes
> today**: the **three-process model of alertness (TPMA)**, reduced to its two-process core
> **`A = S + C`**. The v1.0 **sleep-debt ledger** and the old two-process energy curve are **gone**
> — replaced in Phase 1+2. The **honesty UI** (Phase 3, D-021), the **chronotype** phase-shift
> (Phase 4, D-022), and **gap handling** (Phase 5, D-038) have since shipped on top (decisions
> **D-020–D-038**). Forward-looking work (docs hygiene) lives in
> [`SCIENCE_PLAN.md`](SCIENCE_PLAN.md).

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

Canonical works behind the model. Standard, publicly documented sources — cite them, don't copy
from them (clean-room). **Verified 2026-12-09** against primary records (PubMed / Europe PMC /
publisher metadata); full provenance ledger in [`CITATIONS.md`](CITATIONS.md).

**Three-process model of alertness (TPMA)**
- Åkerstedt, T., & Folkard, S. (1995). *Validation of the S and C components of the three-process
  model of alertness regulation.* Sleep, 18(1), 1–6. doi:10.1093/sleep/18.1.1
- Åkerstedt, T., Folkard, S., & Portin, C. (2004). *Predictions from the three-process model of
  alertness.* Aviation, Space, and Environmental Medicine, 75(3, Suppl.), A75–A83.
- Ingre, M., et al. (2014). *Validating and extending the three-process model of alertness in
  airline operations.* PLoS ONE, 9(10), e108679. doi:10.1371/journal.pone.0108679

**Two-process basis**
- Borbély, A. A. (1982). *A two process model of sleep regulation.* Human Neurobiology, 1(3), 195–204.
- Borbély, A. A., Daan, S., Wirz-Justice, A., & Deboer, T. (2016). *The two-process model of sleep
  regulation: a reappraisal.* Journal of Sleep Research, 25(2), 131–143. doi:10.1111/jsr.12371

**Recommended sleep duration**
- Hirshkowitz, M., et al. (2015). *National Sleep Foundation's sleep time duration recommendations:
  methodology and results summary.* Sleep Health, 1(1), 40–43. doi:10.1016/j.sleh.2014.12.010
- Watson, N. F., et al. (2015). *Recommended Amount of Sleep for a Healthy Adult* (AASM/SRS
  consensus). Sleep, 38(6), 843–844. doi:10.5665/sleep.4716

**Melatonin timing / DLMO**
- Lewy, A. J., & Sack, R. L. (1989). *The dim light melatonin onset (DLMO) as a marker for
  circadian phase position.* Chronobiology International, 6(1), 93–102.
- Burgess, H. J., & Eastman, C. I. (2005). *The dim light melatonin onset following fixed and free
  sleep schedules.* Journal of Sleep Research, 14(3), 229–237.

**Caffeine and sleep**
- Drake, C., et al. (2013). *Caffeine effects on sleep taken 0, 3, or 6 hours before going to bed.*
  Journal of Clinical Sleep Medicine, 9(11), 1195–1200.

**Circadian alertness / post-lunch dip**
- Monk, T. H. (2005). *The post-lunch dip in performance.* Clinics in Sports Medicine, 24(2),
  e15–e23 — the dip is linked to the 12 h harmonic of the circadian system. *The app does **not**
  model it: the harmonic was dropped (D-037).*

> Reminder: the **specific constants** in this app that are *not* in the table above (the ± 30 min
> need band, the index transform and band cuts, the 120-min melatonin window) are **this project's
> own illustrative design**, not values taken from the literature. See "Known simplifications &
> caveats".
