#!/usr/bin/env python3
"""Credential-free structural and semantic checks for the SYNTAX draft plugin contract.

This validates JSON/schema/fixture consistency only. It does not establish publisher trust,
package safety, runtime isolation, broker authorization, or Android device behaviour.
"""
from __future__ import annotations

import json
import re
import sys
from datetime import datetime
from pathlib import Path
from typing import Any

from jsonschema import Draft202012Validator, FormatChecker

ROOT = Path(__file__).resolve().parents[1]
MAX_JSON_BYTES = 1_048_576
MAX_JSON_DEPTH = 32
SCHEMA_PATHS = {
    "manifest": "schemas/plugin-manifest.schema.json",
    "protocol": "schemas/plugin-protocol.schema.json",
    "publisher": "schemas/publisher-statement.schema.json",
    "catalogue": "schemas/plugin-capability-catalogue.schema.json",
}


class ContractError(Exception):
    pass


def reject_constant(value: str) -> None:
    raise ContractError(f"non-JSON numeric constant {value!r}")


def unique_object(pairs: list[tuple[str, Any]]) -> dict[str, Any]:
    result: dict[str, Any] = {}
    for key, value in pairs:
        if key in result:
            raise ContractError(f"duplicate JSON object key {key!r}")
        result[key] = value
    return result


def check_depth(value: Any, depth: int = 0) -> None:
    if depth > MAX_JSON_DEPTH:
        raise ContractError(f"JSON nesting exceeds {MAX_JSON_DEPTH}")
    if isinstance(value, dict):
        for key, child in value.items():
            key.encode("utf-8", errors="strict")
            check_depth(child, depth + 1)
    elif isinstance(value, list):
        for child in value:
            check_depth(child, depth + 1)
    elif isinstance(value, str):
        value.encode("utf-8", errors="strict")


def load_json(relative: str) -> Any:
    path = ROOT / relative
    raw = path.read_bytes()
    if len(raw) > MAX_JSON_BYTES:
        raise ContractError(f"{relative}: exceeds {MAX_JSON_BYTES} bytes")
    if raw.startswith(b"\xef\xbb\xbf"):
        raise ContractError(f"{relative}: UTF-8 BOM is forbidden")
    try:
        value = json.loads(
            raw.decode("utf-8", errors="strict"),
            object_pairs_hook=unique_object,
            parse_constant=reject_constant,
        )
        check_depth(value)
        return value
    except (UnicodeDecodeError, json.JSONDecodeError, ContractError) as error:
        raise ContractError(f"{relative}: {error}") from error


FORMAT_CHECKER = FormatChecker()


@FORMAT_CHECKER.checks("date-time")
def valid_rfc3339_datetime(value: Any) -> bool:
    if not isinstance(value, str):
        return True
    if not re.fullmatch(
        r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?(?:Z|[+-]\d{2}:\d{2})",
        value,
    ):
        return False
    try:
        datetime.fromisoformat(value[:-1] + "+00:00" if value.endswith("Z") else value)
        return True
    except ValueError:
        return False


def schema_validator(schema: dict[str, Any], label: str) -> Draft202012Validator:
    Draft202012Validator.check_schema(schema)
    return Draft202012Validator(schema, format_checker=FORMAT_CHECKER)


def schema_errors(validator: Draft202012Validator, instance: Any) -> list[str]:
    errors = sorted(validator.iter_errors(instance), key=lambda error: list(map(str, error.absolute_path)))
    return [
        f"{'/'.join(map(str, error.absolute_path)) or '<root>'}: {error.message}"
        for error in errors
    ]


def schema_for_fixture(name: str) -> str:
    if name.startswith("manifest."):
        return "manifest"
    if name.startswith("protocol."):
        return "protocol"
    if name.startswith("publisher-statement."):
        return "publisher"
    raise ContractError(f"fixture has no schema family: {name}")


def semver_tuple(value: str) -> tuple[int, int, int]:
    if not isinstance(value, str) or not re.fullmatch(
        r"(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)", value
    ):
        raise ValueError(f"not strict core SemVer: {value!r}")
    return tuple(int(part) for part in value.split("."))


