# SYNTAX 0.1.0 → 0.2.0 Contract Semantic Review

**Review date:** 26 December 2026  
**Workstream:** Device 1 / SYNTAX 0.2.3  
**Status:** Candidate 0.2.0 contract reviewed; not adopted as the production host pin  
**Comparison:** host integration 0.1.0-draft / API 1.0.0 vs immutable 0.2.0-draft / API 1.1.0

## 1. Reviewed immutable candidate

The exact 0.2.0 contract snapshot used by the existing validation workflow is commit:

`d2ad1276fc4633f06011c1a1e254c1870d80bc8d`

The Device 2 source commit previously recorded is `293baa3555d3292b93427fbc203b01d3415c805f`. Both commits expose the same core contract blob identities:

| Artifact | 0.1.0 host baseline | 0.2.0 candidate |
|---|---|---|
| Descriptor | `7bd84c02b187a9d630e8c868b68c4be8d67f4e85` | `c51570073d5c203ca487093b20516d99e6742e97` |
| Capability catalogue | `801743cb9babc85a8eec833cae999f2653a77db6` | `e19afc4901904523f428f039ab697fdc62e4c095` |
| Protocol schema | `70e93064f0f08c8727bba827dac1c1185931d062` | `08988e57d58188472b9187315e78401aa0d803e0` |
| Capability catalogue schema | `bc724eb1b9e053820d348667400ecbf11b4511a7` | `304502f5aecf701f39c58439dfda49576a1b7a7c` |
| Fixture index | `840aae923e803414c646d816b297f389c0cb13a6` | `6cd090451842b570551f11acedbfa0e1605712de` |

The 0.2.0 descriptor, catalogue, protocol schema, capability schema, fixture index and protocol documentation at the candidate commit were inspected. The validation workflow itself checks out the exact `d2ad...` snapshot, and its Python runner hard-pins that same SHA. This makes `d2ad...` the best reproducible candidate pin for the JVM consumer preparation. It is not a new production-host acceptance or migration decision.

## 2. Descriptor and version semantics

The following identifiers remain stable:
- Contract ID `syntax.plugin-host`.
- Protocol ID/version `syntax.plugin/1`.
- Manifest schema version 1.
- Package ID/version `syntax-plugin-zip/1`.
- Runtime identifier/version `syntax-js-sandbox/1`, still explicitly `proposed-unverified`.
- Publisher statement remains Ed25519 and `proposed-unverified`.
- Immutable commit pinning remains mandatory; matching version strings do not establish compatibility.

The intentional version changes are:
- Contract: `0.1.0-draft` → `0.2.0-draft`.
- Host API: `1.0.0` → `1.1.0`.
- Capability catalogue: `1.0.0-draft` → `1.1.0-draft`.
- Fixture set: `0.1.0-draft` → `0.2.0-draft`.

The protocol major remains 1. This is not a no-op update: the request allowlist and event capability vocabulary expand, so 0.1.0 consumers must not silently assume the new method exists.

## 3. Capability catalogue and schema

The original three capabilities remain:
- `ui.panel.present` v1
- `storage.private` v1
- `health.summary.read` v1

The 0.2.0 catalogue adds exactly:
- `diagnostics.report.present` v1
- Method: `diagnostics.report.present`
- `defaultGrant: false`

The explicitly-absent capability list is preserved. In particular, network, filesystem, downloads, tabs, history, cookies, page DOM, clipboard, location, camera, microphone, notifications, arbitrary intents, shell, native code, background execution, cross-plugin messaging and automatic repair remain absent.

The 0.2.0 capability catalogue schema updates its version constraint to `1.1.0-draft` and adds the diagnostics method to the closed method enum. The protocol schema's request-method enum and lifecycle capability-ID enums also include the new capability. The catalogue and protocol method sets therefore have an explicit parity requirement for the JVM consumer.

## 4. Protocol/schema semantic delta

The protocol remains `syntax.plugin/1`, with the following additions in the 0.2.0 protocol schema and companion protocol document:

