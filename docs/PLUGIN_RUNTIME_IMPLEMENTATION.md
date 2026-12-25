# SYNTAX Android Plugin Runtime — implementation checkpoint

**Branch:** `work/syntax-android-plugin-runtime-isolation-v0.1`  
**Status:** Experimental Android runtime, lifecycle and capability-broker foundation. Not a production plugin platform.

## Implemented

- `IsolatedJavaScriptPluginRuntime` uses AndroidX JavaScriptEngine's dedicated sandbox process, requires Android 10+ and requires isolate-termination support. It bounds source size (256 KiB), result size (64 KiB), execution deadline (100 ms–30 s; default 5 s), and tears down the dedicated sandbox on timeout.
- The runtime exposes no Android `Context`, Java object bridge, WebView, file descriptor, network client, shell, or native-code interface to plugin JavaScript.
- `CapabilityBroker` implements the draft `syntax.plugin/1` request envelope and the three v1 draft capabilities: `ui.panel.present@1`, `storage.private@1`, and `health.summary.read@1`. Unknown methods, unknown fields, malformed requests, oversized messages, disabled plugins, closed sessions and missing grants fail closed.
- Capability grants are volatile, plugin-scoped and copied into sessions. Revocation removes the capability from active sessions. There is no persistent grant restoration.
- `PluginLifecycleManager` coordinates installed-disabled → enabled → installed-disabled transitions, starts only explicitly installed-disabled records, terminates sessions on stop/revocation, and recovers stale ENABLED metadata as disabled after process restart.
- JVM tests cover default-deny, plugin/session binding, revocation, disabled-state rejection, strict method/parameter handling, panel actions, session closure, lifecycle failure cleanup and restart recovery.
- A branch-scoped JVM-only workflow runs `testDebugUnitTest`; it does not assemble APKs or invoke signing/release tasks.

## Security boundaries and limitations

1. The browser-owned plugin contract remains `syntax.plugin-host 0.1.0-draft`; the browser contract owner has not accepted it. The runtime identifier `syntax-js-sandbox` is still proposed and is not yet owner-approved.
2. The AndroidX dedicated JavaScript sandbox is an isolated process, but this alone is not a complete plugin security certification. WebView/JavaScriptEngine provider versions, sandbox feature availability, memory behaviour, denial-of-service resistance, and Android-version compatibility still require device testing.
3. This branch has no verified ZIP admission, strict duplicate-key manifest parser, exact archive inventory/hash verification, publisher trust or key-revocation implementation. The lifecycle manager's `EntrySourceProvider` is a trusted host boundary and must not be connected to unverified downloads or metadata.
4. The capability broker is a host-side dispatch API. A production JS message-port/transport adapter that carries requests from the isolated JS process to the broker and returns correlated responses is not yet implemented. No plugin-facing native bridge has been exposed.
5. The broker's storage methods delegate to injected host services. A production service must enforce per-plugin namespace isolation, atomic writes, quota, data schema and deletion semantics.
6. The health summary and panel host services are injected interfaces; production implementations and privacy review are still required.
7. The current lifecycle manager is not wired into `PluginManagementActivity`. The existing management screen remains metadata-only and does not execute plugin code. Do not mark plugins enabled through metadata-only controls and assume that code is running.
8. There is no physical Android device validation, hostile package corpus, runtime penetration test, or production approval.

## Explicitly not done

- No merge, rebase, reset, force-push or branch deletion.
- No APK build, signing, publication, release or deployment.
- No changes to EXTENZA.
- No claim that the runtime is production-secure, fully sandboxed against all attacks, or ready for third-party plugins.

## Next dependency-ready work

1. Add a bounded, correlated message-port transport between the isolated JS runtime and `CapabilityBroker`, with timeout/cancellation and revocation propagation.
2. Implement strict package admission and a verified-entry artifact before any untrusted package can reach `EntrySourceProvider`.
3. Implement durable, user-visible permission approval/revocation UI backed by the broker; never infer grants from manifest declarations.
4. Implement host-owned storage and privacy-reviewed health/panel services.
5. Run JVM tests and Android instrumentation on supported API levels; separately validate dedicated sandbox availability and forced termination on physical devices.
