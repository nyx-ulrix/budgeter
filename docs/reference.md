# Reference

## Source layout (`app/src/main/java/com/nyxulrix/budgeter/`)

| Package | Files | What it does |
|---|---|---|
| `core` | `Budget.kt`, `Money.kt`, `Split.kt`, `Receipt.kt`, `ReceiptText.kt`, `Macros.kt`, `DateMoney.kt` | Pure logic, no Android imports: daily budget replay and pace, minor-unit money, bill splitting, the parsed-receipt model and the offline receipt reader, macros, date-budget maths |
| `data` | `State.kt`, `Store.kt`, `Actions.kt`, `Ledger.kt`, `Records.kt`, `Rates.kt`, `Countries.kt` | The one `AppState` (saved atomically to `files/state.json`), every state change as a pure function, period snapshots, sync records, exchange rates |
| `sync` | `Sheets.kt` | Google Sign-In + Drive/Sheets REST: find or create the "Budgeter" spreadsheet, write month tabs, merge `_sync` |
| `date` | `DateClient.kt` | Firebase Auth (`signInWithIdp`) + Firestore REST for the shared date budget; refresh token encrypted with the Keystore |
| `ai` | `Ai.kt`, `Food.kt`, `OpenRouterLogin.kt` | Providers, `chat`, `models`, receipt `parse`, macros look-up; `Secrets` (AES-GCM key in the Android Keystore) |
| `ocr` | `Scanner.kt` | ML Kit text recognition first, then photo → AI provider, or the text → `ReceiptText` |
| `ui` | `Root.kt`, `HomeScreen.kt`, `TxnsScreen.kt`, `ExpenseScreen.kt`, `BudgetScreen.kt`, `TripScreen.kt`, `PlannedScreen.kt`, `MacrosScreen.kt`, `DateScreen.kt`, `ProfileScreen.kt`, `SetupScreen.kt`, `CameraScreen.kt`, `Components.kt`, `AiKeyDialog.kt`, `Theme.kt` | Compose screens and the pixel component kit (`Window`, `PixelButton`, `PixelField`, `PixelDialog`, `Choice`, ...) |
| `widget` | `Widgets.kt`, `WidgetArt.kt` | Glance widgets: left to spend today (with Scan and +), today and this month as bars, macros |

The web app ([budgeter-web](https://github.com/nyx-ulrix/budgeter-web)) mirrors `core/` and `data/` file for file in TypeScript, with matching tests for the shared logic; its [reference](https://github.com/nyx-ulrix/budgeter-web/blob/main/docs/reference.md) documents the shared state JSON and the `_sync` record format (`setup`, `categories`, `macros`, `plan:<period>`, `txn:<id>`, `planned:<id>`, `trip:<id>`, `meal:<id>`, `preset:<id>`).

## Money and state

Amounts are `Long` minor units of the home currency. `Store.update { state -> newState }` saves the JSON and stamps every record whose content changed, which sync compares. `state.json` written by the phone loads unchanged in the web app's localStorage and back.

## AI

OpenAI-style `POST {base}/chat/completions` with the visitor's own key (Gemini, OpenRouter, Claude, OpenAI, DeepSeek, Perplexity or a custom server). Keys live only on the phone, encrypted with the Android Keystore, never synced. `readyAi(ctx)` returns the active provider if it has a key; otherwise `AiKeyDialog` asks for one in place and hands the new provider back to the action.

The cheapest setup is a free Gemini key from https://aistudio.google.com/apikey, added under Profile → AI receipt reading. The default model is `gemini-3.8-flash`, asked to think little (`reasoning_effort: "low"`) so a receipt comes back in a few seconds; `gemini-3.5-flash-lite` is faster and cheaper still. Without any key the built-in offline reader is used.

## Build configuration

| Gradle property / env var | Used for |
|---|---|
| `appVersion` (`-PappVersion=1.19.0`) | `versionName` (default 1.9.2); `versionCode` = major×10000 + minor×100 + patch |
| `storeFile` / `BUDGETER_KEYSTORE` | Release keystore path |
| `storePassword` / `BUDGETER_KEYSTORE_PASSWORD` | Keystore password |
| `keyAlias` / `BUDGETER_KEY_ALIAS` | Key alias (default `budgeter`) |
| `keyPassword` / `BUDGETER_KEY_PASSWORD` | Key password |
| `firebaseApiKey` / `FIREBASE_API_KEY` | Android-restricted Firebase key for the date budget (optional) |
| `updateRepo` | GitHub `owner/repo` the update check reads (default `nyx-ulrix/budgeter`) |

The Gradle properties come from `keystore.properties` (not in git); the env vars are what GitHub Actions sets from repository secrets `BUDGETER_KEYSTORE_B64`, `BUDGETER_KEYSTORE_PASSWORD` and `FIREBASE_API_KEY`. Without a keystore both build types fall back to the debug key.

## Tests

`./gradlew :app:testDebugUnitTest` runs `core/CoreTest`, `MacrosTest`, `DateMoneyTest`, `data/LedgerTest`, `RecordsTest`, `date/DateClientTest`, `ui/DateCoverTest` and `update/UpdaterTest`.
