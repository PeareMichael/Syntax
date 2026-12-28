package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.Collections;
import java.util.List;

public final class PluginPermissionManagerTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private static final class MutableRepository implements PluginRepository {
        private PluginRecord current;
        MutableRepository(PluginRecord initial) { current = initial; }
        @Override public void put(PluginRecord record) { current = record; }
        @Override public PluginRecord get(String id) {
            return current.id.equals(id) ? current : null;
        }
        @Override public List<PluginRecord> list() { return Collections.singletonList(current); }
        @Override public boolean remove(String id) { return false; }
    }

    private static PluginRecord record(PluginRecord.State state) {
        return new PluginRecord("com.example.plugin", "org.example.plugin", "Example Plugin",
                "1.0.0", "description", "1.0.0",
                Collections.singletonList("storage.private"), state);
    }

    @Test public void uninstalledMetadataCannotExposeOrCreateCapabilityGrants() throws Exception {
        File root = temporary.newFolder("uninstalled-capability");
        MutableRepository repository = new MutableRepository(record(PluginRecord.State.AVAILABLE));
        LocalPluginPermissionStore store = new LocalPluginPermissionStore(root);
        store.put(new PluginPermissionStore.Decision("com.example.plugin",
                "storage.private", true, 1234L));
        PluginPermissionManager manager = new PluginPermissionManager(repository, store);

        assertFalse("A stale pre-install grant must not be effective for an AVAILABLE record",
                manager.isGranted("com.example.plugin", "storage.private"));
        try {
            manager.recordExplicitDecision("com.example.plugin", "storage.private", true);
            fail("Capability grants must require an installed package record");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("installed"));
        }
        try {
            manager.revoke("com.example.plugin", "storage.private");
            fail("Permission changes must require an installed package record");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("installed"));
        }

        repository.put(record(PluginRecord.State.INSTALLED_DISABLED));
        manager.recordExplicitDecision("com.example.plugin", "storage.private", true);
        assertTrue("An explicit grant is effective only after package installation",
                manager.isGranted("com.example.plugin", "storage.private"));
    }

    @Test public void failedOrMissingMetadataNeverAuthorizesCapabilities() throws Exception {
        File root = temporary.newFolder("failed-capability");
        MutableRepository repository = new MutableRepository(record(PluginRecord.State.INSTALL_FAILED));
        LocalPluginPermissionStore store = new LocalPluginPermissionStore(root);
        store.put(new PluginPermissionStore.Decision("com.example.plugin",
                "storage.private", true, 1234L));
        PluginPermissionManager manager = new PluginPermissionManager(repository, store);

        assertFalse(manager.isGranted("com.example.plugin", "storage.private"));
        try {
            manager.recordExplicitDecision("com.example.plugin", "storage.private", true);
            fail("INSTALL_FAILED metadata must not accept capability grants");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("installed"));
        }
        assertFalse(manager.isGranted("missing.plugin", "storage.private"));
    }
}
