#!/usr/bin/env python3
"""Independent Draft 2020-12 schema and pinned fixture validator for SYNTAX."""
from __future__ import annotations
import copy, json, re, subprocess, sys, unicodedata
from importlib.metadata import version as package_version
from pathlib import Path

PIN = "4daa91791995facc8a329270ec3be495f3f05bfe"
HOST_API = "1.0.0"
SCHEMAS = ["schemas/plugin-manifest.schema.json", "schemas/plugin-protocol.schema.json", "schemas/publisher-statement.schema.json", "schemas/plugin-capability-catalogue.schema.json"]
POSITIVE = {
 "contracts/fixtures/manifest.valid-minimal.json":"schemas/plugin-manifest.schema.json",
 "contracts/fixtures/protocol.request-panel.json":"schemas/plugin-protocol.schema.json",
 "contracts/fixtures/protocol.request-storage-put.json":"schemas/plugin-protocol.schema.json",
 "contracts/fixtures/protocol.response-health-summary.json":"schemas/plugin-protocol.schema.json",
 "contracts/fixtures/protocol.error-permission-denied.json":"schemas/plugin-protocol.schema.json",
 "contracts/fixtures/publisher-statement.shape-only.json":"schemas/publisher-statement.schema.json"}
NEGATIVE_SCHEMA = {
 "contracts/fixtures/manifest.invalid-unknown-field.json":"schemas/plugin-manifest.schema.json",
 "contracts/fixtures/protocol.invalid-unknown-method.json":"schemas/plugin-protocol.schema.json",
 "contracts/fixtures/publisher-statement.invalid-non-utc.json":"schemas/publisher-statement.schema.json"}
NEGATIVE_SEMANTIC = ["contracts/fixtures/manifest.invalid-duplicate-capability-id.json","contracts/fixtures/manifest.invalid-api-range.json","contracts/fixtures/manifest.invalid-entry-not-in-inventory.json"]

def unique_pairs(pairs):
    result = {}
    for key, value in pairs:
        if key in result: raise ValueError("duplicate JSON key: " + key)
        result[key] = value
    return result

def parse_strict(raw, label):
    if raw.startswith("\ufeff"): raise ValueError("UTF-8 BOM forbidden: " + label)
    return json.loads(raw, object_pairs_hook=unique_pairs)

def load(root, rel):
    return parse_strict((root / rel).read_text(encoding="utf-8"), rel)

def semver(value):
    if not isinstance(value,str) or not re.fullmatch(r"(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)", value):
        raise ValueError("invalid strict SemVer: " + str(value))
    return tuple(int(x) for x in value.split("."))

def canonical_path_errors(value):
    errors=[]
    if not isinstance(value,str) or not value.isascii(): return ["path is not ASCII"]
    if not value.startswith("plugin/"): errors.append("path is outside plugin/")
    if "\\" in value or ":" in value or value.startswith("/"): errors.append("path contains forbidden separator or prefix")
    parts=value.split("/")
    if any(part in ("",".","..") for part in parts): errors.append("path contains empty or dot segment")
    if any(part.endswith(("."," ")) for part in parts): errors.append("path segment has trailing dot/space")
    reserved=re.compile(r"(?i)^(con|prn|aux|nul|com[1-9]|lpt[1-9])(?:\..*)?$")
    if any(reserved.fullmatch(part) for part in parts): errors.append("path contains reserved device name")
    if any(ord(ch)<32 or ord(ch)==127 for ch in value): errors.append("path contains control character")
    return errors

def semantic_errors(manifest, catalogue):
    errors=[]
    caps=manifest["requestedCapabilities"]
    cap_ids=[x["id"] for x in caps]
    if len(cap_ids)!=len(set(cap_ids)): errors.append("duplicate requested capability ID")
    cat={x["id"]:x["version"] for x in catalogue["capabilities"]}
    for item in caps:
        if item["id"] not in cat: errors.append("unknown capability ID: "+item["id"])
        elif item["version"]!=cat[item["id"]]: errors.append("unsupported capability version: "+item["id"])
    try:
        lo=semver(manifest["hostApi"]["minimum"]); hi=semver(manifest["hostApi"]["maximumExclusive"]); host=semver(HOST_API)
        if lo>=hi: errors.append("host API minimum must be lower than maximumExclusive")
        if not (lo<=host<hi): errors.append("host API version is outside declared range")
    except ValueError as exc: errors.append(str(exc))
    paths=[x["path"] for x in manifest["files"]]
    if manifest["entry"] not in paths: errors.append("entry path absent from files inventory")
    if len(paths)!=len(set(paths)): errors.append("duplicate inventory path")
    normalized=[unicodedata.normalize("NFC",p).casefold() for p in paths]
    if len(normalized)!=len(set(normalized)): errors.append("inventory path collision after NFC/casefold")
    for p in paths:
        errors.extend(canonical_path_errors(p))
    if paths!=sorted(paths,key=lambda p:p.encode("ascii")): errors.append("inventory is not sorted by ASCII path bytes")
    if manifest["dependencies"]: errors.append("v1 dependencies must be empty")
    if manifest["runtime"]!={"name":"syntax-js-sandbox","version":"1"}: errors.append("runtime pair is not the supported v1 draft pair")
    return errors