def manifest_semantic_errors(
    manifest: dict[str, Any],
    catalogue: dict[str, Any],
    descriptor: dict[str, Any],
    publisher_statement: dict[str, Any],
) -> list[str]:
    errors: list[str] = []
    try:
        minimum = semver_tuple(manifest["hostApi"]["minimum"])
        maximum = semver_tuple(manifest["hostApi"]["maximumExclusive"])
        if minimum >= maximum:
            errors.append("hostApi.minimum must be lower than maximumExclusive")
        host_version = semver_tuple(descriptor["hostApi"]["version"])
        if not minimum <= host_version < maximum:
            errors.append("host API version must satisfy minimum <= host < maximumExclusive")
    except (KeyError, TypeError, ValueError) as error:
        errors.append(f"invalid host API range: {error}")

    manifest_publisher = manifest.get("publisher", {})
    if manifest.get("id") != publisher_statement.get("pluginId"):
        errors.append("manifest id must match publisher statement pluginId")
    if manifest.get("version") != publisher_statement.get("pluginVersion"):
        errors.append("manifest version must match publisher statement pluginVersion")
    if manifest_publisher.get("id") != publisher_statement.get("publisherId"):
        errors.append("manifest publisher.id must match publisher statement publisherId")

    expected_runtime = descriptor.get("runtime", {})
    actual_runtime = manifest.get("runtime", {})
    if (
        actual_runtime.get("name") != expected_runtime.get("id")
        or actual_runtime.get("version") != expected_runtime.get("version")
    ):
        errors.append("manifest runtime name/version does not match the host contract")

    requested = manifest.get("requestedCapabilities", [])
    requested_ids = [item.get("id") for item in requested if isinstance(item, dict)]
    if len(requested_ids) != len(set(requested_ids)):
        errors.append("requested capability IDs must be unique")

    supported = {
        (item.get("id"), item.get("version"))
        for item in catalogue.get("capabilities", [])
        if isinstance(item, dict)
    }
    for item in requested:
        if isinstance(item, dict) and (item.get("id"), item.get("version")) not in supported:
            errors.append(
                f"unsupported capability/version: {item.get('id')!r} v{item.get('version')!r}"
            )

    files = manifest.get("files", [])
    paths = [item.get("path") for item in files if isinstance(item, dict)]
    entry = manifest.get("entry")
    if paths.count(entry) != 1:
        errors.append("entry must match exactly one declared inventory path")
    if paths != sorted(paths, key=lambda value: value.encode("ascii", errors="strict")):
        errors.append("file inventory must be sorted by ascending ASCII path bytes")
    if len(paths) != len(set(paths)):
        errors.append("file inventory paths must be unique")
    canonical_paths: list[str] = []
    reserved_device_names = {
        "CON", "PRN", "AUX", "NUL",
        *(f"COM{number}" for number in range(1, 10)),
        *(f"LPT{number}" for number in range(1, 10)),
    }
    for path in paths:
        if not isinstance(path, str):
            errors.append(f"non-canonical inventory path: {path!r}")
            continue
        try:
            path.encode("ascii", errors="strict")
        except UnicodeEncodeError:
            errors.append(f"inventory path must be ASCII: {path!r}")
            continue
        if not re.fullmatch(r"plugin/[A-Za-z0-9._/-]+", path):
            errors.append(f"non-canonical inventory path: {path!r}")
            continue
        segments = path.split("/")
        if (
            not path.startswith("plugin/")
            or path.endswith("/")
            or any(segment in {"", ".", ".."} for segment in segments)
        ):
            errors.append(f"non-canonical inventory path: {path!r}")
            continue
        invalid_segment = False
        for segment in segments:
            if segment.endswith(".") or segment.endswith(" "):
                errors.append(f"inventory path segment has a trailing dot or space: {path!r}")
                invalid_segment = True
                break
            device_stem = segment.split(".", 1)[0].upper()
            if device_stem in reserved_device_names:
                errors.append(f"inventory path uses a reserved device name: {path!r}")
                invalid_segment = True
                break
        if not invalid_segment:
            canonical_paths.append(path)

    folded_paths = [path.casefold() for path in canonical_paths]
    if len(folded_paths) != len(set(folded_paths)):
        errors.append("file inventory paths must be unique after case folding")
    if manifest.get("dependencies") != []:
        errors.append("protocol v1 dependencies must be empty")
    return errors


