# Architecture decision records

The main technical choices in Budgeter for Android, written up on 24 December 2026 from the code, [PLAN.md](../PLAN.md) and the commit history. Dates are when each change landed. The web app's own choices are in [its decision records](https://github.com/nyx-ulrix/budgeter-web/blob/main/docs/decisions.md).

| # | Decision | Status |
|---|---|---|
| [1](#adr-1-keep-the-whole-state-in-one-json-file) | Keep the whole state in one JSON file | In use |
| [2](#adr-2-count-money-in-whole-minor-units) | Count money in whole minor units | In use |
| [3](#adr-3-replay-the-month-day-by-day) | Replay the month day by day | In use, replaced an earlier formula |
| [4](#adr-4-use-the-users-google-sheet-and-no-server) | Use the user's Google Sheet, and no server | In use |
| [5](#adr-5-sync-one-record-at-a-time-last-change-wins) | Sync one record at a time, last change wins | In use, replaced one-way export |
| [6](#adr-6-read-receipts-on-the-phone-with-ai-as-an-option) | Read receipts on the phone, with AI as an option | In use, revised |
| [7](#adr-7-keep-the-shared-date-budget-in-firestore) | Keep the shared date budget in Firestore | In use |
| [8](#adr-8-use-few-libraries) | Use few libraries | In use |
| [9](#adr-9-release-through-github-and-update-in-the-app) | Release through GitHub and update in the app | In use |
| [10](#adr-10-look-food-up-with-the-same-ai-provider) | Look food up with the same AI provider | In use, replaced the USDA database |

## ADR 1: Keep the whole state in one JSON file

**6 October 2026**

- **Context.** One person's budget is a few thousand records a year. A database would add data-access classes, migrations and an annotation processor.
- **Decision.** The whole state lives in memory as a `StateFlow` and is rewritten atomically to `files/state.json` on each change. New fields get default values, so old files still load.
- **Trade-off.** Very little storage code, and the web app can read the same JSON. Every change rewrites the whole file. The plan sets the limit at roughly 10,000 transactions, after which Room would be the next step.

## ADR 2: Count money in whole minor units

**6 October 2026**

- **Context.** Decimal fractions stored as floating point drift, and a split bill must add up to the cent.
- **Decision.** Amounts are `Long` minor units (cents, or whole yen). Shares are divided by largest remainder, so the parts always sum to the total. Since version 1.9.2 the number of decimals per currency comes from a fixed table shared with the web app, not from the phone.
- **Trade-off.** Totals are exact and both apps agree. Every input and exchange rate has to be converted and rounded at the edges.

## ADR 3: Replay the month day by day

**8 October 2026 (version 1.5.1)**

- **Context.** The daily budget must carry unspent money forward without making later days jump around, and spending on groceries or bills should not wipe out a single day.
- **Decision.** `today()` in `core/Budget.kt` starts at the first day of the budget month and works through each day. Leftovers go to a saved-up bonus. Overspending and monthly categories use the bonus first, then lower the days that remain.
- **Trade-off.** Nothing derived is stored, so correcting an old expense corrects every later day. Budget lines are dated, so adding one does not re-score earlier days, but a changed income, budget or savings target applies to the whole month.

## ADR 4: Use the user's Google Sheet, and no server

**6 October 2026**

- **Context.** The project was planned without a backend, and a budget is private.
- **Decision.** Backup and sync use one spreadsheet in the user's own Drive. The scope is `drive.file`: the app sees only files it made, and Google classes the scope as non-sensitive, so no verification is needed.
- **Trade-off.** No server to run, and the user can read their data in a normal spreadsheet. Sync depends on Google's sign-in and limits, and the APK must be signed with the key registered in Google Cloud.

## ADR 5: Sync one record at a time, last change wins

**13 October 2026 (version 1.6.0)**

- **Context.** Sync began as an export to readable month tabs. The web app needed changes to travel both ways.
- **Decision.** A hidden `_sync` tab has one row per record with its key, time of last change and JSON. Each app takes newer records and uploads its own newer ones. A delete is an empty record with a time. The month tabs stay as a readable copy.
- **Trade-off.** Edits to different records on two devices both survive, and no server has to merge them. If the same record is edited on both, the earlier edit is lost. "Newer" relies on the devices' clocks. `Records.kt` and the web's `records.ts` must stay in step.

## ADR 6: Read receipts on the phone, with AI as an option

**6 October 2026, revised 10 October 2026 (version 1.5.3)**

- **Context.** At first the AI was only given text recognised on the phone, never the photo. Prices and labels are easily mismatched in recognised text.
- **Decision.** ML Kit always reads the photo on the phone first. If the user has set up an AI provider with their own key, the photo itself is sent to it. If the model cannot take the photo, the text is sent; if that fails, a rule-based reader (`ReceiptText`) sorts the text. Tax and service charge are only taken from the receipt, never estimated.
- **Trade-off.** Scanning works offline and without a key. With a provider, the photo leaves the phone, which the privacy policy states. A photo in which ML Kit finds no text is rejected even when a provider is set.

## ADR 7: Keep the shared date budget in Firestore

**13 October 2026, moved 17 October 2026 (version 1.9.0)**

- **Context.** The date budget is shared by two people with different Google accounts, so one person's spreadsheet does not fit. It already existed as the separate DateBudget site.
- **Decision.** Budgeter reads and writes the same Firestore documents over REST. On 17 October the data moved into Budgeter's own Firebase project, so one Google login covers both.
- **Trade-off.** Phone, web and site show the same fund. This is the one part of a user's data held in the project's Firebase and not in their own account. The access rules are kept in the private DateBudget repository, so they cannot be reviewed here.

## ADR 8: Use few libraries

**6 October 2026**

- **Context.** The app is a single module with one shared object, the store, and a handful of web requests.
- **Decision.** No dependency-injection framework and no HTTP library: `HttpURLConnection` and kotlinx.serialization cover the Sheets, Firestore, AI and update calls.
- **Trade-off.** Fewer dependencies to update and a simpler build. Retry, error and token handling are written by hand in each client.

## ADR 9: Release through GitHub and update in the app

**6 October 2026**

- **Context.** The app is installed from an APK, not from a store, so nothing else would tell users about new versions.
- **Decision.** Pushing a `v*` tag makes GitHub Actions run the tests, build and sign the APK and publish a release. The app checks the latest release, verifies that the download has the same signer, and opens the system installer.
- **Trade-off.** A release is one command, and a build without the real key is refused. Users must allow installs from outside a store. Losing the signing key would mean everyone has to reinstall.

## ADR 10: Look food up with the same AI provider

**15 October 2026 (version 1.8.2)**

- **Context.** Macros first used the free USDA food database for look-ups, with AI as an extra.
- **Decision.** The USDA look-up was removed. **Look up** and **Fill all from the name** ask the user's AI provider.
- **Trade-off.** One provider and one key serve both features. Look-ups now need a key, and the figures are a model's estimates, so they can be edited before saving. Presets and typing from a label work without one.
