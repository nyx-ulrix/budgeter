# Graph Report - budgeter  (2026-12-18)

## Corpus Check
- 64 files · ~157,360 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1011 nodes · 1811 edges · 285 communities (32 shown, 253 thin omitted)
- Extraction: 71% EXTRACTED · 29% INFERRED · 0% AMBIGUOUS · INFERRED: 524 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c110e3b9`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Small
- assertequals
- Sheets
- Actions.kt
- Widgets.kt
- AppState
- Ai
- Ledger.kt
- DateClient.kt
- Art
- Budgeter README
- Receipt Pipeline
- collectasstate
- asimagebitmap
- CoreTest
- env
- Budgeter graphics list
- Daily budget replay with leftovers
- Turning on Google Sheets sync (setup guide)
- alpha
- DateMoney.kt
- Budgeter Privacy Policy
- alignment
- Release GitHub Actions workflow
- Rates
- backhandler
- Updater
- .rows
- androidview
- enableedgetoedge
- Budget.kt
- gradlew
- base64
- Receipt scanning flow
- Screen
- Widget Picker Previews
- Budgeter Web (React Native for Web)
- currency
- UpdaterTest
- actionstartactivity
- activity
- activityresultcontracts
- animatefloat
- arrangement
- aspectratio
- assertfalse
- assertnull
- asserttrue
- async
- atomicfile
- authorizationrequest
- authorizationresult
- authrequest
- await
- awaiteachgesture
- awaitfirstdown
- background
- backoffpolicy
- basictextfield
- bigdecimal
- biginteger
- bitmapfactory
- booleanornull
- border
- box
- build
- buildconfig
- buildjsonarray
- buildjsonobject
- cameraselector
- cancellationexception
- canvas
- chronounit
- cipher
- clearandsetsemantics
- clickable
- clipboardmanager
- clipdata
- collectispressedasstate
- color
- column
- columnscope
- composable
- compositionlocalof
- compositionlocalprovider
- constraints
- contentdescription
- contentornull
- contentscale
- context
- contextcompat
- coroutinescope
- credentialmanager
- currencycodes
- date
- date_transfer
- datecontributions
- dateformat
- datepickerdialog
- default_categories
- defaultminsize
- delay
- dialog
- dispatchers
- disposableeffect
- double
- doubleornull
- dp
- drag
- drawbehind
- duration
- existingworkpolicy
- experimentallayoutapi
- file
- fileprovider
- fillmaxsize
- fillmaxwidth
- filterquality
- floor
- flowrow
- font
- fontfamily
- fontweight
- gcmparameterspec
- getcredentialcancellationexception
- getcredentialrequest
- getgoogleidoption
- getvalue
- glancemodifier
- googleidtokencredential
- heading
- height
- heightin
- httpurlconnection
- identity
- image
- imagebitmap
- imagecapture
- imagecaptureexception
- imagedecoder
- imageprovider
- imageresource
- inetaddress
- infiniterepeatable
- inputimage
- intentsenderrequest
- intoffset
- ioexception
- json
- jsonarray
- jsonnull
- jsonobject
- jsonprimitive
- keyboardoptions
- keygenerator
- keygenparameterspec
- keyproperties
- keystore
- launch
- launchedeffect
- lifecycle
- lifecyclescope
- lightcolorscheme
- listserializer
- livetxns
- localconfiguration
- localcontext
- localdate
- localdatetime
- locale
- locallifecycleowner
- localsize
- log
- long
- longornull
- macro
- managedactivityresultlauncher
- manifest
- materialtheme
- me
- meal_category
- messagedigest
- modifier
- month
- mutableinteractionsource
- mutableintstateof
- mutablestateflow
- mutablestatelistof
- mutablestatemapof
- mutablestateof
- mutex
- networktype
- offset
- onetimeworkrequestbuilder
- onfocuschanged
- onsizechanged
- overspend
- packagemanager
- padding
- paint
- pickvisualmediarequest
- pointerinput
- preset
- presets
- preview
- previewview
- processcameraprovider
- progressbarrangeinfo
- properties
- providecontent
- put
- putjsonarray
- putjsonobject
- r
- remember
- remembercoroutinescope
- rememberinfinitetransition
- rememberlauncherforactivityresult
- remembersaveable
- rememberscanner
- rememberscrollstate
- rememberupdatedstate
- repeatmode
- repeatonlifecycle
- resourcescompat
- role
- roundingmode
- roundtolong
- row
- rowscope
- safedrawing
- scope
- securerandom
- selected
- semantics
- serversocket
- setcontent
- setprogress
- settings
- setvalue
- size
- sizemode
- solidcolor
- sp
- spacer
- startday
- startoffset
- statedescription
- supervisorjob
- suppresslint
- telephonymanager
- text
- textalign
- textrecognition
- textrecognizeroptions
- textstyle
- thread
- timeunit
- toast
- toggleable
- totals
- trip_cost_kinds
- tween
- update
- updateall
- url
- urlencoder
- uuid
- verticalscroll
- width
- widthin
- windowinsets
- windowinsetspadding
- withcontext
- withlock
- workerparameters
- workmanager
- yearmonth
- Tutorials and how-to guides
- Reference
- troubleshooting.md

## God Nodes (most connected - your core abstractions)
1. `AppState` - 71 edges
2. `Small()` - 39 edges
3. `PixelButton()` - 38 edges
4. `ExpenseScreen()` - 31 edges
5. `Txn` - 30 edges
6. `Body()` - 27 edges
7. `money()` - 25 edges
8. `PixelField()` - 24 edges
9. `HomeScreen()` - 24 edges
10. `Root()` - 24 edges

## Surprising Connections (you probably didn't know these)
- `Daily budget replay with leftovers` --semantically_similar_to--> `Today's budget day-by-day replay`  [INFERRED] [semantically similar]
  PLAN.md → README.md