1. Request method `diagnostics.report.present`.
2. Exact request parameter object: required `detailLevel`, enum `overview | detailed`, no additional properties.
3. Success result object: required `reportId` and `presentation`; presentation is the constant `accepted`; no additional properties.
4. The result union includes the diagnostics result.
5. `lifecycle.start.grantedCapabilities` and `lifecycle.permission_changed.capabilityId` accept the diagnostics capability ID.

The protocol method is a host-UI request, not a diagnostics read API. The plugin receives only an opaque report ID and accepted status. Report content is not returned to plugin code.

Existing request/response envelope rules, closed top-level objects, bounded identifiers, known error codes, existing panel/storage/health methods and session-correlation obligations remain. JSON Schema cannot enforce session binding, one-request-per-launch, foreground state, dispatch-time revocation or rate limiting; those remain host broker obligations.

## 5. Diagnostics security and privacy contract

The separate diagnostics specification adds these normative constraints:
- Default-deny capability; explicit user grant required.
- Foreground, explicit user-initiated plugin launch only.
- At most one report request per launch.
- Capability checked at dispatch; revocation blocks later calls.
- Host gathers authoritative data and renders native SYNTAX UI.
- Plugin cannot supply report fields, arbitrary content, HTML, links, styles, views or actions.
- Report is read-only and cannot repair or mutate state.
- Copy occurs only after a user tap; export is host-owned and uses Android's document picker after user confirmation.
- No report model, clipboard contents or exported content is returned to the plugin.
- Privacy exclusions cover URLs, page/search content, history, cookies, credentials, form/clipboard data, download names, paths, account/device identifiers, precise endpoints, plugin storage/source/logs, raw exceptions, stack traces, memory dumps and key material.
- Missing information is marked unknown/unavailable rather than fabricated.

These are specification-level controls. They are not evidence of a production broker, native UI, device enforcement or privacy review having passed.

## 6. Fixture-set comparison

The 0.1.0 fixture index has six positive fixtures, three negative-schema fixtures, three negative-semantic fixtures and 42 hostile archive cases.

The 0.2.0 index retains the existing positive and negative fixture categories and adds four diagnostics protocol fixtures:
- request diagnostics report;
- response diagnostics report;
- lifecycle start carrying a granted diagnostics capability;
- permission-changed event for the diagnostics capability.

The hostile archive case count rises from 42 to 44. The 0.2.0 index additionally declares:
- an RFC 8785 cross-language canonicalization vector;
- six RFC 8785 reference vectors;
- 26 number-serialization vectors;
- an ephemeral generated hostile ZIP corpus.

The diagnostics request fixture uses `detailLevel: detailed`; the response fixture contains only `reportId` and `presentation: accepted`. The lifecycle fixtures demonstrate a granted state; they do not override the catalogue's default-deny rule. A separate manifest fixture requests only the panel capability, so the consumer must test that diagnostics requests are rejected unless the manifest requests the diagnostics capability and the host grants it.

## 7. Validation evidence and limitations

Inspected:
- both contract descriptors and capability catalogues;
- both fixture-set indexes;
- both protocol schemas and both capability-catalogue schemas;
- diagnostics request/response fixtures and diagnostics lifecycle fixtures;
- the 0.2.0 diagnostics specification;
- the 0.2.0 protocol companion document;
- the pinned Python validator, Ajv validator and contract-validation workflow.

The 0.2.0 Python validator contains explicit diagnostics checks for capability declaration/default-deny behaviour, method/result correspondence and rejection of report-data leakage. The Ajv runner includes the four new diagnostics fixtures in its positive schema fixture set. The workflow is credential-free for validation (read-only repository permission; pinned validator packages) and has a `workflow_dispatch` trigger.

The pinned validators and archive reference pipeline have now been executed successfully:

