# SYNTAX Contract Specifications

This directory contains the browser-owned draft host contract for the first two SYNTAX goals.

**Current draft:** `syntax.plugin-host 0.2.0-draft`  
**Status:** Draft extension; pending owner acceptance, privacy/threat review, full validation, publisher trust and Android device evidence.

| Document | Purpose |
|---|---|
| [Host contract](PLUGIN_HOST_CONTRACT.md) | Trust boundaries, admission, lifecycle, storage, UI, updates and acceptance gates |
| [Protocol](PLUGIN_PROTOCOL.md) | Structured request/response/event messages and errors |
| [Capability catalogue](PLUGIN_CAPABILITY_CATALOGUE.md) | Closed allowlist, grants and privacy limits |
| [Package specification](PLUGIN_PACKAGE_SPECIFICATION.md) | ZIP layout, publisher statement proposal, archive safety and provenance |
| [Diagnostics report](DIAGNOSTICS_REPORT_SPECIFICATION.md) | Host-generated overview/detailed report, privacy allowlist, user-controlled copy/export |
| [Publisher trust and update security](PUBLISHER_TRUST_AND_UPDATE_SECURITY.md) | First trust, key rotation/revocation, anti-rollback and GitHub transport boundaries |
| [ZIP parser candidate/profile](ZIP_PARSER_CANDIDATE_AND_STRICT_PROFILE.md) | Commons Compress candidate, strict ZIP preflight and bounded streaming requirements |

Machine-readable companion files:
- `../../schemas/plugin-manifest.schema.json` — Draft 2020-12 manifest schema.
- `../../contracts/fixtures/` — shared JSON contract vectors and hostile-package rejection case IDs.

The browser repository is authoritative. The Diagnostics repository must consume these specifications and fixtures by pinned commit/version; it must not maintain a divergent copy.

These documents do not establish a working Android runtime, package installer, signature verifier, trusted publisher registry, physical-device compatibility or production security. The draft remains unaccepted until all gates in the host contract and master action plan are closed.



## Machine-readable contract files

- `../../contracts/host-contract.json` — draft contract descriptor and canonical file references.
- `schemas/plugin-manifest.schema.json` — manifest v1.
- `../../schemas/plugin-protocol.schema.json` — protocol v1 request/response/event envelope.
- `../../schemas/publisher-statement.schema.json` — publisher statement v1 shape; does not validate trust or signatures.
- `../../contracts/plugin-capabilities.json` — closed draft capability allowlist.

The JSON Schema files target JSON Schema Draft 2020-12. JSON syntax/read-back checks have been performed; independent JSON Schema conformance validation and semantic validation remain open gates. The host must additionally enforce rules that JSON Schema cannot express, including duplicate object keys, canonicalized path uniqueness, semantic version range ordering, exact ZIP inventory, cryptographic trust and safe extraction.


Additional shared vectors:
- `publisher-statement.shape-only.json` — publisher statement shape only; no signature or trust is implied.
- `protocol.invalid-unknown-method.json` — must fail the protocol schema because the method is not in the allowlist.


## Validation and capability schemas

- `../../schemas/plugin-capability-catalogue.schema.json` validates the machine-readable capability catalogue.
- `CONTRACT_VALIDATION_PLAN.md` defines strict parsing, Draft 2020-12 validation, semantic checks, protocol/storage/health assertions and the 42-case hostile ZIP corpus design.
- `../../contracts/fixtures/hostile-zip-corpus/README.md` specifies the future binary corpus. No binary ZIP corpus has been generated yet.


## Contract validation plan

See [Contract Validation Plan](CONTRACT_VALIDATION_PLAN.md) for schema/semantic validation, storage and health-summary rules, protocol result matching, hostile ZIP corpus design and acceptance criteria. The machine-readable fixture-set index is `../../contracts/fixtures/fixture-set.json`.


## Draft 0.2.0 diagnostics extension

Draft 0.2.0 adds the default-deny `diagnostics.report.present` capability and host-generated report request. The host renders an overview or detailed privacy-filtered report; no report data is returned to plugin code. The exact field allowlist and Copy/Export interaction are defined in [Diagnostics Report Specification](DIAGNOSTICS_REPORT_SPECIFICATION.md). Host API version is 1.1.0; protocol major remains `syntax.plugin/1`.


## Draft 0.2.0 validation evidence

The immutable draft snapshot `976054894a36e74fc82be4067c90dde6d38aad82` passed independent Draft 2020-12 schema and indexed fixture validation. See [Validation Results — Draft 0.2.0](VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md) and [GitHub Actions run 51655578847](https://github.com/PeareMichael/Syntax/actions/runs/51655578847). This is schema/fixture evidence only, not owner acceptance, publisher trust, ZIP safety, production broker, runtime isolation or device acceptance.
