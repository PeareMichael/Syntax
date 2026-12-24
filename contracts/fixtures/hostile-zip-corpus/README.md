# Hostile ZIP Binary Corpus — Planned

Status: Not yet generated. This directory intentionally contains no ZIP files in the documentation-only phase.

The normative named case list is ../package.rejection-cases.json (42 cases). Once parser test tooling is explicitly in scope, generate one deterministic archive per case from a minimal positive control and apply exactly one mutation. Record generator/version, source fixture SHA-256, mutation parameters, archive SHA-256, expected rejection phase and diagnostic class in a corpus manifest.

Every test must assert no execution, no installed-package/data mutation, no permission grant and safe staging cleanup. Include positive controls and fuzz seeds. Do not use real signing keys or publish signed packages; publisher trust and signing approval remain separate gates.

See the Contract Validation Plan at ../../../docs/contracts/CONTRACT_VALIDATION_PLAN.md, section 3.
