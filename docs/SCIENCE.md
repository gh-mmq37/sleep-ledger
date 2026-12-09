# The Science (and the Model)

> **⚠ Documents the *shipped* v1.0 model — being reframed.** This file describes **exactly what
> v1.0 computes today**: the recency-weighted debt ledger and the two-process energy model. The
> model is being reframed toward the **three-process (TPMA)** approach — sleep **debt → sleep
> pressure**, **"energy %" → energy index** — under the *mirror, not scoreboard* stance.
> **The direction is [`SCIENCE_PLAN.md`](SCIENCE_PLAN.md)** (decisions **D-020–D-029**); this file
> will be rewritten in **Phase 1–2** when the code changes. Until then, read it as *"what ships,"*
> not *"what's planned."*

This document describes **exactly** what Sleep Ledger computes, so the numbers are never a
black box. Everything here is implemented in `domain/SleepMath.kt` and
`domain/EnergyModel.kt`. Constants are named in code and are meant to be tuned.

> **Clean-room note.** This is a transparent model built on *public, documented* sleep
> science. It is **not** any commercial product's algorithm, and it will produce **different
> numbers** than other apps. It is an educational guide, **not a medical device**.

---

## 1. Sleep need

Your personal nightly target, in minutes.

- **Auto (default):** take the nightly durations of up to the **30 most recent** main
  (non-nap) sleeps, sort them, and pick the **75th percentile**. Rationale: on unrestricted
  nights people drift toward their true need, so the upper end approximates it.
- Requires **at least 7 nights** of history; otherwise falls back to **8h**.
- Clamped to **6.5h – 10h** (`MIN_NEED_MIN` .. `MAX_NEED_MIN`).
- **Manual override:** the user can set any value; this wins over the estimate.

Constants: `DEFAULT_NEED_MIN = 480`, `MIN_NEED_MIN = 390`, `MAX_NEED_MIN = 600`.

Source: duration guidance from the National Sleep Foundation / AASM (roughly 7-9h for
adults). The *estimation method* is this app's own design.

## 2. Sleep debt

A rolling, **recency-weighted** total of missed sleep, in minutes.

```
debt = sum over n in 0..13 of  weight(n) * (need - sleptOnDay[n])
weight(n) = 0.9 ^ n          # today's night weighs 1.0, 13 nights ago weighs ~0.25
debt = max(debt, 0)          # no negative debt
```

- Window: **14 nights** (`DEBT_WINDOW_NIGHTS`).
- Decay: **0.9** per night (`RECENCY_DECAY`) — recent nights count more.
- Nights are keyed by the **local calendar date the sleep *ended*** (the "wake date").
- **Un-logged nights are skipped**, not imputed. A gap neither adds nor subtracts debt.
- Floored at 0 — surplus sleep reduces debt but never goes negative.

Status labels (`debtLabel`): `<= 1h` "Rested", `<= 5h` "Low", `<= 8h` "Moderate", else "High".
`GOOD_DEBT_HOURS = 5.0` is the "aim under" guidance shown in the UI.

## 3. Melatonin window

An estimate of the ~2h window before habitual sleep onset when sleep comes easiest — a proxy
for **DLMO** (dim-light melatonin onset).

- Take the **last 7** main bedtimes and compute their **circular mean** (so 11:30pm and
  12:30am average correctly across midnight).
- Window = `[bedtime - 120min, bedtime)`.
- Falls back to a **23:00** bedtime if there is no history.

Source: DLMO / melatonin timing research. Using habitual sleep onset as a DLMO proxy is a
standard simplification.

## 4. Recommended bedtime, caffeine cutoff

- `recommendedBedtime = targetWake - sleepNeed` (mod 24h).
- `caffeineCutoff = recommendedBedtime - 8h` (`CAFFEINE_LEAD_MIN = 480`).

Source: caffeine half-life is roughly 5-6h, so an 8h lead keeps most of it out of sleep.

## 5. Energy Potential (0-100) — the two-process model

Combines three terms:

```
C        = circadian alertness at the current hour (0..1, interpolated from a 24-value table)
base     = 30 + 70 * C
homeo    = 25 * clamp(hoursAwake / 16, 0..1)      # Process S: sleep pressure grows while awake
debtPen  = 30 * clamp(debtHours / 10, 0..1)       # debt lowers the whole curve
energy   = clamp(base - homeo - debtPen, 0, 100)
```

- **Process C (circadian):** a fixed 24-value qualitative template with an early-morning
  trough (~04:00), a late-morning peak (~10:00), a post-lunch dip (~14:00), and a second
  wind (~17:00). It is **not personalized** to the user's chronotype.
- **Process S (homeostatic):** grows linearly with hours awake, saturating at 16h.
- **Debt penalty:** higher debt lowers overall energy and damps the peaks.

Source: the two-process model of sleep regulation (Borbely, 1982). The specific constants
(base 30, 70, 25, 30, saturations) are **illustrative** and chosen to produce sane-looking
0-100 output, not fit to data.

### The 24-hour curve

`EnergyModel.dayCurve(hoursAwakeNow, nowHourFraction, debtHours)`:

1. Infer the day's wake time-of-day: `wakeTod = now - hoursAwake (mod 24)`.
2. For each hour `h` in 0..23:
   - if `h < wakeTod` (before today's wake — you were asleep): `awake = 0`;
   - otherwise: `awake = h - wakeTod`.
   Then `energy(h, awake, debt)`.

So hours **before** you woke carry **no** homeostatic penalty — they show only the circadian
shape (Process C) and the curve rises steadily once the day's wake time is reached. (Earlier
builds applied a large "hours awake" value to the pre-wake hours, which wrongly flattened the
early-morning part of the curve; a unit test now guards this.)

