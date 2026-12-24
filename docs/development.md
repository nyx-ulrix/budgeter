# Development guide

How to build, test and release Budgeter for Android. To use the app, see the [tutorials](tutorials.md).

## Set up

| Prerequisite | Version |
|---|---|
| JDK | 17 or later (GitHub Actions uses Temurin 17; Android Studio's bundled JDK works) |
| Android SDK | Platform 36 |
| Phone or emulator | Android 8.0 (API 26) or later |

Gradle comes from the wrapper. Android Studio sets the SDK path in `local.properties`; without it, set `ANDROID_HOME`.

```bash
git clone https://github.com/nyx-ulrix/budgeter
cd budgeter
export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"   # Windows, Git Bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

A build of your own differs from a released one:

- Without a keystore it is signed with the debug key. It cannot replace an installed release, and Google sign-in does not work until your key's SHA-1 is registered ([google-setup.md](google-setup.md)).
- Without `firebaseApiKey` the shared date budget is off. Everything else works.
- Without `-PappVersion` it reports version 1.9.2, the default in `app/build.gradle.kts`, so the app may offer an update to the latest release.

All build settings are in the [reference](reference.md#build-configuration).

## Install on a plugged-in phone

Double-click **`Install on phone.cmd`**. It builds the release variant, waits for a device, and installs and opens the app on every phone plugged in by USB.

The phone needs USB debugging once: Settings → About phone → tap **Build number** 7 times, then Developer options → **USB debugging**. On Oppo/ColorOS: Settings → About device → Version → tap Build number. Accept the "Allow USB debugging" prompt when you plug in.

## Tests

```bash
./gradlew :app:testDebugUnitTest
```

These are JVM unit tests; no device is needed. They cover the budget, money, split and receipt rules, the ledger, sync records, date-budget maths and the update check. There are no automated tests of the screens, widgets, camera or live Google and Firebase calls. The [reference](reference.md#tests) lists the classes.

If a build runs out of memory on Windows, a system-wide `_JAVA_OPTIONS` heap limit is the likely cause. The `.cmd` scripts clear it for their own window.

## Conventions

- **`core/` has no Android imports.** That keeps it testable and portable.
- **Every state change is a function in `data/Actions.kt`**, applied through `Store.update`, which stamps the changed records for sync.
- **Keep the web app in step.** `core/` and `data/` have counterparts in [budgeter-web](https://github.com/nyx-ulrix/budgeter-web). `Records.kt` and `records.ts` define the shared sync format: a field one app does not know is dropped when that app saves the record.
- **New stored fields need a default value**, so older files and records still load.
- **Money is `Long` minor units.** Convert at the edges with `parseMoney` and `convert`.

## Release

```mermaid
flowchart LR
    dev["Commit"] --> pub["Publish release.cmd<br/>tests → tag vX.Y.Z → push"]
    pub --> act["GitHub Actions release.yml<br/>signs the APK with the release key<br/>(secrets: keystore + FIREBASE_API_KEY)"]
    act --> rel["GitHub Release<br/>budgeter-vX.Y.Z.apk"]
    rel --> upd["Installed apps show Update"]
    webdev["Budgeter Web commit"] --> build["npm run build:web"] --> deploy["firebase deploy --only hosting<br/>(site budgeter-app)"]
    docs["docs/ (this site)"] --> deploy2["firebase deploy --only hosting<br/>(default site → budgeter.liewjiaen.com)"]
```

1. Commit your changes.
2. Run **`Publish release.cmd`** and type the new version, for example `1.19.1`. It runs the tests, tags the commit and pushes.
3. GitHub Actions ([release.yml](../.github/workflows/release.yml)) runs the tests again, builds the signed APK and publishes the release. Installed apps then offer the update.

Every build, local or from GitHub, must be signed with the same release key (`keystore.properties` and the key file, neither in git). Android only installs an update signed with that key, so **keep a backup of both**. Losing them means users must uninstall to get new versions.

To build a signed APK locally, set `BUDGETER_KEYSTORE`, `BUDGETER_KEYSTORE_PASSWORD` and `BUDGETER_KEY_PASSWORD` (and optionally `FIREBASE_API_KEY`), then run `./gradlew :app:assembleRelease -PappVersion=1.19.1`. Never commit the keystore or its passwords.

The website in `docs/` (`index.html`, `privacy.html`) is published separately with `firebase deploy --only hosting`. Markdown files are left out of that deploy.

## Code map

[`graphify-out/graph.html`](../graphify-out/graph.html) is an interactive map of the code (open it in a browser after cloning). [`GRAPH_REPORT.md`](../graphify-out/GRAPH_REPORT.md) summarises its main parts. Regenerate it with `graphify update .` after code changes.
