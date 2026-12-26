#!/usr/bin/env node
"use strict";

// Independent Draft 2020-12 schema/fixture cross-check using Ajv.
// This is a second schema implementation, not a duplicate-key JSON parser,
// semantic contract validator, ZIP parser, publisher-trust check or runtime test.
const fs = require("node:fs");
const path = require("node:path");
const Ajv2020 = require("ajv/dist/2020").default;
const addFormats = require("ajv-formats");

const root = path.resolve(__dirname, "..");
const descriptorPath = "contracts/host-contract.json";
const fixtureSetPath = "contracts/fixtures/fixture-set.json";

function loadJson(relative) {
  const absolute = path.join(root, relative);
  const bytes = fs.readFileSync(absolute);
  if (bytes.length > 1024 * 1024) throw new Error(`${relative}: exceeds 1 MiB`);
  if (bytes.subarray(0, 3).equals(Buffer.from([0xef, 0xbb, 0xbf]))) {
    throw new Error(`${relative}: UTF-8 BOM is forbidden`);
  }
  return JSON.parse(bytes.toString("utf8"));
}

function familyFor(name) {
  const base = path.basename(name);
  if (base.startsWith("manifest.")) return "manifest";
  if (base.startsWith("protocol.")) return "protocol";
  if (base.startsWith("publisher-statement.")) return "publisher";
  throw new Error(`fixture has no schema family: ${name}`);
}

function assertValid(validate, value, label) {
  if (!validate(value)) {
    const detail = (validate.errors || [])
      .map((error) => `${error.instancePath || "/"} ${error.message}`)
      .join("; ");
    throw new Error(`${label}: unexpected schema rejection: ${detail}`);
  }
}

function assertInvalid(validate, value, label) {
  if (validate(value)) throw new Error(`${label}: expected schema rejection, but passed`);
}

function main() {
  const descriptor = loadJson(descriptorPath);
  const fixtureSet = loadJson(fixtureSetPath);
  const schemaPaths = {
    manifest: descriptor.manifest.schema,
    protocol: descriptor.protocol.schema,
    publisher: descriptor.publisherStatement.schema,
    catalogue: descriptor.capabilityCatalogue.schema,
  };
  const referencedSchemas = Object.values(schemaPaths);
  if (new Set(referencedSchemas).size !== referencedSchemas.length
      || JSON.stringify([...referencedSchemas].sort())
        !== JSON.stringify([...fixtureSet.schemas].sort())) {
    throw new Error("Descriptor and fixture-set schema references differ or contain duplicates");
  }
  if (descriptor.contractVersion !== fixtureSet.contractVersion
      || descriptor.contractVersion !== fixtureSet.version) {
    throw new Error("Descriptor and fixture-set contract versions differ");
  }
  if (fixtureSet.catalogue !== descriptor.capabilityCatalogue.path
      || fixtureSet.protocol !== `${descriptor.protocol.id}/${descriptor.protocol.version}`) {
    throw new Error("Fixture-set protocol/catalogue references differ from the descriptor");
  }

  const ajv = new Ajv2020({
    allErrors: true,
    strict: true,
    validateFormats: true,
    validateSchema: true,
  });
  addFormats(ajv);

  const validators = {};
  for (const [family, relative] of Object.entries(schemaPaths)) {
    const schema = loadJson(relative);
    // Ajv's Draft 2020-12 implementation validates each schema against its
    // bundled meta-schema during compilation.
    validators[family] = ajv.compile(schema);
    console.log(`PASS independent Draft 2020-12 meta/schema validation: ${relative}`);
  }

  assertValid(
    validators.catalogue,
    loadJson(descriptor.capabilityCatalogue.path),
    descriptor.capabilityCatalogue.path
  );
  console.log("PASS independent capability catalogue instance validation");

  for (const relative of fixtureSet.positiveFixtures) {
    assertValid(validators[familyFor(relative)], loadJson(relative), relative);
    console.log(`PASS independent positive fixture: ${relative}`);
  }
  for (const relative of fixtureSet.negativeSchemaFixtures) {
    assertInvalid(validators[familyFor(relative)], loadJson(relative), relative);
    console.log(`PASS independent expected schema rejection: ${relative}`);
  }
  for (const relative of fixtureSet.negativeSemanticFixtures) {
    assertValid(validators[familyFor(relative)], loadJson(relative), relative);
    console.log(`PASS independent semantic fixture schema acceptance: ${relative}`);
  }

  for (const item of fixtureSet.publisherBindingFixtures || []) {
    assertValid(validators.manifest, loadJson(item.manifest), item.manifest);
    assertValid(validators.publisher, loadJson(item.publisherStatement), item.publisherStatement);
    if (!["match", "reject"].includes(item.expected)) {
      throw new Error(`Unknown publisher binding expectation for ${item.id}`);
    }
    console.log(`PASS independent publisher-binding fixture schemas: ${item.id}`);
  }

  console.log(
    "PASS independent Ajv cross-check: schema/fixture outcomes only; " +
    "no duplicate-key parser, semantic rules, ZIP parser, trust, runtime or device claim"
  );
}

try {
  main();
} catch (error) {
  console.error(`FAIL independent Ajv cross-check: ${error.message}`);
  process.exitCode = 1;
}
