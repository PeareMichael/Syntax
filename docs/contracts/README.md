# SYNTAX Contract Specifications

This directory contains the browser-owned draft host contract for the first two SYNTAX goals.

**Current draft:** `syntax.plugin-host 0.1.0-draft`  
**Status:** Documentation baseline only; pending owner acceptance, independent schema validation, threat review and Android device evidence.

| Document | Purpose |
|---|---|
| [Host contract](PLUGIN_HOST_CONTRACT.md) | Trust boundaries, admission, lifecycle, storage, UI, updates and acceptance gates |
| [Protocol](PLUGIN_PROTOCOL.md) | Structured request/response/event messages and errors |
| [Capability catalogue](PLUGIN_CAPABILITY_CATALOGUE.md) | Closed allowlist, grants and privacy limits |
| [Package specification](PLUGIN_PACKAGE_SPECIFICATION.md) | ZIP layout, publisher statement proposal, archive safety and provenance |

Machine-readable companion files:
- `schemas/plugin-manifest.schema.json` — Draft 2020-12 manifest schema.
- `contracts/fixtures/` — shared JSON contract vectors and hostile-package rejection case IDs.

The browser repository is authoritative. The Diagnostics repository must consume these specifications and fixtures by pinned commit/version; it must not maintain a divergent copy.

These documents do not establish a working Android runtime, package installer, signature verifier, trusted publisher registry, physical-device compatibility or production security. The draft remains unaccepted until all gates in the host contract and master action plan are closed.
