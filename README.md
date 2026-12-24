# Budgeter

**A pixel-art Android budget planner that tells you what you can spend today.**

[Download the latest APK](https://github.com/nyx-ulrix/budgeter/releases/latest) · [Web app](https://app.budgeter.liewjiaen.com) · [Website](https://budgeter.liewjiaen.com) · [Tutorials](docs/tutorials.md) · [Architecture](docs/architecture.md) · [Decisions](docs/decisions.md) · [Reference](docs/reference.md) · [Development](docs/development.md) · [Troubleshooting](docs/troubleshooting.md)

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2025.09-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Google Sheets API](https://img.shields.io/badge/Google%20Sheets-sync-34A853?logo=googlesheets&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%C2%B7%20Firestore-DD2C00?logo=firebase&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-signed%20releases-2088FF?logo=githubactions&logoColor=white)

Budgeter is for one person who wants a daily answer, not a monthly report. You set a monthly budget and a savings target. The app works out what is left to spend today, saves up what you don't spend, and spreads bigger bills over the days that remain. Receipts are scanned on the phone and split per item, trips are saved for month by month, and the data stays on the phone and, if you want, in your own Google Sheet.

[Budgeter Web](https://github.com/nyx-ulrix/budgeter-web) is the same planner in the browser. With Google Sheets sync on in both, they share expenses, budget, planned purchases, trips, meals, categories and settings.

![Budgeter on Android](docs/media/budgeter-android-demo.gif)

Walkthrough video: [docs/media/budgeter-android-demo.mp4](docs/media/budgeter-android-demo.mp4) (made-up demo data).

## Contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Skills demonstrated](#skills-demonstrated)
- [System diagram](#system-diagram)
- [Data flow](#data-flow)
- [Engineering trade-offs](#engineering-trade-offs)
- [Tech stack](#tech-stack)
- [Get the app](#get-the-app)
- [Quickstart for developers](#quickstart-for-developers)
- [Configuration](#configuration)
- [Testing](#testing)
- [Deployment](#deployment)
- [Limitations](#limitations)
- [Project structure](#project-structure)
- [Documentation](#documentation)
- [Credits](#credits)

## Features

| Feature | How |
|---|---|
| Today's budget with saved-up leftovers, pace and savings target | `core/Budget.kt` replays the month day by day |
| Savings per past month, and an "In the bank" check hidden until you tap Show | `data/Ledger.kt` derives both from the logged data |
| Receipt scanning, and per-item split with service charge and GST | CameraX and ML Kit on the phone, optionally your AI provider; `core/ReceiptText.kt`, `core/Split.kt` |
| Trips, planned purchases, foreign currency | Set-asides in the monthly plan; daily rates from open.er-api.com |
| Macros with AI look-up, presets and reports | `ai/Food.kt`, `core/Macros.kt`; asks for an AI key in place when none is saved |
| Shared date budget with a partner | Firebase Auth and Firestore over REST (`date/DateClient.kt`) |
| Phone and web sync | Hidden `_sync` tab in your Google Sheet, last change wins per record (`sync/Sheets.kt`, `data/Records.kt`) |
| Three home-screen widgets | Glance (`widget/`): spend, bars, macros |
| Self-updating APK | Checks GitHub Releases, verifies the signer, then opens the installer |

## Screenshots

| Home | Month in numbers | Transactions | Budget | Macros | AI key popup |
|---|---|---|---|---|---|
| ![Home](docs/media/android-01-home.png) | ![Month](docs/media/android-02-home-scrolled.png) | ![Transactions](docs/media/android-03-transactions.png) | ![Budget](docs/media/android-04-budget.png) | ![Macros](docs/media/android-05-macros.png) | ![AI key](docs/media/android-07-ai-key-popup.png) |

More screens:

| Home | Month in numbers | Budget | Transactions |
|---|---|---|---|
| ![Home](docs/screenshots/01-home.png) | ![Month details](docs/screenshots/02-month-details.png) | ![Budget](docs/screenshots/03-budget.png) | ![Transactions](docs/screenshots/04-transactions.png) |

| Receipt split by item | Trip budget | Receipt camera | Widgets |
|---|---|---|---|
| ![Receipt](docs/screenshots/05-receipt.png) | ![Trip](docs/screenshots/06-trip.png) | ![Camera](docs/screenshots/07-camera.png) | ![Widgets](docs/screenshots/08-widgets.png) |

## Skills demonstrated

| Skill | Where to look |
|---|---|
| Kotlin and Jetpack Compose with a custom component kit | [`ui/`](app/src/main/java/com/nyxulrix/budgeter/ui) |
| Domain logic as pure, unit-tested Kotlin | [`core/`](app/src/main/java/com/nyxulrix/budgeter/core), [`CoreTest.kt`](app/src/test/java/com/nyxulrix/budgeter/core/CoreTest.kt) |
| Two-way sync without a server | [`Sheets.kt`](app/src/main/java/com/nyxulrix/budgeter/sync/Sheets.kt), [`Records.kt`](app/src/main/java/com/nyxulrix/budgeter/data/Records.kt) |
| On-device text recognition and receipt parsing | [`Scanner.kt`](app/src/main/java/com/nyxulrix/budgeter/ocr/Scanner.kt), [`ReceiptText.kt`](app/src/main/java/com/nyxulrix/budgeter/core/ReceiptText.kt) |
| AI integration across several providers with the user's own key | [`Ai.kt`](app/src/main/java/com/nyxulrix/budgeter/ai/Ai.kt) |
| Secrets encrypted with the Android Keystore | `Secrets` in [`ai/`](app/src/main/java/com/nyxulrix/budgeter/ai) |
| Background work and home-screen widgets | WorkManager in [`Sheets.kt`](app/src/main/java/com/nyxulrix/budgeter/sync/Sheets.kt), Glance in [`widget/`](app/src/main/java/com/nyxulrix/budgeter/widget) |
| Signed, tested releases from a tag | [`release.yml`](.github/workflows/release.yml) |

## System diagram

Three front ends share two kinds of data. Each person's own budget lives on their device and in their own Google Sheet; the date budget shared by a couple lives in Budgeter's Firebase project. There is no Budgeter server.

```mermaid
flowchart LR
    subgraph People
        me([You])
        partner([Your partner])
    end

    subgraph Apps["Front ends"]
        android["Budgeter Android<br/>Kotlin · Jetpack Compose<br/>3 home-screen widgets"]
        web["Budgeter Web<br/>React Native for Web (Expo)<br/>app.budgeter.liewjiaen.com"]
        dbsite["DateBudget site<br/>React + Vite<br/>datebudget.liewjiaen.com"]
    end

    subgraph Google["Your Google account"]
        sheet[("Budgeter spreadsheet<br/>month tabs + hidden _sync tab")]
    end

    subgraph Firebase["Firebase project budgeter-510810"]
        auth["Firebase Auth<br/>Google sign-in"]
        fs[("Firestore<br/>budgets/{code}<br/>budgets/{code}/tx/{id}")]
        hosting["Hosting<br/>budgeter.liewjiaen.com · app.budgeter.liewjiaen.com"]
    end

    ai["AI provider of your choice<br/>Gemini · OpenRouter · Claude · OpenAI · DeepSeek · Perplexity<br/>(your own key)"]
    fx["open.er-api.com<br/>exchange rates"]
    gh["GitHub Releases<br/>signed APKs + update check"]

    me --> android & web
    partner --> android & web & dbsite
    android <-->|"two-way sync (Drive/Sheets API)"| sheet
    web <-->|"two-way sync (Drive/Sheets API)"| sheet
    android & web & dbsite -->|"one Google login"| auth
    android & web & dbsite <-->|"date budget (Firestore REST / SDK)"| fs
    android & web -->|"receipt photo, food names"| ai
    android & web -->|"currency codes only"| fx
    android -->|"check + download updates"| gh
    hosting -.serves.-> web
```

The layers inside the app, and a diagram for each flow, are in [docs/architecture.md](docs/architecture.md).

## Data flow

1. **Change.** A screen calls a function in `Actions.kt`. The store saves the new state to one JSON file and marks the changed records with the time.
2. **Recalculate.** Home, Budget and the widgets derive today's budget, pace and savings from the saved data. No totals are stored.
3. **Sync.** About two seconds later the app reads the `_sync` tab, takes any newer records, writes the readable month tabs, then uploads its own newer records. The web app does the same on its side.
4. **Scan.** The phone reads the receipt photo itself. If you have set up an AI provider, the photo goes to it for a better reading. The result opens in the editor for you to check before saving.
5. **Share.** An expense marked "Date budget" goes to Firestore, where your partner's app sees it.

## Engineering trade-offs

| Choice | Benefit | Cost |
|---|---|---|
| One JSON file, not a database | Little code, no migrations, same format as the web app | The whole file is rewritten on each change; planned limit is about 10,000 transactions |
| The user's Google Sheet, not a server | Nothing to host; the data is the user's and readable | Tied to Google sign-in and its limits |
| Last change wins per record | Works offline and needs no merge server | Editing the same record on two devices keeps only the later edit |
| Replaying the month on every read | Corrections flow through; nothing can drift | Changing income or a target mid-month re-scores earlier days |
| Money as whole minor units | Splits and totals are exact | Conversion and rounding at every edge |
| Your own AI key, with an offline reader | No shared key or running cost; scanning works without one | Best results need setup |
| APK from GitHub with an in-app updater | A release is one tag | Users must allow installs from outside a store |

The context behind each choice is in the [architecture decision records](docs/decisions.md).

## Tech stack

| Layer | Tools |
|---|---|
| Language and UI | Kotlin 2.2, Jetpack Compose (Material 3 base, custom pixel components), Glance widgets |
| Camera and text | CameraX, ML Kit text recognition (bundled model) |
| Data | kotlinx.serialization, one atomic JSON file, Android Keystore |
| Background work | WorkManager, coroutines |
| Services | Google Drive and Sheets REST, Firebase Auth and Firestore REST, OpenAI-style chat APIs |
| Build and tests | Gradle (Kotlin DSL), JUnit 4, GitHub Actions |

Android 8.0 (API 26) or later; target API 36.

## Get the app

Download the latest `budgeter-vX.Y.Z.apk` from [Releases](https://github.com/nyx-ulrix/budgeter/releases/latest) and open it on the phone. After that the app updates itself: when a new release is out it shows a blue **Update** strip, or use Profile → Updates → Check for updates.

For AI receipt reading at no cost, get a free Gemini key at https://aistudio.google.com/apikey and add it in Profile. Model choices are in the [reference](docs/reference.md#ai).

## Quickstart for developers

You need JDK 17 or later and Android SDK platform 36. Android Studio provides both.

```bash
git clone https://github.com/nyx-ulrix/budgeter
cd budgeter
./gradlew :app:testDebugUnitTest :app:assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

On Windows, set `JAVA_HOME` to Android Studio's `jbr` folder first. What a self-built copy can and cannot do is in the [development guide](docs/development.md#set-up).

## Configuration

Nothing is needed for a debug build. Release builds read these from `keystore.properties` or the environment:

| Setting | Purpose |
|---|---|
| `storeFile`, `storePassword`, `keyAlias`, `keyPassword` | Release signing key |
| `firebaseApiKey` | Turns on the shared date budget |
| `appVersion` (`-PappVersion=1.19.0`) | Version name and code |
| `updateRepo` | Repository the update check reads |

Environment names and defaults are in the [reference](docs/reference.md#build-configuration). Google Cloud setup is in [google-setup.md](docs/google-setup.md).

## Testing

`./gradlew :app:testDebugUnitTest` runs 45 JVM tests of the budget, split, receipt, ledger, sync-record, date-budget and update rules. Screens, widgets and live services have no automated tests. The release workflow runs the same tests before it builds.

## Deployment

Running **`Publish release.cmd`** tests, tags and pushes a version. GitHub Actions then builds, signs and publishes the APK, and installed apps offer the update. See [Release](docs/development.md#release).

## Limitations

- For one person's budget. Splits record who owes what, but other people don't get an account.
- Two edits to the same record on two devices keep only the later one, judged by the devices' clocks.
- ML Kit reads Latin text only, and a photo in which it finds no text is rejected even when an AI provider is set.
- The shared date budget is for two people and works only in builds that include the Firebase key.
- A build without `-PappVersion` reports version 1.9.2, the default in the build file.
- The shared date budget's Firestore rules are in a private repository.

## Project structure

```text
app/src/main/java/com/nyxulrix/budgeter/
  core/                 pure budget, money, split, receipt and macros logic
  data/                 state, store, actions, totals, sync records
  sync/                 Google Sheets sync
  date/                 shared date budget client
  ai/ ocr/              AI providers, camera and text recognition
  ui/ widget/           Compose screens, home-screen widgets
  update/               release check and installer
app/src/test/           unit tests
docs/                   documentation, media, and the website (index.html)
graphify-out/           generated map of the code
.github/workflows/      release build
```

## Documentation

| Document | What it covers |
|---|---|
| [Architecture](docs/architecture.md) | Layers, a diagram per flow, storage, outside services |
| [Decisions](docs/decisions.md) | Why the main choices were made and what they cost |
| [Reference](docs/reference.md) | Source layout, state, AI models, build settings, tests |
| [Tutorials](docs/tutorials.md) | First month, scanning, splitting, sync, widgets |
| [Development](docs/development.md) | Building, installing on a phone, conventions, releasing |
| [Google setup](docs/google-setup.md) | Cloud project and OAuth client for Sheets sync |
| [Troubleshooting](docs/troubleshooting.md) | FAQ and fixes |
| [PLAN.md](PLAN.md) · [GRAPHICS.md](docs/GRAPHICS.md) | Design log with the rules added in each version; art list |

## Credits

Built by [Jia En](https://liewjiaen.com). Placeholder art is CC0, from Ninja Adventure by Pixel-boy & AAA and 1-bit Pixel Icons by Nikoichu; sources are in [CREDITS.md](CREDITS.md). The repository has no licence file.
