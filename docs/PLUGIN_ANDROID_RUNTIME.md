# Android plugin runtime and broker implementation boundary

## Runtime and broker implementation

The Android branch now contains a native v1 capability broker, per-plugin private storage, one-at-a-time runtime lifecycle manager and an AndroidX JavaScriptSandbox execution adapter using the AndroidX message-port API. The adapter requires runtime support plus message ports, promise return, isolate heap limits and bounded evaluation returns; unsupported devices fail closed. It runs plugin JS in AndroidX's isolated process and closes the sandbox process on termination. The manager requires an injected package-admission verifier before it will return an entry point to the engine. No production verifier is implemented yet, so unsigned/untrusted/unvalidated packages cannot be activated through a default path.

JVM tests exercise broker, storage and lifecycle policy with a fake engine. Android instrumentation tests now include a real sandbox message-port round trip and a plugin-to-native-broker request test, but these tests have not been run on a physical device. CPU-time quotas are not currently enforceable by this adapter; only heap/evaluation-return limits are applied where the required WebView features are present. Runtime/UI integration, full package admission, process crash recovery and physical-device validation remain open gates.
