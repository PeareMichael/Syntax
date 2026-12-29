# SYNTAX — Master Plugin Project / Integration Template

> Copy this file for each independently packaged plugin. The template is not a grant of capability, trust, installation or execution. Replace every bracketed field and preserve every gate.

## 1. Plugin identity and scope

- Plugin name: [name]
- Immutable plugin ID: [reverse-domain ID]
- Publisher ID: [reverse-domain ID]
- Publisher display name: [name]
- Plugin version: [SemVer]
- Manifest version: [version]
- Package format: [e.g. syntax-plugin-zip/1]
- Host contract ID/version: [exact]
- Host API range: [minimum, maximumExclusive]
- Protocol version: [exact]
- Runtime ID/version: [exact]
- Capability catalogue version: [exact]
- Contract/schema/fixture commit SHAs: [immutable pins]
- Repository and exact source SHA: [URL + SHA]
- Status: [proposed / source-reviewed / packaged / verified / trusted / installed-disabled / granted / run-approved / active / accepted]

### Objective
[One concise user-visible outcome.]

### Included / excluded
- Included: [list]
- Excluded: [list]

## 2. Compatibility and dependencies

- Supported host versions: [range]
- Required runtime features: [list]
- Android API/device constraints: [details]
- Dependencies: [v1 contract may disallow dependencies; cite exact spec]
- Data schema version: [integer]
- Migration strategy: [details]
- Incompatible cases and fail-closed result: [list]

## 3. Capability and privacy declaration

| Capability ID@version | Why required | Host operation(s) | Data read/written | User-visible effect |
|---|---|---|---|---|
| [capability] | [reason] | [method] | [data] | [effect] |

- Requested capabilities: [exact list]
- Default grants: none.
- New/expanded capability consent: [required / not applicable]
- Data minimisation: [details]
- Data retention/deletion: [details]
- Network/filesystem/browser-data access: [explicitly state none or separately approved design]
- Background execution/automatic repair: [explicitly state none or separately approved design]
- Privacy review reference: [link]

## 4. Architecture and runtime

- Entrypoint: [path]
- Package file inventory: [paths, byte sizes, SHA-256]
- Manifest: [path + SHA]
- Host broker operations: [exact]
- Runtime adapter: [exact implementation]
- Resource limits: [memory/time/message/storage/concurrency]
- Lifecycle: [start/stop/cancel/revoke/update/uninstall]
- Host-rendered UI contributions: [bounded surfaces]
- Error and timeout contract: [details]
- Runtime feature gate: [required features and fail-closed behaviour]

Do not claim OS-level sandboxing or production admission based solely on a fake adapter, Node VM test or permissive in-memory test fixture.

## 5. Package integrity and publisher trust

- Archive format and limits: [exact spec]
- Exact inventory enforcement: [evidence]
- Manifest schema and semantic validation: [evidence]
- Per-file size and digest: [evidence]
- Publisher statement schema: [version]
- Signature algorithm: [approved algorithm]
- Publisher key ID and public fingerprint: [public identifiers only]
- Trust enrollment method: [out-of-band process]
- Revocation behaviour: [details]
- Tamper/duplicate/path traversal/zip bomb tests: [results]

A signature proves possession of a key, not that the owner should trust that publisher. Package import must never auto-enroll trust. Never include private keys or signing secrets.

## 6. Consent, installation and execution

Keep these separate and record each outcome:

1. Package acquisition and staging: [evidence]
2. Strict validation and publisher verification: [evidence]
3. Publisher trust status: [trusted / untrusted / revoked]
4. Explicit first-install consent for exact package identity/digest: [evidence]
5. Installed-disabled persistence: [evidence]
6. Capability-by-capability review and grants: [evidence]
7. Fresh one-shot Run approval: [evidence]
8. Runtime start and host broker session binding: [evidence]
9. Stop/revoke/disable: [evidence]
10. Update/uninstall/recovery: [evidence]

No plugin may self-grant, auto-run after install, silently add permissions or continue privileged operations after revocation.

## 7. Test matrix and evidence

| Requirement | Test | Exact SHA | Workflow/run/artifact | Result | Bypassed layers / limitation |
|---|---|---|---|---|---|
| Manifest binding | [test] | [SHA] | [link] | [result] | [detail] |
| Archive hostile input | [test] | [SHA] | [link] | [result] | [detail] |
| Publisher trust | [test] | [SHA] | [link] | [result] | [detail] |
| Consent and disabled install | [test] | [SHA] | [link] | [result] | [detail] |
| Capability denial/revocation | [test] | [SHA] | [link] | [result] | [detail] |
| One-shot Run | [test] | [SHA] | [link] | [result] | [detail] |
| Runtime execution | [test] | [SHA] | [link] | [result] | [detail] |
| Stop/crash/recovery | [test] | [SHA] | [link] | [result] | [detail] |
| Update/rollback/uninstall | [test] | [SHA] | [link] | [result] | [detail] |

Required coverage includes valid and malformed package, wrong identity, tampered digest/signature, untrusted/revoked key, incompatible host, unknown capability, consent denial, permission denial/revocation, duplicate requests, timeout, resource exhaustion, crash, cancellation, process restart and recovery.

State whether each test uses production composition root, actual Android runtime, emulator, physical device, fake adapter or in-memory fixtures.

## 8. Update, rollback and data lifecycle

- Candidate version and digest: [details]
- Strictly newer / downgrade policy: [details]
- Capability delta: [details]
- Consent impact: [details]
- Data migration: [details]
- Previous immutable package retention: [details]
- Rollback trust/digest revalidation: [details]
- Startup recovery: [details]
- Uninstall and private data deletion: [details]

## 9. Documentation and support

- User-facing description and permissions: [link]
- Installation/trust instructions: [link]
- Compatibility table: [link]
- Privacy/data statement: [link]
- Known limitations: [list]
- Troubleshooting and recovery: [link]
- Version history: [link]

## 10. Approval gates

| Action | Required authority | Status / evidence |
|---|---|---|
| Source implementation | Active milestone | [status] |
| Publisher signing | Separate explicit owner approval / approved process | [status] |
| Publisher trust enrollment | Separate explicit owner-confirmed out-of-band verification | [status] |
| Install consent | User, for exact package digest | [status] |
| Capability grants | User, per capability | [status] |
| One-shot Run | User, fresh approval | [status] |
| Merge | Separate repository approval | [status] |
| Release/publication/deployment | Separate explicit approval | [status] |
| Owner-device acceptance | Owner | [status] |

## 11. Plugin acceptance closeout

- Exact source SHA: [SHA]
- Exact package digest: [SHA-256]
- Publisher/key identity: [public identifiers]
- Contract pins: [SHAs]
- CI/test evidence: [links and counts]
- Installed version/state: [evidence]
- Runtime and lifecycle proof: [evidence]
- Owner-device evidence: [evidence or not performed]
- Known limitations and residual risks: [list]
- Formal acceptance: [pending / accepted / rejected with evidence]
