# SYNTAX — Goal -0.5 Forward Development Roadmap

**Status:** Sequenced planning baseline; no future phase is authorised to bypass its approval gates.  
**Owner repository:** `PeareMichael/Syntax`  
**Independent plugin repository:** `PeareMichael/Syntax-plugin-foundation`  
**Planning branch:** `goal-minus-0.5/engineering-readiness`  
**Last reconciled head:** `71caae13de4489ffb0166f04e6b484b15c88cf0c`

## 1. Planning rules

This roadmap turns the product vision into dependent work packages. It separates Goal 0 (the smallest usable browser) from later browser depth and the independently delivered plugin platform. Each package is complete only when its acceptance evidence is linked to the exact source commit, workflow run and artifact identity.

The roadmap is a plan, not permission to build, sign, install, merge, release, publish or deploy. The user's explicit approval boundaries remain controlling. No APK build is started without explicit approval of the exact build plan. No Goal 0 implementation begins until Goal -0.5 is complete and the user instructs continuation.

## 2. Workstream ownership

| Workstream | Repository | Owns | Must not own |
|---|---|---|---|
| D1 — Android browser | `PeareMichael/Syntax` | Android app, browser UI/controller, engine adapter, durable settings, browser updater, native host, canonical host contract/SDK | Plugin-specific product implementation |
| D1 — Host contract | `PeareMichael/Syntax` | Manifest/schema, package/protocol definitions, API versioning, capability IDs, fixtures, compatibility policy and SDK release | Plugin's private implementation |
| D2 — Plugin subsystem | `PeareMichael/Syntax-plugin-foundation` | Plugin source/template, manifest consumer, deterministic packaging, plugin tests, plugin release metadata | Native host authority, publisher trust decisions or undocumented browser internals |
| Integration | Both | Pinned contract version, host/plugin compatibility matrix, paired evidence and artifact identity | Unpinned cross-repository changes |

The selected D2 repository was empty at audit. Its first source baseline is deliberately gated on a frozen D1 contract/SDK snapshot. The EXTENZA diagnostics repository is reference-only and must not be treated as the D2 implementation repository.

## 3. Dependency map

```text
Goal -1 accepted consolidation
  └─ Goal -0.5 engineering readiness
      ├─ D1 source/build/dependency audit
      ├─ APK-free reproducible CI baseline
      ├─ architecture + interface inventory
      ├─ host contract + SDK + fixtures (D1 owns)
      │    └─ immutable versioned snapshot
      │         └─ D2 repository bootstrap + independent CI
      │              └─ reference plugin/template
      │                   └─ host/plugin integration proof
      └─ complete Goal 0 implementation plan
           └─ Goal 0 browser foundation (user-authorised later)
                ├─ engine port + WebView adapter
                ├─ address/search + navigation
                ├─ persistent settings
                └─ GitHub update discovery + verified installer handoff
                     └─ later browser expansion + plugin host/runtime
                          └─ universal diagnostics plugin
                               └─ second independent template-derived plugin
```

The contract definition and browser architecture can progress in parallel. D2 may prepare tooling and review the draft contract, but it must not create a plugin implementation that depends on a moving or unaccepted host interface.

## 4. Goal 0 — minimum usable Android browser

**Purpose:** Deliver the first installable, useful SYNTAX browser. This is the first product implementation phase after Goal -0.5 and requires a separate user instruction to begin.

### G0-A — Browser architecture seam
- Add a narrow `BrowserEngine` port and a WebView adapter.
- Keep Android System WebView as the initial engine; do not add GeckoView or dual-engine complexity.
- Keep address resolution and navigation policy as pure-Java components.
- Acceptance: Activity/controller no longer constructs or configures WebView directly; engine operations/events are covered by unit and instrumentation tests; current navigation behaviour is preserved.

