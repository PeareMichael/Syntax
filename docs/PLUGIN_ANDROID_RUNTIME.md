# Android plugin runtime and broker implementation boundary

## Implemented in this stage

- PluginHostBroker is a native allowlist dispatcher for syntax.plugin/1. It binds an opaque in-process Session handle to one plugin ID, checks that the plugin remains enabled and re-checks the declared capability and current persisted user grant on every operation.
- The broker validates exact request/parameter field sets, message size, request ID shape and reuse, method-specific parameters, bounded panel content, empty panel actions, and the fixed health-summary field allowlist.
- FilePluginPrivateStorage provides app-private per-plugin namespaces with per-value, total-byte and key-count ceilings.
- PluginRuntimeManager serialises activation to one plugin at a time, requires an enabled plugin and an app-private package directory, creates a broker session, sends a typed lifecycle start event, and closes broker authority before stop. It applies a stop deadline and calls the engine force-termination hook on timeout or failure.
- PluginRuntimeEngine defines the narrow execution-engine boundary. It is deliberately not a WebView JavaScript bridge.

## Critical implementation boundary

There is not yet a concrete Android isolated JavaScript engine implementation connected to PluginRuntimeEngine. The factory is injected and must be backed by a runtime with demonstrated process/isolate separation, CPU/memory limits, message transport and hard termination. A WebView plus addJavascriptInterface is explicitly not an acceptable substitute. Until a reviewed AndroidX JavaScriptSandbox adapter (or equivalent isolated engine) is implemented and tested on supported devices, no production factory should activate untrusted plugin code.

The runtime manager and broker tests use a fake engine only to verify host policy and lifecycle orchestration. This is not proof of sandboxing or production runtime availability.

## Remaining host work

- Implement and pin an isolated Android JavaScript engine adapter and prove API/device support.
- Connect its bidirectional message channel to PluginHostBroker with session-bound request/response correlation.
- Populate lifecycle start grants from the current permission manager; send permission-change events after revocation, with broker denial occurring first.
- Add runtime process/isolate resource limits, hostile script tests, crash containment and Android instrumentation tests.
- Wire lifecycle manager into actual plugin enable/disable/update/uninstall UI flows only after runtime adapter validation.
