# Universal Diagnostics plugin

Minimal SYNTAX protocol-v1 source for the first compatible, read-only diagnostics slice. It presents the host's existing privacy-filtered health summary; it does not claim to provide the full Diagnostics report interface.

## Behaviour

- Waits for the host's `lifecycle.start` event.
- Makes one read-only `health.summary.read` request.
- Validates the structured protocol-v1 health summary: schema version, calendar-valid UTC check time, overall status and up to five unique known subsystem statuses.
- Displays the result in a bounded host-rendered panel using `ui.panel.present`.
- Fails closed to a warning panel for malformed or unsupported health data.
- Stops before issuing a follow-up panel request if `lifecycle.stop` arrives while the read is pending.
- Does not use network, filesystem, browser content, storage, timers, background execution or automatic repair.

## Capabilities

The manifest requests only:
- `health.summary.read@1` — read the documented privacy-filtered browser health summary.
- `ui.panel.present@1` — display the result using host-owned UI.

Both remain user-controlled, default-deny capabilities. The plugin cannot grant them to itself.

## Tests

Run from the repository root:

```sh
node --check plugins/universal-diagnostics/plugin/main.js
node --test plugins/universal-diagnostics/test/plugin.test.cjs
python3 -m pip install -r requirements-plugin-package.txt
python3 tools/validate_plugin_contract.py
python3 -m unittest tools.test_build_syntax_plugin_package
```

Package-builder tests generate ephemeral test-only Ed25519 keys. They do not read or use the development signing secret.

## Android isolated-runtime integration

The API 35 instrumentation suite includes
`app/src/androidTest/java/com/pearemichael/syntax/plugin/UniversalDiagnosticsRuntimeIntegrationTest.java`.
It loads the plugin entrypoint fixture from
`app/src/androidTest/assets/universal-diagnostics-main.js`, starts the AndroidX isolated
JavaScript runtime, dispatches the real plugin's health-summary request through the host broker,
and verifies the bounded host-owned panel request and orderly runtime shutdown.

The fixture uses in-memory test-only plugin metadata, capability grants and a permissive package
verifier. It does **not** install a package, enrol a real publisher, exercise production package
admission or the composition root's one-shot explicit-Run authorizer, or establish owner-device
acceptance. The test-only asset is a source snapshot and must be refreshed whenever
`plugin/main.js` changes.

The host broker also rejects calendar-impossible UTC timestamps (not merely regex-shaped values);
unit regression cases cover invalid dates and out-of-range clock fields.

## Signed package preparation

`tools/build_syntax_plugin_package.py` builds a deterministic `syntax-plugin-zip/1` archive from the manifest inventory. It verifies every payload size and digest, checks the manifest schema, derives the publisher key ID from the pinned public-key fingerprint, creates the canonical publisher statement, signs it with Ed25519 using the PKCS#8 key supplied through the environment, verifies the signature, and emits only the package archive. The private key is never written to the repository or included in the artifact.

The manual workflow `.github/workflows/build-syntax-universal-diagnostics-package.yml` is restricted to `main` and requires the exact dispatch confirmation `SIGN DEVELOPMENT PLUGIN PACKAGE`. It uploads a short-lived Actions artifact only; it does not publish a release, install the package, or enroll publisher trust. Do not dispatch it until the separate signing approval is explicitly granted.

The deterministic publisher key ID is documented in `docs/keys/SYNTAX_DEV_PLUGIN_PUBLISHER_PUBLIC_KEY.md`. The host trust store still requires a separate, explicit user-confirmed enrollment of that publisher/key pair. A valid signature alone does not establish trust.

## Remaining acceptance

This source and package builder are not yet proof of Android runtime execution or full PMS admission. Package trust/consent, disabled installation, capability review/grants, fresh one-shot Run approval, actual Android runtime execution, stop/revoke and recovery still require verification. Owner-device acceptance and all separate merge, release, publication, deployment and installation approvals remain distinct.

## Android host integration boundary

The browser-side runtime path is host-owned:

1. `PluginRuntimeCompositionRoot.start` re-reads the installed plugin record, checks the version-bound one-shot Run approval, opens a trusted/enabled capability session and delegates startup.
2. `AndroidXPluginRuntime` creates the AndroidX JavaScriptEngine isolate only when the required heap-limit, termination, message-port and Promise-return features are available. It bootstraps the named host port before evaluating the verified entrypoint.
3. `PluginHostOperationBroker` binds identity from the authenticated session and re-authorizes each protocol-v1 operation. The production `PluginHostOperationRegistry` supplies the structured health-summary and host-owned panel handlers.
4. Lifecycle transitions invalidate startup generations; stop/revoke closes the broker session and terminates the isolate.

The plugin tests execute the actual entrypoint in a deterministic Node VM harness. They verify the protocol requests, malformed-summary fail-closed behavior, duplicate-start suppression, stop during an in-flight health read, and terminal stop. The Android JVM broker tests separately exercise host-operation authorization and the structured health-summary contract. These tests do **not** prove that this plugin has been admitted and executed by the AndroidX isolate through the full composition root.

### Android runtime verification status

The exact-head Android CI run verifies the SYNTAX APK build and existing API 35 instrumentation suite. It is not an end-to-end Universal Diagnostics runtime test. A valid end-to-end test still needs a test-only installed-package repository/admission fixture that can issue a verified entrypoint token and one-shot Run approval, then execute the actual plugin source through `PluginRuntimeCompositionRoot` on the emulator and assert the host health and panel adapters. That fixture must not enrol a real publisher, use production signing material, or weaken package/trust/consent gates. Until it exists and passes, Android plugin runtime execution remains unproven.