- `Receipt Pipeline` --semantically_similar_to--> `Receipt scanning flow`  [INFERRED] [semantically similar]
  PLAN.md → README.md
- `Architecture (core, data, ui, ocr, ai, sync, widget)` --semantically_similar_to--> `Layered architecture (UI, Store, core, data, sync, date, ai, widget)`  [INFERRED] [semantically similar]
  PLAN.md → README.md
- `Landing page feature list` --semantically_similar_to--> `Bill Splits and Group Balances`  [INFERRED] [semantically similar]
  docs/index.html → PLAN.md
- `Data stays on the device (no server, no analytics)` --semantically_similar_to--> `Single JSON file storage (not Room)`  [INFERRED] [semantically similar]
  docs/privacy.html → PLAN.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Phone and web share one Google Sheet via _sync records** — readme_budgeter_android, readme_budgeter_web, readme_user_google_sheet, readme_two_way_sync, plan_web_twin_two_way_sync [EXTRACTED 0.95]
- **Release pipeline (tag, signed build, GitHub release, in-app update)** — github_workflows_release_workflow, github_workflows_release_signing_key_step, github_workflows_release_test_and_build, github_workflows_release_publish_step, readme_github_releases [EXTRACTED 0.95]
- **Date budget stack (apps, Firebase Auth login, Firestore)** — readme_date_budget, readme_one_google_login, readme_firebase_project, readme_datebudget_site, plan_date_overspend [INFERRED 0.85]

## Communities (285 total, 253 thin omitted)

### Community 0 - "Small"
Cohesion: 0.08
Nodes (80): convert(), digits(), money(), parseMoney(), plain(), Country, countryName(), currencyOf() (+72 more)

### Community 2 - "Sheets"
Cohesion: 0.11
Nodes (18): Categories, mergeRemote(), recordObjects(), Remote, stampedSince(), toUpload(), withRecord(), enableSync() (+10 more)

### Community 3 - "Actions.kt"
Cohesion: 0.10
Nodes (47): addLine(), addTrip(), boughtNow(), buyNow(), chargeOverspend(), deleteMeal(), deletePlanned(), deletePreset() (+39 more)

### Community 4 - "Widgets.kt"
Cohesion: 0.16
Nodes (15): BarsReceiver, BarsWidget, Context, CoroutineWorker, Result, MacrosReceiver, MacrosWidget, MidnightWorker (+7 more)

