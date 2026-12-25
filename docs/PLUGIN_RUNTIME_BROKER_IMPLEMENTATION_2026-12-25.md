# SYNTAX Android Plugin Runtime and Broker — Implementation Stage

**Branch:** `work/diagnostics-host-runtime-v0.1`  
**Base:** `work/plugin-management-device-2`  
**Contract baseline:** `syntax.plugin-host 0.1.0-draft`, protocol `syntax.plugin/1`, capability catalogue `1.0.0-draft`  
**Status:** Runtime/broker implementation added; package trust and browser UI wiring remain fail-closed.

## Implemented on this branch

- Added a pinned AndroidX JavaScriptEngine dependency `1.2.0-alpha01`. Official AndroidX release notes identify this release as adding dedicated sandbox processes; MessagePort is available from the 1.1 line. The adapter requires API 29+, sandbox support, MessagePort, isolate termination, Promise-return and max-heap features. It refuses to fall back to a browser WebView or shared/legacy runtime.
- Added one dedicated JavaScriptSandbox process per active plugin, a bounded entrypoint (512 KiB), a 32 MiB isolate heap ceiling, startup deadline, MessagePort transport and forced dedicated-process shutdown.
- Plugin entrypoint source is JSON-string-escaped into the bootstrap, and only runs after the host sends the lifecycle.start event. The plugin gets a narrow `syntaxHost` message API, not Java objects, Android Context, WebView, filesystem or a general native bridge.
- Added host lifecycle coordinator and composition root. Only one plugin runtime is active at once. Start is gated by a host-supplied package verifier; update, disable, uninstall, revocation, host-state changes and shutdown terminate the session.
- Added a pending broker session which rejects requests until runtime setup is complete. The broker binds the session to a host-selected plugin ID, checks plugin enabled state, manifest declarations and current persisted grants for every request, enforces the exact five v1 methods, validates method parameters and result shapes, limits messages and rejects duplicate request IDs.
- Added a concrete app-private, SHA-256-namespaced plugin storage store. It enforces the draft 16 KiB value, 256 KiB per-plugin store, 512-key, 16-level nesting and 256 immediate-member limits, and uses atomic replacement.
- Added a default host-services adapter for bounded host-rendered panels, privacy-filtered health and private storage. Panel actions must be empty; health result fields are allowlisted and validated.
- Added unit tests for pending/active session gating, deny-by-default grants, immediate revocation, unknown methods, malformed params, duplicate IDs, health-summary privacy, plugin disable, single-runtime policy and private storage isolation/limits.

## Important compatibility boundary

This implementation intentionally follows the Device 1 branch's pinned `0.1.0-draft` host contract and protocol schema. It does not rewrite the contract descriptor, accept the Device 2 `0.2.0-draft` immutable pin, or claim owner acceptance. The runtime identifier in the draft remains proposed/unverified until host/device acceptance gates are complete.

## Not yet implemented / not safe to enable

1. **Production package admission and publisher trust:** no implementation currently verifies hostile ZIP structure, inventory/digests, Ed25519 publisher statements, trust enrolment, revocation or update provenance. `PluginArtifactVerifier` is an explicit host-owned injection point; `RejectUnverifiedPluginArtifactVerifier` is the safe default. No permissive verifier is supplied. Do not construct `VerifiedPluginArtifact` from untrusted install bytes.
2. **Host UI and health wiring:** the composition root requires real browser-owned `PluginHostServices`. The UI presenter and privacy-filtered health provider are injected interfaces; no UI or sensitive browser data is exposed by the runtime.
3. **Browser app integration:** this branch adds a host composition root and lifecycle APIs but does not change MainActivity, browser WebViews, website permissions or the approved browser UI. A host-owned plugin manager screen and app lifecycle owner still need to instantiate and call this composition root.
4. **Resource controls:** per-isolate heap, message sizes, entrypoint size, storage and startup are bounded. A production CPU/runtime execution deadline, Android process-death recovery and queue/backpressure tests remain outstanding.
5. **Device proof:** no emulator/physical-device runtime launch, MessagePort round-trip, force-termination, low-memory, Android 15/Samsung validation or real plugin install has been performed by this commit.
6. **Draft protocol issue:** the broker uses the exact methods and response structures in the v1 schema; host-generated panel IDs and health summary values must come from real host implementations. Protocol and catalogue remain draft.

## Security invariants

- Website JavaScript is never given this plugin channel.
- No plugin code runs until a host-owned verifier returns a matching verified artifact and the plugin has been explicitly enabled.
- No capability is granted by declaration. Every operation re-checks the current host grant.
- Revocation blocks the next operation before the lifecycle event is sent.
- The broker derives plugin identity from its session, not plugin-supplied fields.
- No shell, filesystem, network, DOM, cookies, history, downloads, arbitrary intents, native code, cross-plugin access or background execution is added.
- Unsupported device/runtime features fail closed; no WebView fallback.
- No signing, APK assembly, install, release, merge or publish action is included.

## Validation

The branch workflow is configured to run JVM unit tests and compile Android instrumentation test sources only. A passing CI run validates compilation and JVM behaviour, not live sandbox availability, package trust or physical-device isolation.