`peakHour` searches 06:00-21:00 for the max; `dipHour` searches 11:00-17:00 for the min.

---

## Known simplifications & caveats (read before trusting a number)

1. **Fixed circadian template.** Everyone gets the same shape; real chronotypes differ
   (morning larks vs night owls). A future version could shift the template by habitual
   bedtime.
2. **Homeostatic + debt double-count.** Time awake and debt both reduce energy, and they are
   correlated, so the penalty is somewhat conservative.
3. **No next-sleep modeling.** The curve assumes you stay awake; it does not show the energy
   you'd have after a nap or a full night.
4. **Debt ignores gaps.** Missing nights are skipped. A user who logs sporadically will see a
   debt that reflects only the nights they logged.
5. **Sleep need is a heuristic.** The 75th-percentile-of-30-nights rule is a reasonable proxy,
   not a measurement.
6. **Naps are stored but not yet modeled.** They are excluded from need estimation and do not
   currently reduce debt or boost energy.
7. **Timezone/DST.** Times are stored as epoch millis; day bucketing uses the device's current
   zone. Traveling across zones can re-bucket old nights.

## Provenance (claim → source → confidence)

What each shipped v1.0 output rests on, and how much to trust it. **Confidence grades our use of
the evidence for *this app*** — it is not a grade of the underlying study quality. The full
claim-by-claim ledger is [`CITATIONS.md`](CITATIONS.md); this is the reader's summary.

| Output | Source | Confidence |
|---|---|---|
| Sleep-need estimate (75th pct of ~30 nights) | Duration guidance: NSF/AASM; *estimation method* = this app | **Design choice, not literature** |
| "Sleep debt" (recency-weighted 14-night total) | "Sleep debt" is poorly defined (Van Dongen 2003) | Low (construct); model = **design choice** |
| Melatonin window (bedtime − 2 h as a DLMO proxy) | Lewy & Sack 1989; Burgess & Eastman 2005 | Medium |
| Caffeine cutoff (bedtime − 8 h) | Caffeine half-life ≈ 5–6 h | Medium |
| Recommended bedtime (wake − need) | Arithmetic; no independent source | **Design choice** |
| Energy Potential (two-process model + constants) | Borbély 1982; constants = this app | Model High; constants **design choice** |
| Fixed circadian template (not personalised) | Simplification — see caveat #1 | **Design choice** |

> **Phase 1–2 note:** the debt ledger and the two-process energy model will be replaced by the
> three-process (TPMA) approach. This table will be rewritten at that point — see
> [`SCIENCE_PLAN.md`](SCIENCE_PLAN.md).

## If you change the model

- Keep constants **named** and documented here.
- Prefer transparent, explainable changes over "fitted" ones.
- Update this file and the in-app `ScienceContent.kt` text together, so the app and docs agree.

---

## References

Canonical works behind the model. Standard, publicly documented sources — cite them, don't copy
from them (clean-room). **Verified 2026-12-09** against primary records (PubMed / Europe PMC /
publisher metadata); full provenance ledger in [`CITATIONS.md`](CITATIONS.md).

**Two-process model**
- Borbély, A. A. (1982). *A two process model of sleep regulation.* Human Neurobiology,
  1(3), 195–204.
- Borbély, A. A., Daan, S., Wirz-Justice, A., & Deboer, T. (2016). *The two-process model of
  sleep regulation: a reappraisal.* Journal of Sleep Research, 25(2), 131–143. doi:10.1111/jsr.12371

**Three-process model (TPMA)**
- Åkerstedt, T., & Folkard, S. (1995). *Validation of the S and C components of the three-process
  model of alertness regulation.* Sleep, 18(1), 1–6. doi:10.1093/sleep/18.1.1
- Åkerstedt, T., Folkard, S., & Portin, C. (2004). *Predictions from the three-process model of
  alertness.* Aviation, Space, and Environmental Medicine, 75(3, Suppl.), A75–A83.

**Recommended sleep duration**
- Hirshkowitz, M., et al. (2015). *National Sleep Foundation's sleep time duration
  recommendations: methodology and results summary.* Sleep Health, 1(1), 40–43.
  doi:10.1016/j.sleh.2014.12.010
- Watson, N. F., et al. (2015). *Recommended Amount of Sleep for a Healthy Adult* (AASM/SRS
  consensus). Sleep, 38(6), 843–844. doi:10.5665/sleep.4716

**Melatonin timing / DLMO**
- Lewy, A. J., & Sack, R. L. (1989). *The dim light melatonin onset (DLMO) as a marker for
  circadian phase position.* Chronobiology International, 6(1), 93–102.
- Burgess, H. J., & Eastman, C. I. (2005). *The dim light melatonin onset following fixed and free
  sleep schedules.* Journal of Sleep Research, 14(3), 229–237.

**Caffeine and sleep**
- Drake, C., et al. (2013). *Caffeine effects on sleep taken 0, 3, or 6 hours before going to
  bed.* Journal of Clinical Sleep Medicine, 9(11), 1195–1200.

**Circadian alertness / dip**
- Åkerstedt & Folkard (1995) for the S/C validation (above); **Monk, T. H. (2005).** *The
  post-lunch dip in performance.* Clinics in Sports Medicine, 24(2), e15–e23 — the dip is linked to the
  **12 h harmonic of the circadian system** (see `SCIENCE_PLAN.md` §2.2a) — *the app does **not**
  model it: the harmonic was dropped (D-037)*.

> Reminder: the **specific constants** in this app (decay 0.9, 75th-percentile need, 120-min
> melatonin window, energy coefficients) are **this project's own illustrative design**, not
> values taken from the literature. See "Known simplifications & caveats" above.
