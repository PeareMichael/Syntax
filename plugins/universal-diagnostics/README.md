# Universal Diagnostics plugin

Minimal SYNTAX protocol-v1 plugin source for the first working Diagnostics vertical slice.

## Behaviour

- Waits for the host's `lifecycle.start` event.
- Makes one read-only `health.summary.read` request.
- Displays the returned coarse health statuses in a bounded host-rendered panel.
- Stops before issuing any follow-up operation if `lifecycle.stop` arrives while the read is pending.
- Does not use network, filesystem, browser content, storage, timers, background execution or automatic repair.

## Capabilities

The manifest requests only:
- `health.summary.read@1` — read the host's privacy-filtered operational summary.
- `ui.panel.present@1` — display the result using host-owned UI.

Both remain user-controlled, default-deny capabilities. The plugin cannot grant them to itself.

## Local tests

Run from the repository root:

```sh
node --test plugins/universal-diagnostics/test/plugin.test.cjs
```

The tests verify manifest-to-entrypoint byte binding, the health-read/panel flow, duplicate-start idempotency and stop handling during an in-flight read.

## Package signing and installation status

This source directory is **not yet an installable signed plugin package**. SYNTAX's package format requires a publisher statement and detached Ed25519 signature in addition to the manifest and payload. The repository contains the development publisher's public verification key, but explicitly does not contain its matching private key. Do not generate a replacement key, bypass signature verification, or commit private signing material. A package can be signed and passed through the existing PMS only when the authorised development signing credential is made available through the approved secure signing process.

Android isolated-runtime execution and the complete PMS import/trust/consent/install/Run lifecycle still require target-device proof. Passing these Node tests is plugin-source evidence only, not Android or PMS end-to-end acceptance.
