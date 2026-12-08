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

# 3. Gradle 9.9.3 (or use the wrapper once generated)
#    e.g. download from https://services.gradle.org/distributions/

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
# Confirm zero platform permissions (expect empty output)
"$ANDROID_HOME/build-tools/37.0.0/aapt2" dump permissions \
  app/build/outputs/apk/debug/app-debug.apk

# Inspect the manifest
"$ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer" manifest print \
  app/build/outputs/apk/debug/app-debug.apk | head -40
```

## Release signing

Release builds are **not yet signed** (there is no `signingConfigs` block). To ship:

1. Create a keystore (keep it secret, back it up):
   ```bash
   keytool -genkeypair -v -keystore release.keystore \
     -alias sleepledger -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Add a `signingConfigs { release { ... } }` block to `app/build.gradle.kts` reading the
   keystore path/passwords from **environment variables or `keystore.properties`** (git-ignored).
3. `./gradlew :app:assembleRelease`.

> **Do not commit the keystore or its passwords.** Add `*.keystore` and `keystore.properties`
> to `.gitignore`.

## Notes for agents

- The Gradle **wrapper jar is not committed** in this repo's current state. Either run
  `gradle wrapper --gradle-version 9.9.3` once to generate it, or use a system Gradle 9.9.3.
- If you change Compose/AndroidX versions, re-check the `compileSdk`/`compileSdkMinor` pair.
- Prefer `--no-daemon` in constrained sandboxes.
