# Goal -0.5 — Device 2 Repository Audit and Selection

**Assessment date:** 25 December 2026  
**Phase:** Goal -0.5 — Active  
**Selected Device 2 repository:** `PeareMichael/Syntax-plugin-foundation`  
**Reference-only repository:** `PeareMichael/-Adim-diagnostics-plugin` (EXTENZA-specific; not selected).  
**Decision:** Device 2 repository selection is complete. The selected repository is empty and will remain untouched until the host contract/SDK hand-off gate.

## 1. Repository identity and current refs

The candidate is an existing EXTENZA Admin Diagnostics project with a separate SYNTAX planning track. It is not currently a SYNTAX plugin implementation.

Observed branches:
- `main` — `bbf7168a66530d5a1de3249b8b2da593860c0289`
- `work/v0.1-diagnostics-starter` — `b815fea967df0b0136aec14450e29601fa811365`
- `syntax/validation-cross-review` — `018e346b6a032b3cc560146d452d7e87aa493f82`

The repository pull-request list returned no open or closed PRs.

Branch comparison:
- `main...work/v0.1-diagnostics-starter`: diverged; work branch 35 commits ahead and 7 behind; merge base `656d36cbb29460c15a8d19273ce935760df66e58`; 15 changed paths.
- `work/v0.1-diagnostics-starter...syntax/validation-cross-review`: diverged; cross-review branch 15 commits ahead and 35 behind; its compared delta adds `docs/SYNTAX_PLUGIN_COMPATIBILITY_PLAN.md`.

No branch was merged, reset, rewritten or deleted.

## 2. Existing implementation identity

The starter branch is explicitly EXTENZA-specific:
- Manifest plugin ID: `com.extenza.admin-diagnostics`.
- Publisher claim: `com.extenza.samples`.
- Runtime: `extenza-js`.
- Entry point uses EXTENZA's `globalThis.extenzaPlugin` lifecycle and `extenza.request(...)` capability bridge.
- Its only requested capability is EXTENZA `ui.panel.show` v1.
- Package, UI, lifecycle and permissions are based on EXTENZA v1, not SYNTAX.

These identities, source files, workflows and release records must remain intact. They must not be copied into a SYNTAX package or silently repurposed.

## 3. Potentially reusable concepts only

After independent reimplementation against the accepted SYNTAX contract, the following concepts may be useful:
- bounded diagnostic check registry;
- normalized per-check results;
- per-check failure isolation and bounded execution;
- deterministic Node.js unit-test patterns;
- manifest and payload inventory validation;
- path traversal and symlink rejection tests;
- least-privilege capability declarations;
- privacy-conscious report wording;
- read-only CI validation.

No existing implementation file is approved for direct SYNTAX reuse by this audit.

## 4. Existing validation evidence

- Validation run [51480341164](https://github.com/PeareMichael/-Adim-diagnostics-plugin/actions/runs/51480341164) on source commit `b2dcf456322842831b166b6901171f2bfcd3ca3e` is recorded as 15 tests passed and package manifest validation passed.
- Latest observed validation workflow run [51502255705](https://github.com/PeareMichael/-Adim-diagnostics-plugin/actions/runs/51502255705) succeeded on `a9da4d9f6be6606c5fe82a4195b60702e340f579`; all defined job steps, including automated tests and manifest/payload validation, passed.
- Current work branch head `b815fea967df0b0136aec14450e29601fa811365` changes only `docs/PROGRESS.md` relative to its parent. The cited validation evidence is therefore earlier than the current branch head; no exact-head test is claimed.
- Release workflow run [51502255745](https://github.com/PeareMichael/-Adim-diagnostics-plugin/actions/runs/51502255745) succeeded, but the public v0.1.0 ZIP is unsigned and not verified on a physical device. Its tag points to merge-base `656d36cbb29460c15a8d19273ce935760df66e58`, while the packaging workflow ran from `a9da4d9f6be6606c5fe82a4195b60702e340f579`. This is a release-provenance mismatch; the tag does not reproduce the build source.
- Automated source tests do not prove SYNTAX host compatibility, package trust, installation or Android runtime behaviour.

## 5. SYNTAX compatibility status

The candidate contains `docs/SYNTAX_PLUGIN_COMPATIBILITY_PLAN.md`, which correctly requires a separate SYNTAX identity and implementation, reimplemented against the browser-owned contract. It says the SYNTAX contract must be accepted before coding and that EXTENZA source/history must be preserved.

The SYNTAX browser repository currently records:
- main-branch host contract: `syntax.plugin-host 0.1.0-draft`;
- expanded Goal -1 consolidation candidate: `syntax.plugin-host 0.2.0-draft`;
- 0.2.0 remains draft and pending owner acceptance, threat review and Android runtime proof.

The candidate repository must pin the exact accepted SYNTAX contract/fixture snapshot before implementation. Neither draft version should be treated as an accepted production API.

## 6. Initial assessment

**Strengths**
- Separate Git repository already exists.
- Existing independent plugin source, test harness, validator and CI patterns provide useful lessons.
- A dedicated SYNTAX planning track and compatibility mapping already exist.
- Existing branch/history separation can preserve EXTENZA work.

**Risks / blockers**
- The implementation and manifest are EXTENZA-specific, not SYNTAX-compatible.
- Main and starter branches are diverged and require provenance-aware handling; no merge shortcut is appropriate.
- The v0.1.0 release tag/source mismatch is unresolved.
- The public ZIP is unsigned and not device-verified; it must not be presented as a SYNTAX deliverable.
- The browser-owned SYNTAX host contract is still draft; no plugin implementation may assume its API is accepted or enforced.
- Current branch protections are disabled on the inspected refs.

**Historical disposition — superseded by Section 8:** this repository is not selected for Device 2. Retain it as read-only EXTENZA reference material. No SYNTAX implementation may be copied or relabelled from it.

## 7. Historical read-only audit actions (superseded by Section 8)

1. Complete file-by-file and history review of the starter branch and the SYNTAX compatibility branch.
2. Inspect release/tag/asset metadata and workflow triggers/permissions at exact commits.
3. Reconcile all prior test claims with exact workflow run SHAs and reports.
4. Map the candidate's reusable concepts to the browser-owned SYNTAX contract and fixtures.
5. Produce a repository-selection recommendation and a no-cross-contamination branch strategy.


---

## 8. Correct Device 2 repository identified — 25 December 2026

A fresh inventory of all repositories accessible to the owner identified the dedicated repository `PeareMichael/Syntax-plugin-foundation`.

Observed GitHub state:
- Repository exists and is owner-administered.
- Default branch is `main`, but the Git repository is empty.
- No commits, branches, pull requests, Actions runs or release history exist.
- No source or workflows were created during this audit.

**Selection:** `PeareMichael/Syntax-plugin-foundation` is selected as the clean Device 2 repository for SYNTAX plugin subsystem development. This selection is based on its explicit SYNTAX plugin-foundation identity and clean separation from the browser repository.

**Important correction:** `PeareMichael/-Adim-diagnostics-plugin` is not the SYNTAX plugin workstream. It is an existing EXTENZA Admin Diagnostics project and remains read-only reference material only. The earlier candidate audit remains useful for documenting reusable concepts and incompatibilities, but it does not select that repository.

**Next gate:** Device 1 must publish an accepted, immutable SYNTAX host contract/SDK and compatibility fixtures. Only then should Device 2 establish its first implementation baseline, pin that exact contract version, and begin plugin implementation. The two repositories remain independent; no shared working tree or uncontrolled contract edits.

