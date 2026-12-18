# Tutorials and how-to guides

## Install the app

1. On the phone, open the [latest release](https://github.com/nyx-ulrix/budgeter/releases/latest) and download `budgeter-vX.Y.Z.apk`.
2. Open it and allow installing from your browser when Android asks.
3. Later versions install themselves: a blue **Update** strip appears, or Profile → Updates → Check for updates.

## Tutorial: your first month

1. **Setup**: name, country (sets the currency), the day your budget month starts, monthly income and what's in the bank today.
2. **Budget** tab: add fixed costs (rent, phone, gym). They leave the month straight away.
3. Set a **savings target**; it's kept aside first.
4. **Home** shows *Left to spend today*. Unspent money carries to the following days ("Saved up this month").
5. Log spending with **+ Expense**, **Scan** a receipt, or the home-screen widget's buttons.
6. At the end of the month, Budget → Savings shows what the month saved, and **In the bank** (tap Show) should match your bank app.

## How to scan and split a receipt

1. Home → **Scan**. Point the camera at the receipt (or pick a photo).
2. With an AI provider the photo is read by it; without one, ML Kit reads it on the phone.
3. Check the items against the printed total; the editor shows any gap.
4. Open **Split**, pick the number of people and **By item**, and tap P2, P3… under the items they shared. Service charge and GST are spread per item. Only your share counts.

## How to add an AI key

Use **Look up** or **Fill all from the name** in Add food: if no key is saved, an **AI key needed** dialog opens. Pick a provider (Gemini's key is free: **Get a key**), paste the key, press Done or **Save and continue**, and the look-up carries on. Back closes it. Manage keys and models in Profile → AI receipt reading.

## How to sync with the web app

Profile → **Google Sheets sync** → connect your Google account, then do the same in the [web app](https://app.budgeter.liewjiaen.com) with the same account. Setup details: [google-setup.md](google-setup.md).

## How to add the widgets

Long-press the home screen → Widgets → Budgeter: **Budgeter** (left to spend today, with Scan and + buttons), **Budgeter: bars** (today and this month as two bars), **Budgeter: macros** (today against your targets).

## How to build it yourself

```bash
git clone https://github.com/nyx-ulrix/budgeter
cd budgeter
export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"   # Windows, Git Bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Or double-click **Install on phone.cmd** with a phone plugged in (USB debugging on).

## How to publish a signed release

1. Commit, then run **Publish release.cmd** and type the version (e.g. `1.19.0`). It runs the tests, tags `v1.19.0` and pushes.
2. GitHub Actions (`.github/workflows/release.yml`) decodes the keystore from secrets, builds, signs and attaches `budgeter-v1.19.0.apk` to a new release.

Locally, set `BUDGETER_KEYSTORE`, `BUDGETER_KEYSTORE_PASSWORD`, `BUDGETER_KEY_PASSWORD` (and optionally `FIREBASE_API_KEY`) and run `./gradlew :app:assembleRelease -PappVersion=1.19.0`. Never commit the keystore or its passwords.
