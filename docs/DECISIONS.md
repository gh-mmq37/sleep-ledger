# Decision Log (ADR-lite)

Short, dated records of *why* the project is the way it is. New decisions should be appended
here. Format: **Context -> Decision -> Consequences**.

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
