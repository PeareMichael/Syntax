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

1. No production package-admission verifier: archive safety, full inventory/digest checks, publisher trust, signature verification, revocation and update provenance are still absent. The default composition root denies activation.
2. The lifecycle composition root is not yet wired into MainActivity or PluginManagementActivity.
3. Host panel and health providers remain injected host interfaces, not concrete browser UI/data integrations.
4. CPU time quotas and automated hostile-script/flood/resource-exhaustion tests remain outstanding.
5. AndroidX JavaScriptEngine 1.2.0-alpha01 is an alpha dependency. Emulator/physical device and provider compatibility tests remain required.
6. Instrumentation tests compile in CI but have not been run on a device.

## Not claimed

No production trust, safe package installation, complete app lifecycle integration, production-secure isolation, signing, APK assembly, installation, release, merge or publication is claimed.


## CI evidence

Run `51847610625` passed the JVM unit tests and compiled Android instrumentation sources on commit `175e92276a28376d257c3574aa46d1a4cacfda55`. No emulator or physical-device execution occurred. The initial run failed on semantic-version regex escaping; the corrected source passed. This does not close the package-trust or device-validation blockers.
