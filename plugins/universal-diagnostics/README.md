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

## Signed package preparation

`tools/build_syntax_plugin_package.py` builds a deterministic `syntax-plugin-zip/1` archive from the manifest inventory. It verifies every payload size and digest, checks the manifest schema, derives the publisher key ID from the pinned public-key fingerprint, creates the canonical publisher statement, signs it with Ed25519 using the PKCS#8 key supplied through the environment, verifies the signature, and emits only the package archive. The private key is never written to the repository or included in the artifact.

The manual workflow `.github/workflows/build-syntax-universal-diagnostics-package.yml` is restricted to `main` and requires the exact dispatch confirmation `SIGN DEVELOPMENT PLUGIN PACKAGE`. It uploads a short-lived Actions artifact only; it does not publish a release, install the package, or enroll publisher trust. Do not dispatch it until the separate signing approval is explicitly granted.

The deterministic publisher key ID is documented in `docs/keys/SYNTAX_DEV_PLUGIN_PUBLISHER_PUBLIC_KEY.md`. The host trust store still requires a separate, explicit user-confirmed enrollment of that publisher/key pair. A valid signature alone does not establish trust.

## Remaining acceptance

This source and package builder are not yet proof of Android runtime execution or full PMS admission. Package trust/consent, disabled installation, capability review/grants, fresh one-shot Run approval, actual Android runtime execution, stop/revoke and recovery still require verification. Owner-device acceptance and all separate merge, release, publication, deployment and installation approvals remain distinct.
