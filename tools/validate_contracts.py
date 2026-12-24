#!/usr/bin/env python3
"""Independent Draft 2020-12 schema and pinned fixture validator for SYNTAX."""
from __future__ import annotations
import json, re, subprocess, sys
from pathlib import Path

PIN = "4daa91791995facc8a329270ec3be495f3f05bfe"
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

def load(root, rel):
    raw = (root / rel).read_text(encoding="utf-8")
    if raw.startswith("\ufeff"): raise ValueError("UTF-8 BOM forbidden: " + rel)
    return json.loads(raw, object_pairs_hook=unique_pairs)

def semver(value):
    if not re.fullmatch(r"(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)", value):
        raise ValueError("invalid strict SemVer: " + value)
    return tuple(int(x) for x in value.split("."))

def semantic_errors(manifest):
    errors = []
    caps = [x["id"] for x in manifest["requestedCapabilities"]]
    if len(caps) != len(set(caps)): errors.append("duplicate requested capability ID")
    if semver(manifest["hostApi"]["minimum"]) >= semver(manifest["hostApi"]["maximumExclusive"]):
        errors.append("host API minimum must be lower than maximumExclusive")
    inventory = [x["path"] for x in manifest["files"]]
    if manifest["entry"] not in inventory: errors.append("entry path absent from files inventory")
    if len(inventory) != len(set(inventory)): errors.append("duplicate inventory path")
    return errors

def main():
    if len(sys.argv) != 2: raise SystemExit("usage: validate_contracts.py PINNED_CHECKOUT")
    root = Path(sys.argv[1]).resolve()
    head = subprocess.check_output(["git","-C",str(root),"rev-parse","HEAD"],text=True).strip()
    if head != PIN: raise SystemExit("wrong pinned checkout: expected " + PIN + ", got " + head)
    from jsonschema import Draft202012Validator, FormatChecker
    import jsonschema
    checker = FormatChecker()
    schemas = {p:load(root,p) for p in SCHEMAS}
    results = []
    for p,schema in schemas.items():
        Draft202012Validator.check_schema(schema)
        results.append("PASS META " + p)
    cat_schema = schemas["schemas/plugin-capability-catalogue.schema.json"]
    catalogue = load(root,"contracts/plugin-capabilities.json")
    errors = list(Draft202012Validator(cat_schema,format_checker=checker).iter_errors(catalogue))
    if errors: raise AssertionError("catalogue schema failure: " + "; ".join(e.message for e in errors))
    caps = catalogue["capabilities"]
    ids = [x["id"] for x in caps]
    methods = [m for x in caps for m in x["methods"]]
    if len(ids)!=len(set(ids)) or len(methods)!=len(set(methods)): raise AssertionError("duplicate capability ID or method mapping")
    if any(x["defaultGrant"] is not False for x in caps): raise AssertionError("catalogue is not default-deny")
    results.append("PASS SCHEMA + SEMANTIC contracts/plugin-capabilities.json")
    for fixture,schema_path in POSITIVE.items():
        errors=list(Draft202012Validator(schemas[schema_path],format_checker=checker).iter_errors(load(root,fixture)))
        if errors: raise AssertionError("positive fixture failed "+fixture+": "+"; ".join(e.message for e in errors))
        results.append("PASS POSITIVE "+fixture)
    for fixture,schema_path in NEGATIVE_SCHEMA.items():
        errors=list(Draft202012Validator(schemas[schema_path],format_checker=checker).iter_errors(load(root,fixture)))
        if not errors: raise AssertionError("negative schema fixture unexpectedly passed: "+fixture)
        results.append("PASS EXPECTED-REJECTION "+fixture)
    for fixture in NEGATIVE_SEMANTIC:
        instance=load(root,fixture)
        errors=list(Draft202012Validator(schemas["schemas/plugin-manifest.schema.json"],format_checker=checker).iter_errors(instance))
        if errors: raise AssertionError("semantic fixture failed schema stage "+fixture+": "+"; ".join(e.message for e in errors))
        semantic=semantic_errors(instance)
        if not semantic: raise AssertionError("semantic fixture unexpectedly passed: "+fixture)
        results.append("PASS EXPECTED-SEMANTIC-REJECTION "+fixture+": "+"; ".join(semantic))
    valid=load(root,"contracts/fixtures/manifest.valid-minimal.json")
    if semantic_errors(valid): raise AssertionError("valid minimal manifest failed semantic checks")
    results.append("PASS SEMANTIC contracts/fixtures/manifest.valid-minimal.json")
    index=load(root,"contracts/fixtures/fixture-set.json")
    if len(index["positiveFixtures"])!=len(POSITIVE) or len(index["negativeSchemaFixtures"])!=len(NEGATIVE_SCHEMA) or len(index["negativeSemanticFixtures"])!=len(NEGATIVE_SEMANTIC):
        raise AssertionError("fixture index counts differ from runner inventory")
    archive_index=load(root,index["hostileArchiveCaseIndex"])
    if index["hostileArchiveCaseCount"]!=len(archive_index["cases"]): raise AssertionError("hostile archive case count mismatch")
    results.append("PASS FIXTURE INDEX and hostile archive case index")
    print("Validator: python-jsonschema "+jsonschema.__version__+"; Draft202012Validator; FormatChecker enabled")
    print("Pinned contract snapshot: "+PIN)
    for item in results: print(item)
    print("RESULT: PASS ("+str(len(results))+" checks); schema/fixture validation only; no ZIP, cryptographic trust, broker or Android runtime claim.")

if __name__=="__main__": main()
