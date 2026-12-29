/* SYNTAX Universal Diagnostics — minimal protocol-v1 plugin.
 * Read-only: requests the host's privacy-filtered health summary and displays
 * it in a bounded host-rendered panel. No network, storage, browser content,
 * filesystem, timers, background execution, or automatic repair.
 */
(function () {
  "use strict";

  let started = false;
  let stopped = false;

  const STATUSES = ["ok", "degraded", "unavailable", "unknown"];
  const SUBSYSTEMS = ["browser", "update", "plugin_runtime", "plugin_storage", "network"];

  function hasExactKeys(value, expected) {
    return value && typeof value === "object" && !Array.isArray(value)
      && Object.keys(value).sort().join("|") === expected.slice().sort().join("|");
  }

  function isUtcTimestamp(value) {
    if (typeof value !== "string"
        || !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z$/.test(value)) return false;
    const parsed = new Date(value);
    return Number.isFinite(parsed.getTime())
      && parsed.toISOString().slice(0, 19) + "Z" === value;
  }

  function statusLabel(status) {
    switch (status) {
      case "ok": return "OK";
      case "degraded": return "Degraded";
      case "unavailable": return "Unavailable";
      case "unknown": return "Unknown";
      default: throw new Error("Unsupported health status.");
    }
  }

  function subsystemLabel(id) {
    switch (id) {
      case "browser": return "Browser";
      case "update": return "Updates";
      case "plugin_runtime": return "Plugin runtime";
      case "plugin_storage": return "Plugin storage";
      case "network": return "Network";
      default: throw new Error("Unsupported subsystem.");
    }
  }

  function makeSummary(result) {
    if (!hasExactKeys(result, ["schemaVersion", "checkedAt", "overallStatus", "subsystems"])
        || result.schemaVersion !== 1
        || !isUtcTimestamp(result.checkedAt)
        || !STATUSES.includes(result.overallStatus)
        || !Array.isArray(result.subsystems)
        || result.subsystems.length < 1
        || result.subsystems.length > 5) {
      throw new Error("The host returned an unsupported health summary.");
    }

    const seen = new Set();
    const lines = result.subsystems.map(function (item) {
      if (!hasExactKeys(item, ["id", "status"])
          || !SUBSYSTEMS.includes(item.id)
          || seen.has(item.id)
          || !STATUSES.includes(item.status)) {
        throw new Error("The host returned an invalid subsystem status.");
      }
      seen.add(item.id);
      return subsystemLabel(item.id) + ": " + statusLabel(item.status);
    });

    return "Overall: " + statusLabel(result.overallStatus)
      + "\nChecked: " + result.checkedAt
      + "\n\n" + lines.join("\n");
  }

  async function showPanel(title, body, severity) {
    if (stopped) return;
    await syntaxHost.request("ui.panel.present", {
      title: title,
      body: body.slice(0, 8192),
      severity: severity,
      actions: []
    });
  }

  async function runDiagnostics() {
    if (started || stopped) return;
    started = true;
    try {
      const summary = await syntaxHost.request("health.summary.read", {});
      if (stopped) return;
      await showPanel("Universal Diagnostics", makeSummary(summary), "info");
    } catch (_) {
      if (stopped) return;
      try {
        await showPanel(
          "Universal Diagnostics",
          "The health summary could not be read. Check that the required capability is granted, then run the plugin again.",
          "warning"
        );
      } catch (_) {
        // A revoked/closed session is expected to reject pending host operations.
      }
    }
  }

  syntaxHost.on("lifecycle.stop", function () {
    stopped = true;
  });
  syntaxHost.on("lifecycle.start", function () {
    return runDiagnostics();
  });
}());