def catalogue_semantic_errors(
    catalogue: dict[str, Any], protocol_schema: dict[str, Any]
) -> list[str]:
    errors: list[str] = []
    ids: set[str] = set()
    methods: set[str] = set()
    absent = set(catalogue.get("explicitlyAbsent", []))
    for capability in catalogue.get("capabilities", []):
        identifier = capability.get("id")
        if identifier in ids:
            errors.append(f"duplicate capability ID: {identifier}")
        ids.add(identifier)
        if capability.get("defaultGrant") is not False:
            errors.append(f"capability must be default-deny: {identifier}")
        for method in capability.get("methods", []):
            if method in methods:
                errors.append(f"method is assigned more than once: {method}")
            methods.add(method)

    request_methods = set(
        protocol_schema["$defs"]["request"]["properties"]["method"]["enum"]
    )
    if methods != request_methods:
        errors.append(
            "catalogue methods and protocol request methods differ: "
            f"catalogue-only={sorted(methods - request_methods)}, "
            f"protocol-only={sorted(request_methods - methods)}"
        )

    event_schemas = protocol_schema["$defs"]["event"]["oneOf"]
    for event_name, capability_path in (
        ("lifecycle.start", ("grantedCapabilities", "items", "properties", "id", "enum")),
        ("lifecycle.permission_changed", ("capabilityId", "enum")),
    ):
        event_schema = next(
            (
                item for item in event_schemas
                if item.get("properties", {}).get("event", {}).get("const") == event_name
            ),
            None,
        )
        if event_schema is None:
            errors.append(f"protocol schema is missing {event_name}")
            continue
        node: Any = event_schema["properties"]["params"]["properties"]
        for key in capability_path:
            node = node[key]
        if set(node) != ids:
            errors.append(f"{event_name} capability IDs differ from the catalogue")

    overlap = ids.intersection(absent)
    if overlap:
        errors.append(f"capabilities are both defined and explicitly absent: {sorted(overlap)}")
    return errors



def host_java_catalogue_errors(catalogue: dict[str, Any]) -> list[str]:
    """Ensure the Android host's immutable capability snapshot matches the JSON authority."""
    source_path = ROOT / "app/src/main/java/com/pearemichael/syntax/plugin/PluginCapabilityCatalog.java"
    try:
        source = source_path.read_text(encoding="utf-8")
    except OSError as error:
        return [f"host Java capability catalogue unavailable: {error}"]
    version_match = re.search(r'public static final String VERSION = "([^"]+)";', source)
    if version_match is None or version_match.group(1) != catalogue.get("version"):
        return ["host Java capability catalogue version differs from contracts/plugin-capabilities.json"]
    java_entries = {
        capability_id: int(version)
        for capability_id, version in re.findall(
            r'values\\.put\\("([a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*)+)",\\s*(\\d+)\\);',
            source,
        )
    }
    contract_entries = {
        item.get("id"): item.get("version")
        for item in catalogue.get("capabilities", [])
        if isinstance(item, dict)
    }
    if java_entries != contract_entries:
        return [
            "host Java capability IDs/versions differ from contracts/plugin-capabilities.json: "
            f"java={java_entries!r}, contract={contract_entries!r}"
        ]
    return []


