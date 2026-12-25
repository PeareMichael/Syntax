# SYNTAX Dedicated Plugin Runtime — Security Review

**Branch:** `work/syntax-android-plugin-runtime-isolation-v0.1`  
**Base:** `work/syntax-android-plugin-runtime` at `0704369dd1e85d518f09ed9cbe881abf4316c30c`  
**Protocol:** `syntax.plugin/1`, host contract remains draft.

## Implemented hardening

- AndroidX JavaScriptEngine `1.2.0-alpha01`, dedicated sandbox process per plugin, API 29+ requirement and no shared/connected sandbox or WebView fallback.
- Feature-gated MessagePort, Promise return, isolate heap, evaluation return and isolate termination.
- 32 MiB isolate heap, 32 KiB evaluation return, bounded 16-task callback queue.
- Two-phase engine lifecycle: prepare bootstrap, activate broker session, then deliver lifecycle.start and execute the plugin entrypoint.
- Broker session begins pending and cannot be reactivated after close.
- Runtime manager preserves termination callbacks, clears active state on process death, and closes the broker session before stop/termination.
- Host lifecycle controller coordinates metadata and runtime transitions, revocation and update/uninstall shutdown.
- Default host composition rejects activation when no trusted package-admission verifier is configured.
- Strict JSON parser, exact protocol method allowlist, per-call capability checks, bounded storage and path/symlink protections retained.

## Hard blockers

1. No production package-admission integration or publisher trust implementation: the standalone ZIP verifier now checks archive safety, inventory and digests, but trusted key verification, revocation, update provenance and wiring into the install/runtime activation path are absent. The default composition root denies activation.
2. The lifecycle composition root is not yet wired into MainActivity or PluginManagementActivity.
3. Host panel and health providers remain injected host interfaces, not concrete browser UI/data integrations.
4. CPU time quotas and automated hostile-script/flood/resource-exhaustion tests remain outstanding.
5. AndroidX JavaScriptEngine 1.2.0-alpha01 is an alpha dependency. Emulator/physical device and provider compatibility tests remain required.
6. Instrumentation tests compile in CI but have not been run on a device.

## Not claimed

No production trust, safe package installation, complete app lifecycle integration, production-secure isolation, signing, APK assembly, installation, release, merge or publication is claimed.


## CI evidence

Run `51847610625` passed the JVM unit tests and compiled Android instrumentation sources on commit `175e92276a28376d257c3574aa46d1a4cacfda55`. No emulator or physical-device execution occurred. The initial run failed on semantic-version regex escaping; the corrected source passed. This does not close the package-trust or device-validation blockers.


## ZIP package-admission milestone — experimental implementation

Added `PluginZipAdmissionVerifier` on this branch. It is deliberately a standalone admission boundary and is **not wired into the fake install adapter or the production activation path**.

- Requires the archive byte length and SHA-256 to match the separately supplied package descriptor.
- Requires a bounded `META-INF/syntax-plugin.json` wrapper as the first ZIP entry. The wrapper contains a strict JSON `signedPayload` and a Base64 signature.
- Signed payload format is `syntax.plugin-package/1` and binds plugin ID, package name, version, entry point, publisher ID, key ID, declared capabilities and the complete file inventory.
- Delegates cryptographic signature verification to `PublisherTrustVerifier`. This interface must check publisher identity, key ownership, algorithm policy, key validity and revocation. No publisher key registry or production verifier is included.
- Delegates explicit approval to `ConsentVerifier`. The default publisher verifier and default consent verifier reject every package.
- Validates exact ZIP inventory, duplicate paths, strict relative path syntax, entry count, per-file size, aggregate uncompressed size, compression ratio where ZIP metadata exposes it, file SHA-256 and entry-point membership.
- Extracts only after signature and consent checks into a fresh staging directory under the private package root, then atomically moves it to a new destination. Existing destinations and symlink paths are rejected; failed admissions clean up staging.
- Does not replace an existing package, restore trust after process restart, or change plugin metadata to ENABLED.

### Remaining admission gates

