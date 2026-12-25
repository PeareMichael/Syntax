# SYNTAX Goal -0.5 — Engineering Readiness & Development Roadmap

**Priority:** Required phase after Goal -1 and before Goal 0 implementation.  
**Status:** ACTIVE from 25 December 2026; owner accepted Goal -1 and authorised commencement. Planning, audit, stabilisation and APK-free verification only.  
**Purpose:** Turn the consolidated Goal -1 repository into a stable, understood and actionable engineering baseline, then prepare the coordinated two-device development programme and a complete forward roadmap.

## 1. Accepted objective

Goal -0.5 is the bridge between recovery and product implementation. It must establish what code is worth carrying forward, what actually works, what remains provisional, how the system should be structured, and exactly how development will proceed.

This phase is not a second repository-wide recovery exercise and must not discard Goal -1 evidence. Start from the reviewed consolidation branch and its handover. Reuse verified work, reopen only specific findings that new evidence calls into question, and record all changes with branch, commit, test and read-back evidence.

Goal 0 implementation begins only after Goal -1 closeout is accepted and the Goal -0.5 exit criteria are met.

## 2. Codebase stabilisation and cleanup

- Review the selected Android application source and supporting build configuration as a coherent codebase.
- Identify defects, dead code, duplicated logic, inconsistent naming, fragile boundaries and avoidable complexity.
- Classify every proposed cleanup as required fix, safe refactor, deferred improvement or rejected change.
- Preserve useful source, tests, contracts, fixtures, architecture decisions and historical provenance.
- Remove or relocate material only when its duplication/obsolescence and dependencies are demonstrated; preserve recoverability and do not delete remote branches or PRs.
- Keep changes small, reviewable and independently testable. Avoid feature expansion during stabilisation.

**Deliverable:** a code-cleanup register with file/path, finding, rationale, proposed treatment, risk, test evidence and final disposition.

## 3. Reliable technical baseline

Establish a reproducible baseline that another development session/device can check out and understand.

- Record the authoritative repository, branch, exact commit and clean starting state.
- Verify Gradle Wrapper integrity, JDK/Android SDK requirements, dependency versions and build configuration.
- Run permitted APK-free unit tests and static/reference validation; record exact workflow run, commit, job, step outcomes and test totals.
- Distinguish source-reviewed, locally tested, CI-tested, emulator-tested and physical-device-tested behaviour.
- Record known failures, untested areas, platform limits and external prerequisites.
- Define the exact commands and environment needed to reproduce the baseline.

**Deliverable:** a baseline report with reproducibility instructions, evidence links, pass/fail results and an explicit limitations register.

No APK build, signing, installation or emulator test is authorised merely by Goal -0.5. Existing exact-run approval requirements remain in force.

## 4. Architecture and technical decision assessment

Review the current design against the product goals and the evidence preserved in Goal -1.

- Define the Android application layers and boundaries, including browser UI, address/search, navigation, browser engine adapter, settings/persistence and update discovery/handoff.
- Keep the initial WebView implementation behind a replaceable engine boundary; do not silently treat the prototype as a final engine decision.
- Define the host/plugin boundary, canonical contract ownership, SDK distribution, lifecycle, capabilities, permission model and compatibility policy.
- Separate current implementation facts from proposals and unresolved decisions.
- Record architecture decisions with context, options considered, chosen direction, rationale, consequences and revisit triggers.
- Avoid speculative abstractions and security overengineering that do not support a concrete requirement; do not misrepresent draft contracts or probes as production enforcement.

**Deliverable:** an agreed architecture map, component responsibility list, interface inventory and decision register.

## 5. Complete forward development roadmap

Produce one authoritative, sequenced roadmap for the remaining SYNTAX programme.

For every goal, milestone and work package define:
- intended outcome and scope;
- prerequisites and dependencies;
- repository/device owner;
- implementation tasks and expected outputs;
- test strategy and acceptance criteria;
- evidence required to mark it complete;
- risks, unresolved decisions and fallback path;
- explicit approval gates for builds, signing, merges, releases, deployment or irreversible actions.

The roadmap must distinguish the smallest usable Goal 0 browser foundation from later full-browser capabilities and the independently installable plugin platform. It must show critical-path dependencies without forcing unrelated work into a serial sequence.

**Deliverable:** a practical, dependency-aware roadmap with measurable exit criteria and a clear next action for each workstream.

## 6. Two-device parallel development plan

Prepare two genuinely independent workstreams that can progress simultaneously while remaining compatible.

### Device 1 — SYNTAX Android application
- Dedicated working environment and working copy for `PeareMichael/Syntax`.
- Owns the Android browser application, browser engine boundary, UI/navigation, persistent settings and browser update path.
- Owns the canonical SYNTAX host/plugin contract and compatibility policy.

### Device 2 — Independent plugin subsystem
- Dedicated working environment and the selected separate repository `PeareMichael/Syntax-plugin-foundation`.
- This dedicated repository exists but is currently empty (no commits, branches, PRs or Actions runs). Establish its initial source baseline only after Device 1 freezes and publishes an accepted immutable host contract/SDK snapshot.
- `PeareMichael/-Adim-diagnostics-plugin` is an EXTENZA-specific reference project only; it is not the SYNTAX Device 2 repository and its implementation/identity must not be copied or repurposed.
- Owns plugin implementation, plugin-specific UI, manifest, packaging, release metadata and plugin tests.
- Consumes an immutable, versioned SYNTAX host contract/SDK.

The two devices must not share an uncontrolled working tree or silently co-edit the live contract. Define independent branches, CI, test evidence, artifact identity, credential boundaries and hand-off records. Contract changes require proposal, review, versioning and compatibility tests. Record actual device models, Android versions, storage and development tooling before prescribing device-specific setup.

**Integration deliverable:** a compatibility matrix and end-to-end acceptance plan linking both repository commits, the exact contract/SDK version, test runs and package identity.

## 7. Goal 0 readiness gate

Before leaving Goal -0.5, confirm:

- [ ] Code cleanup register completed and justified.
- [ ] Stable, reproducible technical baseline documented.
- [ ] Required APK-free tests and validators pass, with exact evidence.
- [ ] Known failures, unverified behaviour and limitations are explicit.
- [ ] Architecture map, interface ownership and technical decisions are recorded.
- [ ] Complete forward roadmap has dependencies, work packages and measurable acceptance criteria.
- [ ] Device 1 and Device 2 capabilities and responsibilities are documented.
- [x] Plugin repository audited and selected through an evidence-based decision: `PeareMichael/Syntax-plugin-foundation` (clean, dedicated Device 2 repository; empty at audit). `PeareMichael/-Adim-diagnostics-plugin` remains EXTENZA-only reference material.
- [ ] Shared host contract/SDK ownership, versioning and compatibility policy are defined.
- [ ] Independent workstream CI and combined integration acceptance are specified.
- [ ] Goal 0 scope, first implementation task and its approval requirements are unambiguous.

**Exit condition:** a stable baseline exists, the architecture and roadmap are actionable, both workstreams can proceed independently and compatibly, and Goal 0 can start without reopening basic recovery or planning questions.

## 8. Explicit exclusions and governance

Goal -0.5 does not itself authorise feature implementation, modifying an unselected plugin repository, APK builds, signing, installation, merges, branch deletion, history rewrites, releases, publication or deployment. Keep all existing project approval boundaries. Preserve secrets and signing-key material. Record accepted decisions, blockers, evidence and next actions in the repository and verify every material write by reading it back.

