# Device 1 — SYNTAX Android Host: Autonomous PMS Completion Milestone

Date: 2026-12-26
Owner: Device 1
Repository: PeareMichael/Syntax
Workstream: Android host and built-in Plugin Management System (PMS)

## Mission

Complete the SYNTAX Android host-side PMS so it can securely admit, install, permission, execute, diagnose, stop, update/rollback where supported, and remove a compatible plugin. Device 1 is the authoritative host. It owns trust, consent, installation authority, runtime execution, capability enforcement, and authoritative host evidence.

## Start point

Start from this branch's parent planning baseline and perform a fresh repository audit before implementation:

1. Record the exact branch, HEAD commit, working-tree state available to the agent, open relevant PRs, and CI status.
2. Read the current PMS milestone, strict ZIP inspection status, existing PMS UI/repository/permission/lifecycle code, tests, and the Device 2 handoff.
3. Reconcile what is actually implemented and tested. Do not treat the prior strict ZIP preflight as admission: it checks archive structure and byte inventory only. It does not establish trust, consent, installation, or executability.
4. Identify and pin the accepted production host/plugin contract. The previously mentioned 0.2.0-draft / Host API 1.1.0 values are not authoritative merely because they appeared in planning material. Do not silently promote a draft or migrate a contract.
5. Create a checklist mapping every remaining host requirement to source locations, tests, evidence and dependencies.

## Autonomous execution sequence

Work through the following in dependency order, making routine technical and sequencing decisions autonomously and recording rationale:

1. **Admission boundary:** Integrate strict package inspection into a real host-controlled admission pipeline. Enforce package limits, manifest/schema validation, safe archive handling and rejection of malformed or unsafe packages.
2. **Publisher trust:** Implement the approved publisher identity and signature-verification path. Keep trust roots and signing credentials under host/release authority; never copy private keys or secrets to Device 2 or into plugin packages.
3. **Consent and permissions:** Implement explicit user consent and deny-by-default capability enforcement. Ensure grant, denial, revocation and runtime checks are enforced by the host, not trusted to plugin declarations.
4. **Secure installation:** Implement safe staging, integrity verification, atomic activation, failure cleanup and rollback. Prevent partial/corrupt installs from becoming active.
5. **Runtime and broker:** Implement host-controlled plugin lifecycle and bounded messaging/session/error semantics. Enforce capability boundaries on every host operation.
6. **Diagnostics and reports:** Provide host adapters for the Diagnostics contract; validate report structure, provenance and redaction before storage or export. Any GitHub publication remains host-mediated and must not expose credentials to plugins.
7. **Lifecycle completion:** Support safe stop and removal, including cleanup of host-owned state and permissions according to the approved policy.
8. **Regression and security coverage:** Add focused tests for malformed archives, trust failures, consent, permissions, revocation, install rollback, lifecycle failures, broker boundaries, report validation and removal. Run relevant existing and new host tests and CI; repair failures rather than masking them.
9. **Integration:** Consume the pinned Device 2 package and contracts. Verify the full flow with host-controlled evidence. Do not invent APIs or accept unreviewed contract drift.

## Finish point — host implementation complete

This workstream is complete only when all of the following are evidenced:

- A compatible package is inspected and admitted only after the host's approved trust and policy checks.
- Consent is explicit and permissions are deny-by-default, host-enforced, and demonstrably grantable, deniable and revocable.
- Installation is integrity-checked and atomic, with tested failure handling and rollback.
- The host starts and stops the plugin through its own runtime and bounded broker.
- Diagnostics is invoked through the host integration, not by a local plugin-side simulation.
- The host validates and stores a sanitised report with traceable host-side provenance.
- The plugin can be safely removed and cannot continue executing or retain unauthorised capabilities.
- Relevant host tests and CI pass on the recorded commit; evidence distinguishes tests actually executed from source compilation or planned tests.
- A final handoff records exact repo, branch, commit, contract pin, artifact digest, test commands/results, known limitations and the next approval-gated action.

## Explicit boundaries

- Device 1 does not own the reusable plugin SDK/template or plugin-side authoring tools; those belong to Device 2.
- Do not claim host install/runtime success from Device 2 local tests or mocks.
- Do not build or install an APK, use an emulator, conduct physical-device testing, enrol production trust, merge, release, deploy or publish externally without the required explicit approval. Physical-device acceptance is a separate post-APK gate; the user performs the Galaxy A14 Android 15 test after an APK build is explicitly approved.
- Do not change unrelated app behaviour, dependencies, workflows, settings or release configuration unless required by the accepted milestone and authorised.
- Preserve repository separation and use isolated, reviewable changes. Do not merge the Device 2 repository into the host repository.

## Device 2 integration contract

Device 2 supplies a reproducible plugin package, pinned contract/schema versions, template conformance evidence and a host-reporting interface specification. Device 1 independently decides whether the package is trusted, admitted, consented to, installed and executable. A development placeholder signature is never production trust.

## Completion report

Record: start commit; final commit; changed paths; accepted contract/version; package digest; test commands and actual results; CI links/status; security cases covered; remaining blockers; approval gates; and exact next action. Mark each requirement PASS, FAIL or BLOCKED with evidence. Never infer completion from a percentage alone.
