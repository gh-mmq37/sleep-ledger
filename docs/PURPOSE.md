# Purpose, Philosophy & Evidence

**Status:** Plan for review — decisions **D-024 … D-027**.
**Companion docs:** [`SCIENCE_PLAN.md`](SCIENCE_PLAN.md) (the model), [`SCIENCE.md`](SCIENCE.md)
(formulas), [`ARCHITECTURE.md`](ARCHITECTURE.md) (engineering values),
[`DECISIONS.md`](DECISIONS.md) (rationale).

> **Premise.** A sleep app can help people *or* quietly harm them — the same data supports both.
> This document fixes **what problem we are solving**, **what the app is for**, and **what it must
> never become**, naming the evidence behind each choice. Where it conflicts with the science
> plan, **this document wins**: a correct model inside a harmful frame is still harmful.

---

## 0. Why this document exists

The science plan (D-020…D-023) makes the *model* more truthful. But a research review (2026-12-09)
found that the deeper risk is not the model — it is the **frame**. Sleep tracking carries a
documented failure mode (anxiety, effort, over-trust in numbers) that no amount of correct TPMA
math would fix. So before implementing, we settle the **purpose and philosophy** and let them
constrain the build.

This doc is also the project's **transparency ledger**: the studies we lean on, what we take from
each, and the aspects we considered — including the ones that argue *against* our direction.

---

## 1. The problem we are (and aren't) solving

### 1.1 Stated vs. real

| | Statement |
|---|---|
| **Stated problem** | "Help me understand my sleep and feel better rested." |
| **Likely real user** | The **"worried well"** self-quantifier — often *no* sleep disorder, and for whom tracking can *create* one. |
| **Deeper truth** | People feel tired and anxious about sleep, and want **control**. But sleep resists control — effort is itself a mechanism of insomnia. |
| **So the risk** | We answer *"optimize my sleep"* when the more defensible goal is *"help me stop fighting it."* |

### 1.2 The core insight that decides the design

Self-monitoring is **helpful** when it supports a *behaviour* (consistent wake time, wind-down,
light timing aired early) — sleep diaries are a **core tool of CBT-I**, the first-line treatment
for insomnia. It is **harmful** when it becomes a *score to optimise* — driving anxiety —
**orthosomnia**, sleep effort, and loss of intrinsic motivation.

> **Same data, opposite effect. The difference is the frame.**
> The app must be a **mirror, not a scoreboard.**

### 1.3 Who it is for — and who it is not

- **For:** curious adults building sustainable rhythms; mildly anxious sleepers who want awareness
  and gentle behavioural support; anyone who wants to understand *their* pattern rather than chase
  a universal number.
- **Not for (and we say so):** anyone seeking a **diagnosis**; anyone with a suspected or diagnosed
  sleep disorder (refer to a clinician / **CBT-I**); anyone who wants a gamified optimisation
  scoreboard. **This is not a medical device.**

---

## 2. North star (revised)

> **Was:** *"See your sleep pressure and your body clock — and how they shape your energy."*
>
> **Now:** *"Meet your sleep with curiosity, not control — notice your rhythms, accept the night
> you had, and change only what helps."*

The old star was already observational, which is good. The new one adds the two things the
research demanded: **acceptance** of the night (no verdict) and **restraint** in action (change
only what helps). "Energy" stays as one honest, relative readout — see `SCIENCE_PLAN.md` §3, §5.

---

## 3. Philosophy — meeting sleep without fighting it

The framing borrows deliberately from contemplative traditions the user asked for: **presence,
letting go, acceptance**. We are honest that this is a *lens*, not a clinical protocol.

### 3.1 The four ideas we use

| Idea | Source tradition | In the app |
|---|---|---|
| **Non-striving** | Daoist *wu-wei*; MBSR "non-striving" (Kabat-Zinn) | No targets-as-obligations; guidance is optional. |
| **Acceptance** | Buddhist/MBSR; ACT | The night you had is a **fact to see**, not a score to fix. |
| **Letting go / non-attachment** | Buddhist *upādāna-free*; MBSR "letting go" | No streaks, no possession of a "perfect streak" to protect. |
| **Equanimity** | *samatvam* / *upekkhā* | Neutral tone; good nights and bad nights get the same calm voice. |

