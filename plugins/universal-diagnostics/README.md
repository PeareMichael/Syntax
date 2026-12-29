# Universal Diagnostics plugin

Minimal SYNTAX protocol-v1 source for the first compatible, read-only diagnostics slice. It presents the host's existing privacy-filtered health summary; it does not claim to provide the full Diagnostics report interface.

## Behaviour

- Waits for the host's `lifecycle.start` event.
- Makes one read-only `health.summary.read` request.
- Validates the structured protocol-v1 health summary: schema version, UTC check time, overall status and up to five unique known subsystem statuses.
- Displays the result in a bounded host-rendered panel using `ui.panel.present`.
- Fails closed to a warning panel for malformed or unsupported health data.
- Stops before issuing a follow-up panel request if `lifecycle.stop` arrives while the read is pending.
- Does not use network, filesystem, browser content, storage, timers, background execution or automatic repair.

## Capabilities

The manifest requests only:
- `health.summary.read@1` — read the documented privacy-filtered browser health summary.
- `ui.panel.present@1` — display the result using host-owned UI.

Both remain user-controlled, default-deny capabilities. The plugin cannot grant them to itself.

## Local tests

Run from the repository root:

```sh
node --test plugins/universal-diagnostics/test/plugin.test.cjs
```

The tests verify exact manifest-to-entrypoint byte binding, structured host response handling, malformed response rejection, duplicate-start idempotency and stop handling during an in-flight read.

## Package signing and installation status

This source directory is **not yet an installable signed plugin package**. SYNTAX's package format requires a canonical publisher statement and detached Ed25519 signature in addition to the manifest and payload. The public verification key is recorded in `docs/keys/SYNTAX_DEV_PLUGIN_PUBLISHER_PUBLIC_KEY.md`; private signing material must remain outside the repository and must only be used through the separately approved secure signing process. Do not generate a replacement key, bypass verification or commit private material.

Android isolated-runtime execution and the complete PMS import/trust/consent/install/Run lifecycle still require proof. Passing source-level tests is not Android or owner-device acceptance.
