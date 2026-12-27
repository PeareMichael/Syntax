package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class PluginLifecycleTest {
    private static final String ID = "com.example.plugin";

    private static final class MemoryRepository implements PluginRepository {
        PluginRecord record;
        @Override public void put(PluginRecord value) { record = value; }
        @Override public PluginRecord get(String id) {
            return record != null && record.id.equals(id) ? record : null;
        }
        @Override public List<PluginRecord> list() {
            return record == null ? new ArrayList<>() : Arrays.asList(record);
        }
        @Override public boolean remove(String id) {
            if (get(id) == null) return false;
            record = null;
            return true;
        }
    }

    private static final class MemoryPermissions implements PluginPermissionStore {
        final Map<String, Decision> decisions = new HashMap<>();
        private String key(String pluginId, String capability) {
            return pluginId + ":" + capability;
        }
        @Override public Decision get(String pluginId, String capability) {
            return decisions.get(key(pluginId, capability));
        }
        @Override public void put(Decision decision) {
            decisions.put(key(decision.pluginId, decision.capability), decision);
        }
        @Override public boolean remove(String pluginId, String capability) {
            return decisions.remove(key(pluginId, capability)) != null;
        }
        @Override public List<Decision> list(String pluginId) {
            List<Decision> result = new ArrayList<>();
            for (Decision decision : decisions.values()) {
                if (pluginId.equals(decision.pluginId)) result.add(decision);
            }
            return result;
        }
        @Override public boolean removeAll(String pluginId) {
            return decisions.values().removeIf(value -> pluginId.equals(value.pluginId));
        }
    }

    private PluginRecord record(List<String> capabilities) {
        return new PluginRecord(ID, "org.example.plugin", "Example", "1.0.0", "", "",
                capabilities, PluginRecord.State.INSTALLED_DISABLED);
    }

    @Test public void missingCapabilityDecisionPreventsEnablement() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        MemoryPermissions permissions = new MemoryPermissions();
        repository.put(record(Arrays.asList("storage.private")));

        assertFalse(new PluginLifecycle(repository, permissions).enable(ID));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
    }

    @Test public void explicitDenialPreventsEnablement() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        MemoryPermissions permissions = new MemoryPermissions();
        repository.put(record(Arrays.asList("storage.private")));
        permissions.put(new PluginPermissionStore.Decision(ID, "storage.private", false, 10L));

        assertFalse(new PluginLifecycle(repository, permissions).enable(ID));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
    }

    @Test public void everyDeclaredCapabilityMustHaveAnExplicitGrant() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        MemoryPermissions permissions = new MemoryPermissions();
        repository.put(record(Arrays.asList("storage.private", "ui.panel.present")));
        permissions.put(new PluginPermissionStore.Decision(ID, "storage.private", true, 10L));

        assertFalse(new PluginLifecycle(repository, permissions).enable(ID));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);

        permissions.put(new PluginPermissionStore.Decision(ID, "ui.panel.present", true, 11L));
        assertTrue(new PluginLifecycle(repository, permissions).enable(ID));
        assertEquals(PluginRecord.State.ENABLED, repository.record.state);
    }

    @Test public void revokedGrantPreventsSubsequentEnablement() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        MemoryPermissions permissions = new MemoryPermissions();
        repository.put(record(Arrays.asList("storage.private")));
        permissions.put(new PluginPermissionStore.Decision(ID, "storage.private", true, 10L));
        PluginLifecycle lifecycle = new PluginLifecycle(repository, permissions);

        assertTrue(lifecycle.enable(ID));
        assertTrue(lifecycle.disable(ID));
        permissions.remove(ID, "storage.private");

        assertFalse(lifecycle.enable(ID));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
    }

    @Test public void pluginWithoutDeclaredCapabilitiesNeedsNoCapabilityGrant() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        repository.put(record(new ArrayList<>()));

        assertTrue(new PluginLifecycle(repository, new MemoryPermissions()).enable(ID));
        assertEquals(PluginRecord.State.ENABLED, repository.record.state);
    }
}
