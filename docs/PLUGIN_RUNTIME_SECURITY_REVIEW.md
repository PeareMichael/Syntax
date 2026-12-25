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
