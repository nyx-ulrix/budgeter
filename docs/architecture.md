# Architecture

How Budgeter is put together, how data moves, and which outside services it uses. The reasons behind the design are in the [decision records](decisions.md). The web app has its own [architecture document](https://github.com/nyx-ulrix/budgeter-web/blob/main/docs/architecture.md).

## The whole system

Three front ends share two kinds of data. Each person's own budget lives in their device and their own Google Sheet; the date budget shared by a couple lives in Budgeter's Firebase project. There is no Budgeter server.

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

## Layers inside the app

Inside each app the layers are the same, and the Kotlin and TypeScript versions mirror each other file for file (`core/*.kt` ↔ `src/core/*.ts`, `data/*.kt` ↔ `src/data/*.ts`), with matching tests for the shared logic.

```mermaid
flowchart TB
    ui["UI<br/>Compose screens (ui/*.kt) · RN screens (src/screens/*.tsx)<br/>Home · Txns · Budget · Macros · Profile"]
    store["Store<br/>one AppState, saved as state.json / localStorage<br/>every change stamps the records it touched"]
    core["core: pure logic, unit-tested<br/>Budget (daily replay, pace) · Money · Split · Receipt · ReceiptText<br/>Macros · DateMoney"]
    data["data<br/>Actions (every state change) · Ledger (snapshots, totals) · Records (sync records) · Rates"]
    sync["sync<br/>Sheets.kt / sheets.ts: month tabs + _sync merge"]
    date["date<br/>DateClient.kt / client.ts: Firestore REST + Firebase Auth"]
    aiL["ai<br/>receipt reading, macros look up / fill"]
    widget["widget (Android only)<br/>spend · bars · macros"]

    ui --> data --> store
    data --> core
    ui --> core
    store --> sync
    ui --> date
    ui --> aiL
    store --> widget
```

| Layer | What to know |
|---|---|
| `core/` | Pure Kotlin with no Android imports. All money is `Long` minor units. |
| `data/` | One serialisable `AppState`. `Actions.kt` holds every change as a function from state to state; `Ledger.kt` derives totals from it. |
| `Store` | Holds the state in a `StateFlow`. Each change runs under a mutex and rewrites `files/state.json` atomically. A file that cannot be read is copied aside, not overwritten. |
| `ui/` | Compose screens read the state and call actions. On very small cover screens a compact view replaces the normal one. |
| `widget/` | Glance widgets redraw when the state changes and just after midnight. |

## Data flows

### Two-way sync (phone ↔ web)

A sync runs one at a time. It reads the hidden `_sync` tab, takes the newer records, writes the month tabs, then uploads its own newer records.

Every record (`setup`, `categories`, `macros`, `plan:<month>`, `txn:<id>`, `planned:<id>`, `trip:<id>`, `meal:<id>`, `preset:<id>`) carries the time it last changed. Each sync keeps whichever copy is newer; a delete is an empty record with a stamp, so it wins too.

```mermaid
sequenceDiagram
    participant A as Phone (or web)
    participant S as _sync tab in your Sheet
    participant B as Web (or phone)
    A->>A: change → Store.update stamps changed records (now)
    A->>S: read all records
    S-->>A: remote stamps + JSON
    A->>A: mergeRemote: take records newer than mine
    A->>S: write expenses to the readable month tabs
    A->>S: toUpload: write my records newer than the sheet's
    B->>S: next sync (open, change, focus, every minute on web)
    S-->>B: newer records
    B->>B: mergeRemote
```

### Today's budget

What you can spend today is replayed day by day from the start of the budget month, so unspent money carries forward as a saved-up bonus and later days keep their own budget. Spending on monthly categories (groceries, bills) uses the bonus first, then lowers today's budget and every remaining day's.

```mermaid
flowchart TD
    start([Open the app]) --> plan["Spendable this month =<br/>income + extra money − fixed costs − savings − reservations − trip funds<br/>(capped by your planned budget, minus the savings target)"]
    plan --> loop{"For each earlier day<br/>of the month"}
    loop --> pool["pool = what that day could see as spendable − spent so far"]
    pool --> share["day's budget = (pool − carried bonus) ÷ days left"]
    share --> carry["bonus += day's budget − what was spent<br/>(never below 0, never above what's left)"]
    carry --> loop
    loop -->|done| today["Today's budget = (pool − bonus) ÷ days left<br/>bonus = saved-up money, minus today's monthly-category spending"]
    today --> show["Home: left today = budget + bonus − spent today<br/>pace = spent vs. an even burn of the month"]
```

### Savings

A finished month saves everything earned that wasn't spent; an overspent month counts negative. Budget → Savings shows the total so far and, under "Past months", a bar and a row for each of the last 12 finished months with the running total. To check the tally against the bank, enter on Home ("In the bank") what you had before you started Budgeter; the app adds everything you log since and keeps the figure hidden until you tap Show.

```mermaid
flowchart LR
    m["Month saved =<br/>income + extra money − fixed costs<br/>− reservations − trip funds − my spending"] --> t["Saved to date = sum of finished months"]
    bank["In the bank (Home, hidden until Show) =<br/>what you had before Budgeter<br/>+ income and extra money<br/>− fixed costs (this month: once ticked as deducted)<br/>− what bills took out, less shares paid back<br/>− date expenses I paid"]
```

### Scanning a receipt

```mermaid
flowchart TD
    cam([Scan / pick a photo]) --> ocr["On-device text recognition (ML Kit)<br/>stops here if no text is found"]
    ocr --> ai{"AI provider set?"}
    ai -->|yes| send["Photo (≤1600 px) → provider<br/>JSON: items, discount, service charge, tax, total, category"]
    send -.->|"photo not accepted"| text["Recognised text → provider"]
    ai -->|no| rules
    text --> parsed
    text -.->|"that fails too"| rules["Built-in reader (ReceiptText): rows → items, charges, total"]
    send --> parsed["ParsedReceipt"]
    rules --> parsed
    parsed --> date["Date check: a misread year or a date far in the past/future → this year or today"]
    date --> editor["Expense editor: items, charges, split per item, currency + rate"]
    editor --> check{"Items + charges = printed total?"}
    check -->|no| fix["Shows the gap; fix an item or clear the total"] --> editor
    check -->|yes| toward{"Count toward"}
    toward -->|Monthly budget / trip| save["Save expense → Store → Sheets"]
    toward -->|Date budget| shared["Save to the shared date budget (Firestore)"]
    save --> food{"Category Food?"}
    food -->|yes| macros["Save & add to macros → Add food, items filled in"]
```

### Date budget (shared with a partner)

One Google login: the phone signs in quietly with the account it already used (and on Connect Google), the web reuses its Google Sheets token, and the DateBudget site uses Google's sign-in button. All three then read and write the same Firestore documents with the same rules.

```mermaid
sequenceDiagram
    participant App as Budgeter (phone / web)
    participant G as Google sign-in
    participant FA as Firebase Auth (budgeter-510810)
    participant FS as Firestore
    App->>G: ID token (phone) / Sheets access token (web)
    App->>FA: accounts:signInWithIdp
    FA-->>App: Firebase session (refresh token kept encrypted)
    App->>FS: runQuery budgets where members contains me
    FS-->>App: budget {members, names, plan}
    App->>FS: list budgets/{code}/tx
    Note over App: expense with Count toward → Date budget
    App->>FS: POST tx {kind, amount, note, date, by}
    FS-->>App: created document
    App->>App: show it at once, and only the newest reload may replace the list
    opt the expense takes the fund below zero
        App->>FS: POST tx {kind: topup, amount: shortfall} ("Over budget: …")
        App->>App: same amount saved as my own expense ("Date budget overspend")
    end
    Note over App,FS: A monthly set-aside in my own budget covers dates,<br/>so date spending never comes out of it twice.
```

### Macros

```mermaid
flowchart TD
    exp["Food expense (meals, not groceries)"] --> wait["Waits in Macros → Meals: 'tap to add what you ate'"]
    free(["Add food: free food, home cooking"]) --> dlg
    homebtn(["Home: Food button"]) --> dlg
    wait --> dlg["Add food"]
    dlg --> preset["Preset (protein shake, morning coffee, own recipe)"]
    dlg --> look["Look up with AI: matches per 100 g + typical portion<br/>amount × unit (portion, g, ml, oz, cup, tbsp, tsp) → added on"]
    dlg --> fill["Fill all from the name (AI)"]
    dlg --> typed["Type in from a label (all nutrients)"]
    preset & look & fill & typed --> meal["Meal saved (synced to the other app)"]
    meal --> bars["Macros tab bars · Home card · macros widget"]
    meal --> report["Report: 7 / 30 days, average a day, days on target"]
```

## What is stored where

| Data | Place | Leaves the phone? |
|---|---|---|
| Budget, expenses, trips, meals | `files/state.json` in the app's private storage | Only to the user's own Google Sheet, if sync is on |
| AI keys and the date-budget session | Encrypted with an Android Keystore AES key | A key goes only to its own provider |
| Receipt photo | App cache while it is read, then deleted | Only to the AI provider the user set up |
| Shared date budget | Firestore, `budgets/{code}` and `budgets/{code}/tx/{id}` | Yes; it is shared with the other member. Access rules are in the private DateBudget repository |

## Outside services

| Platform | What it's for | Where |
|---|---|---|
| **GitHub** | Code, issues, release builds and APK downloads | [nyx-ulrix/budgeter](https://github.com/nyx-ulrix/budgeter) (Android app + website in `docs/`), [nyx-ulrix/budgeter-web](https://github.com/nyx-ulrix/budgeter-web) (web app), nyx-ulrix/DateBudget (private, DateBudget site). Actions: `.github/workflows/release.yml`. Repository secrets: `BUDGETER_KEYSTORE_B64`, `BUDGETER_KEYSTORE_PASSWORD`, `FIREBASE_API_KEY`. |
| **Firebase project `budgeter-510810`** | Hosting for the website and web app; Firestore and Auth for the shared date budget | [Firebase console](https://console.firebase.google.com/project/budgeter-510810). Hosting sites: default → budgeter.liewjiaen.com (`docs/`), `budgeter-app` → app.budgeter.liewjiaen.com. Firestore `(default)` in asia-southeast1, rules from the DateBudget repo's `firestore.rules`. Auth: Google provider; authorized domains include both sites and datebudget.liewjiaen.com. Apps: "Budgeter" web + Android (package `com.nyxulrix.budgeter`, release SHA-1 registered). |
| **Google Cloud (same project)** | Google sign-in and API keys | [Credentials](https://console.cloud.google.com/apis/credentials?project=budgeter-510810). OAuth clients: "Budgeter Web" (origins app.budgeter.liewjiaen.com, datebudget.liewjiaen.com, localhost:8081) and the Android client for Sheets. API keys: "Browser key (auto created by Firebase)" for the web and DateBudget site, "Android key (auto created by Firebase)" for the phone, each restricted to its apps and to Auth/Firestore. Enabled APIs: Drive, Sheets, Firestore, Identity Toolkit, Firebase Rules, API Keys. No billing account. |
| **Google Drive / Sheets (each user's own)** | Each person's budget, synced between their phone and browser | The user's Drive: one spreadsheet named "Budgeter" (scope `drive.file`, so the apps only see files they made). |
| **Firebase project `datebudget`** | Hosting for the DateBudget site; the old date budget database, kept as a backup | [Firebase console](https://console.firebase.google.com/project/datebudget). Hosting → datebudget.liewjiaen.com. Its data now lives in `budgeter-510810`. |
| **Cloudflare** | DNS for liewjiaen.com | CNAME records (DNS only, not proxied) for budgeter, app.budgeter and datebudget pointing at Firebase Hosting. |
| **AI providers** (optional, user's own key) | Reading receipt photos; macros look up and fill | Gemini, OpenRouter, Anthropic, OpenAI, DeepSeek or Perplexity, set in Profile → AI. Keys are encrypted on the device (Android Keystore / browser WebCrypto) and never synced. |
| **open.er-api.com** | Daily exchange rates for spending abroad | Free, no key; only currency codes are sent. |
| **Developer machine** | Building and publishing | Android Studio (its JDK in `jbr/`), Android SDK, Node.js (web app and DateBudget site), Firebase CLI, GitHub CLI. Not in git: `keystore.properties` + the release key in `%USERPROFILE%\.android\`, `BudgeterWeb/.env.local` and `DateBudget/.env.local` (the Firebase web key). |
