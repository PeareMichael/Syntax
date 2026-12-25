package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginRecord;
import com.pearemichael.syntax.plugin.PluginRepository;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public final class PluginLifecycleManagerTest {
    private static final class Repository implements PluginRepository {
        PluginRecord record;
        Repository(PluginRecord record) { this.record = record; }
        @Override public void put(PluginRecord value) { record = value; }
        @Override public PluginRecord get(String id) {
            return record != null && record.id.equals(id) ? record : null;
        }
        @Override public List<PluginRecord> list() {
            List<PluginRecord> values = new ArrayList<>();
            if (record != null) values.add(record);
            return values;
        }
        @Override public boolean remove(String id) { record = null; return true; }
    }

    private static final class Services implements CapabilityBroker.HostServices {
        @Override public JSONObject storageGet(String id, String key) { return new JSONObject(); }
        @Override public void storagePut(String id, String key, JSONObject value) {}
        @Override public void storageDelete(String id, String key) {}
        @Override public JSONObject readPrivacyFilteredHealthSummary() { return new JSONObject(); }
        @Override public void presentInformationPanel(String id, String title, String body, String severity) {}
    }

    private static PluginRecord installed() {
        return new PluginRecord("example.plugin", "com.example.plugin", "Example", "1.0.0",
            "", "", Collections.singletonList("health.summary.read"),
            PluginRecord.State.INSTALLED_DISABLED);
    }

    @Test public void startRequiresInstalledDisabledAndStopsCleanly() throws Exception {
        Repository repository = new Repository(installed());
        CapabilityBroker broker = new CapabilityBroker();
        final int[] closed = {0};
        PluginLifecycleManager manager = new PluginLifecycleManager(repository, broker, new Services(),
            () -> new PluginLifecycleManager.Runtime() {
                @Override public String evaluate(String source, long timeout) { return "started"; }
                @Override public void close() { closed[0]++; }
            }, record -> "1 + 1;");
        PluginLifecycleManager.StartResult started = manager.start("example.plugin");
        assertEquals("started", started.entryResult);
        assertTrue(manager.isRunning("example.plugin"));
        assertEquals(PluginRecord.State.ENABLED, repository.record.state);
        manager.stop("example.plugin");
        assertFalse(manager.isRunning("example.plugin"));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
        assertEquals(1, closed[0]);
        manager.close();
    }

    @Test public void startFailureClosesRuntimeAndDoesNotEnableRecord() throws Exception {
        Repository repository = new Repository(installed());
        CapabilityBroker broker = new CapabilityBroker();
        final int[] closed = {0};
        PluginLifecycleManager manager = new PluginLifecycleManager(repository, broker, new Services(),
            () -> new PluginLifecycleManager.Runtime() {
                @Override public String evaluate(String source, long timeout) throws Exception {
                    throw new IOException("runtime failure");
                }
                @Override public void close() { closed[0]++; }
            }, record -> "throw new Error('fail');");
        try {
            manager.start("example.plugin");
            fail("Expected startup failure");
        } catch (IOException expected) {
            assertEquals("runtime failure", expected.getMessage());
        }
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
        assertFalse(manager.isRunning("example.plugin"));
        assertEquals(1, closed[0]);
        manager.close();
    }

    @Test public void restartRecoveryDisablesStaleEnabledMetadata() throws Exception {
        Repository repository = new Repository(installed().withState(PluginRecord.State.ENABLED));
        PluginLifecycleManager manager = new PluginLifecycleManager(repository, new CapabilityBroker(),
            new Services(), () -> { throw new AssertionError("Must not auto-start"); },
            record -> { throw new AssertionError("Must not load source"); });
        manager.recoverAfterProcessRestart();
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
        manager.close();
    }

    @Test public void unknownAndNonInstalledPluginsCannotStart() throws Exception {
        Repository repository = new Repository(installed().withState(PluginRecord.State.AVAILABLE));
        PluginLifecycleManager manager = new PluginLifecycleManager(repository, new CapabilityBroker(),
            new Services(), () -> { throw new AssertionError("Must not open runtime"); },
            record -> { throw new AssertionError("Must not load source"); });
        try {
            manager.start("example.plugin");
            fail("Expected invalid state");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("installed-disabled"));
        }
        try {
            manager.start("missing.plugin");
            fail("Expected missing plugin");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("not installed"));
        }
        manager.close();
    }
}
