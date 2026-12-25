package com.pearemichael.syntax.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;

import java.io.File;
import java.nio.file.Files;
import java.util.Collections;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class PluginInstallCoordinatorTest {
    private static final String DIGEST =
        "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    private File directory;
    private LocalPluginRepository repository;
    private PluginRecord available;

    @Before public void setUp() throws Exception {
        directory = Files.createTempDirectory("syntax-pms-coordinator").toFile();
        repository = new LocalPluginRepository(directory);
        available = new PluginRecord("example.reader", "com.example.reader", "Reader",
            "1.2.3", "Test plugin", "syntax>=0.2",
            Collections.singletonList("tabs.read"), PluginRecord.State.AVAILABLE);
        repository.put(available);
    }

    @After public void tearDown() throws Exception {
        File[] children = directory.listFiles();
        if (children != null) for (File child : children) Files.deleteIfExists(child.toPath());
        Files.deleteIfExists(directory.toPath());
    }

    private PluginPackageDescriptor descriptor() {
        return new PluginPackageDescriptor(available.id, available.packageName,
            available.version, DIGEST, 1024L);
    }

    private static PluginInstallAdapter adapterReturning(PluginInstallAdapter.Result result) {
        return new PluginInstallAdapter() {
            @Override public Result install(PluginPackageDescriptor descriptor) { return result; }
            @Override public boolean cancel(String requestId) { return true; }
        };
    }

    @Test public void adapterExceptionFailsClosedAndPersistsInstallFailed() throws Exception {
        PluginInstallAdapter adapter = new PluginInstallAdapter() {
            @Override public Result install(PluginPackageDescriptor descriptor) {
                throw new IllegalStateException("adapter failure");
            }
            @Override public boolean cancel(String requestId) { return false; }
        };

        PluginInstallCoordinator.Outcome outcome =
            new PluginInstallCoordinator(repository, adapter).install(descriptor());

        assertEquals(PluginInstallAdapter.Status.FAILED, outcome.status);
        assertEquals("adapter-error", outcome.errorCode);
        assertEquals(PluginRecord.State.INSTALL_FAILED, repository.get(available.id).state);
    }

    @Test public void nullAdapterResultFailsClosedAndPersistsInstallFailed() throws Exception {
        PluginInstallCoordinator.Outcome outcome =
            new PluginInstallCoordinator(repository, adapterReturning(null)).install(descriptor());

        assertEquals(PluginInstallAdapter.Status.FAILED, outcome.status);
        assertEquals("adapter-error", outcome.errorCode);
        assertEquals(PluginRecord.State.INSTALL_FAILED, repository.get(available.id).state);
    }

    @Test public void missingPluginRecordNeverCallsAdapter() throws Exception {
        final boolean[] called = {false};
        PluginInstallAdapter adapter = new PluginInstallAdapter() {
            @Override public Result install(PluginPackageDescriptor descriptor) {
                called[0] = true;
                return new Result(Status.SUCCEEDED, "", "");
            }
            @Override public boolean cancel(String requestId) { return false; }
        };
        PluginPackageDescriptor unknown = new PluginPackageDescriptor("example.unknown",
            "com.example.unknown", "1.0.0", DIGEST, 1024L);

        PluginInstallCoordinator.Outcome outcome =
            new PluginInstallCoordinator(repository, adapter).install(unknown);

        assertFalse(called[0]);
        assertEquals(PluginInstallAdapter.Status.FAILED, outcome.status);
        assertEquals("missing-metadata", outcome.errorCode);
    }

    @Test public void unsupportedLifecycleStateNeverCallsAdapter() throws Exception {
        repository.put(available.withState(PluginRecord.State.INSTALLED_DISABLED));
        final boolean[] called = {false};
        PluginInstallAdapter adapter = new PluginInstallAdapter() {
            @Override public Result install(PluginPackageDescriptor descriptor) {
                called[0] = true;
                return new Result(Status.SUCCEEDED, "", "");
            }
            @Override public boolean cancel(String requestId) { return false; }
        };

        PluginInstallCoordinator.Outcome outcome =
            new PluginInstallCoordinator(repository, adapter).install(descriptor());

        assertFalse(called[0]);
        assertEquals(PluginInstallAdapter.Status.FAILED, outcome.status);
        assertEquals("invalid-lifecycle-state", outcome.errorCode);
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.get(available.id).state);
    }

    @Test public void cancellationRequiresAdapterConfirmationAndRestoresAvailableState() throws Exception {
        PluginInstallAdapter adapter = new PluginInstallAdapter() {
            @Override public Result install(PluginPackageDescriptor descriptor) {
                return new Result(Status.PENDING, "request-123", "");
            }
            @Override public boolean cancel(String requestId) {
                return "request-123".equals(requestId);
            }
        };
        PluginInstallCoordinator coordinator = new PluginInstallCoordinator(repository, adapter);
        PluginInstallCoordinator.Outcome pending = coordinator.install(descriptor());

        assertEquals(PluginRecord.State.INSTALL_PENDING, repository.get(available.id).state);
        assertFalse(coordinator.cancel(available.id, "wrong-request"));
        assertEquals(PluginRecord.State.INSTALL_PENDING, repository.get(available.id).state);
        assertTrue(coordinator.cancel(available.id, pending.requestId));
        assertEquals(PluginRecord.State.AVAILABLE, repository.get(available.id).state);
        assertFalse(coordinator.cancel(available.id, pending.requestId));
    }

    @Test public void nullDescriptorIsRejectedBeforeAdapterInvocation() throws Exception {
        final boolean[] called = {false};
        PluginInstallAdapter adapter = new PluginInstallAdapter() {
            @Override public Result install(PluginPackageDescriptor descriptor) {
                called[0] = true;
                return new Result(Status.SUCCEEDED, "", "");
            }
            @Override public boolean cancel(String requestId) { return false; }
        };

        PluginInstallCoordinator coordinator = new PluginInstallCoordinator(repository, adapter);
        assertThrows(IllegalArgumentException.class, () -> coordinator.install(null));
        assertFalse(called[0]);
        assertEquals(PluginRecord.State.AVAILABLE, repository.get(available.id).state);
    }
}
