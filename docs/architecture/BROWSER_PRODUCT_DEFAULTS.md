# SYNTAX Browser Product Defaults and Repository Layout

**Date:** 2026-12-24  
**Status:** Assistant-selected routine defaults for the first-two-goals build; no release or identity keys created

## 1. App identity and visual design

- Product name: **SYNTAX**.
- Android application ID: `com.pearemichael.syntax`.
- Visual system: dark surfaces with restrained purple accents, consistent across browser, plugin manager, Universal Diagnostics and Sandbox Self-Test.
- Native Android browser UI. Do not wrap a website as the application.
- Support Android accessibility, system font scaling and large touch targets.

## 2. Browser defaults

- New tab/home: a local SYNTAX page with address/search field, bookmarks and recent tabs. No remote homepage or promotional feed.
- Default search provider: DuckDuckGo. The user can change the provider in settings; search requests are sent only to the selected provider.
- Browsing data: stored locally in app-private storage. No account, cloud sync, telemetry or browsing-history upload.
- Normal tabs: session may be restored after an ordinary app restart. Private tabs are never restored.
- Private browsing: separate ephemeral session; clear private cookies, history, cache and site storage on exit. Downloads are not silently retained; the user must explicitly save a private-session download.
- Cookies: first-party cookies allowed by default; third-party cookies blocked by default with per-site exceptions.
- Permissions: ask per origin and per use; camera, microphone, location, notifications and clipboard access are denied until the user grants them. Grants are visible and revocable in site settings.
- TLS/certificate errors: fail closed; do not offer a routine bypass.
- Active mixed content: blocked. Pop-ups and external intents require a user gesture/confirmation.
- Downloads: full manager with progress, cancellation and pause/resume when supported; download to private staging first, then let the user save/share/open. Never auto-open an executable or package.
- Tab resource policy: soft warning at 15 open tabs, background tabs may be unloaded under memory pressure and restored on selection. No fixed low cap that prevents normal use.
- History, bookmarks and downloads remain local and user-controlled. Clear-data controls are available.

## 3. Update defaults

- Browser update channel: stable only for the first release.
- Automatic check: on app launch and at most once per 24 hours when network is available, plus manual Check now.
- Checking never downloads, installs or changes the app. The user taps Download, verifies, then hands off to Android's installer.
- Plugin checks are per plugin ID and stable release stream. Updates are user-initiated; new/expanded permissions require separate consent.
- GitHub is discovery/transport, not a trust authority. APK signer continuity and publisher signatures are verified locally.

## 4. Plugin repository and package layout

Keep the browser host, the two reference plugins and the master template in the existing `PeareMichael/Syntax` monorepo for the first two goals. This avoids creating extra public repositories and keeps host/plugin contract pins reviewable together. Independent installation is achieved by separate plugin packages and release assets, not by requiring separate source repositories.

Proposed source layout:
- `app/` — native Android host.
- `plugins/universal-diagnostics/` — independently packaged report launcher.
- `plugins/sandbox-self-test/` — independently packaged runtime/storage/API test plugin.
- `templates/plugin-master/` — reusable complete plugin template.
- `tools/create-plugin/` — project generator using the template.
- `contracts/` and `schemas/` — browser-owned host contract and fixtures.

Plugin IDs:
- `com.pearemichael.syntax.plugins.universal-diagnostics`
- `com.pearemichael.syntax.plugins.sandbox-self-test`

Independent stable release tag patterns:
- `universal-diagnostics-vX.Y.Z`
- `sandbox-self-test-vX.Y.Z`

The release workflow builds, validates and publishes one plugin ZIP per selected tag; installing/updating a plugin does not require a browser APK rebuild when its host API range is compatible.

## 5. Publisher identity boundary

The plugin IDs above are package identifiers, not proof of publisher identity. The real publisher ID, public-key fingerprint, key custody and recovery arrangement are not selected here. Use a clearly marked non-trusted test fixture until the user explicitly approves the publisher identity/key arrangement. No real key, signature, publisher enrolment or release is created by these defaults.

## 6. First two plugins

### Universal Diagnostics

- Host-generated diagnostics overview and detailed report.
- Covers browser/host health, plugin inventory, compatibility, permission state, update status, safe error codes and recent operational status.
- Read-only by default; no automatic repair.
- Privacy allowlist: no browsing history, URLs, page contents, cookies, credentials, local file paths, key bytes or private-session data.
- User initiates copy/export; report data is rendered by the host and never returned to the plugin.

### Sandbox Self-Test

- Independent package proving the reusable template and plugin lifecycle.
- Exercises host API negotiation, isolated runtime start/stop, capability request/denial, bounded private storage, health summary, panel rendering, timeout/error handling and recovery.
- Must not request broad browser data or native capabilities.
- Does not claim isolation stronger than the actual AndroidX JavaScriptSandbox process boundary.

## 7. Decisions intentionally left open

- Browser engine and final minSdk remain open until dependency, feature, performance and physical-device tests complete.
- Exact compileSdk/targetSdk are selected at implementation freeze.
- Real publisher ID, signing-key custody, recovery key and each signing operation require explicit approval.
- Public release, publication, deployment and paid services remain out of scope until separately approved.


---

## Current scope clarification — 25 December 2026

This document records **assistant-selected routine defaults for the larger SYNTAX browser/plugin product**, not additional owner-approved Goal 0 acceptance requirements.

Goal 0 is deliberately smaller: basic native browser UI, address/search, navigation, persistent basic settings and the GitHub update/install handoff. Do not add tabs, bookmarks, recent tabs, private browsing, a full download manager, per-site permission UI or the plugin manager merely because they appear in this broader defaults document. Preserve them as later browser-product defaults.

For Goal 0, Android System WebView is the initial engine behind a replaceable internal boundary. API 26 remains the current prototype configuration, not a final support guarantee. The canonical planned plugin IDs are those listed in this document; the older provisional IDs in the reference-plugin design are superseded.
