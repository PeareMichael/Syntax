package com.pearemichael.syntax.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class PluginRepositoryTest {
    private File directory;
    private LocalPluginRepository repository;

    @Before public void setUp() throws Exception {
        directory = Files.createTempDirectory("syntax-pms-test").toFile();
        repository = new LocalPluginRepository(directory);
    }

    @After public void tearDown() throws Exception {
        File[] children = directory.listFiles();
        if (children != null) for (File child : children) Files.deleteIfExists(child.toPath());
        Files.deleteIfExists(directory.toPath());
    }

    private static PluginRecord record(String id, PluginRecord.State state) {
        return new PluginRecord(id, "com.example.p" + id.replace('-', '_').replace('.', '_'),
            "Example " + id, "1.0.0", "Test plugin", "syntax>=0.2",
            Arrays.asList("tabs.read", "history.read"), state);
    }

    @Test public void validatesMetadataAndCopiesCapabilityDeclarations() {
        List<String> capabilities = new ArrayList<>(Collections.singletonList("tabs.read"));
        PluginRecord valid = new PluginRecord("example.reader", "com.example.reader",
            "Reader", "1.0.0", null, null, capabilities, PluginRecord.State.AVAILABLE);
        capabilities.add("host.admin");
        assertEquals(Collections.singletonList("tabs.read"), valid.declaredCapabilities);
        assertThrows(UnsupportedOperationException.class,
            () -> valid.declaredCapabilities.add("host.admin"));
        assertThrows(IllegalArgumentException.class, () -> record("../escape", PluginRecord.State.AVAILABLE));
        assertThrows(IllegalArgumentException.class, () -> new PluginRecord("valid.id",
            "not a package", "Name", "1.0", "", "", Collections.emptyList(),
            PluginRecord.State.AVAILABLE));
        assertThrows(IllegalArgumentException.class, () -> new PluginRecord("valid.id",
            "com.example.plugin", "Name", "1.0", "", "",
            Arrays.asList("tabs.read", "tabs.read"), PluginRecord.State.AVAILABLE));
        assertThrows(IllegalArgumentException.class, () -> new PluginRecord("valid.id",
            "com.example.plugin", "Name", "1.0", "", "",
            Collections.singletonList("host.admin;delete"), PluginRecord.State.AVAILABLE));
    }

    @Test public void persistsListsRetrievesReplacesAndRemovesRecords() throws Exception {
        PluginRecord first = record("zeta.reader", PluginRecord.State.AVAILABLE);
        PluginRecord second = record("alpha.notes", PluginRecord.State.INSTALLED_DISABLED);
        repository.put(first);
        repository.put(second);

        assertEquals(first, repository.get(first.id));
        assertEquals(Arrays.asList("alpha.notes", "zeta.reader"),
            Arrays.asList(repository.list().get(0).id, repository.list().get(1).id));

        PluginRecord enabled = first.withState(PluginRecord.State.ENABLED);
        repository.put(enabled);
        assertEquals(enabled, new LocalPluginRepository(directory).get(first.id));
        assertEquals(2, repository.list().size());
        assertTrue(repository.remove(first.id));
        assertFalse(repository.remove(first.id));
        assertNull(repository.get(first.id));
        assertEquals(1, repository.list().size());
    }

    @Test public void rejectsInvalidIdsAndNullRecords() {
        assertThrows(IllegalArgumentException.class, () -> repository.get("../bad"));
        assertThrows(IllegalArgumentException.class, () -> repository.remove("Bad ID"));
        assertThrows(IllegalArgumentException.class, () -> repository.put(null));
    }

    @Test public void corruptStoreFailsClosedInsteadOfSilentlyDiscardingRecords() throws Exception {
        File store = new File(directory, "syntax_plugins.json");
        Files.write(store.toPath(), "{not-json".getBytes(StandardCharsets.UTF_8));
        java.io.IOException error = assertThrows(java.io.IOException.class, repository::list);
        assertTrue(error.getMessage().contains("invalid"));
    }

    @Test public void recordCountIsBounded() throws Exception {
        for (int i = 0; i < PluginRecord.MAX_RECORDS; i++) {
            repository.put(record("plugin." + i, PluginRecord.State.AVAILABLE));
        }
        assertEquals(PluginRecord.MAX_RECORDS, repository.list().size());
        assertThrows(java.io.IOException.class,
            () -> repository.put(record("plugin.overflow", PluginRecord.State.AVAILABLE)));
        assertNotNull(repository.get("plugin.0"));
    }
}

    @Test public void lifecycleEnablesDisablesAndRemovesOnlyMetadata() throws Exception {
        PluginRecord installed = record("installed.reader", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord pending = record("pending.reader", PluginRecord.State.INSTALL_PENDING);
        repository.put(installed);
        repository.put(pending);
        PluginLifecycle lifecycle = new PluginLifecycle(repository);

        assertTrue(lifecycle.enable(installed.id));
        assertEquals(PluginRecord.State.ENABLED, repository.get(installed.id).state);
        assertFalse(lifecycle.enable(installed.id));
        assertTrue(lifecycle.disable(installed.id));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.get(installed.id).state);
        assertFalse(lifecycle.disable(installed.id));

        assertFalse("An in-flight install record must not be removed", lifecycle.removeRecord(pending.id));
        assertNotNull(repository.get(pending.id));
        assertTrue("Removal affects the record only", lifecycle.removeRecord(installed.id));
        assertNull(repository.get(installed.id));
        assertNotNull("No package path is owned or deleted by this repository", repository.get(pending.id));
    }

    @Test public void permissionsAreDenyByDefaultRequireDeclarationAndCanBeRevoked() throws Exception {
        PluginRecord plugin = new PluginRecord("secure.reader", "com.example.secure_reader",
            "Secure Reader", "1.0", "", "", Arrays.asList("tabs.read", "history.read"),
            PluginRecord.State.INSTALLED_DISABLED);
        repository.put(plugin);
        LocalPluginPermissionStore persisted = new LocalPluginPermissionStore(directory);
        PluginPermissionManager permissions = new PluginPermissionManager(repository, persisted);

        assertFalse("Undecided capabilities must be denied", permissions.isGranted(plugin.id, "tabs.read"));
        assertFalse("Undeclared capabilities must be denied", permissions.isGranted(plugin.id, "host.admin"));
        assertThrows(IllegalArgumentException.class,
            () -> permissions.recordExplicitDecision(plugin.id, "host.admin", true));

        permissions.recordExplicitDecision(plugin.id, "tabs.read", true);
        assertTrue(permissions.isGranted(plugin.id, "tabs.read"));
        assertTrue("A decision should be persisted", new LocalPluginPermissionStore(directory)
            .get(plugin.id, "tabs.read").granted);

        permissions.recordExplicitDecision(plugin.id, "history.read", false);
        assertFalse("An explicit denial remains denied", permissions.isGranted(plugin.id, "history.read"));
        assertEquals(2, permissions.decisionsFor(plugin.id).size());

        assertTrue("Grant revocation should remove the decision",
            permissions.revoke(plugin.id, "tabs.read"));
        assertFalse("Revocation returns to deny-by-default", permissions.isGranted(plugin.id, "tabs.read"));
        assertFalse(permissions.revoke(plugin.id, "tabs.read"));
    }
