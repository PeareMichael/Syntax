# PMS strict ZIP inspection status — 26 December 2026

## Scope implemented on Device 1
- `PluginStrictZipArchiveInspector` reads and cross-checks the EOCD, central directory, local file headers, UTF-8/ASCII entry names, flags, methods, CRCs, sizes, data descriptors and local-record boundaries.
- Multi-disk and ZIP64 archives, encrypted entries, unsupported flags/methods, extra fields, comments on entries, unsafe paths, duplicate/case-colliding paths, file/directory collisions, unreferenced prefix/gap bytes and local/central overlaps are rejected.
- Stored and raw-DEFLATE payloads are bounded, decompressed, size-checked, CRC-checked and SHA-256 checked against an expected inventory.
- `PluginPackageManifestValidator` enforces strict UTF-8/no-BOM, duplicate-key rejection, exact manifest fields, plugin identity/version binding, runtime and host API range, host-supplied capability allowlist, empty v1 dependencies, sorted exact payload inventory and entry-point membership.
- `PluginPublisherStatementValidator` checks exact publisher-statement fields, UTC timestamp shape, Ed25519 profile marker, manifest identity binding, exact raw-manifest SHA-256 and RFC 8785-compatible canonical payload-inventory digest.
- `PluginPackagePreflightService` links descriptor/record consistency, whole-archive size/SHA-256, manifest semantics, publisher-statement bindings and strict ZIP byte inventory.

## Hard security boundary
A successful result means **structure and byte inventory valid only**. It does not mean admitted, trusted, consented, installed or executable. Manifest semantics, publisher signature verification, trust-root policy, explicit user consent, capability grant, atomic installation/rollback, lifecycle/runtime isolation and removal of package bytes remain separate work. The service returns `admitted=false` even on success.

No production install path calls this service yet. No production contract version was changed. No APK, signing, trust enrolment, merge, release or device action was performed.

## Tests and CI
Focused JVM tests cover valid inventory, digest mismatch, undeclared/missing files, traversal, strict archive acceptance, prepended data rejection, corrupt central-directory rejection and the non-admitting preflight service. Run the existing no-emulator JVM suite and credential-free plugin contract workflow on the final branch head before treating this implementation as verified.


## 27 December 2026 — corrupt trust-store regression coverage

- Added a JVM regression test, `corruptPublisherTrustStoreFailsClosedForLookupAndEnrollment`, to verify malformed persisted publisher-trust data fails closed.
- The test asserts that lookup does not treat corrupt trust data as an empty store, explicit enrollment does not overwrite the corrupt file, and the original bytes remain unchanged.
- Test commit: `9e7dbb2352aaa24efb848e416dc3c028a8a02dec`.
- Test source was read back from the Device 1 preflight branch after writing.
- **Validation boundary:** this new test has not yet been executed. The previous 111-test CI result applies to the earlier head `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce` only. Do not count this regression as passed until no-emulator JVM CI runs successfully on the new branch head.
- This is test-only hardening. It does not enable package admission, trust enrollment UI, installation, runtime, or execution. No production contract migration, key enrollment, APK build, merge, release or device testing was performed.


## 27 December 2026 — publisher trust-store bounded reads

- Hardened `LocalPluginPublisherTrustStore.readAll()` against file-growth races: persisted trust data is now streamed through a bounded reader that refuses to consume more than the 256 KiB limit, rather than trusting a prior `File.length()` check followed by an unbounded `readAllBytes()` allocation.
- Trust-store reads now reject symbolic links and non-regular files rather than following unexpected file types.
- Added JVM regression coverage for an oversized persisted trust file.
- Source commit: `9688fc3f8d673035b7afe68dbe1769eef5bac5b1`.
- Test commit / branch head at this checkpoint: `83df9133ac42b71eb69c98c747858040b28ef915`.
- Both changed source and test files were written through GitHub; final read-back and exact-head CI are the next verification gates.
- **Not yet executed:** the oversized-file regression and earlier corrupt-store regression. Previous 111-test evidence remains tied to the earlier source head only.
- This remains trust-store hardening, not package admission or installation. No APK build, signing, merge, release, contract migration or device test was performed.


