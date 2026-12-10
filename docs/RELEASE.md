# Release Checklist

How to cut a signed Sleep Ledger release. Keep it short and follow it every time.

> **Secrets never enter the repo.** The keystore and `keystore.properties` are git-ignored
> (`.gitignore`: `*.keystore`, `*.jks`, `keystore.properties`). Signing is wired in
> `app/build.gradle.kts` (D-018); if `keystore.properties` is missing the build is left
> **unsigned** rather than silently signed with the debug key.

## One-time setup

1. Create the release keystore — **once** (losing it means you can no longer ship updates to
   the same `applicationId`):

   ```bash
   keytool -genkeypair -v -keystore release.keystore -alias sleepledger \
     -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Copy the template and fill it in:

   ```bash
   cp keystore.properties.example keystore.properties
   ```

3. Back up `release.keystore` **and** its passwords somewhere safe — **not** in git.

## Before every release

- [ ] All changes merged to `main`; working tree clean.
- [ ] `./gradlew :app:testDebugUnitTest` → all green.
- [ ] Bump `versionCode` (monotonic, never reused) and `versionName` in `app/build.gradle.kts`.
- [ ] `CHANGELOG.md`: move `[Unreleased]` items under the new version + date.
- [ ] `docs/STATE.md`: update status + changelog.
- [ ] If the model changed: `docs/SCIENCE.md` and `domain/ScienceContent.kt` agree.

## Build & verify

```bash
export ANDROID_HOME="$HOME/android-sdk"
./gradlew :app:clean :app:testDebugUnitTest :app:assembleRelease

# Signed? Expect a non-empty certificate block.
"$ANDROID_HOME/build-tools/37.0.0/apksigner" verify --print-certs \
  app/build/outputs/apk/release/app-release.apk

# Zero platform permissions (expect empty), and backup off.
"$ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer" manifest print \
  app/build/outputs/apk/release/app-release.apk | grep -i "uses-permission\|allowBackup"
```

- [ ] Output is **`app-release.apk`** (signed) — not `app-release-unsigned.apk`.
- [ ] No `INTERNET` permission; `android:allowBackup="false"`.
- [ ] Install on a device/emulator and smoke-test: log a night, edit it, energy curve,
      Learn tab, export/import.

## Tag & publish

```bash
git tag -a v1.0 -m "Sleep Ledger 1.0"
git push origin main --tags
```

- [ ] GitHub Release created for the tag; attach `app-release.apk`.
- [ ] Release notes summarise `CHANGELOG.md`.
- [ ] (Optional) F-Droid submission — see [`FDROID.md`](FDROID.md).

## Release history

### 1.01 — 2026-12-09
- Artifact: `app-release.apk`, `versionCode=2`, `versionName=1.01`, `minSdk 26`.
- Signed with the **same keystore** as 1.0 (same certificate fingerprints — verify against the 1.0
  block below).
- Checks: 47/47 JVM tests passed; release APK carries `allowBackup="false"` and no `INTERNET`.

### 1.0 — 2026-12-08
- Artifact: `app-release.apk` (1.4 MB), `versionCode=1`, `versionName=1.0`, `minSdk 26`.
- Signed with **APK Signature Scheme v2** (v1 off — v2 covers API 24+, and `minSdk 26`, so all
  supported devices verify it). One signer.
- Signing certificate:
  - DN: `CN=Sleep Ledger, OU=Personal, O=Sleep Ledger, L=Unknown, ST=Unknown, C=US`
  - SHA-256: `85DA1FC61D6A8EBA4CAE9B135E3F9B3848745CEEFA2E7CBFE2A3BA0310A069E0`
  - SHA-1:   `4431673CA65BB4F3F76EC54FD43A677FD8D494D6`
- Checks: 25/25 JVM tests passed; release APK carries `allowBackup="false"` and no `INTERNET`.

Verify any download against the fingerprint above with:

```bash
apksigner verify --print-certs app-release.apk
```

## Versioning policy

`MAJOR.MINOR`. `versionCode` increments by 1 for every published build and never decreases.
Once a version is public its APK must stay installable/upgradable, so never reuse or lower a
`versionCode`.