### Community 5 - "AppState"
Cohesion: 0.06
Nodes (47): androidx, App, fmtMacro(), Macro, macroReport(), MacroStat, onTarget(), sumMacros() (+39 more)

### Community 6 - "Ai"
Cohesion: 0.11
Nodes (16): Ai, Dto, ItemDto, Context, Preset, Provider, Secrets, Food (+8 more)

### Community 7 - "Ledger.kt"
Cohesion: 0.09
Nodes (47): activeTrip(), available(), bankBalance(), bankSavings(), bankStart(), byCategory(), dailyAverage(), DateContributions (+39 more)

### Community 8 - "DateClient.kt"
Cohesion: 0.13
Nodes (28): api(), Budget, DateState, dec(), decFields(), detached(), enc(), fields() (+20 more)

### Community 9 - "Art"
Cohesion: 0.35
Nodes (6): Art, Context, WidgetArt, Bitmap, RectF, Typeface

### Community 10 - "Budgeter README"
Cohesion: 0.22
Nodes (9): Data stays on the device (no server, no analytics), Architecture (core, data, ui, ocr, ai, sync, widget), Milestones M0-M9, Budgeter Project Plan, Single JSON file storage (not Room), v1.1 changes (groups removed, separate budget, automatic savings), Budgeter README, Code map (graphify-out) (+1 more)

### Community 11 - "Receipt Pipeline"
Cohesion: 0.27
Nodes (10): Provider Names as Text, No Logos, AI Provider Presets (OpenAI-compatible chat/completions), Expense Entry Modes, Keystore-Encrypted AI Keys, ML Kit On-Device Text Recognition, OpenRouter OAuth PKCE Sign-In, ParsedReceipt Model, Receipt Per-Item Tax/Service Allocation (+2 more)

### Community 14 - "CoreTest"
Cohesion: 0.06
Nodes (22): allocate(), ParsedReceipt, receiptDate(), ReceiptItem, ReceiptText, Seg, itemShares(), split() (+14 more)

### Community 15 - "env"
Cohesion: 0.08
Nodes (24): BUDGETER_KEY_ALIAS, BUDGETER_KEY_PASSWORD, BUDGETER_KEYSTORE, BUDGETER_KEYSTORE_PASSWORD, FIREBASE_API_KEY, GH_TOKEN, KEYSTORE_B64, jobs (+16 more)

### Community 16 - "Budgeter graphics list"
Cohesion: 0.23
Nodes (12): Art credits, CC0 1.0 licence, Ninja Adventure asset pack (Pixel-boy & AAA), 1-bit Pixel Icons pack (Nikoichu), Category icons (8 defaults), Drop-In Drawable Replacement, Drop-in drawable-nodpi asset replacement, Budgeter graphics list (+4 more)

### Community 17 - "Daily budget replay with leftovers"
Cohesion: 0.14
Nodes (19): Budget-Reactive Mascot, Landing page feature list, Currency from Country, Daily Budget, Daily budget replay with leftovers, Date budget overspend covering (v1.9.2), Flip-Phone Cover Screen Concise View, Glance widgets (+11 more)

### Community 18 - "Turning on Google Sheets sync (setup guide)"
Cohesion: 0.22
Nodes (10): Android OAuth Client (package + SHA-1), Turning on Google Sheets sync (setup guide), OAuth Consent Screen (External, Published), Release key SHA-1 fingerprint, Sheets Sync Troubleshooting, AuthorizationClient (Play Services), Google Sheets Sync (Export Only), No DI Framework / No HTTP Library (+2 more)

### Community 20 - "DateMoney.kt"
Cohesion: 0.09
Nodes (33): advance(), budgetRows(), creditDate(), currentStep(), Every, FORTNIGHT, MONTH, WEEK (+25 more)

### Community 21 - "Budgeter Privacy Policy"
Cohesion: 0.23
Nodes (13): Redirect to budgeter.liewjiaen.com, Budgeter landing page, Budgeter Privacy Policy, Publish GitHub release step, Budgeter Android app (Kotlin, Compose), Cloudflare DNS for liewjiaen.com, Date budget shared with a partner (Firestore), DateBudget site (React + Vite) (+5 more)

