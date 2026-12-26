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
const fixtureSetPath = "contracts/fixtures/fixture-set.json";
const schemaPaths = {
  manifest: "schemas/plugin-manifest.schema.json",
  protocol: "schemas/plugin-protocol.schema.json",
  publisher: "schemas/publisher-statement.schema.json",
  catalogue: "schemas/plugin-capability-catalogue.schema.json",
};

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
  const fixtureSet = loadJson(fixtureSetPath);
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
