package com.pearemichael.syntax.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

public final class PluginLifecycleTest {
    private static final String ID = "example.reader";
    private static final String CAPABILITY = "tabs.read";

    private MemoryRepository plugins;
    private MemoryPermissions permissions;
    private PluginLifecycle lifecycle;

    @Before public void setUp() {
        plugins = new MemoryRepository();
        permissions = new MemoryPermissions();
        lifecycle = new PluginLifecycle(plugins, permissions);
    }

    private PluginRecord record(PluginRecord.State state) {
        return new PluginRecord(ID, "com.example.reader", "Example Reader", "1.0.0",
            "Test record", "SYNTAX baseline", Collections.singletonList(CAPABILITY), state);
    }

    @Test public void enableTransitionsOnlyInstalledDisabledRecords() throws Exception {
        plugins.put(record(PluginRecord.State.AVAILABLE));
        assertFalse(lifecycle.enable(ID));
        assertEquals(PluginRecord.State.AVAILABLE, plugins.get(ID).state);

        plugins.put(record(PluginRecord.State.INSTALLED_DISABLED));
        assertTrue(lifecycle.enable(ID));
        assertEquals(PluginRecord.State.ENABLED, plugins.get(ID).state);
        assertFalse(lifecycle.enable(ID));
    }

    @Test public void disableTransitionsOnlyEnabledRecords() throws Exception {
        plugins.put(record(PluginRecord.State.INSTALLED_DISABLED));
        assertFalse(lifecycle.disable(ID));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, plugins.get(ID).state);

        plugins.put(record(PluginRecord.State.ENABLED));
        assertTrue(lifecycle.disable(ID));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, plugins.get(ID).state);
        assertFalse(lifecycle.disable(ID));
    }

    @Test public void enableAndDisableRejectMissingRecords() throws Exception {
        assertFalse(lifecycle.enable(ID));
        assertFalse(lifecycle.disable(ID));
        assertNull(plugins.get(ID));
    }

    @Test public void removeRecordDeletesMetadataAndAssociatedPermissionDecisions() throws Exception {
        plugins.put(record(PluginRecord.State.INSTALLED_DISABLED));
        permissions.put(new PluginPermissionStore.Decision(ID, CAPABILITY, true, 123L));
        permissions.put(new PluginPermissionStore.Decision(ID, "history.read", false, 124L));
        permissions.put(new PluginPermissionStore.Decision("example.notes", CAPABILITY, true, 125L));

        assertTrue(lifecycle.removeRecord(ID));
        assertNull(plugins.get(ID));
        assertTrue(permissions.list(ID).isEmpty());
        assertEquals(1, permissions.list("example.notes").size());
        assertFalse(lifecycle.removeRecord(ID));
    }

    @Test public void pendingInstallCannotBeRemovedOrLosePermissionDecisions() throws Exception {
        plugins.put(record(PluginRecord.State.INSTALL_PENDING));
        permissions.put(new PluginPermissionStore.Decision(ID, CAPABILITY, true, 123L));

        assertFalse(lifecycle.removeRecord(ID));
        assertEquals(PluginRecord.State.INSTALL_PENDING, plugins.get(ID).state);
        assertEquals(1, permissions.list(ID).size());
    }

    @Test public void removalAlsoWorksForEnabledMetadataWithoutExecutingCode() throws Exception {
        plugins.put(record(PluginRecord.State.ENABLED));
        assertTrue(lifecycle.removeRecord(ID));
        assertNull(plugins.get(ID));
    }

    private static final class MemoryRepository implements PluginRepository {
        private final Map<String, PluginRecord> records = new HashMap<>();

        @Override public void put(PluginRecord record) { records.put(record.id, record); }
        @Override public PluginRecord get(String id) { return records.get(id); }
        @Override public List<PluginRecord> list() { return new ArrayList<>(records.values()); }
        @Override public boolean remove(String id) { return records.remove(id) != null; }
    }

    private static final class MemoryPermissions implements PluginPermissionStore {
        private final List<Decision> decisions = new ArrayList<>();

        @Override public Decision get(String pluginId, String capability) {
            for (Decision item : decisions) {
                if (item.pluginId.equals(pluginId) && item.capability.equals(capability)) return item;
            }
            return null;
        }
        @Override public void put(Decision decision) {
            remove(decision.pluginId, decision.capability);
            decisions.add(decision);
        }
        @Override public boolean remove(String pluginId, String capability) {
            return decisions.removeIf(item -> item.pluginId.equals(pluginId)
                && item.capability.equals(capability));
        }
        @Override public List<Decision> list(String pluginId) {
            List<Decision> result = new ArrayList<>();
            for (Decision item : decisions) if (item.pluginId.equals(pluginId)) result.add(item);
            return result;
        }
        @Override public boolean removeAll(String pluginId) {
            return decisions.removeIf(item -> item.pluginId.equals(pluginId));
        }
    }
}
