package com.pearemichael.syntax.plugin;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Exercises the actual Universal Diagnostics entrypoint in AndroidX's isolated JavaScript
 * runtime. Test-only in-memory trust/permission fixtures are used; no package is installed,
 * no real publisher is trusted, and no owner approval or device installation is simulated.
 */
@RunWith(AndroidJUnit4.class)
public final class UniversalDiagnosticsRuntimeIntegrationTest {
    private static final String PLUGIN_ID = "com.pearemichael.syntax.diagnostics";
    private static final String VERSION = "1.0.0";
    private static final String HEALTH = "health.summary.read";
    private static final String PANEL = "ui.panel.present";

    private static final class MemoryPlugins implements PluginRepository {
        private PluginRecord record;
        MemoryPlugins(PluginRecord record) { this.record = record; }
        @Override public void put(PluginRecord value) { record = value; }
        @Override public PluginRecord get(String id) {
            return record != null && record.id.equals(id) ? record : null;
        }
        @Override public List<PluginRecord> list() {
            return record == null ? Collections.emptyList() : Collections.singletonList(record);
        }
        @Override public boolean remove(String id) {
            if (get(id) == null) return false;
            record = null;
            return true;
        }
    }

    private static final class MemoryPermissions implements PluginPermissionStore {
        private final Map<String, Decision> decisions = new HashMap<>();
        MemoryPermissions() {
            decisions.put(HEALTH, new Decision(PLUGIN_ID, HEALTH, true, 1L));
            decisions.put(PANEL, new Decision(PLUGIN_ID, PANEL, true, 1L));
        }
        @Override public Decision get(String pluginId, String capability) {
            return PLUGIN_ID.equals(pluginId) ? decisions.get(capability) : null;
        }
        @Override public void put(Decision decision) { decisions.put(decision.capability, decision); }
        @Override public boolean remove(String pluginId, String capability) {
            return PLUGIN_ID.equals(pluginId) && decisions.remove(capability) != null;
        }
        @Override public List<Decision> list(String pluginId) {
            return PLUGIN_ID.equals(pluginId) ? new ArrayList<>(decisions.values()) : Collections.emptyList();
        }
        @Override public boolean removeAll(String pluginId) {
            if (!PLUGIN_ID.equals(pluginId)) return false;
            boolean changed = !decisions.isEmpty();
            decisions.clear();
            return changed;
        }
    }

    @Test public void actualUniversalDiagnosticsSourceRunsThroughAndroidIsolateAndHostBroker()
            throws Exception {
        assertTrue("AndroidX isolated JavaScript runtime must be available in the API 35 test emulator",
                AndroidXPluginRuntime.isRuntimeSupported());

        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        PluginRecord record = new PluginRecord(PLUGIN_ID, "com.pearemichael.syntax",
                "Universal Diagnostics", VERSION, "", "",
                Arrays.asList(HEALTH, PANEL), PluginRecord.State.ENABLED);
        MemoryPlugins plugins = new MemoryPlugins(record);
        MemoryPermissions permissions = new MemoryPermissions();
        Map<String, Integer> supported = new HashMap<>();
        supported.put(HEALTH, 1);
        supported.put(PANEL, 1);
        PluginCapabilityEnforcer enforcer = new PluginCapabilityEnforcer(
                plugins, permissions, supported, installed -> true);
        PluginCapabilityEnforcer.Session session = enforcer.openSession(PLUGIN_ID);
        assertNotNull("test fixture must open an enabled, test-trusted session", session);

        CountDownLatch presented = new CountDownLatch(1);
        AtomicReference<Map<String, Object>> panel = new AtomicReference<>();
        Map<String, Object> summary = new HashMap<>();
        summary.put("schemaVersion", 1);
        summary.put("checkedAt", "2026-12-29T03:30:00Z");
        summary.put("overallStatus", "degraded");
        Map<String, Object> browser = new HashMap<>();
        browser.put("id", "browser");
        browser.put("status", "ok");
        Map<String, Object> runtimeStatus = new HashMap<>();
        runtimeStatus.put("id", "plugin_runtime");
        runtimeStatus.put("status", "unknown");
        summary.put("subsystems", Arrays.asList(browser, runtimeStatus));

        Map<String, PluginHostOperationBroker.OperationHandler> handlers = new HashMap<>();
        handlers.put(HEALTH, (pluginId, params, cancellation) -> {
            cancellation.throwIfCancelled();
            assertEquals(PLUGIN_ID, pluginId);
            assertTrue(params.isEmpty());
            return summary;
        });
        handlers.put(PANEL, (pluginId, params, cancellation) -> {
            cancellation.throwIfCancelled();
            assertEquals(PLUGIN_ID, pluginId);
            panel.set(new HashMap<>(params));
            presented.countDown();
            Map<String, Object> result = new HashMap<>();
            result.put("panelId", "android-runtime-test-panel");
            result.put("presentation", "accepted");
            return result;
        });
        PluginHostOperationBroker broker = new PluginHostOperationBroker(enforcer, handlers);

        AndroidXPluginRuntime runtime = null;
        try {
            byte[] source;
            try (InputStream input = context.getAssets().open("universal-diagnostics-main.js");
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = input.read(buffer)) != -1) output.write(buffer, 0, read);
                source = output.toByteArray();
            }
            String entrySource = new String(source, java.nio.charset.StandardCharsets.UTF_8);
            VerifiedPluginEntrypoint entrypoint =
                    new VerifiedPluginEntrypoint(PLUGIN_ID, VERSION, entrySource);
            runtime = AndroidXPluginRuntime.start(context, enforcer, session, broker, entrypoint);

            assertTrue("plugin did not request and present its diagnostics panel",
                    presented.await(15, TimeUnit.SECONDS));
            Map<String, Object> shown = panel.get();
            assertNotNull(shown);
            assertEquals("Universal Diagnostics", shown.get("title"));
            assertEquals("info", shown.get("severity"));
            assertEquals(Collections.emptyList(), shown.get("actions"));
            String body = (String) shown.get("body");
            assertTrue(body.contains("Overall: Degraded"));
            assertTrue(body.contains("Browser: OK"));
            assertTrue(body.contains("Plugin runtime: Unknown"));
            assertTrue("panel body must remain within the host protocol bound", body.length() <= 8192);
        } finally {
            if (runtime != null) runtime.stop("host_shutdown");
            else broker.closeSession(session);
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (AndroidXPluginRuntime.isRuntimeActive() && System.nanoTime() < deadline) {
                Thread.sleep(25);
            }
            assertFalse("isolated runtime should terminate after the test", AndroidXPluginRuntime.isRuntimeActive());
        }
    }
}
