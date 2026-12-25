# Hostile ZIP Binary Corpus — Planned

Status: Not yet generated. This directory intentionally contains no ZIP files in the documentation-only phase.

The normative named case list is ../package.rejection-cases.json (42 cases). Once parser test tooling is explicitly in scope, generate one deterministic archive per case from a minimal positive control and apply exactly one mutation. Record generator/version, source fixture SHA-256, mutation parameters, archive SHA-256, expected rejection phase and diagnostic class in a corpus manifest.

Every test must assert no execution, no installed-package/data mutation, no permission grant and safe staging cleanup. Include positive controls and fuzz seeds. Do not use real signing keys or publish signed packages; publisher trust and signing approval remain separate gates.

See the Contract Validation Plan at ../../../docs/contracts/CONTRACT_VALIDATION_PLAN.md, section 3.


The reproducible generator is `tools/generate_hostile_zip_corpus.py`. GitHub Actions run [51656500709](https://github.com/PeareMichael/Syntax/actions/runs/51656500709) generated all 42 indexed ZIP vectors twice and hash-compared each pair. The positive-control archive passed the standard-library ZIP CRC check. The archives were held only in the CI runner's temporary directory and were not uploaded or committed. No package parser, extractor or plugin runtime was executed against them. The next gate is to run this corpus through the selected hardened ZIP parser and assert the expected rejection phase/diagnostic for every case.
