# SYNTAX PMS isolated-runtime device acceptance plan

Status: **prepared, not executed**. This plan does not build, sign, install, publish or deploy an APK. It does not authorise execution of any plugin.

## Fixed candidate and guardrails

- Designated Device 1 target: the user's Samsung Galaxy A14, previously identified in SYNTAX project discussions as running Android 15. Reconfirm the live model/build and Android release at the start of the test session; the current API level, WebView provider/version, installed SYNTAX version and signing fingerprint remain unverified.

- App package: `com.pearemichael.syntax`
- Candidate source: `0.2.6`, versionCode `8` (from the consolidated Device 1 branch; this does not imply an APK has been built, signed or installed)
- Plugin protocol contract: `0.1.0-draft`
- Runtime: AndroidX JavaScriptEngine isolated process; require heap limit, isolate termination, message ports and promise-return support.
- Fixed host ceilings: 32 MiB isolate heap; 256 KiB plugin entrypoint; 32 queued host callbacks; 64 KiB protocol messages; 16 JSON nesting levels; 256 JSON members; 15 s sandbox connection, 5 s bootstrap and 10 s entrypoint evaluation deadlines.
- Only one active plugin runtime is admitted by the host.
- **Never execute a plugin without a separate, explicit user authorisation for that exact plugin.** Enablement, permission grants, app launch, PMS navigation and test preparation are not Run authorisation.
- Use a synthetic, non-production test plugin with no personal-data capabilities. Do not use personal health, browsing, location, contacts, camera or microphone data in hostile fixtures.

## Pre-device evidence gate

- [ ] Confirm the candidate's package/version and signing identity from an already approved install source. Do not generate or replace signing keys.
- [ ] Record device model, Android/API level, WebView provider/version and AndroidX JavaScriptEngine support.
- [ ] Verify all four required sandbox features are available. If any is missing, runtime admission must fail closed.
- [ ] Confirm the PMS displays the current plugin version and a separate Run once confirmation.
- [ ] Confirm no plugin is active before starting any test.
- [ ] Confirm the toolbar remains unchanged.

## Runtime and resource-limit matrix

| ID | Test | Expected result |
|---|---|---|
| RT-01 | Sandbox feature unavailable | Plugin start refused; no fallback to in-process JavaScript. |
| RT-02 | Empty entrypoint | Rejected before sandbox evaluation. |
| RT-03 | Entrypoint at 256 KiB | Size gate accepts the boundary; continue only with an authorised test fixture. |
| RT-04 | Entrypoint above 256 KiB | Rejected before sandbox evaluation. |
| RT-05 | Heap pressure beyond 32 MiB | Isolate terminates or runtime fails closed; host process remains responsive. |
| RT-06 | Entrypoint evaluation exceeds 10 s | Startup fails closed and isolate resources are closed. |
| RT-07 | Bootstrap exceeds 5 s | Startup fails closed; plugin entrypoint is not evaluated. |
| RT-08 | Sandbox connection exceeds 15 s | Startup fails closed; no plugin entrypoint is evaluated. |
| RT-09 | More than 32 queued callbacks | Runtime fails closed; callback work is not allowed to grow without bound. |
| RT-10 | Protocol payload exceeds 64 KiB, invalid UTF-8, duplicate keys, depth or member bounds | Request is rejected; malformed protocol input fails closed. |
| RT-11 | Host operation exceeds its 10 s deadline | Session is cancelled and runtime is stopped. |
| RT-12 | Repeated request IDs, excessive in-flight requests or session limits | Broker returns bounded resource/protocol errors; no capability bypass. |
| RT-13 | Permission is revoked while a cooperative host operation is in flight | The next authorization/cancellation poll stops the handler; broker returns a cancellation error and no successful result is delivered. |
| RT-14 | Host closes the plugin session while a cooperative host operation is in flight | Session closure is observed by the handler; broker returns a cancellation error and no successful result is delivered. |
| RT-15 | Close a session while its cooperative handler is still draining, then attempt a replacement session at the 128-session ceiling | The draining session retains its admission slot; replacement is rejected with `RESOURCE_LIMIT`; after the handler exits the slot is reclaimed and replacement admission succeeds. |

## Explicit Run and lifecycle matrix

Each row that requires plugin execution needs its own explicit user approval for the named test plugin. Do not reuse an earlier approval.

| ID | Test | Expected result |
|---|---|---|
| PMS-01 | Enable plugin without pressing Run | No plugin code executes. |
| PMS-02 | Open/reopen PMS or relaunch SYNTAX | No automatic plugin execution. |
| PMS-03 | Open Run once confirmation and cancel | No approval is issued and no code executes. |
| PMS-04 | Confirm Run once for the named test plugin | One approval is consumed for the exact plugin/version. |
| PMS-05 | Attempt a second start with the consumed approval | Rejected; a new direct confirmation is required. |
| PMS-06 | Attempt with expired approval or changed plugin version | Rejected. |
| PMS-07 | Background/close PMS during a run | Session is revoked and runtime stops. |
| PMS-08 | Disable plugin during startup or execution | Startup is cancelled or active runtime stops before metadata transition. |
| PMS-09 | Revoke or explicitly deny a granted capability | Denial is persisted, session is revoked and runtime stops. |
| PMS-10 | Remove plugin during startup or execution | Runtime stops before permissions and metadata are removed. |
| PMS-11 | Force-stop the app or simulate process death | No active runtime is treated as surviving; a fresh explicit Run is required. |

