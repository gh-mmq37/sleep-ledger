# Citation Provenance Ledger

**Purpose.** A single, auditable list of every external source the Sleep Ledger relies on, what
each is used for, and how far it has been verified. This implements the **provenance discipline**
of **D-027** (claim → source → confidence) and records the **citation verification pass** (**D-030**).

**Single source.** By the doc-precedence rule ([`AGENTS.md`](AGENTS.md)), other docs **link here**
instead of repeating these references.

**Method.** Verified **2026-12-09** against primary/authoritative records via **PubMed /
Europe PMC / Semantic Scholar** and **publisher metadata** (not search snippets alone). This is a
**verification pass**, *not* a PRISMA systematic review — we confirmed the specific works we cite;
we did not exhaustively search the field.

**Legend.**
- ✅ **Verified** — authors, year, journal, volume/pages (or DOI) confirmed from a primary record.
- 🟡 **Verified (minor)** — confirmed, with a small open detail (e.g. exact DOI) flagged inline.
- ⚪ **General** — a *type* of source (e.g. "standard practice"), not one specific citation.
- ❌ **Unverified** — could not be confirmed; treat with caution.

---

## A. Core model — three-process model of alertness (TPMA)

| # | Full reference | Used for | ✓ | Confidence |
|---|---|---|---|---|
| A1 | Borbély, A. A. (1982). A two-process model of sleep regulation. *Human Neurobiology*, 1(3), 195–204. | Two-process foundation (S, C) | ✅ | High |
| A2 | Borbély, A. A., Daan, S., Wirz-Justice, A., & Deboer, T. (2016). The two-process model of sleep regulation: a reappraisal. *J Sleep Res*, 25(2), 131–143. doi:10.1111/jsr.12371 | Modern reappraisal of S/C | ✅ | High |
| A3 | Åkerstedt, T., & Folkard, S. (1995). Validation of the S and C components of the three-process model of alertness regulation. *Sleep*, 18(1), 1–6. doi:10.1093/sleep/18.1.1 | S/C validation | ✅ | High |
| A4 | Åkerstedt, T., Folkard, S., & Portin, C. (2004). Predictions from the three-process model of alertness. *Aviat Space Environ Med*, 75(3 Suppl), A75–A83. | The constants we implement | ✅ | High (all defaults confirmed; 2026-12-09 — D-033) |
| A5 | Ingre, M., et al. (2014). Validating and extending the three-process model of alertness in airline operations. *PLoS ONE*, 9(10), e108679. doi:10.1371/journal.pone.0108679 | **Could not validate W** (→ dropped, D-036); found the 12 h **U** term patched only *default-C* misfit (→ harmonic dropped, D-037); constants cross-check (D-033) | ✅ | High (validation) |
| A6 | Monk, T. H. (2005). The post-lunch dip in performance. *Clin Sports Med*, 24(2), e15–e23. | Dip = 12 h harmonic of the circadian system | ✅ | High |

## B. Recommended sleep duration

| # | Full reference | Used for | ✓ | Confidence |
|---|---|---|---|---|
| B1 | Hirshkowitz, M., et al. (2015). National Sleep Foundation's sleep time duration recommendations. *Sleep Health*, 1(1), 40–43. doi:10.1016/j.sleh.2014.12.010 | 7–9 h range | ✅ | High |
| B2 | Watson, N. F., et al. (2015). Recommended Amount of Sleep for a Healthy Adult (AASM/SRS). *Sleep*, 38(6), 843–844. doi:10.5665/sleep.4716 | Adult ≥7 h recommendation | ✅ | High |

## C. Sleep-tracking accuracy & the measured self