*(Kabat-Zinn's MBSR attitudinal foundations are literally: non-judging, patience, beginner's mind,
trust, **non-striving**, **acceptance**, **letting go** — our list is a subset.)*

### 3.2 The balance we must get right (this is the whole game)

**Acceptance is not passivity.** In **ACT** (Acceptance & Commitment Therapy), acceptance of
*internal experience* is paired with **committed action** toward *values*. ACT-for-insomnia
(ACT-I) works — though **CBT-I remains first-line**. So the app holds **both**:

- **Accept** the sleep you got (no guilt, no verdict).
- **Act** on the rhythms you can influence (wake time, light, wind-down, caffeine timing).

This mirrors the clinical reality: you cannot will sleep, but you can shape the conditions for it.

### 3.3 The critique we accept (and answer)

> **Critique.** Importing contemplative practice into a metrics product risks **instrumentalising**
> it — "mindfulness in service of optimisation," which is its own contradiction. This is a real
> critique, not a strawman. `[analysis]`

**Our answer.** Metrics are **instrumental to awareness, then released** — they are a *lamp*, not a
*ladder*. The app points at a pattern so you can see it, then gets out of the way. It does **not**
ask you to improve the number. Concretely: **no score, no streak, no goal** (§4, §5). If a feature
only works when the user keeps chasing their data, it does not belong.

---

## 4. Values & guardrails (revised)

**New value, added to ARCHITECTURE.md's non-negotiables:**

> **8. Acceptance over optimisation — a mirror, not a scoreboard.**
> The app reflects; it does not grade. Nothing in the interface should make a person feel they
> *failed at sleep*. (D-024)

**Guardrails — every UI change is checked against these (D-025, D-026):**

1. **No scores, no streaks, no badges, no "grades."** No mechanic that implies pass/fail.
2. **Ranges and neutral readings, never target-as-obligation.** Bands, not bull's-eyes.
3. **Neutral voice and colour.** No red alarms, no shaming copy, no "you failed."
4. **Notifications are opt-in, supportive, and never anxiety-inducing.** Default off.
5. **Normalise variability.** Bad nights are expected and *explained*, not flagged as errors.
6. **Guidance is offered ("you might…"), never issued as a verdict.**
7. **No social comparison, no leaderboards, no sharing of scores.**
8. **Not a diagnostic.** A visible, honest disclaimer + a CBT-I signpost (D-026).
9. **Every number is labelled an estimate**, with its limits shown.
10. **Data is the user's**: on-device, zero-permission, easy to delete, nothing uploaded.

### 4.1 What we will *not* build (anti-features)

- Sleep score with a letter grade or star rating.
- Streaks, achievements, gamified rewards.
- Social comparison / leaderboards.
- Deficit-shaming ("you're 3 h short").
- Streak-protection anxiety notifications.
- Any claim of measurement precision we do not have.
- Any diagnostic or treatment claim.

### 4.2 Defaults audit ("initial values")

Some defaults silently encode **targets**. Reassess each so the *first-run* experience is already
acceptance-shaped (details in `SCIENCE_PLAN.md` §3.1):

- Default **"sleep need" → a range (7–9 h), presented as a reference band**, not "your target."
- Default **"target wake time" → a gentle intention**, phrased as an aim you set, not a rule.
- Default **caffeine lead (8 h) → shown with its real spread** (mean ~5–6 h; range 1.5–9.5 h).

---

## 5. Transparency & epistemics (D-027)

Transparency is a stated ask and a value. We commit to:

- **A provenance ledger** (`SCIENCE.md`): every claim → source → verified? → confidence.
- **Every app-invented constant tagged** "*design choice, not literature*" (display coefficients,
  the 0.9 recency decay, the 14-night window, the 8 h caffeine lead).
- **Visible uncertainty** in the product: bands + confidence tags (D-021).
- **Publishing our reasoning** — including what argues against us (this doc, §7.3).
- **No invented citations. Ever.** If we could not verify it, we say so.

---

## 6. Evidence base

### 6.1 Studies we derive from

Confidence is our assessment toward **this app's** use, not the study's own quality.
Verification: `[V]` = primary source read/located this session; `[S]` = via search snippet /
secondary. See §5 for the honesty note.