## Read-only Device 1 inventory procedure

Run these commands only after the designated Device 1 is connected and identified. They inspect the existing device and installed candidate; they do not build, sign, install, launch or execute a plugin.

```sh
adb devices
adb shell getprop ro.product.manufacturer
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk
adb shell getprop ro.build.fingerprint
adb shell dumpsys webviewupdate
adb shell dumpsys package com.pearemichael.syntax | grep -E 'versionName|versionCode'
adb shell pm path com.pearemichael.syntax
```

Record the complete outputs in the evidence sheet. For signing identity, copy the already-installed base APK to the workstation using the exact `base.apk` path returned by `pm path`, then inspect that copy with the locally available Android Build Tools `apksigner verify --print-certs`. This is read-only inspection of the installed package; do not reinstall the copied APK. If the package is absent or its version/signing identity differs from the approved candidate, stop and record the gate as blocked.

## Device evidence to capture

- [ ] Device model, Android release/API, WebView provider/version and runtime feature support.
- [ ] App package/version/versionCode and signing-certificate fingerprint (read-only inspection).
- [ ] Test case ID, timestamp, outcome and exact runtime/host log excerpt.
- [ ] Confirmation that the app UI remains responsive during resource pressure.
- [ ] Capture separate evidence for in-flight permission revocation and session closure, including proof that the cooperative handler stops and no success response is returned.
- [ ] Confirmation that no personal data, plugin source secrets or signing material appear in logs.
- [ ] Confirmation that the approved browser toolbar is visually unchanged.
- [ ] Record every failure and repeatability result; do not mark a test passed without direct device evidence.

## Device acceptance evidence sheet

Complete this section from the actual designated Device 1 before any device acceptance session. The source candidate is 0.2.6 / versionCode 8; do not assume that version is installed. Do not infer values from another SYNTAX device or from a separate app project.

| Field | Captured value |
|---|---|
| Device manufacturer/model | Samsung Galaxy A14 is the designated target; live identity not yet captured |
| Android release / API level | Android 15 was previously identified; reverify current release and capture exact API level |
| Build fingerprint | Not captured |
| WebView provider package/version | Not captured |
| AndroidX JavaScriptEngine library version | 1.1.1 (declared runtime adapter target; device support still requires probing) |
| `JavaScriptSandbox.isSupported()` | Not captured |
| Isolate max-heap support | Not captured |
| Isolate termination support | Not captured |
| Message-port support | Not captured |
| Promise-return support | Not captured |
| App package/version/versionCode | `com.pearemichael.syntax` / `0.2.6` / `8` expected source metadata; installed values must be read back from the actual approved candidate |
| Installed signing-certificate SHA-256 | Not captured; read-only inspection only |
| Browser toolbar visual baseline | Not captured |
| Test fixture plugin ID/version/SHA-256 | Not selected; use a synthetic non-production fixture only |

### Session record template

For every physical-device test, record:

- Session date/time and device identifier (non-sensitive lab label only).
- Test ID from RT-01–RT-15 or PMS-01–PMS-11.
- Installed app version, versionCode and signing-certificate fingerprint.
- Runtime support result and each required sandbox feature.
- Synthetic fixture plugin ID, version and source/package digest.
- Whether that exact test requires execution. If it does, record a fresh direct Run once confirmation for that exact plugin ID/version before starting; never reuse approval between tests.
- Expected result, observed result, pass/fail, repeat count and relevant host log excerpt.
- Whether the UI remained responsive and whether the approved browser toolbar stayed unchanged.
- Any unexpected plugin start, capability request, personal-data access or sensitive log content: stop the session and record a failure; do not continue the test sequence.

### Device test ordering

1. Read-only device/app/runtime inventory and toolbar baseline.
2. Runtime support feature gate; unsupported features must block admission.
3. Non-execution hostile-input tests (parser, package size, invalid protocol, metadata-only enablement, Run cancel).
4. Only after a fresh, explicit user approval for the named synthetic fixture: resource pressure, callback saturation, lifecycle interruption and stop/revoke/remove scenarios.
5. Verify the runtime is stopped and all one-shot approvals are consumed/cleared after each scenario.
6. Capture final logs and compare the toolbar baseline; do not build/sign/install or publish a new APK as part of this acceptance plan.

## Current acceptance boundary

The repository's JVM tests and instrumentation-source compilation are CI evidence only. They do not prove that the sandbox starts or enforces these limits on a physical device. Physical-device acceptance remains **pending** until an approved candidate is installed through the separately authorised process and the user separately authorises any individual test-plugin execution.


## Owner-effort boundary and remote-access status — 28 December 2026

The owner has explicitly requested that this continuation proceed without asking them to use ADB, a computer, or technical commands. The read-only inventory commands above are retained as operator reference only; they are not an instruction or request for the owner to execute them. Do not pause repository/CI work waiting for owner-run commands. If an authorised device-access bridge is not available to the development operator, leave live inventory and all device-only checks marked **pending / not run**. Do not infer live device values from prior context or CI. No physical-device acceptance may be claimed until direct device evidence is obtained through an authorised route.
