# Android plugin runtime and broker implementation boundary

## Implemented

- Native PluginHostBroker implements the allowlisted syntax.plugin/1 methods. Every call is bound to an opaque in-process session and re-checks plugin enabled state, declared capability and the current persisted user grant.
- The broker applies exact field/method validation, strict duplicate-key JSON preflight, a 32 KiB message ceiling, request-ID uniqueness and a 4,096-request session ceiling. Panels are bounded text-only presentations with no actions. Health summaries are constrained to the fixed privacy-filtered v1 schema.
- FilePluginPrivateStorage provides per-plugin app-private namespaces with a 16 KiB item ceiling, 256 KiB aggregate ceiling and 512-key ceiling. Canonical path checks and pre-canonical symlink rejection protect package and storage paths.
- PluginRuntimeManager serialises one active plugin, requires the plugin to be enabled, requires an injected package-admission verifier to return an in-package entry point, emits lifecycle start/stop events and closes broker authority before stop. Permission revocation, update preparation and host shutdown have explicit stop hooks. Runtime crashes close the session and release the active slot.
- AndroidXJavaScriptRuntimeFactory executes entry-point JavaScript using AndroidX JavaScriptSandbox and a dedicated message-port channel. It requires sandbox, message-port, promise-return, isolate-heap-limit and bounded-evaluation-return features. Unsupported devices fail closed. It applies a 32 MiB isolate heap ceiling, a 32 KiB evaluation-return ceiling and a bounded 16-message host callback queue. Termination closes the isolate and sandbox process.
- StrictJsonParser rejects duplicate decoded object keys, excessive nesting, excessive object/array members, invalid escapes and trailing data before the Android JSON object is constructed.

## Validation evidence

The JVM suite covers capability denial/revocation, broker message validation, private storage isolation/quotas, symlink rejection, lifecycle start/stop, crash cleanup and strict JSON parsing. Android instrumentation sources include a real AndroidX sandbox message-port round-trip test and a plugin-to-native-broker request test. CI compiles those instrumentation sources; it does not run them on a device. Physical-device execution remains outstanding.

## Explicit limitations and activation gates

- There is no concrete production PluginPackageAdmissionVerifier yet. It must verify the full safe ZIP admission, manifest and exact inventory, publisher trust/revocation, compatibility and user consent before returning an entry point. The current package installer is still a test adapter, so this runtime must not be exposed as a production activation path.
- The lifecycle manager and broker are implemented as host components but are not yet wired into the Plugin Management UI enable/disable/update/uninstall flows or the app's real host lifecycle. The host must instantiate them only after package admission and connect the permission-store revocation callback and app shutdown/update hooks.
- AndroidX JavaScriptSandbox provides process/isolate separation and the adapter closes the sandbox on stop, but this implementation does not enforce a CPU-time quota. Heap and evaluation-return limits are feature-gated; a device lacking those features is rejected. No claim of production-secure isolation is made until physical-device and hostile-script validation is complete.
- No physical-device validation, hostile-package corpus run, runtime resource-exhaustion test, signed publisher trust implementation, APK build/signing, publication or release is included in this branch.
- Do not use WebView plus addJavascriptInterface as a fallback for plugin execution.


## Follow-on hardening — dedicated process and lifecycle integration

The isolated follow-on branch `work/syntax-android-plugin-runtime-isolation-v0.1` upgrades AndroidX JavaScriptEngine to `1.2.0-alpha01` and uses `createDedicatedSandboxAsync` (API 29+). It requires isolate termination support, keeps a 32 MiB heap ceiling, and has no connected/shared-sandbox or WebView fallback. Runtime startup is now two-phase: prepare the MessagePort bootstrap while the broker session is pending, activate the session, then inject `lifecycle.start` and execute the entrypoint. This closes the early-request window during bootstrap. The engine callback queue is bounded to 16 tasks and the existing termination callback is retained.

That branch also adds `PluginRuntimeLifecycleController` and `PluginRuntimeHost` to coordinate enable/disable/revoke/update/uninstall/shutdown and roll metadata back if runtime startup fails. The default host composition uses a rejecting package-admission verifier. The lifecycle composition root is not yet wired into MainActivity or PluginManagementActivity, and no production package verifier exists. The branch is a development stage, not a live activation/release claim.


## CI verification for the isolation branch

GitHub Actions run [51847610625](https://github.com/PeareMichael/Syntax/actions/runs/51847610625) completed successfully on commit `175e92276a28376d257c3574aa46d1a4cacfda55`. The JVM unit-test task passed and the Android instrumentation test sources compiled successfully. The workflow explicitly does not assemble an APK or run an emulator. An earlier run exposed an incorrectly escaped semantic-version regex in the runtime manager; that was corrected and the full workflow passed on rerun. This is source/compile evidence only, not a runtime-device result.


## ZIP admission implementation checkpoint

`PluginZipAdmissionVerifier` now provides a standalone, fail-closed ZIP admission primitive. It checks the archive descriptor digest, strict signed manifest envelope, metadata and capability binding, publisher signature callback, explicit-consent callback, exact archive inventory, bounded extraction, file digests, path traversal, duplicate entries, and staging-directory promotion. Default publisher and consent callbacks reject all packages.

This is not yet connected to `PluginInstallCoordinator`: the existing `FakePluginInstallAdapter` remains metadata-only and does not handle archive bytes. There is no production publisher trust store, key revocation/rotation, user-facing consent flow, or durable verified-artifact record. Therefore package installation and activation remain unavailable for untrusted packages. The existing runtime composition root's default admission verifier continues to reject activation.

See `docs/PLUGIN_RUNTIME_SECURITY_REVIEW.md` for required follow-up gates and limitations.
