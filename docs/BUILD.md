# Build & Release

Everything needed to build Sleep Ledger from a clean machine.

## Toolchain (verified working versions)

| Tool | Version | Notes |
|---|---|---|
| JDK | **17** | Required by AGP 9 |
| Android Gradle Plugin | **9.5.0** | Needs Gradle >= 9.6.0 |
| Gradle | **9.9.3** | |
| Kotlin | **2.5.0** | Built into AGP 9 (no separate `kotlin-android` plugin) |
| Compose BOM | **2026.12.00** | Compose 1.13.x |
| compileSdk | **37** (+ minor **2**) | AGP 9 split-version DSL: `compileSdk = 37`, `compileSdkMinor = 2` |
| targetSdk | **36** | |
| minSdk | **26** | Android 8.0 |
| Android SDK platform | **android-37.2** | |
| Build Tools | **37.0.0** | |

> **Why compileSdk 37.2?** Compose BOM 2026.12.00 and core-ktx 1.19.1 require API 37. AGP 9
> exposes the minor version separately as `compileSdkMinor`. Keep these in sync if you bump
> Compose/AndroidX.

## One-time setup

```bash
# 1. Android SDK (command-line tools) — set ANDROID_HOME
export ANDROID_HOME="$HOME/android-sdk"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"

# 2. Accept licenses and install packages
yes | sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-37.2" "build-tools;37.0.0"

# 3. Gradle — the repo ships a wrapper, so you can just use ./gradlew

# 4. Point the project at the SDK
echo "sdk.dir=$ANDROID_HOME" > local.properties
```

`local.properties` is git-ignored and machine-specific — never commit it.

## Build

```bash
# Debug APK -> app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleDebug

# Release APK (needs signing, below) -> app/build/outputs/apk/release/app-release.apk
./gradlew :app:assembleRelease
```

### Low-memory hosts (e.g. ~3.4 GB RAM, proot/termux-style environments)

`gradle.properties` is already tuned for this (`org.gradle.daemon=false`, `-Xmx1024m`,
in-process Kotlin). If a build still OOMs:

```bash
gradle :app:assembleDebug --no-daemon --max-workers=1 -Dorg.gradle.jvmargs=-Xmx768m
```

## Verify the APK

```bash
# Confirm zero platform permissions (expect only the self-scoped AndroidX receiver
# permission — no INTERNET) and that backup is off.
"$ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer" manifest print \
  app/build/outputs/apk/debug/app-debug.apk | grep -i "uses-permission\|allowBackup"

# Inspect the whole manifest
"$ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer" manifest print \
  app/build/outputs/apk/debug/app-debug.apk | head -40
```

> Prefer **`apkanalyzer`** (Java-based, works anywhere the build works). `aapt2` is a native
> binary and can fail to launch in restricted sandboxes (proot/termux): *"cannot execute:
> required file not found"*.

## Release signing

Signing is **wired** in `app/build.gradle.kts` (D-018): it reads credentials from a git-ignored
`keystore.properties` at the repo root. If that file is absent, the release build is left
**unsigned** (`app-release-unsigned.apk`) rather than silently signed with the debug key — so
forks and CI still configure and build with no secret present. Full checklist: [`RELEASE.md`](RELEASE.md).

1. Create a keystore **once** (keep it secret; back it up — you cannot update the app without it):
   ```bash
   keytool -genkeypair -v -keystore release.keystore \
     -alias sleepledger -keyalg RSA -keysize 2048 -validity 10000
   ```
2. `cp keystore.properties.example keystore.properties` and fill in `storeFile`,
   `storePassword`, `keyAlias`, `keyPassword`.
3. `./gradlew :app:assembleRelease` → signed `app/build/outputs/apk/release/app-release.apk`.

> **Do not commit the keystore or `keystore.properties`.** Both are already in `.gitignore`
> (`*.keystore`, `*.jks`, `keystore.properties`). Commit only `keystore.properties.example`.

## Notes for agents

- The Gradle **wrapper is committed** (Gradle 9.9.3). Prefer `./gradlew`; it downloads the
  distribution on first run. A system Gradle 9.9.3 also works.
- If you change Compose/AndroidX versions, re-check the `compileSdk`/`compileSdkMinor` pair.
- Prefer `--no-daemon` in constrained sandboxes.
