# PMS strict ZIP inspection status — 26 December 2026

## Scope implemented on Device 1
- `PluginStrictZipArchiveInspector` reads and cross-checks the EOCD, central directory, local file headers, UTF-8/ASCII entry names, flags, methods, CRCs, sizes, data descriptors and local-record boundaries.
- Multi-disk and ZIP64 archives, encrypted entries, unsupported flags/methods, extra fields, comments on entries, unsafe paths, duplicate/case-colliding paths, file/directory collisions, unreferenced prefix/gap bytes and local/central overlaps are rejected.
- Stored and raw-DEFLATE payloads are bounded, decompressed, size-checked, CRC-checked and SHA-256 checked against an expected inventory.
- `PluginPackagePreflightService` links the existing descriptor/record consistency check and whole-archive size/SHA-256 check to the strict ZIP inspector.

## Hard security boundary
A successful result means **structure and byte inventory valid only**. It does not mean admitted, trusted, consented, installed or executable. Manifest semantics, publisher signature verification, trust-root policy, explicit user consent, capability grant, atomic installation/rollback, lifecycle/runtime isolation and removal of package bytes remain separate work. The service returns `admitted=false` even on success.

No production install path calls this service yet. No production contract version was changed. No APK, signing, trust enrolment, merge, release or device action was performed.

## Tests and CI
Focused JVM tests cover valid inventory, digest mismatch, undeclared/missing files, traversal, strict archive acceptance, prepended data rejection, corrupt central-directory rejection and the non-admitting preflight service. Run the existing no-emulator JVM suite and credential-free plugin contract workflow on the final branch head before treating this implementation as verified.