### G0-B — Browser interface and navigation
- Provide address/search bar, Go, Back, Forward, Reload, Stop, Home/new-tab entry, loading progress and recoverable error UI.
- Define default search provider and local new-tab/home surface as distinct settings.
- Acceptance: valid URL/search inputs resolve predictably; navigation controls track engine state; SSL errors fail closed; HTTPS navigation policy tests pass; common navigation flows pass on a physical Android device.

### G0-C — Persistent basic settings
- Define versioned settings schema and migration policy.
- Persist homepage/new-tab choice, search provider, basic privacy/browser preferences and appearance settings.
- Acceptance: values survive process death/relaunch; defaults and corrupt/old schema recovery are tested; migration preserves user choices.

### G0-D — GitHub update discovery and safe handoff
- Define official release source and controlled update manifest.
- Discover releases, compare version codes/channels, show release notes, select compatible APK, download to controlled storage, verify digest and signing-certificate continuity, then invoke Android's supported installer.
- Acceptance: valid update is discovered; invalid digest/package/certificate is rejected; interrupted downloads clean up/retry; Android installer handoff is explicit; app never claims silent installation. Actual APK build/signing/installation requires separate approval.

### Goal 0 exit gate
- Installable app build approved and produced.
- Browser engine, address/search, navigation and persistent settings verified on supported physical device(s).
- Update discovery and verification/handoff tested with controlled artifacts.
- No unresolved crash/data-loss blocker; evidence and tested commit are linked.
- Owner explicitly accepts Goal 0 completion.

## 5. Browser expansion after Goal 0

### B1 — Tabs and session model
- Multi-tab lifecycle, active tab, tab restore, crash recovery and bounded memory behaviour.
- Acceptance: open/switch/close/reopen tabs; restore policy survives process death; renderer failure does not corrupt unrelated tabs.

### B2 — Bookmarks, history and downloads
- Durable storage, search/filter, delete/export policy, download progress/retry/cancel and file-provider handoff.
- Acceptance: CRUD and migration tests; download integrity and interrupted-transfer tests; user confirmation for destructive data removal.

### B3 — Privacy and browser controls
- Site permissions, cookie/storage controls, clear browsing data, content settings and safe defaults.
- Acceptance: settings have observable effect; permission revocation is enforced; no privileged page bridge is exposed.

### B4 — Full-browser engine evaluation
- Compare WebView with alternatives only when a concrete product requirement justifies it.
- Acceptance: common benchmark/test matrix, Android-version coverage, memory/performance evidence, accessibility and compatibility results; architecture decision records chosen engine and revisit triggers.

## 6. Host contract and plugin platform

### P0 — Canonical contract and SDK freeze (D1)
- Finalise manifest identity/version rules, protocol, host API version, capability identifiers, permission semantics, lifecycle, message/error envelope, storage namespace, UI contribution boundary, package format and compatibility policy.
- Publish JSON schemas, semantic fixtures, hostile package corpus, SDK interface and changelog as an immutable versioned snapshot.
- Acceptance: schemas validate with independent validators; positive/negative fixtures pass; package validation rules are unambiguous; version compatibility matrix and deprecation policy are documented; exact snapshot digest/commit is recorded; owner acceptance is recorded before D2 implementation relies on it.

### P1 — D2 independent repository bootstrap
- Create D2 baseline from the accepted snapshot: repository rules, independent source tree, pinned SDK/fixtures, build/test workflows, artifact naming and provenance.
- Acceptance: clean checkout reproduces tests; no secrets or signing keys are stored; plugin build cannot grant capabilities or alter host policy; baseline commit and workflow evidence are recorded.

### P2 — Minimal reference plugin and package pipeline (D2)
- Implement one deliberately small test plugin against the pinned SDK.
- Build deterministic package; validate manifest, archive paths, file inventory, digest and compatibility.
- Acceptance: reproducible package output; invalid/hostile archives rejected; no native code or unrestricted page bridge; host-independent tests pass.

### P3 — Native plugin host and runtime (D1)
- Implement admission/validation, capability broker, permission prompts, lifecycle coordinator, namespaced storage, structured logs and runtime adapter.
- Keep website JavaScript separate from plugin execution and native host.
- Acceptance: least-privilege capability checks; denied/revoked permission enforced; unsupported runtime disables plugins without breaking browsing; lifecycle cleanup and process failure tests pass; no sandbox claim beyond tested enforcement.

