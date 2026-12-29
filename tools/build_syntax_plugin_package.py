#!/usr/bin/env python3
"""Build a signed syntax-plugin-zip/1 package from a validated plugin source directory.

Signing is an explicit, separate action. The private PKCS#8 Ed25519 key is read only
from an environment variable, checked against the pinned public-key fingerprint,
and never written to the repository or printed. This tool does not publish, install,
enroll trust, or execute the package.
"""
from __future__ import annotations

import argparse
import base64
import hashlib
import json
import os
import re
import stat
import subprocess
import tempfile
import zipfile
from datetime import datetime
from pathlib import Path
from typing import Any

MAX_ARCHIVE_BYTES = 25 * 1024 * 1024
MAX_FILE_BYTES = 5 * 1024 * 1024
MAX_TOTAL_PAYLOAD_BYTES = 50 * 1024 * 1024
MAX_MANIFEST_BYTES = 64 * 1024
MAX_PUBLISHER_BYTES = 16 * 1024
KEY_ID_PREFIX = "ed25519-sha256-"
PRIVATE_KEY_ENV = "SYNTAX_DEV_PLUGIN_ED25519_PRIVATE_KEY_PKCS8_BASE64"
PATH_RE = re.compile(r"^plugin/[A-Za-z0-9._/-]+$")
UTC_RE = re.compile(r"^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?Z$")


class PackageBuildError(Exception):
    pass


def reject_duplicate_keys(pairs: list[tuple[str, Any]]) -> dict[str, Any]:
    result: dict[str, Any] = {}
    for key, value in pairs:
        if key in result:
            raise PackageBuildError(f"duplicate JSON key: {key}")
        result[key] = value
    return result


def reject_constant(value: str) -> None:
    raise PackageBuildError(f"non-JSON numeric constant: {value}")


def strict_json(raw: bytes, label: str, limit: int) -> dict[str, Any]:
    if not raw or len(raw) > limit:
        raise PackageBuildError(f"{label} size is invalid")
    if raw.startswith(b"\xef\xbb\xbf"):
        raise PackageBuildError(f"{label} must not contain a UTF-8 BOM")
    try:
        value = json.loads(
            raw.decode("utf-8", errors="strict"),
            object_pairs_hook=reject_duplicate_keys,
            parse_constant=reject_constant,
        )
    except (UnicodeDecodeError, json.JSONDecodeError) as error:
        raise PackageBuildError(f"{label} is not strict UTF-8 JSON: {error}") from error
    if not isinstance(value, dict):
        raise PackageBuildError(f"{label} root must be an object")
    return value


def canonical_json(value: Any) -> bytes:
    return json.dumps(
        value, ensure_ascii=False, allow_nan=False, sort_keys=True, separators=(",", ":")
    ).encode("utf-8", errors="strict")


def sha256(raw: bytes) -> str:
    return hashlib.sha256(raw).hexdigest()


def validate_manifest_schema(manifest: dict[str, Any]) -> None:
    try:
        from jsonschema import Draft202012Validator
    except ImportError as error:
        raise PackageBuildError("the pinned jsonschema build dependency is required") from error
    schema_path = Path(__file__).resolve().parents[1] / "schemas" / "plugin-manifest.schema.json"
    schema = strict_json(schema_path.read_bytes(), "plugin manifest schema", MAX_MANIFEST_BYTES)
    validator = Draft202012Validator(schema)
    errors = sorted(validator.iter_errors(manifest), key=lambda item: list(map(str, item.absolute_path)))
    if errors:
        detail = "; ".join(
            f"{'/'.join(map(str, item.absolute_path)) or '<root>'}: {item.message}"
            for item in errors[:5]
        )
        raise PackageBuildError(f"manifest does not match the v1 schema: {detail}")


