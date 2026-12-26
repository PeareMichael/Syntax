# SYNTAX Contract Review Addendum — Package and Manifest Schema Delta

**Date:** 26 December 2026  
**Compared refs:** `integration/syntax-unified-baseline` vs `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`

## Manifest schema

The manifest schema remains Draft 2020-12, manifest version 1 and package format `syntax-plugin-zip/1`. The publisher-statement schema is byte-identical between the compared refs (blob `742c7201bb8c166fc371ec0af3db4c894140f49d`).

The manifest schema has one observed semantic change in its payload inventory bound:
- 0.1.0: `files.maxItems = 200`
- 0.2.0: `files.maxItems = 61`

This tightens the maximum declared payload file count. It aligns with the revised package profile's 61-payload-file ceiling (64 total ZIP entries including the three required metadata entries). It is a compatibility restriction for packages with more than 61 payload files, even though the package format major and manifest schema version remain 1.

## Package specification

The package format identifier remains `syntax-plugin-zip/1`, but the 0.2.0 draft tightens archive acceptance and resource limits:

| Rule | 0.1.0 | 0.2.0 |
|---|---|---|
| Explicit ZIP directory entries | Optional; safe non-colliding directory markers ignored | Forbidden; hierarchy inferred from declared regular-file paths |
| Payload file count | 200 | 61 maximum; 64 total ZIP entries including three required metadata entries |
| Total expanded payload | 50 MiB | 25 MiB |
| ZIP data descriptors | Permitted when local/central metadata and CRC/size agree after streaming verification | Forbidden; flag must be clear and local header CRC/size must exactly match central directory |
| Directory-entry hostile case | Not a rejection rule | Explicit `directory-entry` rejection before extraction |
| Data-descriptor hostile case | Not a rejection rule | Explicit `data-descriptor-flag` rejection before extraction |

The 0.2.0 package specification therefore is not purely additive. It rejects some archives that the 0.1.0 draft profile could accept and halves the total expanded payload ceiling. Existing packages relying on explicit directory entries, ZIP data descriptors, more than 61 payload files or 25–50 MiB expanded payload require migration/rejection analysis before host adoption.

## Compatibility impact

- Package format remains v1, but the acceptance profile is materially stricter.
- Manifest schema version remains v1, but the inventory upper bound narrows from 200 to 61.
- A 0.1.0 host must not claim 0.2.0 package-profile conformance merely because the ZIP format identifier matches.
- The JVM consumer must include boundary tests at 61/62 payload files, 25 MiB/over-limit expanded size, explicit directory entries, data-descriptor flag and local-header/central-directory disagreement.
- The hostile archive fixture index increases from 42 to 44 cases; the new package rules are represented by the added directory-entry and data-descriptor rejection cases.
- The unchanged publisher schema does not establish publisher trust; signature verification and trust-anchor policy remain outside schema validation.

## Evidence and test status

The compared manifest schema files were inspected directly. The only changed schema line is the `files.maxItems` bound (200 → 61). The publisher schema content is identical. The package specification was compared directly and the above semantic rule changes were identified.

The pinned validation pipeline has now passed on the exact host source commit `293baa3555d3292b93427fbc203b01d3415c805f` ([host run 51708715008](https://github.com/PeareMichael/Syntax/actions/runs/51708715008)) and the copied Device 2 snapshot branch head `1f9d3233befd44851fcf4e8e934891b8f6a022ea` ([Device 2 run 51709366395](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/51709366395)). The fixture-set and rejection-index blobs match the selected `d2ad1276fc4633f06011c1a1e254c1870d80bc8d` candidate snapshot.

The run generated all 44 deterministic hostile ZIP vectors twice and hash-compared them. Commons Compress 1.28.0 passed the positive control, rejected 28 cases at the structural stage, and deferred 16 cases to package-stage reference checks. The package-stage validator rejected all 16 deferred cases, including two streaming-stage size/ratio cases. Python semantic checks and independent Ajv/JCS checks also passed.

These are test-harness/reference results, not production parser acceptance. The package-stage verifier uses a test-only signature stub; the ZIP structural probe performs no extraction or plugin execution. The separate requirement for a production ZIP parser, signature/trust implementation and Android/device evidence remains open.

This addendum is documentation-only. No contract snapshot, application code, app build configuration, dependencies, UI/layouts, signing, APK, merge or release was changed.
