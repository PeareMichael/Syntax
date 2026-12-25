# SYNTAX Browser Data Foundation — Goal 0

**Status:** Proposed schema and lifecycle baseline; implementation must follow focused migration and regression tests.
**Repository:** `PeareMichael/Syntax`
**Implementation branch:** `implementation/android-browser-foundation`

## 1. Principles

- Browser-private data is owned by the browser host, not by websites or plugins.
- Persist only what is needed for the current browser feature set.
- Keep data categories separate so users can clear them independently.
- Use stable identifiers, schema versions and transactional writes for structured records.
- Never put credentials, cookies, page bodies or sensitive full URLs into diagnostic logs.
- Do not add cloud sync, analytics or telemetry in this foundation.
- Plugin data, when implemented, must be namespaced by immutable plugin ID and kept separate from browser-private records.

## 2. Storage selection

Use app-private storage. Keep simple user preferences in Android SharedPreferences while they remain few and scalar. Use a versioned SQLite-backed store (Room is a candidate, not yet added) for relational browser records once bookmarks, history, tabs and downloads are introduced. Avoid introducing a database dependency solely for the current homepage preference.

WebView's own cookies, cache and web storage remain provider-managed; browser records must not pretend to represent or control all provider data.

## 3. Proposed logical records

### Browser settings
- `key` (stable string, primary key)
- `value` (typed/validated value)
- `updated_at` (UTC epoch milliseconds)
- Initial setting: `home_page`, defaulting to the current search/home URL.
- Validate homepage as a normalized HTTP(S) URL; reject credentials, unsupported schemes, whitespace and invalid ports.

### Tabs and session
- `tab_id` (UUID, primary key)
- `position` (non-negative integer)
- `title` (bounded display text)
- `current_url` (HTTP(S) URL; redact from diagnostics)
- `is_active` (at most one active tab)
- `last_active_at` (UTC epoch milliseconds)
- Session snapshots are best-effort metadata, not a promise that WebView can restore every page/process state.
- Current session store retains up to 20 validated URLs and the selected index; individual tab navigation stacks are not restored.

### Bookmarks
- `bookmark_id` (SQLite integer primary key)
- `title` (bounded display text)
- `url` (normalized HTTP(S) URL)
- `folder_id` (nullable future grouping reference)
- `created_at`, `updated_at` (UTC epoch milliseconds)
- Duplicate policy: normalized URL is unique; a duplicate insert is rejected without replacing the existing title.

### History
- `history_id` (SQLite integer primary key)
- `url` (HTTP(S), sensitive)
- `title` (bounded display text)
- `visited_at` (UTC epoch milliseconds)
- `visit_count` (positive integer)
- Record only top-level successful/meaningful navigations; do not record subresources.
- Provide clear-history and retention policy before enabling persistence.
- Default policy proposal: local-only, no automatic expiry initially; user can clear all. Revisit only with explicit product decision.

### Downloads
- `download_id` (UUID, primary key)
- `source_origin` (origin only where possible; avoid retaining full query-bearing URL)
- `display_name` (sanitized filename)
- `mime_type` (nullable)
- `destination_uri` (Android content URI, not an arbitrary raw filesystem path)
- `bytes_total`, `bytes_received` (nullable/non-negative)
- `state` (queued, running, completed, failed, cancelled)
- `created_at`, `updated_at`
- Store only metadata needed for display/recovery; never store file contents in the database.

### Site permissions
- `origin` (normalized scheme/host/port)
- `permission_type`
- `decision` (granted/denied)
- `updated_at`
- No permission is granted by default. Persist only decisions the user explicitly chooses to remember. Revocation is available in SYNTAX settings; Android app-level grants remain controlled by Android settings.

## 4. Retention and deletion

- Homepage preference persists until changed or app data is cleared.
- Bookmarks persist until user deletion or app-data clearing.
- History must have a visible clear-all action before it is enabled.
- Download files are user-visible files; deleting a history/download record must not silently delete the downloaded file.
- Clearing browser cache is distinct from clearing cookies, web storage, history, bookmarks and downloads.
- Clearing cookies/web storage must use supported WebView APIs and clearly describe its scope.
- App uninstall follows Android app-private storage behaviour; shared/downloaded files may remain.
- No plugin may read browser history, cookies, bookmarks or downloads through an implicit shared database.