1. Implement a production publisher trust store with pinned public keys, approved signature algorithm, key rotation, revocation, publisher identity policy and auditable trust decisions.
2. Implement a foreground consent UI that shows publisher, requested capabilities, package digest and version, and invokes the consent callback only after an explicit user action.
3. Add a real package-source/install adapter and connect it to this verifier. The current `FakePluginInstallAdapter` remains test-only and does not read package bytes.
4. Bind the verified package descriptor and extracted inventory to persisted install metadata so later runtime admission rechecks the exact installed artifact, rather than trusting a mutable directory.
5. Extend adversarial tests to cover malformed/duplicate manifest keys, ZIP bombs, duplicate entries, truncated archives, forged signatures, revoked keys, archive replacement races and filesystem-specific atomic-move behaviour.
6. Run JVM CI and physical Android validation. No signing, build, publication, release, merge or deployment is included.

This milestone does **not** close the publisher-trust blocker. The default runtime host still rejects activation without an independently supplied trusted admission verifier.


## Publisher trust, durable provenance and installer integration checkpoint

Added the next implementation layer:

- `LocalPublisherTrustStore`: app-private, atomic JSON registry of explicitly pinned RSA publisher public keys (minimum 2048-bit), key IDs, creation time and permanent per-key revocation. Signatures use the fixed `SHA256withRSA` algorithm; there is no algorithm negotiation, TOFU, remote key discovery or automatic trust. Re-pinning an existing publisher/key ID is rejected; rotation requires a new key ID. An optional host audit sink receives pin/revoke events.
- `VerifiedPluginPackageStore`: durable app-private record binding plugin ID/package/version, archive digest and size, publisher/key IDs, entry point, verification timestamp and complete per-file digest inventory. It uses bounded records and atomic file replacement.
- `VerifiedPluginInstallAdapter`: real synchronous adapter contract that obtains archive bytes through a host-injected `ArchiveProvider`, calls ZIP admission (including the configured explicit-consent verifier), and persists verified provenance before reporting success. The existing `PluginInstallCoordinator` then transitions only to `INSTALLED_DISABLED`; it never enables the plugin. Failed admission removes partial package/provenance state. Cancellation is not supported by this synchronous adapter.
- `VerifiedPackageRuntimeAdmission`: checks installed metadata against the durable proof, re-verifies the signed manifest using the current publisher key registry (so revocation blocks future starts), compares signed and stored inventories, rejects symlink components, and recomputes every installed file size and SHA-256 before returning an entry point.
- Tests cover publisher key pinning, signature verification, unknown-key rejection, revocation after reload, duplicate key-ID rejection, durable proof reload/removal, and runtime denial after publisher revocation.

### Still deliberately not production-enabled

1. No concrete `ArchiveProvider` or foreground consent UI is supplied. The consent interface must be bound to an explicit user Allow action showing publisher identity, version, digest and requested capabilities.
2. No trust-store owner UI or protected administrative provisioning workflow exists. The trust store API is a host-only primitive; it must never be exposed as a plugin capability.
3. `PluginRuntimeHost` still defaults to an admission implementation that rejects every start. Production wiring must explicitly inject `VerifiedPackageRuntimeAdmission`, `VerifiedPluginPackageStore` and the publisher trust store only after the user-consent UI and trust-provisioning flow are implemented and reviewed.
4. The existing fake adapter remains test-only. The new adapter is an integration seam, not a completed download/catalogue/consent UI. The browser's plugin-management screen is not yet connected.
5. The trust registry is app-private but not hardware-backed or tamper-evident against a compromised app process/rooted device. Key import, backup, rollback and trust-store recovery policy require review.
6. RSA/SHA-256 is a fixed initial policy, not a final cryptographic policy approval. Publisher identity validation, transparency, key expiry/rotation ceremony and external revocation distribution remain future work.
7. Installer integration and runtime admission need end-to-end tests over real package bytes, interrupted writes, stale metadata, concurrent install/uninstall, process restart and hostile archive corpora.

### CI recheck

Earlier run `51850390362` completed `testDebugUnitTest` successfully and compiled Android instrumentation sources successfully; GitHub marked the job cancelled during/after the instrumentation-source step, so the run conclusion is not a full green. New trust/provenance tests were added after that run and require a fresh CI result. No APK assembly, signing, emulator execution, physical-device test, merge, release or publication is claimed.


## Verification note — 2026-12-25

The pre-change run `51850390362` completed the JVM test task successfully and compiled the Android instrumentation test sources successfully, but GitHub cancelled the overall job during the later instrumentation-source stage. A subsequent run `51850668865` was cancelled during Gradle cache setup when newer commits arrived; it did not execute test tasks. The current publisher/provenance test additions therefore await a clean, non-cancelled run.
