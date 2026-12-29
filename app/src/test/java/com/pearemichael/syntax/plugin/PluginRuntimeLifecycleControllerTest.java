package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public final class PluginRuntimeLifecycleControllerTest {
    private static final String ID = "example.plugin";
    private static final String CAP = "health.summary.read";

    private static final class Repo implements PluginRepository {
        final List<String> events;
        PluginRecord record;
        boolean failPut;
        Repo(List<String> events) { this.events = events; }
        @Override public void put(PluginRecord value) throws java.io.IOException {
            if (failPut) throw new java.io.IOException("simulated metadata persistence failure");
            record = value; events.add("metadata:" + value.state.name());
        }
        @Override public PluginRecord get(String id) { return record != null && record.id.equals(id) ? record : null; }
        @Override public List<PluginRecord> list() { return record == null ? Collections.emptyList() : Arrays.asList(record); }
        @Override public boolean remove(String id) { events.add("metadata:removed"); if (get(id) == null) return false; record = null; return true; }
    }

    private static final class Permissions implements PluginPermissionStore {
        final List<String> events;
        Decision decision;
        boolean failPut;
        boolean failRemove;
        Permissions(List<String> events) { this.events = events; }
        @Override public Decision get(String id, String cap) { return decision; }
        @Override public void put(Decision value) throws java.io.IOException {
            if (failPut) throw new java.io.IOException("simulated permission persistence failure");
            decision = value; events.add("permission:" + value.granted);
        }
        @Override public boolean remove(String id, String cap) throws java.io.IOException {
            if (failRemove) throw new java.io.IOException("simulated permission removal failure");
            events.add("permission:revoked"); boolean had=decision!=null;decision=null;return had;
        }
        @Override public List<Decision> list(String id) { return decision==null?Collections.emptyList():Collections.singletonList(decision); }
        @Override public boolean removeAll(String id) { events.add("permission:removeAll");boolean had=decision!=null;decision=null;return had; }
    }

    private static PluginRecord enabled() {
        return new PluginRecord(ID, "com.example.plugin", "Example", "1.0.0",
                "", "", Collections.singletonList(CAP), PluginRecord.State.ENABLED);
    }

    @Test public void disableStopsRuntimeBeforeChangingMetadata() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        PluginRuntimeLifecycleController controller = new PluginRuntimeLifecycleController(
                repo, permissions, (id, reason) -> events.add("stop:" + reason));
        assertTrue(controller.disable(ID));
        assertEquals(Arrays.asList("stop:user_disabled", "metadata:INSTALLED_DISABLED"), events);
    }

    @Test public void revokePersistsDenyBeforeStoppingRuntime() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);
        PluginRuntimeLifecycleController controller = new PluginRuntimeLifecycleController(
                repo, permissions, (id, reason) -> events.add("stop:" + reason));
        assertTrue(controller.revoke(ID, CAP));
        assertEquals(Arrays.asList("metadata:INSTALLED_DISABLED", "permission:revoked", "stop:permission_revoked"), events);
    }

    @Test public void explicitDenialPersistsBeforeStoppingRuntime() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        PluginRuntimeLifecycleController controller = new PluginRuntimeLifecycleController(
                repo, permissions, (id, reason) -> events.add("stop:" + reason));
        controller.recordExplicitDecision(ID, CAP, false);
        assertEquals(Arrays.asList("metadata:INSTALLED_DISABLED", "permission:false",
                "metadata:INSTALLED_DISABLED", "stop:permission_revoked"), events);
        assertFalse(repo.record.isCapabilityInvalidated(CAP));
        assertFalse(permissions.decision.granted);
    }

    @Test public void removeStopsRuntimeBeforeRemovingPermissionsAndMetadata() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);
        PluginRuntimeLifecycleController controller = new PluginRuntimeLifecycleController(
                repo, permissions, (id, reason) -> events.add("stop:" + reason));
        assertTrue(controller.remove(ID));
        assertEquals(Arrays.asList("stop:uninstall", "metadata:INSTALLED_DISABLED", "permission:removeAll", "metadata:removed"), events);
    }


    @Test public void disableKeepsStartAdmissionBlockedUntilMetadataTransitionCompletes() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { events.add("transition:begin"); }
            @Override public void stop(String id, String reason) { events.add("stop:" + reason); }
            @Override public void endTransition(String id) { events.add("transition:end"); }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, permissions, stopper);

        assertTrue(controller.disable(ID));
        assertEquals(Arrays.asList("transition:begin", "stop:user_disabled",
                "metadata:INSTALLED_DISABLED", "transition:end"), events);
    }

    @Test public void revokeFencesStartsAcrossPermissionPersistenceAndRuntimeStop() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { events.add("transition:begin"); }
            @Override public void stop(String id, String reason) { events.add("stop:" + reason); }
            @Override public void endTransition(String id) { events.add("transition:end"); }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, permissions, stopper);

        assertTrue(controller.revoke(ID, CAP));
        assertEquals(Arrays.asList("transition:begin", "metadata:INSTALLED_DISABLED",
                "permission:revoked", "stop:permission_revoked", "transition:end"), events);
    }

    @Test public void revokeStopsRuntimeAndReleasesStartFenceWhenPermissionRemovalFails() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);
        permissions.failRemove = true;
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { events.add("transition:begin"); }
            @Override public void stop(String id, String reason) { events.add("stop:" + reason); }
            @Override public void endTransition(String id) { events.add("transition:end"); }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, permissions, stopper);

        assertThrows(java.io.IOException.class, () -> controller.revoke(ID, CAP));
        assertEquals(Arrays.asList("transition:begin", "metadata:INSTALLED_DISABLED",
                "stop:permission_revoked", "transition:end"), events);
    }

    @Test public void explicitDenialStopsRuntimeAndReleasesStartFenceWhenPersistenceFails()
            throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);
        permissions.failPut = true;
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { events.add("transition:begin"); }
            @Override public void stop(String id, String reason) { events.add("stop:" + reason); }
            @Override public void endTransition(String id) { events.add("transition:end"); }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, permissions, stopper);

        assertThrows(java.io.IOException.class,
                () -> controller.recordExplicitDecision(ID, CAP, false));
        assertEquals(Arrays.asList("transition:begin", "metadata:INSTALLED_DISABLED",
                "stop:permission_revoked", "transition:end"), events);
        assertTrue(permissions.decision.granted);
        assertTrue(repo.record.isCapabilityInvalidated(CAP));
        PluginPermissionManager manager = new PluginPermissionManager(repo, permissions);
        assertFalse("Old durable Allow cannot override the tombstone", manager.isGranted(ID, CAP));
        assertFalse("The plugin cannot be re-enabled with the stale Allow",
                new PluginLifecycle(repo, permissions).enable(ID));

        permissions.failPut = false;
        manager.recordExplicitDecision(ID, CAP, true);
        assertFalse(repo.record.isCapabilityInvalidated(CAP));
        assertTrue(manager.isGranted(ID, CAP));
        assertTrue(new PluginLifecycle(repo, permissions).enable(ID));
    }

    @Test public void grantingCapabilityDoesNotStopOrExecutePlugin() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        PluginRuntimeLifecycleController controller = new PluginRuntimeLifecycleController(
                repo, permissions, (id, reason) -> events.add("stop:" + reason));
        controller.recordExplicitDecision(ID, CAP, true);
        assertEquals(Collections.singletonList("permission:true"), events);
    }

    @Test public void disableReleasesStartFenceWhenMetadataPersistenceFails() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events);
        repo.record = enabled();
        repo.failPut = true;
        PluginRuntimeStartGate gate = new PluginRuntimeStartGate();
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { gate.beginLifecycleTransition(id); }
            @Override public void stop(String id, String reason) { events.add("stop:" + reason); }
            @Override public void endTransition(String id) { gate.endLifecycleTransition(id); }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, new Permissions(events), stopper);

        assertThrows(java.io.IOException.class, () -> controller.disable(ID));
        assertEquals(PluginRecord.State.ENABLED, repo.record.state);
        assertEquals(Collections.singletonList("stop:user_disabled"), events);

        long nextStart = gate.beginStart(ID);
        assertTrue("failed persistence must not leave future explicit starts permanently fenced",
                gate.isCurrent(ID, nextStart));
    }

    @Test public void revokeClosesActiveBrokerSessionAndCancelsInflightHostOperation()
            throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events);
        repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);

        PluginCapabilityEnforcer enforcer = new PluginCapabilityEnforcer(repo, permissions,
                Collections.singletonMap(CAP, 1), record -> true);
        PluginCapabilityEnforcer.Session session = enforcer.openSession(ID);
        assertNotNull(session);

        java.util.concurrent.CountDownLatch entered = new java.util.concurrent.CountDownLatch(1);
        PluginHostOperationBroker broker = new PluginHostOperationBroker(enforcer,
                Collections.singletonMap(CAP, (pluginId, params, cancellation) -> {
                    entered.countDown();
                    while (true) {
                        cancellation.throwIfCancelled();
                        try {
                            Thread.sleep(5L);
                        } catch (InterruptedException interrupted) {
                            Thread.currentThread().interrupt();
                            cancellation.throwIfCancelled();
                            throw interrupted;
                        }
                    }
                }));
        java.util.concurrent.ExecutorService worker =
                java.util.concurrent.Executors.newSingleThreadExecutor();
        PluginRuntimeStartGate gate = new PluginRuntimeStartGate();
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) {
                events.add("transition:begin");
                gate.beginLifecycleTransition(id);
            }
            @Override public void stop(String id, String reason) {
                events.add("stop:" + reason);
                broker.closeSession(session);
            }
            @Override public void endTransition(String id) {
                gate.endLifecycleTransition(id);
                events.add("transition:end");
            }
        };

        try {
            java.util.concurrent.Future<PluginHostOperationBroker.Response> pending =
                    worker.submit(() -> broker.dispatch(session, "in-flight-revoke",
                            CAP, Collections.emptyMap()));
            assertTrue("Host operation did not start", entered.await(5,
                    java.util.concurrent.TimeUnit.SECONDS));

            PluginRuntimeLifecycleController controller =
                    new PluginRuntimeLifecycleController(repo, permissions, stopper);
            assertTrue(controller.revoke(ID, CAP));

            PluginHostOperationBroker.Response response =
                    pending.get(5, java.util.concurrent.TimeUnit.SECONDS);
            assertFalse(response.ok);
            assertEquals("REQUEST_TIMEOUT", response.errorCode);
            assertTrue("Revocation must close the authenticated runtime session", session.isClosed());
            assertEquals(PluginRecord.State.INSTALLED_DISABLED, repo.record.state);
            assertEquals(Arrays.asList("transition:begin", "metadata:INSTALLED_DISABLED",
                    "permission:revoked", "stop:permission_revoked", "transition:end"), events);
        } finally {
            broker.closeSession(session);
            worker.shutdownNow();
        }
    }
}