### P4 — Cross-repository integration
- Pair exact browser commit, plugin commit, contract/SDK version and package digest.
- Test install/enable/disable/start/stop, messaging, permission grant/revocation, storage isolation, update, rollback and uninstall.
- Acceptance: compatibility matrix passes on actual target device; invalid package/API/permission paths fail safely; exact evidence exists in both repositories.

### P5 — Universal Diagnostics reference plugin/template (D2)
- Build practical browser/plugin health diagnostics, compatibility, permission, update and error reporting using only documented host APIs.
- Package as a reusable starter template with identity separation and documented clone procedure.
- Acceptance: real data, not placeholder UI; no EXTENZA dependency; all contract and lifecycle tests pass; a clean clone builds independently.

### P6 — Second independent plugin proof (D2 + D1)
- Create a second plugin from the template with a different purpose and identity.
- Acceptance: independent repository/package identity; no hidden dependency on diagnostics code; passes the same contract, compatibility and lifecycle suite.

## 7. Parallel execution sequence

| Stage | Device 1 | Device 2 | Integration checkpoint |
|---|---|---|---|
| A — Contract design | Finalise host API, schema, fixtures, SDK | Review draft; prepare repo/tooling plan only | Contract review findings reconciled |
| B — Freeze | Publish immutable snapshot and compatibility policy | Bootstrap repo and pin snapshot | Digest/version and CI provenance match |
| C — Independent work | Browser Goal 0 implementation when authorised; host foundations later | Minimal plugin and deterministic package pipeline | Contract tests on both sides |
| D — Runtime integration | Implement host admission/runtime/permissions | Implement reference plugin against pinned SDK | Paired commits and package digest |
| E — Template proof | Maintain compatibility suite | Diagnostics template then second plugin | Full end-to-end acceptance |

No shared working tree. Contract changes use explicit versioned snapshots; neither device silently changes the other's dependency.

## 8. Cross-cutting acceptance and evidence

Every completed work package must record:
- repository, branch and exact commit;
- contract/SDK version and digest where applicable;
- workflow run, job, step outcomes and test totals;
- artifact name, digest and provenance;
- supported Android/API/device matrix;
- known failures and unverified behaviour;
- approval record for any gated action.

A green build is not equivalent to a verified feature. CI unit tests do not replace physical-device acceptance. Documentation does not prove runtime isolation. A checksum does not establish publisher identity.

## 9. Approval gates and non-goals

- No APK build without explicit approval of the exact build plan.
- Signing, installation, merge, release, publication, deployment and irreversible repository operations require their applicable explicit approval.
- Preserve secrets and signing-key material; never print or commit values.
- Do not start Goal 0 until Goal -0.5 is complete and the user instructs continuation.
- Do not add unrelated platforms or feature scope to Goal 0.
- Do not copy or rebrand EXTENZA-specific plugin code.

## 10. Goal -0.5 completion checklist

- [ ] D1 codebase, dependencies, workflows and cleanup register fully reviewed; every finding has a disposition.
- [ ] Reproducible exact-head APK-free CI evidence and limitations recorded.
- [ ] Architecture component map and method-level interface inventory complete.
- [ ] Contract/SDK proposal, fixtures, versioning, compatibility and trust boundaries defined.
- [ ] D2 repository selected and its initialisation/independent CI plan ready.
- [ ] Two-device sequence, handoff, compatibility matrix and integration acceptance defined.
- [ ] Complete forward roadmap and dependencies accepted as the authoritative next-work plan.
- [ ] Goal 0 scope, first work package and approval requirements unambiguous.
- [ ] Final read-back of every Goal -0.5 deliverable completed.

**Stop condition:** when the checklist and Goal -0.5 work-order exit criteria are complete, report completion and pause. Goal 0 must not start automatically.
