# SYNTAX Plugin Protocol

**Protocol:** `syntax.plugin/1`  
**Status:** Draft companion to `PLUGIN_HOST_CONTRACT.md` version `0.1.0-draft`.

## 1. Transport and framing

The transport is a host-mediated, structured message channel between one plugin runtime session and the native host broker. It is not a network protocol and is never exposed to website JavaScript. The concrete Android transport adapter remains an implementation detail, but it must preserve message ordering, bounded framing, cancellation and session isolation.

Messages are UTF-8 JSON objects. Reject invalid UTF-8, non-object roots, duplicate JSON keys, unknown message types, oversized messages, excessive nesting, invalid identifiers and malformed values. The host must parse into bounded typed structures before dispatch. Prototype-sensitive keys are treated as ordinary data and never merged into privileged objects.

## 2. Common envelope

Every message contains exactly the fields required by its type. Unknown top-level fields are rejected in protocol v1.

Request:
```json
{
  "protocol": "syntax.plugin/1",
  "type": "request",
  "id": "r-000001",
  "method": "ui.panel.present",
  "params": { "title": "Diagnostics", "body": "Checks completed." }
}
```

Response:
```json
{
  "protocol": "syntax.plugin/1",
  "type": "response",
  "id": "r-000001",
  "ok": true,
  "result": { "presentation": "accepted" }
}
```

Error response:
```json
{
  "protocol": "syntax.plugin/1",
  "type": "response",
  "id": "r-000001",
  "ok": false,
  "error": { "code": "PERMISSION_DENIED", "message": "The required capability is not granted." }
}
```

Host event:
```json
{
  "protocol": "syntax.plugin/1",
  "type": "event",
  "event": "lifecycle.stop",
  "params": { "reason": "user_disabled" }
}
```

Request IDs are unique within a session, bounded strings and never reused while outstanding. The host rejects duplicate outstanding IDs. A response must match an outstanding request and the same session. Late, unsolicited or cross-session responses are discarded and counted as protocol violations. A plugin cannot choose its own trusted plugin ID, publisher identity, grants or session identity in a message; the host binds these out-of-band to the runtime instance.

## 3. Request methods

The v1 draft allowlist is intentionally small:

| Method | Capability | Purpose |
|---|---|---|
| `ui.panel.present` | `ui.panel.present` v1 | Ask host to display a bounded declarative information panel |
| `storage.get` | `storage.private` v1 | Read own namespaced persisted value |
| `storage.put` | `storage.private` v1 | Write own namespaced persisted value |
| `storage.delete` | `storage.private` v1 | Delete own namespaced persisted value |
| `health.summary.read` | `health.summary.read` v1 | Read the privacy-filtered host health summary |

A method is unavailable unless the manifest requests its corresponding capability and the user grants it. The broker checks the grant for every request. There is no generic filesystem, network, browser-history, cookie, DOM, arbitrary intent, shell, native-code, or reflection method in v1.

Storage is scoped to the authenticated plugin ID and declared schema version; caller-supplied namespace fields are forbidden. The host validates record size and schema on read and write.

## 4. Lifecycle events

Host-to-plugin events:

- `lifecycle.start`: includes host API version, plugin version, granted capability IDs/versions and a session-scoped opaque context.
- `lifecycle.stop`: includes a bounded reason; plugin must stop timers/tasks and release resources.
- `lifecycle.permission_changed`: reports grant/revocation changes; revoked methods are already blocked before delivery.
- `lifecycle.host_state_changed`: optional coarse state only; no browsing content.
- `lifecycle.storage_migration`: host-controlled migration request with old/new schema versions and bounded migration input.
- `lifecycle.update_pending`: informs the plugin that it is being stopped for staged update; it does not authorise update.

Events are ordered per session. The host may terminate a runtime after the stop deadline. Events are not proof that an operation succeeded; plugin code must use request responses.

## 5. Error model

The error object has exactly `code` and `message`; messages are bounded and must not contain secrets or stack traces. Stable codes:

- `INVALID_MESSAGE`
- `UNSUPPORTED_PROTOCOL`
- `UNKNOWN_METHOD`
- `INVALID_PARAMS`
- `PERMISSION_DENIED`
- `PLUGIN_DISABLED`
- `SESSION_CLOSED`
- `REQUEST_TIMEOUT`
- `RESOURCE_LIMIT`
- `STORAGE_QUOTA_EXCEEDED`
- `SCHEMA_MISMATCH`
- `HOST_UNAVAILABLE`
- `INTERNAL_ERROR`

Clients branch on codes, never message text. Unknown error codes are treated as `INTERNAL_ERROR`. Do not expose internal exception details.

## 6. Declarative panel shape

`ui.panel.present` accepts only:
```json
{
  "title": "Diagnostics",
  "body": "Four checks completed.",
  "severity": "info",
  "actions": []
}
```
Allowed severity values: `info`, `success`, `warning`, `error`. `actions` is an array of at most three host-defined action identifiers with bounded labels; v1 defines no destructive plugin actions. No HTML, URL, script, style, arbitrary native view or executable callback is accepted. The host escapes all text and owns rendering, accessibility and dismissal.

## 7. Cancellation, deadlines and limits

Every request is bounded by host-defined message/output limits and a deadline. Lifecycle stop and permission revocation cancel pending requests. The host drops late responses. The initial proposed limits are in `PLUGIN_PACKAGE_SPECIFICATION.md`; actual enforcement must be demonstrated on target devices.

## 8. Compatibility rules

A plugin must negotiate the protocol version declared by its manifest and host API compatibility range. Unsupported major protocol versions reject activation. Minor additive changes are permitted only through explicit schema evolution rules. Unknown methods and fields fail closed. No implicit fallback to an EXTENZA bridge or undocumented host API is permitted.


## 9. Machine-readable envelope schema

The draft JSON Schema for request, success response, error response and lifecycle event envelopes is `../../schemas/plugin-protocol.schema.json`. Method-specific parameters are constrained where defined. Session binding, request/response correlation, deadlines, capability authorization and ordering remain runtime broker checks and cannot be proven by validating one JSON message in isolation.

The schema is a draft and must pass independent Draft 2020-12 validation before it is treated as an executable contract.


## 10. Typed lifecycle payloads

The protocol schema now constrains the required payload fields for each v1 lifecycle event:
- `lifecycle.start`: host API version, plugin version, granted capability IDs/versions and opaque session context.
- `lifecycle.stop`: enumerated stop reason.
- `lifecycle.permission_changed`: capability ID, version and grant state.
- `lifecycle.host_state_changed`: coarse host state only.
- `lifecycle.storage_migration`: migration ID and old/new data-schema versions; the host controls migration sequencing.
- `lifecycle.update_pending`: target plugin version.

The host must still authenticate session binding and lifecycle ordering outside JSON Schema. The schema is at `../../schemas/plugin-protocol.schema.json`; it is a draft contract and requires independent conformance validation.