def safe_payload_path(path: Any) -> bool:
    if not isinstance(path, str) or not PATH_RE.fullmatch(path):
        return False
    if "\\" in path or ":" in path or path.startswith("/") or path.endswith("/"):
        return False
    parts = path.split("/")
    if len(parts) < 2 or parts[0] != "plugin":
        return False
    reserved = {"CON", "PRN", "AUX", "NUL", *(f"COM{i}" for i in range(1, 10)),
                *(f"LPT{i}" for i in range(1, 10))}
    for part in parts[1:]:
        if part in {"", ".", ".."} or part.endswith((".", " ")):
            return False
        if part.split(".", 1)[0].upper() in reserved:
            return False
    return True


def validate_created_at(value: str) -> str:
    if not UTC_RE.fullmatch(value):
        raise PackageBuildError("createdAt must be RFC 3339 UTC with a trailing Z")
    try:
        parsed = datetime.fromisoformat(value[:-1] + "+00:00")
    except ValueError as error:
        raise PackageBuildError("createdAt is not a valid UTC timestamp") from error
    if parsed.utcoffset() is None or parsed.utcoffset().total_seconds() != 0:
        raise PackageBuildError("createdAt must be UTC")
    return value


def load_and_verify_payload(plugin_dir: Path, manifest_bytes: bytes) -> tuple[dict[str, Any], dict[str, bytes]]:
    manifest = strict_json(manifest_bytes, "manifest.json", MAX_MANIFEST_BYTES)
    validate_manifest_schema(manifest)
    if manifest.get("manifestVersion") != 1 or manifest.get("dependencies") != []:
        raise PackageBuildError("unsupported manifest version or non-empty dependencies")
    plugin_id = manifest.get("id")
    version = manifest.get("version")
    publisher = manifest.get("publisher")
    if not isinstance(plugin_id, str) or not isinstance(version, str) or not isinstance(publisher, dict):
        raise PackageBuildError("manifest identity fields are invalid")
    publisher_id = publisher.get("id")
    if not isinstance(publisher_id, str):
        raise PackageBuildError("manifest publisher ID is missing")
    if manifest.get("runtime") != {"name": "syntax-js-sandbox", "version": "1"}:
        raise PackageBuildError("unsupported plugin runtime")
    if not isinstance(manifest.get("hostApi"), dict):
        raise PackageBuildError("hostApi declaration is missing")

    files = manifest.get("files")
    entry = manifest.get("entry")
    if not isinstance(files, list) or not files or len(files) > 200:
        raise PackageBuildError("manifest payload inventory count is invalid")
    if not isinstance(entry, str):
        raise PackageBuildError("manifest entry is missing")

    payload: dict[str, bytes] = {}
    previous_path: bytes | None = None
    total = 0
    for item in files:
        if not isinstance(item, dict) or set(item) != {"path", "size", "sha256"}:
            raise PackageBuildError("manifest inventory record fields are invalid")
        path = item["path"]
        size = item["size"]
        digest = item["sha256"]
        if not safe_payload_path(path):
            raise PackageBuildError(f"unsafe payload path: {path!r}")
        path_bytes = path.encode("ascii")
        if previous_path is not None and path_bytes <= previous_path:
            raise PackageBuildError("manifest inventory must be sorted by ascending ASCII path")
        previous_path = path_bytes
        if not isinstance(size, int) or isinstance(size, bool) or size < 0 or size > MAX_FILE_BYTES:
            raise PackageBuildError(f"payload size is invalid: {path}")
        if not isinstance(digest, str) or not re.fullmatch(r"[a-f0-9]{64}", digest):
            raise PackageBuildError(f"payload digest is invalid: {path}")
        file_path = plugin_dir.joinpath(*path.split("/"))
        if file_path.is_symlink() or not file_path.is_file():
            raise PackageBuildError(f"payload is missing or is not a regular file: {path}")
        raw = file_path.read_bytes()
        if len(raw) != size or sha256(raw) != digest:
            raise PackageBuildError(f"payload inventory mismatch: {path}")
        total += len(raw)
        if total > MAX_TOTAL_PAYLOAD_BYTES:
            raise PackageBuildError("total payload size limit exceeded")
        payload[path] = raw

    if entry not in payload:
        raise PackageBuildError("entrypoint is not present in the declared inventory")

    payload_root = plugin_dir / "plugin"
    actual: set[str] = set()
    if not payload_root.is_dir() or payload_root.is_symlink():
        raise PackageBuildError("plugin payload directory is missing or unsafe")
    for path in payload_root.rglob("*"):
        if path.is_symlink():
            raise PackageBuildError("symlinks are not permitted in plugin payloads")
        if path.is_file():
            actual.add(path.relative_to(plugin_dir).as_posix())
        elif not path.is_dir():
            raise PackageBuildError("special files are not permitted in plugin payloads")
    if actual != set(payload):
        raise PackageBuildError(
            f"payload directory and manifest inventory differ: extra={sorted(actual-set(payload))}, "
            f"missing={sorted(set(payload)-actual)}"
        )
    return manifest, payload