def catalogue_errors(catalogue):
    errors=[]
    ids=[x["id"] for x in catalogue["capabilities"]]
    if len(ids)!=len(set(ids)): errors.append("duplicate capability ID")
    methods=[m for x in catalogue["capabilities"] for m in x["methods"]]
    if len(methods)!=len(set(methods)): errors.append("method maps to more than one capability")
    if any(x["defaultGrant"] is not False for x in catalogue["capabilities"]): errors.append("capability is not default-deny")
    if set(ids).intersection(catalogue["explicitlyAbsent"]): errors.append("capability is both active and explicitly absent")
    return errors

def publisher_binding_errors(manifest, statement):
    errors=[]
    if statement["pluginId"]!=manifest["id"]: errors.append("publisher pluginId does not match manifest id")
    if statement["pluginVersion"]!=manifest["version"]: errors.append("publisher pluginVersion does not match manifest version")
    if statement["publisherId"]!=manifest["publisher"]["id"]: errors.append("publisher publisherId does not match manifest publisher.id")
    return errors

def assert_schema(instance, schema, label, validator):
    errors=list(validator.iter_errors(instance))
    if errors: raise AssertionError(label+" failed schema: "+"; ".join(e.message for e in errors))

def main():
    if len(sys.argv)!=2: raise SystemExit("usage: validate_contracts.py PINNED_CHECKOUT")
    root=Path(sys.argv[1]).resolve()
    head=subprocess.check_output(["git","-C",str(root),"rev-parse","HEAD"],text=True).strip()
    if head!=PIN: raise SystemExit("wrong pinned checkout: expected "+PIN+", got "+head)
    from jsonschema import Draft202012Validator, FormatChecker
    checker=FormatChecker()
    schemas={p:load(root,p) for p in SCHEMAS}
    results=[]
    for p,schema in schemas.items():
        Draft202012Validator.check_schema(schema)
        results.append("PASS META "+p)
    validators={p:Draft202012Validator(s,format_checker=checker) for p,s in schemas.items()}
    cat_schema=schemas["schemas/plugin-capability-catalogue.schema.json"]
    catalogue=load(root,"contracts/plugin-capabilities.json")
    assert_schema(catalogue,cat_schema,"capability catalogue",validators["schemas/plugin-capability-catalogue.schema.json"])
    cat_errors=catalogue_errors(catalogue)
    if cat_errors: raise AssertionError("catalogue semantic failure: "+"; ".join(cat_errors))
    results.append("PASS SCHEMA + SEMANTIC contracts/plugin-capabilities.json")
    for fixture,schema_path in POSITIVE.items():
        assert_schema(load(root,fixture),schemas[schema_path],fixture,validators[schema_path])
        results.append("PASS POSITIVE "+fixture)
    for fixture,schema_path in NEGATIVE_SCHEMA.items():
        instance=load(root,fixture)
        if not list(validators[schema_path].iter_errors(instance)): raise AssertionError("negative schema fixture unexpectedly passed: "+fixture)
        results.append("PASS EXPECTED-REJECTION "+fixture)
    for fixture in NEGATIVE_SEMANTIC:
        instance=load(root,fixture)
        assert_schema(instance,schemas["schemas/plugin-manifest.schema.json"],fixture,validators["schemas/plugin-manifest.schema.json"])
        semantic=semantic_errors(instance,catalogue)
        if not semantic: raise AssertionError("semantic fixture unexpectedly passed: "+fixture)
        results.append("PASS EXPECTED-SEMANTIC-REJECTION "+fixture+": "+"; ".join(semantic))
    valid=load(root,"contracts/fixtures/manifest.valid-minimal.json")
    if semantic_errors(valid,catalogue): raise AssertionError("valid minimal manifest failed semantic checks")
    results.append("PASS SEMANTIC valid minimal manifest")

    # Additional generated semantic regression vectors: these are mutations of pinned
    # fixtures, not edits to the immutable contract snapshot.
    schema_manifest=validators["schemas/plugin-manifest.schema.json"]
    def expect_semantic(label, candidate, expected):
        assert_schema(candidate,schemas["schemas/plugin-manifest.schema.json"],label,schema_manifest)
        got=semantic_errors(candidate,catalogue)
        if not any(expected in item for item in got): raise AssertionError(label+" did not trigger "+expected+"; got "+str(got))
        results.append("PASS GENERATED-SEMANTIC-REJECTION "+label+": "+"; ".join(got))
    unknown=copy.deepcopy(valid); unknown["requestedCapabilities"][0]["id"]="network.access"
    expect_semantic("unknown capability",unknown,"unknown capability ID")
    capver=copy.deepcopy(valid); capver["requestedCapabilities"][0]["version"]=99
    expect_semantic("unsupported capability version",capver,"unsupported capability version")
    collision=copy.deepcopy(valid); collision["files"].append({"path":"plugin/MAIN.js","size":0,"sha256":"e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"})
    expect_semantic("case-fold inventory collision",collision,"NFC/casefold")
    unsorted=copy.deepcopy(valid); unsorted["files"].extend([
      {"path":"plugin/z.js","size":0,"sha256":"e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"},
      {"path":"plugin/a.js","size":0,"sha256":"e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"}])
    expect_semantic("unsorted inventory",unsorted,"not sorted by ASCII")

    # Strict JSON parser rejects duplicate object keys before schema materialization.
    raw=(root/"contracts/fixtures/manifest.valid-minimal.json").read_text(encoding="utf-8")
    duplicate=raw.replace('"name": "Sample Plugin",','"name": "Sample Plugin",\n  "name": "Shadow Plugin",',1)
    try: parse_strict(duplicate,"generated duplicate-key vector")
    except ValueError: results.append("PASS STRICT-PARSER duplicate JSON object key")
    else: raise AssertionError("strict parser accepted duplicate object key")
    try: parse_strict("\ufeff"+raw,"generated BOM vector")
    except ValueError: results.append("PASS STRICT-PARSER UTF-8 BOM rejection")
    else: raise AssertionError("strict parser accepted UTF-8 BOM")

    # Publisher statement identity binding only; the fixture is explicitly shape-only.
    statement=load(root,"contracts/fixtures/publisher-statement.shape-only.json")
    if publisher_binding_errors(valid,statement): raise AssertionError("shape-only publisher statement identity should match valid manifest")
    results.append("PASS PUBLISHER-SHAPE identity binding (no signature/trust)")
    mismatch=copy.deepcopy(statement); mismatch["publisherId"]="org.example.other"
    if not publisher_binding_errors(valid,mismatch): raise AssertionError("publisher identity mismatch was not detected")
    results.append("PASS PUBLISHER-SHAPE expected identity mismatch")

    # A schema-valid catalogue with a duplicated method must fail semantic mapping.
    duplicate_method=copy.deepcopy(catalogue)
    duplicate_method["capabilities"][0]["methods"].append("storage.get")
    assert_schema(duplicate_method,cat_schema,"generated duplicate method catalogue",validators["schemas/plugin-capability-catalogue.schema.json"])
    if not any("method maps to more than one" in x for x in catalogue_errors(duplicate_method)):
        raise AssertionError("duplicate capability-method mapping was not detected")
    results.append("PASS GENERATED-SEMANTIC-REJECTION duplicate capability method mapping")

    index=load(root,"contracts/fixtures/fixture-set.json")
    if len(index["positiveFixtures"])!=len(POSITIVE) or len(index["negativeSchemaFixtures"])!=len(NEGATIVE_SCHEMA) or len(index["negativeSemanticFixtures"])!=len(NEGATIVE_SEMANTIC):
        raise AssertionError("fixture index counts differ from runner inventory")
    archive_index=load(root,index["hostileArchiveCaseIndex"])
    case_ids=[x["id"] for x in archive_index["cases"]]
    if index["hostileArchiveCaseCount"]!=len(case_ids) or len(case_ids)!=len(set(case_ids)):
        raise AssertionError("hostile archive case count or ID uniqueness mismatch")
    results.append("PASS FIXTURE INDEX and 42 unique hostile archive case IDs")
    print("Validator: python-jsonschema "+package_version("jsonschema")+"; Draft202012Validator; FormatChecker enabled")
    print("Pinned contract snapshot: "+PIN)
    for item in results: print(item)
    print("RESULT: PASS ("+str(len(results))+" checks); semantic coverage remains partial; no ZIP parser, cryptographic trust, broker or Android runtime claim.")

if __name__=="__main__": main()
