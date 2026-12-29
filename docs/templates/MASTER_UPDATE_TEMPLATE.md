# SYNTAX — Master Browser Update / Release Template

> Copy this file for a new browser update, updater change or release candidate. Replace every bracketed field. Do not delete security, verification or approval sections; mark genuinely not applicable with a reason.

## 1. Identity and scope

- Change / release name: [name]
- Change ID / issue / PR: [links]
- Source branch and exact base SHA: [branch + SHA]
- Candidate source SHA: [SHA]
- Current installed baseline: [versionCode, versionName, tag, source SHA]
- Candidate version: [versionCode, versionName, tag]
- Change owner: [owner]
- Status: [proposed / approved for implementation / implemented / tested / signed / published / installed / accepted]

### Objective
[User-visible outcome and reason.]

### Included
- [item]

### Explicitly excluded
- [item]

## 2. Compatibility and impact

- Android application ID: `com.pearemichael.syntax` (must remain stable)
- minSdk / targetSdk / compileSdk: [values]
- Android/Java/Gradle/AGP versions: [values]
- Supported device/API matrix: [matrix]
- Data migration impact: [none / details]
- Browser profile, tabs, history, bookmarks, downloads and site-permission impact: [details]
- Plugin/PMS compatibility impact: [details]
- Network/update manifest/asset-origin impact: [details]
- Rollback compatibility: [details]

## 3. Architecture and implementation

- Affected modules/files: [paths]
- Existing components reused: [components]
- New components/dependencies: [why necessary; versions and licences]
- State transitions: [before → after]
- Failure and cancellation behaviour: [details]
- Persistence and migration: [details]
- Resource/performance implications: [details]

## 4. Security and privacy review

- Threats and untrusted inputs: [list]
- HTTPS/redirect/origin policy: [details]
- Package ID and version validation: [details]
- APK signing certificate expected fingerprint: [public fingerprint reference]
- APK signature verification method/result: [details]
- Update-manifest signature/key identity: [separate identity]
- Digest verification: [algorithm, expected source, result]
- Permissions/exports/FileProvider paths: [review]
- Secret handling: [confirm no secret in source/log/artifact]
- User data/privacy implications: [details]
- Fail-closed cases: [list]
- Security reviewer / decision reference: [reference]

Never paste keystore bytes, passwords, private keys, tokens or secret values into this record.

## 5. Test plan and evidence

| Requirement | Test / command | Exact SHA | Run / artifact | Result | Limitation |
|---|---|---|---|---|---|
| [ID] | [test] | [SHA] | [URL/ID] | [pass/fail] | [detail] |

Minimum relevant checks:
- [ ] Static and source validation.
- [ ] JVM/unit tests.
- [ ] Android instrumentation source compilation.
- [ ] Emulator/instrumentation where applicable.
- [ ] Clean build and APK metadata checks.
- [ ] Signature continuity and manifest verification.
- [ ] Upgrade/data-preservation and rollback tests.
- [ ] Failure-path tests: invalid digest, signer, metadata, version, origin, interruption and storage failure.
- [ ] Exact logs/artifacts inspected and checksums recorded.

Do not count a skipped test as passed. Distinguish infrastructure failure from product failure.

## 6. Release pipeline

- Workflow: [path]
- Trigger and protected branch: [details]
- Workflow run ID and exact source SHA: [details]
- Validate job result: [result]
- Signing job result: [result]
- Release environment gate: [details]
- Tag and release URL: [details]
- Asset names, sizes and SHA-256: [details]
- Read-back verification: [details]
- Previous release retained: [details]

Signing, publication and deployment require their existing explicit approvals. This template does not grant them.

## 7. Installation and device acceptance

- Installer handoff method: [Android system installer]
- User confirmation required: [yes/details]
- Device model / Android version: [only if owner provides]
- Installed prior version and signer: [evidence]
- Installed candidate version and signer: [evidence]
- Data preservation verified: [evidence]
- Core browsing/update/PMS smoke tests: [evidence]
- Failure/recovery observed: [evidence]
- Owner acceptance statement and date: [exact record]

If no physical-device test occurred, state: **Not performed — no owner-device acceptance claimed.**

## 8. Rollback and recovery

- Trigger conditions: [list]
- Previous known-good version/artifact: [exact identity]
- Data compatibility / rollback constraints: [details]
- Recovery procedure: [steps]
- Tests proving rollback: [evidence]
- User-visible failure state: [details]

## 9. Approval gates

| Action | Required authority | Status / evidence |
|---|---|---|
| Source implementation | Active milestone approval | [status] |
| Protected CI build | Existing CI/build approval rules | [status] |
| Production signing | Separate explicit owner approval / configured gate | [status] |
| Publication | Separate release approval / configured gate | [status] |
| Deployment | Separate explicit approval | [status] |
| Owner-device installation | Separate explicit owner action | [status] |
| Final acceptance | Owner | [status] |

## 10. Completion report

- Verified result: [facts]
- Exact source commit: [SHA]
- Exact artifact/release: [identity]
- Tests: [counts and links]
- Known limitations: [list]
- Unresolved risks: [list]
- Follow-up issue(s): [links]
- Final state: [implemented / tested / published / installed / accepted — choose only evidenced states]