## 27 December 2026 — reject linked or special package source files

- The private-staging preflight entry points now reject a symbolic-link source and any source that is not a regular file (checked without following links) before opening it.
- Added JVM regression coverage confirming a symlink to an otherwise valid package is rejected, no staged file remains, and the result remains non-admitting.
- This is a source-file boundary hardening step only. It does not close all possible filesystem races on a concurrently mutable source path, and it does not establish admission, consent, installation, rollback or execution.
- Exact source/test/documentation commits and latest-head CI evidence must be read back before treating this increment as verified.


## 27 December 2026 — persistent verified staging primitive

- Added `PluginPackageStagingStore` as a separate host-side primitive. It copies a regular non-link source into a fresh app-private staging directory, enforces the descriptor and archive size bounds while streaming, hashes the copied bytes, fsyncs the temporary file, and requires atomic publication into its final staging name.
- The API returns a handle to the staged copy and supports explicit deletion of that issued handle. It never changes plugin metadata state and does not admit, install, activate, or execute a package.
- Added JVM test source for verified copy/delete, digest mismatch cleanup, and symbolic-link source rejection.
- Important remaining review items: concurrent source-path replacement resistance, directory/file permission hardening, crash recovery/orphan cleanup, cross-process locking, and installer transaction semantics. No tests are claimed passed until a latest-head workflow reports results.


## 27 December 2026 — staging ownership hardening and explicit install consent

- Staging now opens source bytes with a no-follow link option, restricts the staging directory and package files to the app's OS account, serializes in-process stage/delete operations, and binds each staged handle to the store instance that issued it. A different store instance cannot use that handle to delete the staged package.
- Added regression coverage for cross-instance handle rejection.
- Added a separate `LocalPluginInstallConsentStore`. Consent is persisted against the exact tuple of plugin ID, publisher ID, version and SHA-256 digest, with timestamp; it supports exact-match lookup and revocation. Corrupt or linked stores fail closed, and writes require atomic replacement.
- The consent API is intentionally separate from capability permissions and preflight. Its explicit-record method must only be invoked by a future user-confirmation UI action. It does not itself admit, install or activate packages.
- Not yet implemented: safe crash-orphan recovery (must avoid deleting active cross-process staging files), a cross-process lock, durable installation transaction journal, and a production UI caller for explicit consent. Source-path replacement races are reduced by no-follow open but still require platform-specific validation on target Android/filesystem.
- Latest-head tests remain unexecuted unless a matching CI run reports otherwise.


## 27 December 2026 — cross-process staging recovery and host consent confirmation

- The persistent staging store now serializes stage/delete operations using both an in-process monitor and an OS file lock in the private staging directory. While holding that lock, each operation recovers abandoned files matching only the store's exact `syntax-package-*.part` temporary naming convention. The lock is released automatically on process termination, so a later operation can safely recover interrupted writes without racing another cooperating process.
- Added regression coverage proving a stale partial is removed, unrelated files are preserved, and staged bytes can be revalidated before consent. The symlink regression now correctly accepts that early rejection may leave the staging directory uncreated.
- Staged package handles expose an integrity recheck (regular non-link file, exact length and SHA-256). The host consent confirmation dialog displays plugin ID, publisher, version and digest, rechecks the staged bytes after the user confirms, and persists consent only after that recheck. Cancellation records nothing.
- Consent persistence now uses an OS file lock, owner-only directory/file/lock permissions, unique synced temporary files, atomic replacement, and lock-protected cleanup of abandoned consent temporary files. Dangling consent-store symlinks fail closed.
- The confirmation dialog is a host UI boundary for a future package-import/preflight flow. The current PMS screen has no package-import workflow, so there is intentionally no automatic caller yet. Consent remains separate from capability grants and is not admission, installation, activation or execution.
- Remaining: platform validation of Java NIO no-follow and file-lock behavior on supported Android filesystems; parent-directory fsync durability; explicit package-import/preflight screen wiring; a transaction journal and real host admission/install/rollback implementation. No crash recovery is attempted outside the private staging directory's cooperative file lock.
- CI must be read against the exact latest commit; no test result is inferred from source edits or compilation.

