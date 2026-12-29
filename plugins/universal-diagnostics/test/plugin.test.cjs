const assert = require("node:assert/strict");
const crypto = require("node:crypto");
const fs = require("node:fs");
const path = require("node:path");
const test = require("node:test");
const vm = require("node:vm");

const root = path.resolve(__dirname, "..");
const manifest = JSON.parse(fs.readFileSync(path.join(root, "manifest.json"), "utf8"));
const entryPath = path.join(root, "plugin", "main.js");
const source = fs.readFileSync(entryPath, "utf8");

test("manifest binds the exact plugin entry bytes and requests only required capabilities", () => {
  const entry = manifest.files.find(file => file.path === manifest.entry);
  assert.ok(entry, "entrypoint must be in the declared payload inventory");
  assert.equal(entry.size, Buffer.byteLength(source, "utf8"));
  assert.equal(entry.sha256, crypto.createHash("sha256").update(source, "utf8").digest("hex"));
  assert.deepEqual(
    manifest.requestedCapabilities.map(capability => capability.id).sort(),
    ["health.summary.read", "ui.panel.present"]
  );
  assert.equal(manifest.dependencies.length, 0);
});

test("lifecycle start reads the host summary once and renders a bounded panel", async () => {
  const handlers = new Map();
  const calls = [];
  const summary = {
    schemaVersion: 1,
    checkedAt: "2026-12-29T02:50:00Z",
    overallStatus: "degraded",
    subsystems: [
      { id: "browser", status: "ok" },
      { id: "plugin_runtime", status: "unknown" },
      { id: "network", status: "degraded" }
    ]
  };
  const context = {
    syntaxHost: {
      on(event, handler) { handlers.set(event, handler); },
      async request(method, params) {
        calls.push({ method, params });
        if (method === "health.summary.read") return summary;
        if (method === "ui.panel.present") return { panelId: "panel-1", presentation: "accepted" };
        throw new Error("unexpected host method");
      }
    }
  };

  vm.runInNewContext(source, context, { timeout: 1000 });
  assert.equal(handlers.has("lifecycle.start"), true);
  assert.equal(handlers.has("lifecycle.stop"), true);
  await handlers.get("lifecycle.start")();

  assert.equal(calls.length, 2);
  assert.equal(calls[0].method, "health.summary.read");
  assert.equal(Object.keys(calls[0].params).length, 0);
  assert.equal(calls[1].method, "ui.panel.present");
  assert.match(calls[1].params.body, /Overall: Degraded/);
  assert.match(calls[1].params.body, /plugin runtime: Unknown/);
  assert.match(calls[1].params.body, /network: Degraded/);
  assert.equal(calls[1].params.actions.length, 0);

  await handlers.get("lifecycle.start")();
  assert.equal(calls.length, 2, "duplicate start events must not repeat diagnostics");
});

test("stop during an in-flight health read prevents a later panel request", async () => {
  const handlers = new Map();
  let resolveHealth;
  const calls = [];
  const context = {
    syntaxHost: {
      on(event, handler) { handlers.set(event, handler); },
      request(method) {
        calls.push(method);
        if (method === "health.summary.read") {
          return new Promise(resolve => { resolveHealth = resolve; });
        }
        return Promise.resolve({ panelId: "panel-2", presentation: "accepted" });
      }
    }
  };

  vm.runInNewContext(source, context, { timeout: 1000 });
  const running = handlers.get("lifecycle.start")();
  handlers.get("lifecycle.stop")();
  resolveHealth({
    schemaVersion: 1,
    overallStatus: "ok",
    checkedAt: "2026-12-29T02:50:00Z",
    subsystems: [{ id: "browser", status: "ok" }]
  });
  await running;
  assert.deepEqual(calls, ["health.summary.read"]);
});
