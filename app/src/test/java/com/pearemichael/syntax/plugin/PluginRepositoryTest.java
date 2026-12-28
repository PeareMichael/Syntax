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

    @Test public void legacyMetadataWithoutInvalidationFieldLoadsAndRoundTrips() throws Exception {
        File store = new File(directory, "syntax_plugins.json");
        String legacy = "[{\"id\":\"legacy.reader\",\"packageName\":\"com.example.legacy\","
            + "\"displayName\":\"Legacy Reader\",\"version\":\"1.0.0\","
            + "\"description\":\"\",\"compatibility\":\"\","
            + "\"declaredCapabilities\":[\"tabs.read\"],\"state\":\"INSTALLED_DISABLED\"}]";
        Files.write(store.toPath(), legacy.getBytes(StandardCharsets.UTF_8));
        PluginRecord loaded = repository.get("legacy.reader");
        assertNotNull(loaded);
        assertTrue(loaded.invalidatedCapabilities.isEmpty());
        repository.put(loaded.withInvalidatedCapability("tabs.read"));
        PluginRecord reloaded = new LocalPluginRepository(directory).get("legacy.reader");
        assertEquals(Collections.singletonList("tabs.read"), reloaded.invalidatedCapabilities);
        assertFalse(reloaded.withoutInvalidatedCapability("tabs.read")
            .isCapabilityInvalidated("tabs.read"));
    }

    @Test public void malformedInvalidationFieldFailsClosed() throws Exception {
        File store = new File(directory, "syntax_plugins.json");
        String prefix = "[{\"id\":\"legacy.reader\",\"packageName\":\"com.example.legacy\","
            + "\"displayName\":\"Legacy Reader\",\"version\":\"1.0.0\","
            + "\"description\":\"\",\"compatibility\":\"\","
            + "\"declaredCapabilities\":[\"tabs.read\"],";
        String suffix = "\"state\":\"INSTALLED_DISABLED\"}]";
        for (String malformed : Arrays.asList("\"invalidatedCapabilities\":\"tabs.read\"",
                "\"invalidatedCapabilities\":{}", "\"invalidatedCapabilities\":null",
                "\"invalidatedCapabilities\":[1]")) {
            Files.write(store.toPath(), (prefix + malformed + "," + suffix)
                .getBytes(StandardCharsets.UTF_8));
            java.io.IOException error = assertThrows(java.io.IOException.class,
                () -> repository.get("legacy.reader"));
            assertTrue("Malformed invalidation metadata must fail closed",
                error.getMessage().contains("invalid"));
        }
    }

    @Test public void putIfAbsentNeverReplacesAnExistingPluginId() throws Exception {
        PluginRecord first = record("example.reader", PluginRecord.State.AVAILABLE);
        PluginRecord second = new PluginRecord(first.id, first.packageName, "Replacement",
                "2.0.0", "different candidate", first.compatibility,
                first.declaredCapabilities, PluginRecord.State.AVAILABLE);

        assertTrue(repository.putIfAbsent(first));
        assertFalse(repository.putIfAbsent(second));
        assertEquals(first, repository.get(first.id));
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

    @Test public void lifecycleEnablesDisablesAndRemovesOnlyMetadata() throws Exception {
        PluginRecord installed = record("installed.reader", PluginRecord.State.INSTALLED_DISABLED);
        PluginRecord pending = record("pending.reader", PluginRecord.State.INSTALL_PENDING);
        repository.put(installed);
        repository.put(pending);
        LocalPluginPermissionStore permissionStore = new LocalPluginPermissionStore(directory);
        PluginPermissionManager permissionManager = new PluginPermissionManager(repository, permissionStore);
        permissionManager.recordExplicitDecision(installed.id, "tabs.read", true);
        permissionManager.recordExplicitDecision(installed.id, "history.read", true);
        PluginLifecycle lifecycle = new PluginLifecycle(repository, permissionStore);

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
        assertNull("Removing a plugin record must also clear its saved grants",
            permissionStore.get(installed.id, "tabs.read"));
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

    @Test public void packageDescriptorAndFakeAdapterCoverInstallOutcomes() throws Exception {
        PluginRecord available = record("package.reader", PluginRecord.State.AVAILABLE);
        repository.put(available);
        String digest = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(
            available.id, available.packageName, available.version, digest, 1024L);
        assertTrue(PluginPackageValidator.validate(descriptor, available).valid);
        assertFalse(PluginPackageValidator.validate(
            new PluginPackageDescriptor(available.id, "com.other.package",
                available.version, digest, 1024L), available).valid);
        assertThrows(IllegalArgumentException.class, () -> new PluginPackageDescriptor(
            available.id, available.packageName, available.version, "not-a-digest", 1024L));

        FakePluginInstallAdapter adapter = new FakePluginInstallAdapter();
        PluginInstallCoordinator coordinator = new PluginInstallCoordinator(repository, adapter);

        adapter.setNextResult(PluginInstallAdapter.Status.PENDING, "");
        PluginInstallCoordinator.Outcome pending = coordinator.install(descriptor);
        assertEquals(PluginInstallAdapter.Status.PENDING, pending.status);
        assertEquals(PluginRecord.State.INSTALL_PENDING, repository.get(available.id).state);
        assertTrue(coordinator.cancel(available.id, pending.requestId));
        assertEquals(PluginRecord.State.AVAILABLE, repository.get(available.id).state);

        adapter.setNextResult(PluginInstallAdapter.Status.SUCCEEDED, "");
        assertEquals(PluginInstallAdapter.Status.SUCCEEDED, coordinator.install(descriptor).status);
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.get(available.id).state);

        assertFalse("Installed plugins must not be reinstalled by this metadata coordinator",
            coordinator.install(descriptor).status == PluginInstallAdapter.Status.SUCCEEDED);
    }

    @Test public void packageAdapterFailureAndCancellationReturnSafeMetadataStates() throws Exception {
        PluginRecord available = record("package.notes", PluginRecord.State.AVAILABLE);
        repository.put(available);
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(available.id,
            available.packageName, available.version,
            "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789", 2048L);
        FakePluginInstallAdapter adapter = new FakePluginInstallAdapter();
        PluginInstallCoordinator coordinator = new PluginInstallCoordinator(repository, adapter);

        adapter.setNextResult(PluginInstallAdapter.Status.FAILED, "package-rejected");
        PluginInstallCoordinator.Outcome failed = coordinator.install(descriptor);
        assertEquals(PluginInstallAdapter.Status.FAILED, failed.status);
        assertEquals("package-rejected", failed.errorCode);
        assertEquals(PluginRecord.State.INSTALL_FAILED, repository.get(available.id).state);

        adapter.setNextResult(PluginInstallAdapter.Status.CANCELLED, "");
        PluginInstallCoordinator.Outcome cancelled = coordinator.install(descriptor);
        assertEquals(PluginInstallAdapter.Status.CANCELLED, cancelled.status);
        assertEquals(PluginRecord.State.AVAILABLE, repository.get(available.id).state);
    }

    @Test public void pendingInstallRequiresBoundedSafeRequestIdentifier() {
        assertThrows(IllegalArgumentException.class, () -> new PluginInstallAdapter.Result(
            PluginInstallAdapter.Status.PENDING, "", ""));
        assertThrows(IllegalArgumentException.class, () -> new PluginInstallAdapter.Result(
            PluginInstallAdapter.Status.PENDING, "../unsafe", ""));
        assertThrows(IllegalArgumentException.class, () -> new PluginInstallAdapter.Result(
            PluginInstallAdapter.Status.FAILED, "", "invalid error code"));
        assertEquals("request-1", new PluginInstallAdapter.Result(
            PluginInstallAdapter.Status.PENDING, "request-1", "").requestId);
    }

}
