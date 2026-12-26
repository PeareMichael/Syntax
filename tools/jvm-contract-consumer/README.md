# SYNTAX JVM Contract Consumer

Standalone JVM-only contract consumer and simulator tests. This module is deliberately **not** included in `settings.gradle`, the Android app module, production source sets or app dependency graph.

## Requirements and execution

- JDK 17+
- Maven 3.9+
- Git with the immutable candidate commit object available locally
- Network access only to download pinned Maven Central dependencies on the first run; no GitHub credentials, Android SDK, emulator, device, signing key or release secret is needed.

From the repository root:

```sh
git fetch https://github.com/PeareMichael/Syntax.git d2ad1276fc4633f06011c1a1e254c1870d80bc8d
mvn -f tools/jvm-contract-consumer/pom.xml test
```

The test code reads the contract artifacts and fixture set using `git show <immutable-commit>:<path>`; it does not read mutable working-tree contract files. Before parsing anything it checks the immutable commit and all five required Git blob SHAs. A missing object, path, schema, fixture or mismatched SHA fails closed.

## Coverage

- JSON Schema Draft 2020-12 validation for every indexed positive fixture and expected rejection of every indexed negative-schema fixture.
- Semantic rejection checks for the indexed negative-semantic manifest fixtures.
- Descriptor / fixture-set version and protocol identity checks.
- Exact catalogue-method ↔ protocol request enum parity, unique method ownership and lifecycle capability enum parity.
- Protocol request/response ID, originating method and session correlation, duplicate outstanding ID rejection, unsolicited/late reply rejection and cross-session isolation.
- Capability declaration + explicit grant default-deny simulation, dispatch-time revocation, diagnostics foreground/user-launch gating and one-request-per-launch.
- Diagnostics response minimisation: opaque report ID and accepted marker only; report content never enters the plugin response.

The simulator is intentionally not a runtime broker. Tests do not prove Android permission enforcement, ZIP extraction safety, publisher trust/signature verification, JS sandbox isolation, native UI, clipboard/export handling or physical-device behaviour. The selected 0.2.0 pin is a test-harness baseline only; it does not migrate the production host from 0.1.0.

All dependencies are version-pinned. Maven Central dependency retrieval is unauthenticated. No application source, app Gradle files, Android modules, layouts or release configuration are modified by this module.
