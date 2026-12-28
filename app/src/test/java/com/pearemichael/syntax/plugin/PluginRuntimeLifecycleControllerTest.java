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

    @Test public void revokeDisablesBeforeRemovingGrantAndStoppingRuntime() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);
        PluginRuntimeLifecycleController controller = new PluginRuntimeLifecycleController(
                repo, permissions, (id, reason) -> events.add("stop:" + reason));
        assertTrue(controller.revoke(ID, CAP));
        assertEquals(Arrays.asList("metadata:INSTALLED_DISABLED", "permission:revoked", "stop:permission_revoked"), events);
    }

    @Test public void explicitDenialDisablesBeforePersistingAndStoppingRuntime() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        PluginRuntimeLifecycleController controller = new PluginRuntimeLifecycleController(
                repo, permissions, (id, reason) -> events.add("stop:" + reason));
        controller.recordExplicitDecision(ID, CAP, false);
        assertEquals(Arrays.asList("metadata:INSTALLED_DISABLED", "permission:false", "stop:permission_revoked"), events);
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
    }

    @Test public void revokePreservesPermissionFailureWhenRuntimeStopAlsoFails() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);
        permissions.failRemove = true;
        IllegalStateException stopFailure = new IllegalStateException("simulated runtime stop failure");
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { events.add("transition:begin"); }
            @Override public void stop(String id, String reason) {
                events.add("stop:" + reason);
                throw stopFailure;
            }
            @Override public void endTransition(String id) { events.add("transition:end"); }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, permissions, stopper);

        java.io.IOException failure = assertThrows(java.io.IOException.class,
                () -> controller.revoke(ID, CAP));
        assertEquals("simulated permission removal failure", failure.getMessage());
        assertArrayEquals(new Throwable[] {stopFailure}, failure.getSuppressed());
        assertEquals(Arrays.asList("transition:begin", "metadata:INSTALLED_DISABLED",
                "stop:permission_revoked", "transition:end"), events);
    }

    @Test public void explicitDenialPreservesPersistenceFailureWhenRuntimeStopAlsoFails()
            throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.failPut = true;
        IllegalStateException stopFailure = new IllegalStateException("simulated runtime stop failure");
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) { events.add("transition:begin"); }
            @Override public void stop(String id, String reason) {
                events.add("stop:" + reason);
                throw stopFailure;
            }
            @Override public void endTransition(String id) { events.add("transition:end"); }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, permissions, stopper);

        java.io.IOException failure = assertThrows(java.io.IOException.class,
                () -> controller.recordExplicitDecision(ID, CAP, false));
        assertEquals("simulated permission persistence failure", failure.getMessage());
        assertArrayEquals(new Throwable[] {stopFailure}, failure.getSuppressed());
        assertEquals(Arrays.asList("transition:begin", "metadata:INSTALLED_DISABLED",
                "stop:permission_revoked", "transition:end"), events);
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
    @Test public void disableInvalidatesOldStartAndBlocksNewAdmissionUntilStopAndMetadataFinish()
            throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        PluginRuntimeStartGate gate = new PluginRuntimeStartGate();
        long admittedBeforeDisable = gate.beginStart(ID);
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) {
                gate.beginLifecycleTransition(id);
                events.add("transition:begin");
            }
            @Override public void stop(String id, String reason) {
                events.add("stop:" + reason);
                assertFalse("A lifecycle transition must invalidate a previously admitted start",
                        gate.isCurrent(ID, admittedBeforeDisable));
                try {
                    gate.beginStart(ID);
                    fail("A new start must not enter while disable is in progress");
                } catch (java.util.concurrent.CancellationException expected) {
                    events.add("start:blocked");
                }
            }
            @Override public void endTransition(String id) {
                events.add("transition:end");
                gate.endLifecycleTransition(id);
            }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, permissions, stopper);

        assertTrue(controller.disable(ID));
        assertEquals(Arrays.asList("transition:begin", "stop:user_disabled", "start:blocked",
                "metadata:INSTALLED_DISABLED", "transition:end"), events);
        long afterDisable = gate.beginStart(ID);
        assertTrue("A later explicit start may enter after the durable transition completes",
                gate.isCurrent(ID, afterDisable));
        assertFalse(gate.isCurrent(ID, admittedBeforeDisable));
    }

    @Test public void revokeInvalidatesOldStartAndBlocksNewAdmissionUntilGrantRemovalAndStopFinish()
            throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);
        PluginRuntimeStartGate gate = new PluginRuntimeStartGate();
        long admittedBeforeRevoke = gate.beginStart(ID);
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) {
                gate.beginLifecycleTransition(id);
                events.add("transition:begin");
            }
            @Override public void stop(String id, String reason) {
                events.add("stop:" + reason);
                assertFalse(gate.isCurrent(ID, admittedBeforeRevoke));
                try {
                    gate.beginStart(ID);
                    fail("A new start must not enter while revoke is in progress");
                } catch (java.util.concurrent.CancellationException expected) {
                    events.add("start:blocked");
                }
            }
            @Override public void endTransition(String id) {
                events.add("transition:end");
                gate.endLifecycleTransition(id);
            }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, permissions, stopper);

        assertTrue(controller.revoke(ID, CAP));
        assertEquals(Arrays.asList("transition:begin", "metadata:INSTALLED_DISABLED",
                "permission:revoked", "stop:permission_revoked", "start:blocked",
                "transition:end"), events);
        long afterRevoke = gate.beginStart(ID);
        assertTrue(gate.isCurrent(ID, afterRevoke));
        assertFalse(gate.isCurrent(ID, admittedBeforeRevoke));
    }

    @Test public void removeInvalidatesOldStartAndBlocksNewAdmissionUntilMetadataRemovalFinishes()
            throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events); repo.record = enabled();
        Permissions permissions = new Permissions(events);
        permissions.decision = new PluginPermissionStore.Decision(ID, CAP, true, 1L);
        PluginRuntimeStartGate gate = new PluginRuntimeStartGate();
        long admittedBeforeRemove = gate.beginStart(ID);
        PluginRuntimeLifecycleController.RuntimeStopper stopper =
                new PluginRuntimeLifecycleController.RuntimeStopper() {
            @Override public void beginTransition(String id) {
                gate.beginLifecycleTransition(id);
                events.add("transition:begin");
            }
            @Override public void stop(String id, String reason) {
                events.add("stop:" + reason);
                assertFalse(gate.isCurrent(ID, admittedBeforeRemove));
                try {
                    gate.beginStart(ID);
                    fail("A new start must not enter while removal is in progress");
                } catch (java.util.concurrent.CancellationException expected) {
                    events.add("start:blocked");
                }
            }
            @Override public void endTransition(String id) {
                events.add("transition:end");
                gate.endLifecycleTransition(id);
            }
        };
        PluginRuntimeLifecycleController controller =
                new PluginRuntimeLifecycleController(repo, permissions, stopper);

        assertTrue(controller.remove(ID));
        assertEquals(Arrays.asList("transition:begin", "stop:uninstall", "start:blocked",
                "metadata:INSTALLED_DISABLED", "permission:removeAll", "metadata:removed",
                "transition:end"), events);
        assertNull(repo.get(ID));
        long afterRemove = gate.beginStart(ID);
        assertTrue(gate.isCurrent(ID, afterRemove));
        assertFalse(gate.isCurrent(ID, admittedBeforeRemove));
    }

    @Test public void enableFencesStartsAcrossGrantCheckAndMetadataTransition() throws Exception {
        List<String> events = new ArrayList<>();
        Repo repo = new Repo(events);
        repo.record = enabled().withState(PluginRecord.State.INSTALLED_DISABLED);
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

        assertTrue(controller.enable(ID));
        assertEquals(Arrays.asList("transition:begin", "metadata:ENABLED", "transition:end"), events);
    }

}
