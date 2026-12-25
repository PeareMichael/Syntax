> **Archive status:** Superseded planning proposal. The authoritative, reconciled roadmap is [GOAL_MINUS_0_5_FORWARD_DEVELOPMENT_ROADMAP.md](GOAL_MINUS_0_5_FORWARD_DEVELOPMENT_ROADMAP.md). Current phase status and remaining gates are in [GOAL_MINUS_0_5_FINAL_READINESS_AND_HANDOFF_2026-12-25.md](GOAL_MINUS_0_5_FINAL_READINESS_AND_HANDOFF_2026-12-25.md). Retained for provenance; do not use this duplicate as the active plan.

# SYNTAX — Goal -0.5 Forward Development Roadmap

**Status:** Engineering roadmap proposal prepared; not an implementation authorisation.  
**Prepared against:** `goal-minus-0.5/engineering-readiness` at `71caae13de4489ffb0166f04e6b484b15c88cf0c` (superseded by this documentation commit).  
**Owners:** Device 1 — `PeareMichael/Syntax`; Device 2 — `PeareMichael/Syntax-plugin-foundation`.  
**Rule:** Goal 0 does not begin until Goal -0.5 is complete and the owner instructs continuation.

## 1. Workstream sequence

| Stage | Device 1 — Browser / host | Device 2 — Plugin subsystem | Exit evidence |
|---|---|---|---|
| R0 Contract acceptance | Resolve draft contract, SDK surface, manifest/package/protocol schemas, capability catalogue, error model, lifecycle and compatibility policy; publish immutable versioned snapshot | Read-only review and compatibility feedback only | Owner acceptance; immutable snapshot ID/hash; cross-review record |
| R1 Independent foundations | Create narrow browser-engine seam; document host API ownership; establish contract tests and versioned SDK packaging | Establish clean repo baseline, language/toolchain, plugin skeleton and CI pinned to R0 snapshot | Both repos have reproducible APK-free CI and pinned dependency identity |
| R2 Minimal vertical slice | Implement host-side package admission, permission broker, lifecycle and minimal panel/storage API as separately testable components | Implement minimal plugin manifest, entry point, lifecycle and panel request using only SDK | Cross-repo contract tests and negative cases pass |
| R3 Browser Goal 0 | Deliver Android browser foundation: engine, address/search, navigation, session/settings persistence, update discovery and installer handoff | Continue independent plugin skeleton, conformance tests and sample UI without requiring browser APK changes | Browser acceptance on approved target devices; no claim from JVM tests alone |
| R4 Plugin platform | Integrate host/runtime, package validation, permissions, storage namespace, manager and update path | Complete universal diagnostics reference plugin and package/release metadata | End-to-end host/plugin compatibility matrix; install/update/disable/revoke/uninstall recovery |
| R5 Template proof | Maintain compatibility and regression suite | Extract reusable template and create a second independent sample plugin | Two independently authored plugins pass same pinned contract and host matrix |

## 2. Dependency graph

- R0 is a hard prerequisite for Device 2 implementation and R1 SDK publication.
- Device 1 may continue browser-only work after Goal 0 is authorised; plugin runtime must not be treated as a Goal 0 prerequisite unless the accepted Goal 0 scope explicitly requires it.
- R1 Device 1 host interfaces and Device 2 SDK consumer skeleton can proceed in parallel after R0.
- R2 is the first cross-repository vertical slice; do not declare compatibility based on schema validation alone.
- R3 browser and Device 2 plugin development can proceed in parallel after R0, with contract compatibility tested continuously.
- R4 requires the host/runtime and plugin package/lifecycle implementation to converge on the same immutable contract version.
- R5 requires a working first plugin and independent second-plugin proof; only then is the template reusable claim justified.

## 3. Detailed work packages and acceptance

### Device 1 — Android browser and host

1. **D1-01 Engine seam:** define a minimal interface for load, navigate, history, lifecycle, settings and callbacks; adapt current WebView without changing observable browser behaviour. Unit-test policy independent of Android; device-test engine lifecycle later.
2. **D1-02 Browser state:** specify durable settings/session model, migration/versioning, privacy controls and recovery behaviour. Acceptance includes restart persistence and corruption-safe defaults on approved devices.
3. **D1-03 Browser foundation:** address/search, back/forward/reload/stop/home, loading/error states, session restore and accessible dark-purple UI. Acceptance by functional tests and physical-device walkthrough.
4. **D1-04 Update discovery:** fetch trusted release metadata, compare version codes/channels, display notes, validate package identity/hash/signature continuity and hand off through Android installer. Acceptance includes malformed metadata, interrupted download, wrong hash/certificate and user-cancel cases.
5. **D1-05 Host contract/SDK:** publish canonical schemas, protocol types, capability IDs, lifecycle/error semantics, compatibility range, test fixtures and SDK artifact identity. Breaking changes require version bump and migration notes.
6. **D1-06 Host runtime:** implement package validation, bounded archive extraction, publisher/trust policy, permission broker, namespaced storage, lifecycle containment and manager UI only after runtime/device evidence supports the selected execution model.
7. **D1-07 Integration:** maintain a compatibility matrix mapping browser commit, SDK/contract digest, plugin commit, package digest, Android version and test run.

