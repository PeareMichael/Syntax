import base64
import hashlib
import json
import os
import subprocess
import tempfile
import unittest
import zipfile
from pathlib import Path

from tools.build_syntax_plugin_package import (
    KEY_ID_PREFIX,
    PRIVATE_KEY_ENV,
    PackageBuildError,
    create_package,
)


class PluginPackageBuilderTests(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory(prefix="syntax-package-test-")
        self.root = Path(self.temporary.name)
        self.plugin_dir = self.root / "plugin-source"
        (self.plugin_dir / "plugin").mkdir(parents=True)
        self.entry = self.plugin_dir / "plugin" / "main.js"
        self.entry.write_text('"use strict";\n', encoding="utf-8")
        payload = self.entry.read_bytes()
        manifest = {
            "manifestVersion": 1,
            "id": "com.example.syntax.test",
            "version": "1.0.0",
            "name": "Test plugin",
            "description": "Ephemeral package-builder test fixture.",
            "publisher": {"id": "com.example.syntax", "displayName": "Test publisher"},
            "entry": "plugin/main.js",
            "runtime": {"name": "syntax-js-sandbox", "version": "1"},
            "hostApi": {"minimum": "1.0.0", "maximumExclusive": "2.0.0"},
            "requestedCapabilities": [],
            "dependencies": [],
            "files": [{
                "path": "plugin/main.js",
                "size": len(payload),
                "sha256": hashlib.sha256(payload).hexdigest(),
            }],
            "dataSchemaVersion": 1,
        }
        (self.plugin_dir / "manifest.json").write_text(
            json.dumps(manifest, indent=2) + "\n", encoding="utf-8"
        )

        self.private_der = self.root / "private.der"
        self.public_der = self.root / "public.der"
        pem = self.root / "private.pem"
        subprocess.run(["openssl", "genpkey", "-algorithm", "Ed25519", "-out", str(pem)],
                       check=True, capture_output=True)
        subprocess.run(["openssl", "pkcs8", "-topk8", "-nocrypt", "-in", str(pem),
                        "-outform", "DER", "-out", str(self.private_der)],
                       check=True, capture_output=True)
        subprocess.run(["openssl", "pkey", "-inform", "DER", "-in", str(self.private_der),
                        "-pubout", "-outform", "DER", "-out", str(self.public_der)],
                       check=True, capture_output=True)
        self.public_fingerprint = hashlib.sha256(self.public_der.read_bytes()).hexdigest()
        self.environment_before = os.environ.get(PRIVATE_KEY_ENV)
        os.environ[PRIVATE_KEY_ENV] = base64.b64encode(self.private_der.read_bytes()).decode("ascii")
        self.created_at = "2026-12-29T03:05:00Z"

    def tearDown(self):
        if self.environment_before is None:
            os.environ.pop(PRIVATE_KEY_ENV, None)
        else:
            os.environ[PRIVATE_KEY_ENV] = self.environment_before
        self.temporary.cleanup()

    def build(self, output):
        return create_package(
            self.plugin_dir, output, self.created_at, self.public_fingerprint
        )

    def test_builds_exact_signed_archive_and_verifies_detached_signature(self):
        output = self.root / "dist" / "test.syntax-plugin.zip"
        result = self.build(output)
        self.assertTrue(output.is_file())
        self.assertEqual(result["publisherKeyId"], KEY_ID_PREFIX + self.public_fingerprint)
        self.assertEqual(result["payloadFiles"], 1)
        self.assertEqual(result["payloadBytes"], len(self.entry.read_bytes()))

        payload_path = self.root / "payload-main.js"
        payload_path.write_bytes(self.entry.read_bytes())
        classes = self.root / "java-classes"
        classes.mkdir()
        repository_root = Path(__file__).resolve().parents[1]
        subprocess.run([
            "javac", "-d", str(classes),
            str(repository_root / "app/src/main/java/com/pearemichael/syntax/plugin/PluginStrictZipArchiveInspector.java"),
            str(repository_root / "tools/PluginStrictZipArchiveInspectorHarness.java"),
        ], check=True, capture_output=True)
        subprocess.run([
            "java", "-cp", str(classes),
            "com.pearemichael.syntax.plugin.PluginStrictZipArchiveInspectorHarness",
            str(output), str(payload_path),
        ], check=True, capture_output=True, text=True)

        with zipfile.ZipFile(output, "r") as archive:
            self.assertEqual(
                set(archive.namelist()),
                {
                    "manifest.json",
                    "plugin/main.js",
                    "META-INF/syntax/publisher.json",
                    "META-INF/syntax/publisher.sig",
                },
            )
            self.assertIsNone(archive.testzip())
            statement_bytes = archive.read("META-INF/syntax/publisher.json")
            signature = archive.read("META-INF/syntax/publisher.sig")
            self.assertEqual(len(signature), 64)
            statement = json.loads(statement_bytes)
            self.assertEqual(statement["pluginId"], "com.example.syntax.test")
            self.assertEqual(statement["publisherId"], "com.example.syntax")
            self.assertEqual(statement["keyId"], result["publisherKeyId"])

            canonical = json.dumps(
                statement, ensure_ascii=False, sort_keys=True, separators=(",", ":")
            ).encode("utf-8")
            canonical_path = self.root / "statement.canonical.json"
            signature_path = self.root / "publisher.sig"
            canonical_path.write_bytes(canonical)
            signature_path.write_bytes(signature)
            subprocess.run([
                "openssl", "pkeyutl", "-verify", "-rawin", "-pubin",
                "-inkey", str(self.public_der), "-keyform", "DER",
                "-in", str(canonical_path), "-sigfile", str(signature_path),
            ], check=True, capture_output=True)

    def test_builds_actual_universal_diagnostics_plugin_and_production_parser_accepts_it(self):
        repository_root = Path(__file__).resolve().parents[1]
        actual_plugin_dir = repository_root / "plugins" / "universal-diagnostics"
        actual_entry = actual_plugin_dir / "plugin" / "main.js"
        output = self.root / "dist" / "universal-diagnostics.syntax-plugin.zip"

        result = create_package(
            actual_plugin_dir, output, self.created_at, self.public_fingerprint
        )
        self.assertEqual(result["payloadFiles"], 1)
        self.assertEqual(result["payloadBytes"], actual_entry.stat().st_size)

        classes = self.root / "actual-plugin-java-classes"
        classes.mkdir()
        subprocess.run([
            "javac", "-d", str(classes),
            str(repository_root / "app/src/main/java/com/pearemichael/syntax/plugin/PluginStrictZipArchiveInspector.java"),
            str(repository_root / "tools/PluginStrictZipArchiveInspectorHarness.java"),
        ], check=True, capture_output=True)
        subprocess.run([
            "java", "-cp", str(classes),
            "com.pearemichael.syntax.plugin.PluginStrictZipArchiveInspectorHarness",
            str(output), str(actual_entry),
        ], check=True, capture_output=True, text=True)

        with zipfile.ZipFile(output, "r") as archive:
            self.assertEqual(set(archive.namelist()), {
                "manifest.json",
                "plugin/main.js",
                "META-INF/syntax/publisher.json",
                "META-INF/syntax/publisher.sig",
            })
            manifest = json.loads(archive.read("manifest.json"))
            statement = json.loads(archive.read("META-INF/syntax/publisher.json"))
            self.assertEqual(manifest["id"], "com.pearemichael.syntax.diagnostics")
            self.assertEqual(statement["pluginId"], manifest["id"])
            self.assertEqual(statement["pluginVersion"], manifest["version"])
            self.assertEqual(statement["keyId"], KEY_ID_PREFIX + self.public_fingerprint)
            self.assertEqual(archive.read("plugin/main.js"), actual_entry.read_bytes())

    def test_rejects_private_key_that_does_not_match_pinned_public_key(self):
        with self.assertRaisesRegex(PackageBuildError, "does not match"):
            create_package(
                self.plugin_dir, self.root / "wrong.zip", self.created_at, "0" * 64
            )
        self.assertFalse((self.root / "wrong.zip").exists())

    def test_rejects_payload_tampering_before_package_creation(self):
        self.entry.write_text("tampered();\n", encoding="utf-8")
        with self.assertRaisesRegex(PackageBuildError, "inventory mismatch"):
            self.build(self.root / "tampered.zip")
        self.assertFalse((self.root / "tampered.zip").exists())

    def test_rejects_unlisted_payload_files(self):
        (self.plugin_dir / "plugin" / "extra.js").write_text("extra();\n", encoding="utf-8")
        with self.assertRaisesRegex(PackageBuildError, "differ"):
            self.build(self.root / "extra.zip")
        self.assertFalse((self.root / "extra.zip").exists())

    def test_refuses_to_overwrite_existing_package(self):
        output = self.root / "existing.zip"
        output.write_bytes(b"preserve")
        with self.assertRaisesRegex(PackageBuildError, "overwrite"):
            self.build(output)
        self.assertEqual(output.read_bytes(), b"preserve")


if __name__ == "__main__":
    unittest.main()
