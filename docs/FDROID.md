# F-Droid Submission

Goal: publish Sleep Ledger on [F-Droid](https://f-droid.org). This is a checklist and a map of
requirements, based on F-Droid's Inclusion Policy. **Release signing is wired (D-018); the
remaining items below are not started.**

## Why this app is a good fit

- ✅ **FOSS.** MIT-licensed; all dependencies (AndroidX, Compose) are FOSS.
- ✅ **No tracking, no ads, no analytics, no network.**
- ✅ **No non-free dependencies or blobs.**
- ✅ **Small, single-module, builds from source.**

## Hard requirements (must be true at submission)

- [x] **Signed release builds.** F-Droid requires the app to be buildable as a signed release.
      **Done:** `signingConfigs` is wired via a git-ignored `keystore.properties` (D-018), and a
      signed `app-release.apk` has been produced. See [`RELEASE.md`](RELEASE.md).
- [ ] **Reproducible-ish build.** Document exact toolchain versions (already in
      [`BUILD.md`](BUILD.md)). F-Droid runs its own build; versions must be pinned and
      available.
- [ ] **No prebuilt binaries** checked in (no committed APKs/AARs/JARs). Ensure `.gitignore`
      excludes `*.apk`, `*.aab`.
- [ ] **Fastlane metadata** (`fastlane/metadata/android/en-US/`): title, short + full
      description, and screenshots. F-Droid prefers this over `README`.
- [ ] **Icons** at the sizes F-Droid expects (the launcher mipmaps generally suffice; a
      512x512 is used for the store listing).
- [ ] **A `LICENSE`** in the repo root (present: MIT).
- [ ] **No Google Play Services / Firebase / proprietary SDKs** (none present).
- [x] **`allowBackup` / data extraction rules** reviewed — set to `allowBackup="false"` and the
      backup-rules XML removed; data leaves the device only via explicit export. (D-014)

## Metadata to prepare

`fastlane/metadata/android/en-US/`:
- `title.txt` — "Sleep Ledger"
- `short_description.txt` — <=80 chars
- `full_description.txt` — a few paragraphs, plain text
- `changelogs/<versionCode>.txt` — release notes
- `images/icon.png`, `images/phoneScreenshots/1.png` ... (min ~2)

## Submission paths

1. **Merge Request** to `fdroid/fdroiddata` with a metadata YAML
   (`metadata/com.sleepledger.app.yml`) pointing at the repo, plus a build recipe. Best if you
   want to maintain it.
2. **Request For Packaging (RFP)** issue on the F-Droid tracker if you'd rather the community
   handle it.
   https://f-droid.org/docs/Inclusion_Policy/ and https://f-droid.org/docs/Submitting_to_F-Droid_Quick_Start_Guide/

## Suggested order

1. ~~Wire up release signing and produce a signed APK.~~ **Done** — signed `app-release.apk`
   built (D-018).
2. Publish a **GitHub Release** for tag `v1.0` *(tag already pushed)* with the signed APK + source.
3. Add **Fastlane metadata** + screenshots.
4. File the **fdroiddata MR** (or RFP).

## Notes / gotchas

- F-Droid builds from **source at a tagged commit**; untagged or dirty trees can't be used.
- The app id `com.sleepledger.app` is permanent once published — confirm before submitting.
- If a future feature adds a permission (e.g. notifications for reminders), F-Droid will
  surface it in the store listing as an anti-feature; keep new permissions opt-in.
- Keep `versionCode` strictly increasing across releases.