- Host authority run [51708715008](https://github.com/PeareMichael/Syntax/actions/runs/51708715008) passed on exact source commit `293baa3555d3292b93427fbc203b01d3415c805f`.
- Device 2 independent copied-snapshot run [51709366395](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/51709366395) passed on branch `contract/0.2.0-draft-snapshot`, head `1f9d3233befd44851fcf4e8e934891b8f6a022ea`.
- Python validator reported 82 passing checks, including schema meta-validation, semantic and protocol checks, strict JSON parsing, publisher digest binding, diagnostics data-boundary checks, six RFC 8785 reference vectors and 26 RFC 8785 number vectors.
- Independent Ajv 8.17.1 / ajv-formats 3.0.1 passed the four Draft 2020-12 meta-schema checks, catalogue schema, 10 positive fixtures, 3 negative fixtures, six RFC 8785 reference vectors and 26 number vectors. The Python and JavaScript canonicalizers also matched on the cross-language vector.
- The deterministic hostile ZIP generator produced all 44 indexed archives twice and hash-compared each pair. Commons Compress 1.28.0 rejected 28 structural cases and deferred 16 to package-stage validation; the package-stage reference validator rejected all 16, including two streaming-stage cases. The positive control passed.

This is contract/reference evidence only. The package-stage verifier is a test stub; no real signature verification, production parser/extraction, plugin execution, production broker, Android runtime or device security claim is established.

Important limits: no cryptographic publisher trust, production ZIP parser, runtime sandbox, broker enforcement, Android UI, physical-device evidence or app-level integration is validated by the contract review.

## 8. JVM consumer preparation decision

Prepare the host-side consumer against the exact 0.2.0 candidate snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`, because:
- the contract files have fixed blob SHAs listed above;
- the candidate's Python validator pins the same commit;
- the candidate's CI workflow checks out that same immutable contract snapshot;
- the companion Ajv validator and diagnostics fixtures are present in that snapshot.

This is a test-harness pin only. Keep the current host integration baseline at 0.1.0 until the owner accepts migration. Do not modify either immutable snapshot or copy floating branch contents into the consumer.

The JVM consumer should be an isolated, non-production test module and should:
1. Read the descriptor and fixture index from the pinned snapshot and fail closed on any commit/blob/version mismatch.
2. Check Draft 2020-12 schemas and validate positive/negative fixtures using an explicitly pinned validator implementation.
3. Assert exact parity among descriptor, catalogue, protocol method allowlist, capability-to-method mapping and lifecycle capability IDs.
4. Validate request parameters and method-specific result shapes.
5. Correlate response IDs, method and session; reject duplicate outstanding IDs, late/unsolicited replies and cross-session responses.
6. Test default-deny capability decisions, manifest declaration and dispatch-time revocation as simulator rules, not OS-enforced permissions.
7. Test diagnostics no-data response, one-request-per-launch, foreground/explicit-launch gating and revocation scenarios.
8. Verify fixture-index paths, counts, uniqueness, hostile-archive case IDs and RFC 8785 vectors.
9. Label all outputs as contract/simulator evidence only, never production sandbox or Android runtime proof.

No JVM module or production dependency has been added in this documentation increment. The implementation can proceed as a separate test-only module after the current PR's evidence is reviewed; do not alter app Gradle configuration or locked UI.

## 9. Progress and change control

- [x] Recover PR #20 and exact branch state.
- [x] Confirm current 0.1.0 host baseline and 0.2.0 candidate.
- [x] Compare descriptor version semantics.
- [x] Compare capability additions and closed method allowlists.
- [x] Compare protocol request/result/lifecycle schema additions.
- [x] Review diagnostics privacy and host-owned UI constraints.
- [x] Compare fixture-set inventories and added diagnostics/JCS/hostile-archive coverage.
- [x] Select one exact, reproducible candidate pin for JVM consumer preparation.
- [x] Execute pinned Python and Ajv validators; 82 Python checks and independent Ajv schema/fixture/JCS checks passed.
- [x] Execute hostile ZIP corpus/probe; 44 deterministic vectors generated and checked, 28 structural and 16 package-stage rejections passed.
- [ ] Complete owner threat/privacy review and accept or reject 0.2.0 migration.
- [ ] Implement isolated JVM consumer and tests against the selected test-harness pin.
- [ ] Cross-repository artifact-consumption gate and independent review.

No production code, app dependency, Gradle build configuration, locked browser or installer/update layout, signing configuration, Device 2 immutable snapshot, APK or release artifact was changed. No APK build, signing, installation, merge, release, publication or deployment was performed.