### Community 23 - "Release GitHub Actions workflow"
Cohesion: 0.47
Nodes (6): Repository secrets (keystore, keystore password, FIREBASE_API_KEY), Signing key step (refuses throwaway key), Test and build step (gradle testDebugUnitTest + assembleRelease), Release GitHub Actions workflow, Release flow (Publish release.cmd, tag, Actions, Release), Release signing key must be backed up

### Community 26 - "Updater"
Cohesion: 0.12
Nodes (11): Context, start(), MainActivity, BudgeterTheme(), Context, Release, Updater, Bundle (+3 more)

### Community 27 - ".rows"
Cohesion: 0.33
Nodes (4): Context, Ocr, Scanner, Uri

### Community 30 - "Budget.kt"
Cohesion: 0.19
Nodes (10): Day, DaySpend, ofKey(), Pace, ON_TRACK, OVER, SLIGHTLY_OVER, Period (+2 more)

### Community 31 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 33 - "Receipt scanning flow"
Cohesion: 0.32
Nodes (8): AI receipt and macros data sent to provider, AI provider access (one OpenAI-compatible client, presets), Gemini reasoning_effort low (v1.9.1), OpenRouter sign-in (OAuth PKCE), AI providers (user's own key), Cheapest AI Setup (Free Gemini Key), Macros (meals, presets, AI look up), Receipt scanning flow

### Community 37 - "Screen"
Cohesion: 0.07
Nodes (27): Ai, BottomBar(), Camera, Credits, EditSetup, Expense, com, moodOf() (+19 more)

### Community 39 - "Budgeter Web (React Native for Web)"
Cohesion: 0.24
Nodes (10): Google user data and Limited Use policy, Budget Planner App PRD, drive.file OAuth Scope, Google Sheets sync, Two-way sync with web app via _sync tab (Records.kt), Budgeter Web (React Native for Web), Layered architecture (UI, Store, core, data, sync, date, ai, widget), Today's budget day-by-day replay (+2 more)

### Community 282 - "Tutorials and how-to guides"
Cohesion: 0.20
Nodes (9): How to add an AI key, How to add the widgets, How to build it yourself, How to publish a signed release, How to scan and split a receipt, How to sync with the web app, Install the app, Tutorial: your first month (+1 more)

### Community 283 - "Reference"
Cohesion: 0.29
Nodes (6): AI, Build configuration, Money and state, Reference, Source layout (`app/src/main/java/com/nyxulrix/budgeter/`), Tests

## Knowledge Gaps
- **93 isolated node(s):** `Preset`, `Dto`, `ItemDto`, `ON_TRACK`, `SLIGHTLY_OVER` (+88 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **253 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppState` connect `AppState` to `Small`, `Sheets`, `Actions.kt`, `Screen`, `Ledger.kt`, `Art`, `CoreTest`, `DateMoney.kt`?**
  _High betweenness centrality (0.115) - this node is a cross-community bridge._
- **Why does `DateBudgetFold()` connect `DateMoney.kt` to `Small`, `AppState`, `CoreTest`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Why does `ExpenseScreen()` connect `Small` to `Screen`, `DateMoney.kt`, `AppState`, `CoreTest`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._
- **Are the 19 inferred relationships involving `AppState` (e.g. with `.foodExpensesWaitUntilLoggedAndMealsSync()` and `.aDateExpenseHasAtMostOneOverspendChargeReplacedOnEverySave()`) actually correct?**
  _`AppState` has 19 INFERRED edges - model-reasoned connections that need verification._
- **Are the 36 inferred relationships involving `Small()` (e.g. with `AiKeyDialog()` and `CameraScreen()`) actually correct?**
  _`Small()` has 36 INFERRED edges - model-reasoned connections that need verification._
- **Are the 32 inferred relationships involving `PixelButton()` (e.g. with `AiKeyDialog()` and `CameraScreen()`) actually correct?**
  _`PixelButton()` has 32 INFERRED edges - model-reasoned connections that need verification._
- **Are the 23 inferred relationships involving `ExpenseScreen()` (e.g. with `allocate()` and `convert()`) actually correct?**
  _`ExpenseScreen()` has 23 INFERRED edges - model-reasoned connections that need verification._