- Crash recovery boundary: abandoned `.part` files are safely recoverable under the cross-process lock. A crash after atomic publication of a final `.zip` but before the caller receives its handle can leave an unreferenced staged object. It is deliberately not auto-deleted: the store has no durable active-handle registry or transaction journal yet, and deleting an apparently unused final package could invalidate a live staged handle. A future transaction journal/lease design must resolve this before claiming complete orphan cleanup.


## 27 December 2026 — durable staging journal and host package-review flow

- CI run `52037078098` completed with 123 tests and two failures. Both were staging-test assertion defects: the symlink test assumed a directory existed after early rejection; the digest-mismatch test expected an empty directory despite the persistent lock file. The tests now assert no staged `.zip` or `.part` payload while allowing the lock file and absent directory.
- Each successfully published staged package now receives a small versioned `.record` journal binding the UUID package filename to its SHA-256 digest and byte length. The journal is written to a unique temporary file, flushed/synced, then atomically published while holding the cross-process staging lock.
- `recover(stagingId)` reopens a package after process restart only when the bounded journal parses, the staged object is a regular non-link file, and exact size and SHA-256 match. Deletion removes both package and journal. Recovery rejects corrupt/tampered journals.
- On the next locked staging operation, orphaned `.part` files and UUID-named final `.zip` objects without a journal are removed; orphan journals without payloads are removed. Objects with an existing journal are retained for explicit recovery and integrity verification.
- Added tests for cross-instance restart recovery, orphan final-object cleanup and corrupt journal rejection.
- PMS now offers **Review package and consent** for an existing AVAILABLE or INSTALL_FAILED metadata record. It opens the Android document picker, copies the selected ZIP into a bounded app-private temporary source, creates a durable verified staged copy, runs host preflight against that staged copy, requires an active host-enrolled publisher signature, then shows the explicit exact-package consent dialog. Cancel/failure removes the staged package; successful consent leaves the staged object recoverable for a future separately approved install transaction.
- The import path currently supplies an empty supported-capability map. This is deliberately fail-closed: packages requesting capabilities are rejected until the host capability catalogue is wired into this flow. The user cannot use the import screen to grant capabilities. The host API value is the current 1.0.0 baseline.
- The confirmation stores consent only. It does not create/update a PluginRecord, admit, install, enable, grant capabilities, activate or execute the package. The existing metadata record must already exist and match the selected package's plugin ID, package name and version.
- Remaining: verify Java NIO file locks/no-follow behaviour on supported Android versions/filesystems; consider parent-directory fsync for power-loss durability; replace the empty capability map with the authoritative host catalogue; implement a durable install transaction journal, admission, installation and rollback. A journalled staged package can persist across process restart but remains inert until a future separately approved installation transaction.
- The corrected unit tests and latest Android-source compilation are pending CI on the new commit. No APK assembly or emulator is part of that validation.


### Follow-up corrections and validation state

- The first CI run on the revised staging tests exposed the two assertion defects recorded above. The corrected assertions now ignore the persistent lock file and safely handle a directory that does not exist.
- Review of the new journal code caught and corrected an escaped-newline serialization issue before treating journal recovery as valid. The writer now stores actual line separators; the bounded parser requires the exact four-field, newline-terminated format.
- The host package-review action is wired into the existing Plugin Management Activity for an existing metadata record. It uses Android's document picker, bounded private copying, durable staging, staged-byte integrity validation, strict manifest/ZIP preflight, active publisher-key verification, and then the explicit consent dialog.
- The package-review path uses an empty host capability catalogue for now. That is a deliberate fail-closed limitation, not a grant: packages requesting any capability will not pass until the authoritative catalogue is integrated.
- CI on the exact final head is still pending. Previous run `52037078098` failed before these latest corrections; its result must not be presented as validation of the new head.