### Device 2 — independent plugin subsystem

1. **D2-01 Repository bootstrap:** establish repository documentation, source layout, pinned toolchain, read-only CI, branch/commit baseline and artifact naming. No source bootstrap before R0.
2. **D2-02 SDK consumer:** pin exact accepted SDK version and digest; add compile-time and fixture-based compatibility checks. Do not copy host internals.
3. **D2-03 Minimal plugin:** implement manifest, identity, entry point, lifecycle, panel request and structured errors solely through public SDK.
4. **D2-04 Diagnostics:** add bounded diagnostic registry, normalized results, per-check isolation, privacy-safe output and deterministic tests. Reimplement concepts from EXTENZA reference; do not copy EXTENZA-specific implementation or identities.
5. **D2-05 Packaging/release metadata:** produce deterministic package inventory, integrity metadata and publisher statement compatible with the accepted host package contract. Publication/release remains separately approval-gated.
6. **D2-06 Template:** extract cloneable project only after diagnostics passes host integration; prove it by creating a second independently identified plugin.

## 4. Cross-repository contract and integration protocol

- Device 1 owns the canonical contract and SDK release source.
- Device 2 consumes immutable versioned snapshots; never tracks a moving branch for compatibility acceptance.
- Each integration record pins both repository commits, contract/SDK version and digest, package digest, test run IDs and Android test environment.
- Contract changes are proposed in Device 1, accompanied by schema/semantic fixtures and compatibility impact. Device 2 reviews and tests before a breaking change is accepted.
- Required gates: valid/invalid manifest, unknown fields, duplicate capabilities, API range mismatch, path traversal, symlink, duplicate archive entries, decompression limits, malformed metadata, permission denial/revocation, lifecycle failure, storage isolation, interrupted update and rollback.
- Cross-repository success requires both independent CI results plus host/plugin integration evidence. Schema validation alone is not runtime compatibility.

## 5. Goal 0 minimum scope boundary

Goal 0 remains the smallest usable Android browser foundation: installable Android app, working Android-compatible browser engine, address/search, navigation controls, basic browser UI, persistent basic settings and GitHub update discovery with integrity verification and Android installer handoff. Tabs, bookmarks, full history/download manager, plugin runtime and full plugin marketplace are later work unless already explicitly included in the owner-accepted Goal 0 scope. No build is authorised by this roadmap.

## 6. Approval and safety gates

- No APK build without exact user approval of the build plan.
- Signing, installation, emulator/device testing where approval is required, merge, release, publication, deployment, branch deletion, history rewrite and destructive repository operations remain explicitly gated.
- Keep development secrets private; do not expose values or place private key material in source, logs or artifacts.
- Use least-privilege CI, pinned dependencies and read-back verification.
- Do not claim a sandbox, publisher trust, update authenticity or device compatibility without implementation and corresponding evidence.

## 7. Current readiness gaps

- The host contract and SDK are draft; schema/fixture validation passes but does not constitute owner acceptance, runtime implementation or Android proof.
- The dedicated Device 2 repository is empty and intentionally not bootstrapped until R0.
- Current Android source remains a compact WebView prototype with direct WebView construction in MainActivity; the engine adapter does not yet exist.
- No physical-device or emulator acceptance is established by the current JVM/contract workflows.
- Browser persistence, update discovery/handoff, plugin host/runtime and plugin manager are not implemented.
- Android minimum supported version and final browser engine remain provisional.
- Branch protection is disabled on the Goal -0.5 working branch; changing repository protection is an administrative mutation and has not been made.

## 8. Completion rule

This roadmap is a planning deliverable, not proof that any stage is implemented. Goal -0.5 can close only when its baseline, cleanup disposition, architecture/interface map, complete sequenced roadmap, Device 2 repository decision, independent workstream plan, immutable contract/SDK readiness and Goal 0 readiness assessment are all evidenced. Any owner-acceptance gate that cannot be satisfied autonomously must be called out explicitly; it must not be self-approved by the assistant. Goal 0 remains paused until the user explicitly directs it to start.