| # | Full reference | Used for | ✓ | Confidence |
|---|---|---|---|---|
| C1 | Chinoy, E. D., et al. (2021). Performance of seven consumer sleep-tracking devices compared with polysomnography and actigraphy. *Sleep*, 44(4), zsaa291. doi:10.1093/sleep/zsaa291 | Trackers **overestimate** sleep (poor wake detection; >90% sens, 29–52% spec) | ✅ | High |
| C2 | Schyvens, A. M., et al. (2025). A performance validation of six commercial wrist-worn wearable sleep-tracking devices for sleep-stage scoring vs polysomnography. *Sleep Advances*, doi:10.1093/sleepadvances/zpaf021 *(= PMC12038347)* | Corroborates device limits | 🟡 | Medium-High |
| C3 | Baron, K. G., et al. (2017). Orthosomnia: are some patients taking the quantified self too far? *J Clin Sleep Med*, 13(2), 351–354. doi:10.5664/jcsm.6472 | Fixation on scores can worsen sleep | ✅ | High (phenomenon) |
| C4 | Jahrami, H., et al. (2024). Prevalence of orthosomnia in a general population sample. *Brain Sciences*, 14(11), 1123. doi:10.3390/brainsci14111123 | Orthosomnia prevalence: **3.0% → 8.6%** (n=523) | ✅ | Medium-High |
| C5 | Etkin, J. (2016). The hidden cost of personal quantification. *J Consumer Research*, 42(6), 967–984. doi:10.1093/jcr/ucv095 | Measurement undermines intrinsic motivation | ✅ | High (mechanism); extrapolated to sleep |
| C6 | Van Dongen, H. P. A., et al. (2003). The cumulative cost of additional wakefulness… *Sleep and Biological Rhythms*, 1(1), 5–13. | "Sleep debt" is poorly defined → drop it (D-020) | ✅ | High |

## D. Circadian phase / melatonin / caffeine / inertia

| # | Full reference | Used for | ✓ | Confidence |
|---|---|---|---|---|
| D1 | Lewy, A. J., & Sack, R. L. (1989). The dim light melatonin onset (DLMO) as a marker for circadian phase position. *Chronobiol Int*, 6(1), 93–102. | DLMO = gold-standard phase marker | ✅ | High |
| D2 | Burgess, H. J., & Eastman, C. I. (2005). The dim light melatonin onset following fixed and free sleep schedules. *J Sleep Res*, 14(3), 229–237. | Practical DLMO estimation | ✅ | High |
| D3 | Drake, C., et al. (2013). Caffeine effects on sleep taken 0, 3, or 6 hours before going to bed. *J Clin Sleep Med*, 9(11), 1195–1200. | Caffeine lead-time guidance | ✅ | High |
| D4 | Hilditch, C. J., & McHill, A. W. (2019). Sleep inertia: current insights. *Nat Sci Sleep*, 11, 155–165. | Process W (inertia) | ✅ | High |
| D5 | Mongrain, V., et al. (2004). Phase relationships between sleep-wake cycle and underlying circadian rhythms in morningness–eveningness. *J Biol Rhythms*, 19(3), 248–257. doi:10.1177/0748730404264365 | Chronotype phase offset ≈**2 h between extremes** (D-022) | ✅ | High |
| D6 | Roenneberg, T., et al. (2007). Epidemiology of the human circadian clock. *Sleep Med Rev*, 11(6), 429–438. doi:10.1016/j.smrv.2007.07.005 | Chronotype distribution / population spread | ✅ | High |

## E. Sleep need & recovery

| # | Full reference | Used for | ✓ | Confidence |
|---|---|---|---|---|
| E1 | Fjell, A. M., & Walhovd, K. B. (2024). Individual sleep need is flexible and dynamically related to cognitive function. *Nat Hum Behav*, 8(3), 422–430. | Need as a **range** (D-021) | ✅ | High |
| E2 | Scott, H., & Perlis, M. (2025). The Sleep Opportunity, Need and Ability (SONA) Theory. *J Sleep Res*, 34. | Need "cannot currently be directly measured" | ✅ | High |
| E3 | Kitamura, S., et al. (2016). Estimating individual optimal sleep duration and potential sleep debt. *Sci Rep*, 6, 35812. doi:10.1038/srep35812 | Optimal-duration estimation concept | ✅ | Medium-High |
| E4 | Guzzetti, J. R., & Banks, S. (2023). Dynamics of recovery sleep from chronic sleep restriction. *Sleep Advances*, 4, zpac044. doi:10.1093/sleepadvances/zpac044 | **Recovery is not 1:1** | ✅ | High |

## F. Philosophy & treatment (MBSR, ACT-I, CBT-I)