def main() -> int:
    try:
        descriptor = load_json("contracts/host-contract.json")
        fixture_set = load_json("contracts/fixtures/fixture-set.json")
        catalogue = load_json("contracts/plugin-capabilities.json")
        publisher_statement = load_json("contracts/fixtures/publisher-statement.shape-only.json")
        case_index = load_json("contracts/fixtures/package.rejection-cases.json")

        schemas: dict[str, dict[str, Any]] = {}
        validators: dict[str, Draft202012Validator] = {}
        for family, path in SCHEMA_PATHS.items():
            schema = load_json(path)
            schemas[family] = schema
            validators[family] = schema_validator(schema, family)
            print(f"PASS schema meta-validation: {path}")

        catalogue_errors = schema_errors(validators["catalogue"], catalogue)
        if catalogue_errors:
            raise ContractError("catalogue schema failure: " + "; ".join(catalogue_errors))
        semantic_catalogue = catalogue_semantic_errors(catalogue, schemas["protocol"])
        if semantic_catalogue:
            raise ContractError("catalogue semantic failure: " + "; ".join(semantic_catalogue))
        java_catalogue_errors = host_java_catalogue_errors(catalogue)
        if java_catalogue_errors:
            raise ContractError("host capability catalogue failure: " + "; ".join(java_catalogue_errors))
        print("PASS capability catalogue: schema, semantic and Android host consistency")

        descriptor_schemas = {
            descriptor["manifest"]["schema"],
            descriptor["protocol"]["schema"],
            descriptor["publisherStatement"]["schema"],
            descriptor["capabilityCatalogue"]["schema"],
        }
        if descriptor_schemas != set(fixture_set["schemas"]):
            raise ContractError("descriptor schema references and fixture-set schema list differ")
        for path in descriptor_schemas:
            if not (ROOT / path).is_file():
                raise ContractError(f"referenced schema does not exist: {path}")
        if descriptor["contractVersion"] != fixture_set["contractVersion"]:
            raise ContractError("contract and fixture-set versions differ")
        if descriptor["contractVersion"] != fixture_set["version"]:
            raise ContractError("fixture-set version does not match contract version")
        if descriptor["capabilityCatalogue"]["version"] != catalogue["version"]:
            raise ContractError("descriptor and capability catalogue versions differ")
        if fixture_set["catalogue"] != descriptor["capabilityCatalogue"]["path"]:
            raise ContractError("fixture-set catalogue path differs from descriptor")
        if fixture_set["protocol"] != f'{descriptor["protocol"]["id"]}/{descriptor["protocol"]["version"]}':
            raise ContractError("fixture-set protocol identifier differs from descriptor")
        print("PASS descriptor, schema, catalogue and fixture-set references")

        positives = fixture_set["positiveFixtures"]
        negatives = fixture_set["negativeSchemaFixtures"]
        semantic_negatives = fixture_set["negativeSemanticFixtures"]
        for name in positives:
            instance = load_json(name)
            family = schema_for_fixture(Path(name).name)
            errors = schema_errors(validators[family], instance)
            if errors:
                raise ContractError(f"positive fixture {name} rejected: {'; '.join(errors)}")
            if family == "manifest":
                semantic_errors = manifest_semantic_errors(instance, catalogue, descriptor, publisher_statement)
                if semantic_errors:
                    raise ContractError(
                        f"positive fixture {name} failed semantic checks: {'; '.join(semantic_errors)}"
                    )
            print(f"PASS positive fixture: {name}")

        for name in negatives:
            instance = load_json(name)
            family = schema_for_fixture(Path(name).name)
            errors = schema_errors(validators[family], instance)
            if not errors:
                raise ContractError(f"negative schema fixture unexpectedly passed: {name}")
            print(f"PASS expected schema rejection: {name}")

        for name in semantic_negatives:
            instance = load_json(name)
            family = schema_for_fixture(Path(name).name)
            errors = schema_errors(validators[family], instance)
            if errors:
                raise ContractError(
                    f"semantic-negative fixture must pass schema before semantic checks: {name}: "
                    + "; ".join(errors)
                )
            if family != "manifest":
                raise ContractError(f"semantic fixture uses unsupported family: {name}")
            semantic_errors = manifest_semantic_errors(instance, catalogue, descriptor, publisher_statement)
            if not semantic_errors:
                raise ContractError(f"semantic-negative fixture unexpectedly passed: {name}")
            print(f"PASS expected semantic rejection: {name}")

        cross_file_fixtures = fixture_set.get("publisherBindingFixtures", [])
        cross_file_ids = [item.get("id") for item in cross_file_fixtures]
        if len(cross_file_ids) != len(set(cross_file_ids)):
            raise ContractError("publisher binding fixture IDs are not unique")
        for item in cross_file_fixtures:
            manifest = load_json(item["manifest"])
            statement = load_json(item["publisherStatement"])
            manifest_schema_errors = schema_errors(validators["manifest"], manifest)
            statement_schema_errors = schema_errors(validators["publisher"], statement)
            if manifest_schema_errors or statement_schema_errors:
                raise ContractError(
                    f"publisher binding fixture {item.get('id')!r} must pass both schemas: "
                    + "; ".join(manifest_schema_errors + statement_schema_errors)
                )
            binding_errors = manifest_semantic_errors(
                manifest, catalogue, descriptor, statement
            )
            expected = item.get("expected")
            if expected == "match" and binding_errors:
                raise ContractError(
                    f"publisher binding fixture {item.get('id')!r} unexpectedly failed: "
                    + "; ".join(binding_errors)
                )
            if expected == "reject" and not binding_errors:
                raise ContractError(
                    f"publisher binding fixture {item.get('id')!r} unexpectedly matched"
                )
            if expected not in {"match", "reject"}:
                raise ContractError(
                    f"publisher binding fixture {item.get('id')!r} has unknown expectation"
                )
            print(f"PASS publisher binding {expected}: {item.get('id')}")

        all_names = positives + negatives + semantic_negatives
        if len(all_names) != len(set(all_names)):
            raise ContractError("fixture index contains duplicate fixture references")
        case_ids = [case.get("id") for case in case_index.get("cases", [])]
        if len(case_ids) != len(set(case_ids)):
            raise ContractError("hostile archive case IDs are not unique")
        if len(case_ids) != fixture_set["hostileArchiveCaseCount"]:
            raise ContractError("hostile archive case count differs from fixture-set declaration")
        allowed_phases = {
            "reject_before_extraction",
            "reject_before_activation",
            "reject_during_streaming_extraction",
        }
        for case in case_index.get("cases", []):
            if case.get("expected") not in allowed_phases:
                raise ContractError(f"unknown expected rejection phase for {case.get('id')!r}")
        print(
            f"PASS hostile archive case index: {len(case_ids)} unique definitions "
            "(binary corpus generation/execution remains outstanding)"
        )
        print(
            "PASS contract validation complete: schema and fixture semantics only; "
            "no publisher trust, ZIP parser, broker, runtime or device claim"
        )
        return 0
    except (ContractError, KeyError, TypeError, ValueError, OSError) as error:
        print(f"FAIL contract validation: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