def run_openssl(args: list[str]) -> None:
    try:
        subprocess.run(args, check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    except FileNotFoundError as error:
        raise PackageBuildError("OpenSSL is required to sign the package") from error
    except subprocess.CalledProcessError as error:
        # Never include command output: it could contain sensitive key diagnostics.
        raise PackageBuildError("OpenSSL could not process the development signing key") from error


def create_package(plugin_dir: Path, output: Path, created_at: str,
                   expected_public_fingerprint: str) -> dict[str, Any]:
    if not re.fullmatch(r"[a-f0-9]{64}", expected_public_fingerprint):
        raise PackageBuildError("expected public-key fingerprint must be 64 lowercase hex characters")
    created_at = validate_created_at(created_at)
    output.parent.mkdir(parents=True, exist_ok=True)
    if output.exists() or output.is_symlink():
        raise PackageBuildError("refusing to overwrite an existing package output")
    key_text = os.environ.get(PRIVATE_KEY_ENV, "")
    key_text = "".join(key_text.split())
    if not key_text or not re.fullmatch(r"[A-Za-z0-9+/]+={0,2}", key_text):
        raise PackageBuildError(f"{PRIVATE_KEY_ENV} is missing or is not valid Base64")
    try:
        private_der = base64.b64decode(key_text, validate=True)
    except ValueError as error:
        raise PackageBuildError(f"{PRIVATE_KEY_ENV} is not valid Base64") from error
    if not private_der or len(private_der) > 4096:
        raise PackageBuildError("PKCS#8 private key size is invalid")

    manifest_bytes = (plugin_dir / "manifest.json").read_bytes()
    if len(manifest_bytes) > MAX_MANIFEST_BYTES:
        raise PackageBuildError("manifest size limit exceeded")
    manifest, payload = load_and_verify_payload(plugin_dir, manifest_bytes)
    inventory = manifest["files"]
    canonical_inventory = canonical_json([
        {"path": item["path"], "sha256": item["sha256"], "size": item["size"]}
        for item in sorted(inventory, key=lambda item: item["path"].encode("ascii"))
    ])

    with tempfile.TemporaryDirectory(prefix="syntax-plugin-sign-") as temporary:
        temp = Path(temporary)
        private_path = temp / "publisher-private.der"
        public_path = temp / "publisher-public.der"
        canonical_path = temp / "publisher-canonical.json"
        signature_path = temp / "publisher.sig"
        private_path.write_bytes(private_der)
        os.chmod(private_path, stat.S_IRUSR | stat.S_IWUSR)

        run_openssl([
            "openssl", "pkey", "-inform", "DER", "-in", str(private_path),
            "-pubout", "-outform", "DER", "-out", str(public_path)
        ])
        public_der = public_path.read_bytes()
        fingerprint = sha256(public_der)
        if fingerprint != expected_public_fingerprint:
            raise PackageBuildError("development private key does not match the pinned public key")
        key_id = KEY_ID_PREFIX + fingerprint

        statement = {
            "format": "syntax-publisher-statement/1",
            "pluginId": manifest["id"],
            "pluginVersion": manifest["version"],
            "publisherId": manifest["publisher"]["id"],
            "manifestSha256": sha256(manifest_bytes),
            "payloadInventorySha256": sha256(canonical_inventory),
            "packageFormat": "syntax-plugin-zip/1",
            "keyId": key_id,
            "createdAt": created_at,
            "signatureAlgorithm": "Ed25519",
        }
        statement_bytes = canonical_json(statement)
        if len(statement_bytes) > MAX_PUBLISHER_BYTES:
            raise PackageBuildError("publisher statement size limit exceeded")
        canonical_path.write_bytes(statement_bytes)
        run_openssl([
            "openssl", "pkeyutl", "-sign", "-rawin",
            "-inkey", str(private_path), "-keyform", "DER",
            "-in", str(canonical_path), "-out", str(signature_path)
        ])
        signature = signature_path.read_bytes()
        if len(signature) != 64:
            raise PackageBuildError("Ed25519 signature must be exactly 64 bytes")
        run_openssl([
            "openssl", "pkeyutl", "-verify", "-rawin", "-pubin",
            "-inkey", str(public_path), "-keyform", "DER",
            "-in", str(canonical_path), "-sigfile", str(signature_path)
        ])

        output.parent.mkdir(parents=True, exist_ok=True)
        if output.exists() or output.is_symlink():
            raise PackageBuildError("refusing to overwrite an existing package output")
        entries: dict[str, bytes] = {
            "manifest.json": manifest_bytes,
            "META-INF/syntax/publisher.json": statement_bytes,
            "META-INF/syntax/publisher.sig": signature,
            **payload,
        }
        if len(entries) > 205:
            raise PackageBuildError("ZIP entry count limit exceeded")
        with tempfile.TemporaryDirectory(prefix=".syntax-package-", dir=output.parent) as build_directory:
            temporary_archive = Path(build_directory) / "package.zip"
            with zipfile.ZipFile(temporary_archive, "w", compression=zipfile.ZIP_STORED, allowZip64=False) as archive:
                archive.comment = b""
                for name in sorted(entries):
                    info = zipfile.ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
                    info.compress_type = zipfile.ZIP_STORED
                    info.create_system = 3
                    info.external_attr = (stat.S_IFREG | 0o644) << 16
                    info.extra = b""
                    info.comment = b""
                    archive.writestr(info, entries[name])

            if temporary_archive.stat().st_size > MAX_ARCHIVE_BYTES:
                raise PackageBuildError("compressed package size limit exceeded")
            with zipfile.ZipFile(temporary_archive, "r") as archive:
                names = archive.namelist()
                if len(names) != len(set(names)) or set(names) != set(entries):
                    raise PackageBuildError("built archive entry set is not exact")
                bad_entry = archive.testzip()
                if bad_entry is not None:
                    raise PackageBuildError("built archive failed CRC verification")
            try:
                os.link(temporary_archive, output)
            except FileExistsError as error:
                raise PackageBuildError("refusing to overwrite an existing package output") from error

    return {
        "path": str(output),
        "size": output.stat().st_size,
        "sha256": sha256(output.read_bytes()),
        "publisherKeyId": key_id,
        "publisherPublicKeySha256": fingerprint,
        "payloadFiles": len(payload),
        "payloadBytes": sum(len(item) for item in payload.values()),
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--plugin-dir", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--created-at", required=True)
    parser.add_argument("--expected-public-key-sha256", required=True)
    args = parser.parse_args()
    try:
        result = create_package(
            args.plugin_dir.resolve(),
            args.output.resolve(),
            args.created_at,
            args.expected_public_key_sha256,
        )
    except (PackageBuildError, OSError, ValueError) as error:
        print(f"ERROR: {error}")
        return 1
    print("PASS: signed development plugin package built and self-verified")
    for key, value in result.items():
        print(f"{key}: {value}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
