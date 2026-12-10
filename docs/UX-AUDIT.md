# UX/UI Audit — 2026-12-10 (frozen report)

Point-in-time record of the UX/UI findings from the **2026-12-10 UX/UI audit**. Like
[`BUGS.md`](BUGS.md), this file is the **frozen source report** that was used to file the issues;
the **live tracker is GitHub** — status, assignment and discussion live on each issue, not here.

- **IDs** are stable: `SL-Uxx` (Sleep Ledger – UX). Each ID is the prefix of its GitHub issue
  title, so the IDs below map 1:1 to the filed issues.
- **GitHub issues:** [#33–#41](https://github.com/gh-mmq37/sleep-ledger/issues) — `SL-U01` → #33
  … `SL-U09` → #41. [`ROADMAP.md`](ROADMAP.md) links to each issue directly.
- **Scope.** This is a **code-level** audit of the Compose UI — **not** a rendered/device audit.
  No emulator or screenshots were available (`docs/screenshots/` is empty), so perceived spacing,
  motion, and real TalkBack output are **not** verified here. Contrast ratios **are** computed
  directly from the hex values in `ui/theme/Color.kt`.
- **Cross-checked** against the 2026-12-09 audit (`SL-B01–B16`, issues #12–#27) and the requested
  features (#29–#31) to avoid duplicates. Where a finding neighbours an existing item, the link is
  noted in its **Refs** line.
- **Practice references:** W3C WCAG 2.2, Material 3 (touch targets, motion, components),
  Android "Accessibility in Jetpack Compose", NN/g and Smashing Magazine (inline validation,
  empty states, data-viz alt text).

### Tag legend

| Tag | Values |
|---|---|
| **Type** | `bug` (behaviour is wrong) · `improvement` (works, could be better) · `enhancement` (new capability) |
| **Area** | `area:ux` · `area:accessibility` · `area:i18n` |
| **Severity** | `severity:medium` · `severity:low` |
| **Status** | ultimately `open`; **GitHub is authoritative** (this is a "later" list) |

### Index

| ID | Type | Area | Sev | Title | Issue |
|---|---|---|---|---|---|
| SL-U01 | improvement | ux / a11y | med | Bottom-nav uses emoji instead of icons | [#33](https://github.com/gh-mmq37/sleep-ledger/issues/33) |
| SL-U02 | bug | a11y | med | Energy scrub bubble fails WCAG AA contrast (light theme) | [#34](https://github.com/gh-mmq37/sleep-ledger/issues/34) |
| SL-U03 | improvement | a11y | med | "Why?" / nuance disclosures below the 48dp touch-target minimum | [#35](https://github.com/gh-mmq37/sleep-ledger/issues/35) |
| SL-U04 | improvement | ux | low | Settings feedback is a bare text line (can be off-screen) | [#36](https://github.com/gh-mmq37/sleep-ledger/issues/36) |
| SL-U05 | improvement | ux / i18n | low | Log sheet shows a raw ISO date | [#37](https://github.com/gh-mmq37/sleep-ledger/issues/37) |
| SL-U06 | improvement | ux / a11y | med | Energy chart has no hour / axis labels | [#38](https://github.com/gh-mmq37/sleep-ledger/issues/38) |
| SL-U07 | improvement | ux / a11y | low | "Now" marker drawn in the error (red) colour | [#39](https://github.com/gh-mmq37/sleep-ledger/issues/39) |
| SL-U08 | improvement | a11y / i18n | low | Chronotype selector relies on fill alone; row can overflow | [#40](https://github.com/gh-mmq37/sleep-ledger/issues/40) |
| SL-U09 | enhancement | ux | low | Optional: adopt Material You dynamic colour (Android 12+) | [#41](https://github.com/gh-mmq37/sleep-ledger/issues/41) |

---

## SL-U01 — Bottom-nav uses emoji instead of icons (selection state lost)

- **Type:** improvement · **Area:** ux / accessibility · **Severity:** medium · **Status:** open
- **Component:** `ui/AppRoot.kt`

**Summary.** The bottom navigation uses **emoji glyphs as icons** (`🌙 📥 💡 ⚙️`) rendered via
`Text`, instead of vector `Icon`s.

**Evidence.** `AppRoot.kt` defines `Destination(label, emoji)` and passes
`icon = { Text(dest.emoji, …) }` to `NavigationBarItem`.

**Impact.**
- **Selected/unselected state is lost.** `NavigationBarItem` conveys selection by tinting the icon;
  colour-emoji glyphs **ignore the tint**, so the only remaining cue is the small pill behind the
  label — weaker than intended.
- **Inconsistent rendering.** Emoji appearance varies by OEM, Android version and font.
- **Semantic mismatch.** "History" uses an *inbox-tray* (download) glyph, not a history/clock one.
- Screen readers may announce the raw emoji name.

**Proposed fix.** Replace the emoji with Material Symbols vector icons (`Icons.Outlined.*`, or
bundled vector drawables to keep the zero-dependency rule): Today → `NightsStay`/`Bedtime`,
History → `History`/`CalendarMonth`, Learn → `MenuBook`, Settings → `Settings`.

**Acceptance.** Nav icons are vectors that reflect the selected/unselected state; no emoji in the nav bar.

**Refs.** Material 3 `NavigationBar` guidance; sibling of SL-B03 (a11y).

---

## SL-U02 — Energy scrub bubble fails WCAG AA contrast (light theme)

- **Type:** bug · **Area:** accessibility · **Severity:** medium · **Status:** open
- **Components:** `ui/EnergyChart.kt`, `ui/theme/Color.kt`

**Summary.** The scrub read-out bubble draws **near-white text on the amber accent**, which **fails
WCAG AA** contrast in the light theme. (Distinct from SL-B05, which is about *showing the raw
number*; this is about *legibility*.)

**Evidence.** `EnergyChart.kt` sets `scrubColor = secondary`, `onScrub = onSecondary`, then draws the
bubble with `scrubColor` and the label with `onScrub` at `fontSize = 14.sp, FontWeight.Bold`.
Light theme (`Color.kt`): `secondary = Amber = #D98E2B`, `onSecondary = Cloud = #FDFBFF`.

**Measured contrast (WCAG 2.x, computed from the hex values):** `#FDFBFF` on `#D98E2B` →
**2.60 : 1**. Required for this text (14sp bold is **not** "large text") is **4.5 : 1** → **fails AA**.

**Impact.** The scrub value — the whole point of the interaction — is hard to read for low-vision
users and in bright light. Also fails WCAG 1.4.3.

**Proposed fix.** Use a bubble foreground/background pair that meets ≥ 4.5:1 (e.g. `onSecondaryContainer`
text on a `secondaryContainer` bubble, or dark text on the amber). Verify both light **and** dark
schemes, consistent with SL-B05's band-word change.

**Acceptance.** Scrub bubble text meets ≥ 4.5:1 in both themes.

**Refs.** WCAG 2.2 SC 1.4.3; sibling of SL-B05 (#16).

---

## SL-U03 — "Why?" / nuance disclosures below the 48dp touch-target minimum

- **Type:** improvement · **Area:** accessibility · **Severity:** medium · **Status:** open
- **Component:** `ui/InfoSnippet.kt`

**Summary.** The tappable **"Why?"** and **"What we mean by …"** disclosures are **shorter than the
48dp (Material) / 24px (WCAG 2.2 AA) minimum touch target**.

**Evidence.** In `InfoSnippet.kt`, both `WhySnippet` and `NuanceNote` build a `Row` with
`.clickable { … }.padding(vertical = 2.dp)` around a `labelMedium` (~12sp) glyph + text → total
height ≈ 20dp.

**Impact.** Motor-impaired and one-handed users can miss the tap; the rows are the app's main
explainability affordance, so the cost is high. Fails Material's 48dp minimum and WCAG 2.2 SC 2.5.8.

**Proposed fix.** Apply `Modifier.minimumInteractiveComponentSize()` (or `.heightIn(min = 48.dp)` +
padding) to the clickable row. Keep visual density by padding rather than a bigger glyph.

**Acceptance.** Every `WhySnippet`/`NuanceNote` row has a ≥ 48dp touch target; the TalkBack focus
ring covers the full row.

**Refs.** Material 3 touch targets; WCAG 2.2 SC 2.5.8.

---

## SL-U04 — Settings feedback is a bare text line (can be off-screen)

- **Type:** improvement · **Area:** ux · **Severity:** low · **Status:** open
- **Component:** `ui/SettingsScreen.kt`

**Summary.** Export / import / erase feedback is shown as a **bare `Text` at the very bottom of the
scrolling column**, so it can render **below the fold** and is not announced.

**Evidence.** `SettingsScreen.kt` holds `var status by remember { mutableStateOf<String?>(null) }`;
the export/import/erase callbacks set it (`"Exported."`, `"Imported."`, `"All data erased."`), and it
is rendered by a single `status?.let { Text(...) }` after the last card.

**Impact.** After a destructive or important action the user may see **no feedback** (it is
off-screen), and there is no accessibility live-region announcement.

**Proposed fix.** Use a **`Snackbar`** via `SnackbarHostState` (Scaffold-level). It appears above the
nav bar, is announced, and provides a natural home for the **undo** action SL-B01 wants.

**Acceptance.** Export/import/erase show a Snackbar visible regardless of scroll position and
announced to TalkBack; failures are distinguishable from success.

**Refs.** Material 3 Snackbar; complements SL-B01 (#12).

---

## SL-U05 — Log sheet shows a raw ISO date

- **Type:** improvement · **Area:** ux / i18n · **Severity:** low · **Status:** open
- **Component:** `ui/LogSleepDialog.kt`

**Summary.** The log/edit sheet shows the **raw ISO date** (`2026-12-10`) rather than a
human-readable, locale-aware date.

**Evidence.** `LogSleepDialog.kt` renders `Text(wakeDate.toString(), …)` under the "Night of" label;
`LocalDate.toString()` produces ISO-8601.

**Impact.** ISO dates read as noise to most users and don't localise (order, month name). Inconsistent
with the rest of the app, which formats dates as `"EEE, MMM d"`.

**Proposed fix.** Format with `DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)` or reuse
`"EEE, MMM d"`. Consider merging with SL-B10 so all date/time presentation respects locale.

**Acceptance.** The date shown is human-readable and locale-aware; no raw ISO string in the UI.

**Refs.** Related: SL-B10 (#21).

---

## SL-U06 — Energy chart has no hour / axis labels

- **Type:** improvement · **Area:** ux / accessibility · **Severity:** medium · **Status:** open
- **Component:** `ui/EnergyChart.kt`

**Summary.** The 24-hour energy curve has **no hour labels and no axis annotations**, so a user can't
tell *when* a peak or dip happens without scrubbing to find it.

**Evidence.** `EnergyChart.kt` draws only five horizontal grid lines and the curve; the only time cue
is the "now" marker line. There is no x-axis (hour) or y-axis (band) labelling anywhere on the canvas.

**Impact.** The chart communicates *shape* without *time*. Users who don't discover the drag-to-scrub
gesture (SL-B03) get little from it. Also worsens the screen-reader gap.

**Proposed fix.** Add minimal x-axis tick labels (e.g. **6a / 12p / 6p / 12a**) drawn with the existing
`rememberTextMeasurer`, and/or label the y-axis by band (`Higher / Steady / Lower`). Keep it sparse.

**Acceptance.** The chart shows at least a few hour labels and a band reference, so time-of-day is
readable at a glance.

**Refs.** Overlaps SL-B03 (#14) and SL-B04 (#15) — coordinate the fix.

---

## SL-U07 — "Now" marker drawn in the error (red) colour

- **Type:** improvement · **Area:** ux / accessibility · **Severity:** low · **Status:** open
- **Component:** `ui/EnergyChart.kt`

**Summary.** The chart's **"now" marker is drawn in the `error` colour (red)** and the value is
encoded **by colour alone**.

**Evidence.** `EnergyChart.kt`: `val marker = MaterialTheme.colorScheme.error`, then
`drawLine(marker, …)` for the vertical "now" line. No shape/label distinguishes it beyond colour.

**Impact.** (a) **Semantic mismatch** — in Material, red/`error` means "something is wrong"; using it
for "the current time" is confusing. (b) **Colour-only encoding** fails WCAG 1.4.1.

**Proposed fix.** Draw the "now" marker in a neutral/`primary`/`onSurfaceVariant` tone and pair the
colour with a shape or a small **"Now" label** at the top of the line (also helps SL-U06).

**Acceptance.** The "now" marker is not red and is distinguishable without relying on colour.

**Refs.** WCAG 2.2 SC 1.4.1.

---

## SL-U08 — Chronotype selector relies on fill alone; row can overflow

- **Type:** improvement · **Area:** accessibility / i18n · **Severity:** low · **Status:** open
- **Component:** `ui/SettingsScreen.kt`

**Summary.** The **chronotype selector** signals the current choice by **fill vs. outline only**, and
its three equal-width buttons can overflow with longer/localised labels.

**Evidence.** `SettingsScreen.kt` renders `Chronotype.values().forEach { ct -> … if (selected)
Button(…) else OutlinedButton(…) }` inside a `Row`, each with `Modifier.weight(1f)`.

**Impact.** (a) **Selection is shape/colour-only** (filled vs outlined), with no
`semantics { selected = true }` → weak for TalkBack / colour-blind users (WCAG 1.4.1, 4.1.2).
(b) **Overflow risk** — three weighted buttons with 3-way labels crowd or clip at large font scales.

**Proposed fix.** Use a single-choice control (`SegmentedButton` / `FilterChip` group or `RadioGroup`)
that exposes **selected state semantically**, and let it **wrap or scroll** rather than force three
equal columns.

**Acceptance.** The chosen chronotype is exposed as *selected* to assistive tech; the control stays
usable at large font scales and with longer labels.

**Refs.** WCAG 2.2 SC 1.4.1, 4.1.2; Material 3 SegmentedButton.

---

## SL-U09 — Optional: adopt Material You dynamic colour (Android 12+)

- **Type:** enhancement · **Area:** ux · **Severity:** low · **Status:** open
- **Component:** `ui/theme/Theme.kt`

**Summary.** The app ships a fixed indigo/amber palette and does **not** opt into **Material You
dynamic colour** on Android 12+ (API 31+). This is an **optional** enhancement — flagged for a
conscious yes/no rather than assumed.

**Evidence.** `Theme.kt` hardcodes `lightColorScheme(...)` / `darkColorScheme(...)` from `Color.kt`;
`SleepLedgerTheme` only branches on `isSystemInDarkTheme()`. No `dynamicLightColorScheme(context)` /
`dynamicDarkColorScheme(context)` path exists.

**Impact.** Cons: the app ignores the user's system accent / wallpaper palette, so it can look out of
place next to Material-You apps. Pros of keeping it: a fixed brand palette is **deterministic** and
lets us guarantee the contrast the app depends on (see SL-U02), and works identically on API 26–30.

**Proposed fix (if adopted).** Gate on `Build.VERSION.SDK_INT >= S` and prefer dynamic schemes, with
a **user-visible toggle** in Settings (default off), or simply follow the system. If the contrast
guarantee decides it, record the decision to **stay fixed** in [`DECISIONS.md`](DECISIONS.md) and
close as `wontfix` — either outcome is acceptable; the point is to decide deliberately.

**Acceptance.** A decision is recorded (adopt with a toggle, or explicitly decline); if adopted, both
light and dark dynamic schemes keep all text ≥ 4.5:1 and the app builds/tests green on API 26–35.

**Refs.** Material 3 dynamic colour; interacts with SL-U02 and D-015.
