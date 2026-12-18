# Troubleshooting and FAQ

**"App not installed" / "package conflicts with an existing package".**
The installed copy is signed with a different key (for example a debug build). Uninstall it first; your data stays only if sync is on.

**The Update strip never shows.** Profile → Updates → Check for updates. The check reads the latest GitHub release; it needs internet.

**Google Sheets sync says it's paused.** Reconnect in Profile → Google Sheets sync. If it still fails, the Android OAuth client's SHA-1 must match the key the APK is signed with (see [google-setup.md](google-setup.md)).

**The date budget never connects.** It needs the Firebase key baked in at build time (`FIREBASE_API_KEY`). Release builds from GitHub include it; local builds need it in `keystore.properties` (`firebaseApiKey`).

**"... rejected the key" / "has no key saved".** Paste a new key in Profile → AI, or use the AI action again and the key dialog appears. A 404 means the model isn't available to your key: pick another.

**Receipts read badly offline.** ML Kit reads Latin text only and needs a sharp, flat photo. Add an AI key for photo reading, and edit any item by hand.

**Today's budget looks wrong after changing the month start day.** Budgets are replayed from the start of the budget month; changing the start day moves which month expenses belong to. Check Budget → the month's dates.

**Two devices disagree.** Sync is last-writer-wins per record. Open the app on both to sync.

**Where is my data?** `files/state.json` in the app's private storage and, with sync on, your own Google Sheet. Uninstalling removes the phone copy.

**Building on Windows runs out of memory.** A system-wide `_JAVA_OPTIONS=-Xmx512M` starves Gradle; clear it for the shell (`set "_JAVA_OPTIONS="`), as the .cmd scripts do.
