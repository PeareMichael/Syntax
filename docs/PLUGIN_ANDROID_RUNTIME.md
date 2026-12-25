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
