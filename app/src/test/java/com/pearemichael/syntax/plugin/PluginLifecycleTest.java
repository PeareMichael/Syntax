package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;

public class PluginLifecycleTest {
    private static final String ID = "com.example.plugin";

    private static final class MemoryRepository implements PluginRepository {
        PluginRecord record;
        boolean failRemove;
        @Override public void put(PluginRecord value) { record = value; }
        @Override public PluginRecord get(String id) {
            return record != null && record.id.equals(id) ? record : null;
        }
        @Override public List<PluginRecord> list() {
            return record == null ? new ArrayList<>() : Arrays.asList(record);
        }
        @Override public boolean remove(String id) throws IOException {
            if (failRemove) throw new IOException("Injected repository removal failure");
            if (get(id) == null) return false;
            record = null;
            return true;
        }
    }

    private static final class MemoryPermissions implements PluginPermissionStore {
        final Map<String, Decision> decisions = new HashMap<>();
        volatile CountDownLatch readEntered;
        volatile CountDownLatch continueRead;
        volatile boolean blockNextRead;
        private String key(String pluginId, String capability) {
            return pluginId + ":" + capability;
        }
        @Override public Decision get(String pluginId, String capability) throws IOException {
            if (blockNextRead) {
                blockNextRead = false;
                readEntered.countDown();
                try {
                    if (!continueRead.await(5, TimeUnit.SECONDS)) {
                        throw new IOException("Timed out waiting to release permission read");
                    }
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Permission read interrupted", interrupted);
                }
            }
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

    @Test public void explicitDenialImmediatelyDisablesAnEnabledPlugin() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        MemoryPermissions permissions = new MemoryPermissions();
        repository.put(record(Arrays.asList("storage.private")).withState(PluginRecord.State.ENABLED));
        permissions.put(new PluginPermissionStore.Decision(ID, "storage.private", true, 10L));

        new PluginPermissionManager(repository, permissions)
                .recordExplicitDecision(ID, "storage.private", false);

        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
        assertFalse(permissions.get(ID, "storage.private").granted);
    }

    @Test public void failedRecordRemovalLeavesPluginDisabledAndClearsItsGrants() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        MemoryPermissions permissions = new MemoryPermissions();
        repository.put(record(Arrays.asList("storage.private")).withState(PluginRecord.State.ENABLED));
        permissions.put(new PluginPermissionStore.Decision(ID, "storage.private", true, 10L));
        repository.failRemove = true;

        try {
            new PluginLifecycle(repository, permissions).removeRecord(ID);
            fail("Injected repository failure should be propagated");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("Injected"));
        }

        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
        assertNull(permissions.get(ID, "storage.private"));
    }

    @Test public void concurrentRevocationCannotRaceWithEnablement() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        MemoryPermissions permissions = new MemoryPermissions();
        repository.put(record(Arrays.asList("storage.private")));
        permissions.put(new PluginPermissionStore.Decision(ID, "storage.private", true, 10L));
        permissions.readEntered = new CountDownLatch(1);
        permissions.continueRead = new CountDownLatch(1);
        permissions.blockNextRead = true;

        PluginLifecycle lifecycle = new PluginLifecycle(repository, permissions);
        PluginPermissionManager manager = new PluginPermissionManager(repository, permissions);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        AtomicReference<Boolean> enableResult = new AtomicReference<>();
        AtomicReference<Boolean> revokeResult = new AtomicReference<>();

        Thread enable = new Thread(() -> {
            try { enableResult.set(lifecycle.enable(ID)); }
            catch (Throwable error) { failure.compareAndSet(null, error); }
        }, "pms-enable-race-test");
        enable.start();
        assertTrue("Enable must reach the permission read",
                permissions.readEntered.await(5, TimeUnit.SECONDS));

        CountDownLatch revokeStarted = new CountDownLatch(1);
        Thread revoke = new Thread(() -> {
            revokeStarted.countDown();
            try { revokeResult.set(manager.revoke(ID, "storage.private")); }
            catch (Throwable error) { failure.compareAndSet(null, error); }
        }, "pms-revoke-race-test");
        revoke.start();
        assertTrue(revokeStarted.await(5, TimeUnit.SECONDS));

        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (revoke.getState() != Thread.State.BLOCKED
                && revoke.getState() != Thread.State.TERMINATED
                && System.nanoTime() < deadline) {
            Thread.yield();
        }
        assertEquals("Revocation must wait for the atomic enablement check-and-write",
                Thread.State.BLOCKED, revoke.getState());

        permissions.continueRead.countDown();
        enable.join(5000);
        revoke.join(5000);
        assertFalse("Enable thread must finish", enable.isAlive());
        assertFalse("Revocation thread must finish", revoke.isAlive());
        if (failure.get() != null) throw new AssertionError("Concurrent permission operation failed", failure.get());

        assertEquals(Boolean.TRUE, enableResult.get());
        assertEquals(Boolean.TRUE, revokeResult.get());
        assertEquals("Revocation must leave the plugin disabled",
                PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
        assertNull("Revoked capability must no longer have a stored grant",
                permissions.get(ID, "storage.private"));
    }

    @Test public void pluginWithoutDeclaredCapabilitiesNeedsNoCapabilityGrant() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        repository.put(record(new ArrayList<>()));

        assertTrue(new PluginLifecycle(repository, new MemoryPermissions()).enable(ID));
        assertEquals(PluginRecord.State.ENABLED, repository.record.state);
    }
    @Test public void revokingRequiredCapabilityDisablesEnabledPluginAndPreservesOtherGrant()
            throws Exception {
        MemoryRepository repository = new MemoryRepository();
        MemoryPermissions permissions = new MemoryPermissions();
        repository.put(record(Arrays.asList("storage.private", "ui.panel.present")));
        PluginPermissionManager manager = new PluginPermissionManager(repository, permissions);
        manager.recordExplicitDecision(ID, "storage.private", true);
        manager.recordExplicitDecision(ID, "ui.panel.present", true);
        PluginLifecycle lifecycle = new PluginLifecycle(repository, permissions);
        assertTrue(lifecycle.enable(ID));

        assertTrue(manager.revoke(ID, "storage.private"));
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, repository.record.state);
        assertNull(permissions.get(ID, "storage.private"));
        assertTrue(permissions.get(ID, "ui.panel.present").granted);
        assertFalse(lifecycle.enable(ID));
    }

}