| # | Full reference | Used for | ✓ | Confidence |
|---|---|---|---|---|
| F1 | Kabat-Zinn, J. (2013). *Full Catastrophe Living: Using the Wisdom of Your Body and Mind to Face Stress, Pain, and Illness* (rev. ed.; orig. 1990). Bantam. | Non-striving / acceptance / letting go | ✅ | High (framework) |
| F2 | Rusch, H. L., et al. (2019). The effect of mindfulness meditation on sleep quality: a systematic review and meta-analysis of RCTs. *Ann N Y Acad Sci*, 1445(1), 5–16. doi:10.1111/nyas.13996 | Meditation has modest sleep signal | ✅ | Medium |
| F3 | Espie, C. A., et al. (2006). The attention–intention–effort pathway in psychophysiologic insomnia. *Sleep Med Rev*, 10(4), 215–245. doi:10.1016/j.smrv.2006.03.002 | Sleep *effort* backfires | ✅ | High (theory) |
| F4 | El Rafihi-Ferreira, R., et al. (2023). A pilot RCT of ACT vs CBT for chronic insomnia. *Behav Sleep Med*, 21(2), 193–207. doi:10.1080/15402002.2022.2071272 | ACT-I works; CBT-I still stronger | ✅ | Medium-High |
| F5 | Barroso, D., et al. (2026). Acceptance and commitment therapy for insomnia: an updated meta-analysis of RCTs. *J Clin Sleep Med*, 22, 132. doi:10.1007/s44470-026-00125-4 | ACT-I evidence base | ✅ | Medium-High |
| F6 | Spielman, A. J., Saskin, P., & Thorpy, M. J. (1987). Treatment of chronic insomnia by restriction of time in bed. *Sleep*, 10(1), 45–56. doi:10.1093/sleep/10.1.45 | Sleep-restriction therapy | ✅ | High |
| F7 | Carney, C. E., et al. (2012). The Consensus Sleep Diary: standardizing prospective sleep self-monitoring. *Sleep*, 35(2), 287–302. doi:10.5665/sleep.1642 | Sleep diaries are core CBT-I | ✅ | High |

## G. Framing & commentary

| # | Full reference | Used for | ✓ | Confidence |
|---|---|---|---|---|
| G1 | van der Helm, E. (2026). Research: Sleep deprivation is a leadership problem. *Harvard Business Review*, Oct 2026. | Rest instrumentalised as productivity input | ✅ | Medium (commentary) |
| G2 | HBR (2020). How the cult of sleep-deprivation affects work and mental health. *HBR* (podcast). | Origin of "cult of sleep deprivation" framing | ✅ | Medium (commentary) |
| G3 | Self-tracking / quantified-self wellbeing literature (incl. C5). | Mixed wellbeing effects; eudaemonic motivation | ⚪ | Medium |

---

## Corrections applied in this pass (D-030)

1. **Guzzetti & Banks (2023)** — recovery-sleep review was cited as *"Sleep Advances 2022"*; real
   citation is **2023**, *Sleep Adv* **4**, zpac044. *(Fixed in `SCIENCE_PLAN.md` §12.)*
2. **PMC12038347 → Schyvens et al. (2025)** — the vague "wrist-worn validation" entry is now a
   named source. *(`PURPOSE.md` §6.1 row 5.)*
3. **"Burgess et al. 2019" (vague) → removed**; DLMO entries are now **Lewy & Sack 1989** +
   **Burgess & Eastman 2005**. *(`SCIENCE.md` references.)*
4. **"Standard circadian alertness literature (to verify)" → pinned** to **Åkerstedt & Folkard
   (1995)** + **Monk (2005)**. *(`SCIENCE.md` references.)*
5. **Kabat-Zinn edition resolved** → rev. ed. **2013**, Bantam (orig. 1990).
5b. **Barroso 2026 journal/DOI reconciled** — it *is* *J Clin Sleep Med* (now published via
   Springer Nature; the `10.1007/` prefix is legitimate, confirmed at the DOI resolver).
5c. **Carney 2012 pages confirmed** — *Sleep* 35(2):287–302. **Chronotype offset anchored** to
   **Mongrain et al. 2004** (≈2 h between extremes; exact value is a design choice).
6. **ACT-I pinned** → El Rafihi-Ferreira et al. (2023) + Barroso et al. (2026) (were `[verify]`).
7. **U phase reference removed** from the chronotype section (`SCIENCE_PLAN.md` §6) — consistent
   with **D-029**.

## Still open

- **Chronotype phase-offset magnitude** — anchored to a source (Mongrain et al. 2004, ≈2 h between
  extremes), but the *exact* value we ship is a **design choice**, not a single-source constant.
- **W-decay constant — resolved.** Åkerstedt 2004 caption gives `WDecay = 0.65692` (matches the app);
  Ingre's `−1.51` is a re-estimate (**D-033**). *(All TPM constants are now confirmed.)*

*(Barroso 2026 and Carney 2012 are now fully verified.)*

*No citation in this project was invented; anything unconfirmed is marked `[verify]` above.*
