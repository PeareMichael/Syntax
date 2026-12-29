# Universal Diagnostics plugin

Minimal SYNTAX protocol-v1 plugin source for the first compatible, read-only diagnostics slice. It presents the host's existing coarse health summary; it does not claim to provide a full subsystem diagnostics report.

## Behaviour

- Waits for the host's `lifecycle.start` event.
- Makes one read-only `health.summary.read` request.
- Displays the host-provided `summary` string in a bounded host-rendered panel.
- Validates that the result is a string no longer than the host contract's 2,048-character limit.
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

The tests verify exact manifest-to-entrypoint byte binding, the actual protocol-v1 `{ summary: string }` response shape, malformed/oversized result handling, duplicate-start idempotency and stop handling during an in-flight read.

## Package signing and installation status

This source directory is **not yet an installable signed plugin package**. SYNTAX's package format requires a publisher statement and detached Ed25519 signature in addition to the manifest and payload. The repository contains the development publisher public verification key, but not its matching private key. Do not generate a replacement key, bypass signature verification, or commit private signing material. A package can be signed only when the authorised development signing credential is made available through the approved secure signing process.

Android isolated-runtime execution and the complete PMS import/trust/consent/install/Run lifecycle still require proof. Passing source-level tests is not Android or owner-device acceptance.
