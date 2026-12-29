/* SYNTAX Universal Diagnostics — minimal protocol-v1 plugin.
 * Read-only: requests only the host's privacy-filtered health summary and
 * displays a bounded host-rendered panel. No network, storage, browser data,
 * filesystem, timers, or background work.
 */
(function () {
  "use strict";

  let started = false;
  let stopped = false;

  function statusLabel(status) {
    switch (status) {
      case "ok": return "OK";
      case "degraded": return "Degraded";
      case "unavailable": return "Unavailable";
      case "unknown": return "Unknown";
      default: return "Unknown";
    }
  }

  function makeSummary(result) {
    if (!result || result.schemaVersion !== 1 || !Array.isArray(result.subsystems)) {
      throw new Error("The host returned an unsupported health summary.");
    }

    const lines = result.subsystems.map(function (item) {
      const id = typeof item.id === "string" ? item.id.replace(/_/g, " ") : "Subsystem";
      return id + ": " + statusLabel(item.status);
    });

    return "Overall: " + statusLabel(result.overallStatus)
      + "\nChecked: " + String(result.checkedAt || "time unavailable")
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