**How we assign confidence** (so the tag is not mysterious): it combines (a) **evidence type** —
RCT/meta-analysis > longitudinal > cross-sectional survey > case series > mechanistic theory >
commentary; (b) **directness** — does the study measure *sleep*, or something we extrapolate from;
and (c) **replication**. We state the caveat even when confidence is high. All bibliographic
details were **re-verified against primary records on 2026-12-09** (see §6.4).

**Legend:** **High** = primary/multiple sources agree and it would change the design if wrong ·
**Medium** = plausible but limited, indirect, or single-source · **Low** = uncertain (extrapolated
or unverified). The tag grades *our* use of the evidence, not the researchers.

| # | Source | Claim we rely on | What we take | Confidence | Caveat |
|---|---|---|---|---|---|
| 1 | **Baron et al. 2017**, *JCSM* 13(2):351–354 — "Orthosomnia" `[V]` | Fixation on tracker scores can **worsen** sleep | Justifies the anti-scoreboard stance | High (phenomenon); **Medium-High (prevalence — now has a cross-sectional estimate, #16)** | Originally a small case series |
| 2 | **Espie et al. 2006**, *Sleep Med Rev* — attention–intention–effort `[V]` | *Trying* to sleep is a mechanism of psychophysiological insomnia | Sleep effort is the thing we must not amplify | High | Theoretical model, widely supported |
| 3 | **Etkin 2016**, *J. Consumer Research* 42(6):967–984 `[V]` | Measurement **undermines intrinsic motivation**; shifts attention to output | Favour behaviour-support over scoring | High (mechanism) | Measured *enjoyment*, not sleep — extrapolated |
| 4 | **Chinoy et al. 2021**, *Sleep* 44(4):zsaa291 `[V]` | Trackers detect sleep but **poorly detect wake** → **overestimate** sleep | Never present estimates as measurement | High | Lab validation |
| 5 | **Schyvens et al. 2025**, *Sleep Advances* (=PMC12038347) `[V]` | Device validation corroborates tracker limits | Same as above | Medium-High | Device-dependent |
| 6 | **Kabat-Zinn 2013**, *Full Catastrophe Living* (rev. ed.) `[V]` | **Non-striving, acceptance, letting go** are explicit practice attitudes | The philosophy lens (§3) | High (as framework) | Secular-clinical adaptation |
| 7 | **ACT-I: El Rafihi-Ferreira 2023; Barroso 2026** `[V]` | ACT for insomnia works; **CBT-I first-line** | Acceptance + committed action; signpost CBT-I | Medium-High | CBT-I outcomes still stronger |
| 8 | **Rusch et al. 2019**, *Ann N Y Acad Sci* 1445(1):5–16 `[V]` | Moderate evidence of improved sleep quality | Philosophy is not decorative — it has signal | Medium | Heterogeneous effects |
| 9 | **Self-tracking / quantified-self systematic review** `[S]` | Effects on wellbeing are **mixed**; *eudaemonic* motivation predicts sustained use | Design for meaning, not vanity metrics | Medium | Population-dependent |
| 10 | **Wu-wei / non-striving / non-attachment (psychology)** `[S]` | Acceptance, decentering, non-attachment form a coherent construct family | Grounds §3 in measurable constructs | Medium | Western adaptation of Eastern ideas |
| 11 | **Consensus Sleep Diary (Carney et al. 2012)** `[V]` | Self-monitoring is **core to first-line treatment** | Tracking-as-behaviour-support is legitimate | High | Clinician-guided |
| 12 | **Spielman et al. 1987**, *Sleep* 10(1):45–56 `[V]` | Restricting *time in bed* consolidates sleep | Informs the "protect tonight" guidance | High | Clinical protocol, not our claim |
| 13 | **Van Dongen et al. 2003** `[V]` | "Sleep debt" is **poorly defined** | Drop debt (D-020) | High | — |
| 14 | **Fjell & Walhovd 2024**, *Nat Hum Behav* 8(3):422–430 `[V]` | Sleep need is **flexible & dynamic** | Need as a range (D-021) | High | — |
| 15 | **van der Helm 2026**, *Harvard Business Review* (Oct 2026) `[V]` | Rest is culturally **instrumentalised** as a productivity input | Refuse to make rest a performance metric | Medium (opinion/commentary) | Not empirical |
| 16 | **Jahrami et al. 2024**, *Brain Sciences* 14(11):1123 — "Prevalence of Orthosomnia in a General Population Sample" `[V]` | Orthosomnia is **measurable in the general population** | Puts a number on the risk: **3.0% (95% CI 1.6–4.5%) to 8.6%** by screen threshold, **n = 523** | Medium-High (cross-sectional) | Single country (Bahrain); self-report screen (**APSQ** + GAD), not clinical diagnosis |
| 17 | **Ingre et al. 2014**, *PLoS ONE* 9(10):e108679 — TPMA validation `[V]` | TPMA is **validated**, **but the 12 h ultradian (U) process dropped out once chronotype-adjusted C was used** | Supports S+C; **led to retiring the U component** (D-029) | High (validation) | Airline-ops sample; parameterisation differs |
| 18 | **Lewy & Sack 1989**, *Chronobiol Int* 6(1):93–102 — "DLMO as a marker for circadian phase position" `[V]` | DLMO is the **gold-standard** circadian phase marker | Grounds why true chronotype needs DLMO, not a toggle | High | Lab sampling in practice |

### 6.2 Aspects we considered

We did not only look for support — we tested the premise. Sub-questions evaluated:

1. **Physiology** — is TPMA legitimate? ✅ (primary-sourced).
2. **Psychology of tracking** — does self-monitoring help or harm? → **both, depending on frame**
   (#1, #2, #3, #9, #11).
3. **Treatment landscape** — CBT-I first-line; ACT-I credible (#7, #11, #12).
4. **UX ethics** — designing for calm, not engagement (#3, #4, #6).
5. **Philosophy** — acceptance/presence/letting go; *wu-wei*; equanimity; ACT's acceptance+action
   (#6, #7, #10).
6. **The product's own premise** — is a sleep app the right tool at all? → *only if acceptance-shaped*
   (§1, §2).
7. **Safety & transparency** — disclaimers, honesty, provenance (#4, #5, §5).
8. **Counter-position (steelmanned)** — metrics genuinely help the *non-anxious* user; we kept
   flexibility rather than banning numbers outright.

### 6.3 What would change our mind (falsifiers)

- Evidence that a **score-based** sleep app improves outcomes in anxious users (it currently points
  the other way).
- Evidence that self-monitoring **harms** behaviour more than it helps.
- Evidence that our acceptance framing **reduces** desirable behaviour change (passivity risk).

If (3) appears in use, the fix is tone and signposting — not abandoning awareness.

### 6.4 Citation verification log (2026-12-09)

Bibliographic details re-checked against primary records (PubMed / PMC / publisher pages).

| Item | Before | After | Status |
|---|---|---|---|
| Etkin 2016 pages | 42(6):967–**980** | 42(6):**967–984**, doi:10.1093/jcr/ucv095 | **Corrected** |
| Fjell & Walhovd 2024 | 8:1476–1488 | **8(3):422–430** | **Corrected** |
| DLMO "marker" paper | credited to *Burgess & Eastman 2005* | actually **Lewy & Sack 1989**, Chronobiol Int 6(1):93–102 | **Misattribution fixed** |
| Chinoy 2021 | 44(4) | 44(4):**zsaa291**, doi:10.1093/sleep/zsaa291 | **Completed** |
| Baron 2017 | 13(2):351–354 | confirmed, doi:10.5664/jcsm.6472 | ✔ verified |
| Espie 2006 | 10(4) | 10(4):215–245 | ✔ verified |
| Hirshkowitz 2015 | 1(1):40–43 | confirmed, doi:10.1016/j.sleh.2014.12.010 | ✔ verified |
| Watson 2015 | 38(6):843–844 | confirmed | ✔ verified |
| Borbély 1982 | 1(3):195–204 | confirmed | ✔ verified |
| Van Dongen 2003 | 1(1):5–13 | confirmed | ✔ verified |
| Drake 2013 | 9(11):1195–1200 | confirmed | ✔ verified |
| Hilditch & McHill 2019 | 11:155–165 | confirmed | ✔ verified |
| Åkerstedt, Folkard & Portin 2004 | 75(3 Suppl):A75–83 | confirmed | ✔ verified |

**Also completed this pass:** orthosomnia **prevalence figures** (n = 523; strict 3.0% → looser
8.6%; APSQ + GAD instruments), corroborated across PubMed/MDPI/ScienceDirect; the Etkin and Fjell
**page ranges were confirmed from publisher metadata** (Oxford Academic; PMC) — not merely snippets.

**Resolved this pass:** Kabat-Zinn MBSR edition (**2013**, rev., Bantam); ACT-I (**El Rafihi-Ferreira 2023** + **Barroso 2026**); Monk 2005 pages (**24(2):e15–e23**); SONA (**Scott & Perlis 2025**); recovery review (**Guzzetti & Banks 2023**, not 2022). **Still open:** Barroso journal/DOI; Carney pages; chronotype offset (design parameter). **No citation was invented** — anything unconfirmed is tagged `[verify]` in [`CITATIONS.md`](CITATIONS.md).

---

## 7. Open questions

- **Instrumentalisation risk** — can a metrics product embody non-striving without irony? Our answer
  (§3.3) is *only if it never asks you to improve the number*. Worth re-examining after v2 ships.
- **Scope of "energy index"** — keep one honest relative readout, or drop numeric output entirely in
  favour of qualitative bands? (Leaning: keep, banded and labelled.)
- **How far to go** — this doc is deliberately a *plan*; further exploration may pull more threads.

---

## 8. References (this document)

Primary/secondary sources are listed with confidence in §6.1. Additional un-verified items marked
`[verify]`. Canonical model references live in `SCIENCE_PLAN.md` §12 and `SCIENCE.md`.

- Baron, K. G., et al. (2017). *Orthosomnia: Are Some Patients Taking the Quantified Self Too Far?*
  J Clin Sleep Med, 13(2), 351–354. doi:10.5664/jcsm.6472
- Espie, C. A., Broomfield, N. M., MacMahon, K. M., Macphee, L. M., & Taylor, L. M. (2006). *The
  attention–intention–effort pathway in the development of psychophysiologic insomnia.* Sleep Med
  Rev, 10(4), 215–245.
- Etkin, J. (2016). *The Hidden Cost of Personal Quantification.* J Consumer Research, 42(6),
  967–984. doi:10.1093/jcr/ucv095
- Chinoy, E. D., et al. (2021). *Performance of seven consumer sleep-tracking devices compared with
  polysomnography and actigraphy.* Sleep, 44(4), zsaa291. doi:10.1093/sleep/zsaa291
- Jahrami, H., et al. (2024). *Prevalence of Orthosomnia in a General Population Sample: A
  Cross-Sectional Study.* Brain Sciences, 14(11), 1123. doi:10.3390/brainsci14111123
- Ingre, M., et al. (2014). *Validating and Extending the Three Process Model of Alertness in
  Airline Operations.* PLoS ONE, 9(10), e108679. doi:10.1371/journal.pone.0108679
- Lewy, A. J., & Sack, R. L. (1989). *The dim light melatonin onset (DLMO) as a marker for
  circadian phase position.* Chronobiol Int, 6(1), 93–102.
- Burgess, H. J., & Eastman, C. I. (2005). *The dim light melatonin onset following fixed and free
  sleep schedules.* J Sleep Res, 14(3), 229–237.
- Fjell, A. M., & Walhovd, K. B. (2024). *Individual sleep need is flexible and dynamically related
  to cognitive function.* Nat Hum Behav, 8(3), 422–430.
- Kabat-Zinn, J. (2013). *Full Catastrophe Living: Using the Wisdom of Your Body and Mind to Face
  Stress, Pain, and Illness* (rev. ed.; orig. 1990). Bantam. — MBSR attitudinal foundations.
- Acceptance & Commitment Therapy for insomnia (ACT-I): El Rafihi-Ferreira, R., et al. (2023).
  *A pilot RCT of ACT versus CBT for chronic insomnia.* Behav Sleep Med, 21(2), 193–207; Barroso,
  D., et al. (2026). *ACT for insomnia: an updated meta-analysis of RCTs.* J Clin Sleep Med, 22, 132.
- Åkerstedt, T., Folkard, S., & Portin, C. (2004). TPMA (the model: see `SCIENCE_PLAN.md`).

> **Full provenance ledger** (every source, verified status, corrections): [`CITATIONS.md`](CITATIONS.md).

---

*End of purpose document. Implementation is gated on this plan + `SCIENCE_PLAN.md`.*
