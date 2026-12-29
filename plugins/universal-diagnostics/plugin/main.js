/* SYNTAX Universal Diagnostics — minimal protocol-v1 plugin.
 * Read-only: requests only the host's privacy-filtered health summary and
 * displays a bounded host-rendered panel. No network, storage, browser data,
 * filesystem, timers, or background work.
 */
(function () {
  "use strict";

  let started = false;
  let stopped = false;

  function makeSummary(result) {
    if (!result || typeof result.summary !== "string"
        || result.summary.length > 2048) {
      throw new Error("The host returned an unsupported health summary.");
    }
    return result.summary;
  }

  async function showPanel(title, body, severity) {
    if (stopped) return;
    await syntaxHost.request("ui.panel.present", {
      title: title,
      body: body.slice(0, 2048),
      severity: severity,
      actions: []
    });
  }

  async function runDiagnostics() {
    if (started || stopped) return;
    started = true;
    try {
      const result = await syntaxHost.request("health.summary.read", {});
      if (stopped) return;
      await showPanel("Universal Diagnostics", makeSummary(result), "info");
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
