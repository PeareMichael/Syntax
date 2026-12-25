# SYNTAX Plugin Runtime and Broker Security Review

**Scope:** AndroidX dedicated JavaScript runtime, lifecycle manager, protocol v1 broker and private storage on `work/diagnostics-host-runtime-v0.1`.  
**Contract:** `syntax.plugin-host 0.1.0-draft`; no contract acceptance is implied.

## Trust boundaries

- Browser app and host service adapters are trusted.
- Plugin package, manifest, publisher metadata, entrypoint and all runtime messages are untrusted.
- Website WebViews remain a separate environment. No plugin bridge is installed into website WebViews.
- AndroidX JavaScriptSandbox is a separate isolated process. The implementation uses a dedicated process per plugin and requires API 29+ and explicit runtime feature support. No legacy/shared sandbox or WebView fallback is allowed.
- Host service calls pass through a session-bound broker; no Android object references are passed to plugin code.

## Controls implemented

| Threat | Control |
|---|---|
| Website JavaScript reaches plugin broker | No website WebView bridge; MessagePort exists only inside the dedicated JS isolate |
| Plugin forges plugin identity | Plugin ID derived from host-created session token |
| Undeclared or ungranted method | Fixed method-to-capability map; declaration and persisted grant checked on every request |
| Permission revoked while plugin active | Persisted grant is removed before event notification; next broker call is denied |
| Session starts before runtime ready | Broker session is pending until runtime startup is complete |
| Replayed request IDs | Duplicate IDs rejected; bounded per-session ID set |
| Protocol smuggling / extra fields | Exact envelope and method-specific parameter/result keys |
| Oversized payload | 64 KiB protocol messages; 512 KiB entrypoint; bounded panel and storage values |
| Excessive JSON recursion/collections | Pre-parse nesting limit and recursive 16-level/256-member checks |
| Cross-plugin storage | SHA-256 filename derived from host-authenticated plugin ID; no caller namespace |
| Storage exhaustion | 16 KiB per value, 256 KiB per plugin, 512 keys |
| Runtime memory exhaustion | 32 MiB isolate heap; feature required or runtime refuses to start |
| Uncooperative runtime at stop | Dedicated sandbox process is closed, terminating the process |
| Host response leaks browser data | Health summary exact schema and subsystem allowlist; panel actions must be empty |
| Runtime unavailable on device | Fail closed; no fallback to WebView or shared/legacy engine |
| Unverified package execution | Verifier is mandatory injection point; provided safe default rejects all activation |

## Residual risks / blockers

1. The production package verifier and publisher trust lifecycle are absent. No trusted source currently creates verified artifacts. This is a hard activation blocker, not a TODO that can be bypassed.
2. The UI presenter and health provider must be real host-owned implementations. Their interfaces are not proof that MainActivity is wired.
3. AndroidX JavaScriptEngine 1.2.0-alpha01 is an alpha dependency. Its APIs and behaviour require pinned dependency verification, device compatibility testing and an explicit decision before release.
4. The implementation currently limits entrypoint bytes, heap, messages and storage, but does not yet enforce a CPU time budget or queue backpressure for a plugin that floods the MessagePort. Host close terminates a dedicated sandbox, but automated deadline/watchdog and saturation tests remain.
5. The host lifecycle composition root is not yet instantiated by MainActivity or a persistent host service. Activity/process death handling and crash recovery must be added before production use.
6. A dedicated sandbox is a strong process isolation boundary, not a proof against WebView/V8/provider vulnerabilities, kernel compromise or all side channels.
7. No hostile ZIP, signature, update rollback, Android device or malicious JavaScript corpus tests were run by this source change.

## Explicitly not claimed

This is not a production-secure, trusted, installable or release-ready plugin system. It does not implement publisher key management, hostile archive admission, signature verification, full app UI integration, CPU quotas, automatic rollback or physical-device validation. No APK was assembled or installed. No signing key, release, publication or merge was touched.