## 5. Migration and recovery

- Every structured schema has an integer version.
- Migrations are ordered, deterministic and tested from the previous released schema.
- Use a transaction for each migration where supported.
- If migration fails, preserve the prior database and surface a recoverable error; never silently wipe user data.
- Add migration tests for fresh install, upgrade from previous version, interrupted migration and malformed/corrupt store.
- Keep a backup only where the Android storage/backup policy and user expectations explicitly permit it; current manifest disables app backup, so do not assume backup exists.
- Do not introduce destructive database reset as a migration fallback.

## 6. Implementation status

- Homepage preferences remain in SharedPreferences with regression coverage for defaults, valid HTTP saves and rejected schemes. Execution is pending an approved Android instrumentation run.
- Bookmarks use `BookmarkStore` in `syntax_browser_data.db` (schema version 1), with normalized unique URLs, save/list/open/edit/delete controls. Duplicate URL edits are rejected.
- History uses `HistoryStore` in a separate `syntax_browser_history.db` (schema version 1), records successful top-level HTTP(S) page finishes, suppresses duplicate callbacks within three seconds, lists the latest 100 visits and provides a confirmed clear-all action.
- `BrowserTabSessionStore` persists up to 20 validated HTTP(S) tab URLs and the selected index in SharedPreferences. The native UI supports create/switch/close; inactive tabs load lazily. It does not restore each tab's complete WebView back/forward stack.
- `BrowserDownloadStore` uses Android DownloadManager, tracks SYNTAX-owned download IDs, sanitizes filenames, shows status/progress, supports cancellation and opens completed files. Files are placed in the app-specific external Downloads directory.
- `SitePermissionStore` stores optional remembered allow/block decisions for camera, microphone and location per normalized origin. Browser prompts require consent; Android runtime permissions are separately required. Settings lists and revokes remembered decisions and links to Android app-permission settings.
- Clear browsing data removes WebView cache/form/history state, cookies, WebStorage, SYNTAX history and remembered site decisions. Bookmarks and downloaded files remain; Android app-level permissions are unchanged.
- GitHub latest-release discovery, RSA-signed manifest verification, bounded APK download, SHA-256 digest verification, package/version inspection, installed signing-certificate comparison and Android installer handoff are implemented. The pinned publisher key is empty, so the verifier fails closed until configured.
- WebView renderer termination now replaces the affected tab and reloads its last URL.
- Instrumentation tests cover homepage preferences, bookmark CRUD/edit/duplicate handling, history, tab-session persistence, download filename sanitization, remembered site permissions, signed manifest validation/tamper rejection and APK digest mismatch. They have not been executed.
- All new source and documentation writes are read back from GitHub. Read-back does not establish compilation or runtime correctness.

## 7. Implementation order

1. Source implementation for browser shell, bookmarks/history, tabs/session, downloads, site permission controls, data clearing, renderer recovery and update handoff is present.
2. Configure the official publisher public key and publish a signed `syntax-update.json` manifest plus matching APK release asset. Keep the private key outside source control.
3. Execute unit and instrumentation tests on the current branch after explicit approval for the build/emulator work.
4. Inspect UI, navigation, tabs, downloads, permission prompts, clear-data behaviour, renderer recovery and update installation on an authorised test device.
5. Complete accessibility, minimum-supported-API and physical-device acceptance.
6. Close Goal 0 only after every acceptance gate has evidence.

No APK build, emulator test, physical installation, signing operation, release, merge or deployment is implied by source implementation or this document.

## 8. Acceptance gates

- [ ] Data categories, ownership and retention rules are documented.
- [ ] Homepage persistence and validation tests pass.
- [ ] Structured store is selected only with a concrete feature need.
- [ ] Every schema has migration tests and deterministic IDs.
- [ ] Clear-data behaviour is explicit and tested independently.
- [ ] Download metadata deletion does not delete user files unexpectedly.
- [ ] Browser-private data is inaccessible to plugin APIs by default.
- [ ] Logs and test artifacts contain no browsing secrets or sensitive URLs.
