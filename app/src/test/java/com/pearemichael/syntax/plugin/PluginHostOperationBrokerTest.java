package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;

public final class PluginHostOperationBrokerTest {
    private static final String ID = "example.plugin";
    private static final String CAP = "ui.panel.present";

    private static final class Plugins implements PluginRepository {
        PluginRecord record;
        @Override public void put(PluginRecord value) { record = value; }
        @Override public PluginRecord get(String id) { return record != null && record.id.equals(id) ? record : null; }
        @Override public List<PluginRecord> list() { return record == null ? Collections.emptyList() : Arrays.asList(record); }
        @Override public boolean remove(String id) { if (get(id) == null) return false; record = null; return true; }
    }
    private static final class Permissions implements PluginPermissionStore {
        boolean granted;
        @Override public Decision get(String id, String cap) { return granted ? new Decision(id, cap, true, 1) : null; }
        @Override public void put(Decision d) { granted = d.granted; }
        @Override public boolean remove(String id, String cap) { boolean old=granted;granted=false;return old; }
        @Override public List<Decision> list(String id) { return Collections.emptyList(); }
        @Override public boolean removeAll(String id) { boolean old=granted;granted=false;return old; }
    }

    private static final class Fixture {
        final Plugins plugins = new Plugins();
        final Permissions permissions = new Permissions();
        final PluginCapabilityEnforcer enforcer;
        final PluginCapabilityEnforcer.Session session;
        final PluginHostOperationBroker broker;
        Fixture() throws Exception {
            plugins.record = new PluginRecord(ID, "com.example.plugin", "Example", "1.0.0",
                    "", "", Arrays.asList(CAP), PluginRecord.State.ENABLED);
            enforcer = new PluginCapabilityEnforcer(plugins, permissions,
                    Collections.singletonMap(CAP, 1), record -> true);
            session = enforcer.openSession(ID);
            Map<String, PluginHostOperationBroker.OperationHandler> handlers = new HashMap<>();
            handlers.put(CAP, (pluginId, params, cancellation) -> {
                cancellation.throwIfCancelled();
                assertEquals(ID, pluginId);
                Map<String,Object> result=new HashMap<>();result.put("panelId","panel-1");result.put("presentation","accepted");return result;
            });
            broker = new PluginHostOperationBroker(enforcer, handlers);
        }
    }

    private static Map<String,Object> panelParams() {
        Map<String,Object> params = new HashMap<>();
        params.put("title", "Diagnostics");
        params.put("body", "Test panel");
        params.put("severity", "info");
        params.put("actions", Collections.emptyList());
        return params;
    }

    @Test public void dispatchRequiresFreshExplicitCapabilityGrant() throws Exception {
        Fixture f = new Fixture();
        PluginHostOperationBroker.Response denied = f.broker.dispatch(f.session, "r-1", CAP,
                panelParams());
        assertFalse(denied.ok);
        assertEquals("PERMISSION_DENIED", denied.errorCode);
        f.permissions.granted = true;
        PluginHostOperationBroker.Response allowed = f.broker.dispatch(f.session, "r-2", CAP,
                panelParams());
        assertTrue(allowed.ok);
        assertEquals("panel-1", allowed.result.get("panelId"));
        assertEquals("accepted", allowed.result.get("presentation"));
    }

    @Test public void callerCannotSelectAnotherPluginIdentity() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        Map<String,Object> params = new HashMap<>();
        params.put("pluginId", "attacker.plugin");
        PluginHostOperationBroker.Response response = f.broker.dispatch(f.session, "r-1", CAP, params);
        assertFalse(response.ok);
        assertEquals("INVALID_PARAMS", response.errorCode);
    }

    @Test public void requestIdsCannotBeReusedWithinSession() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        assertTrue(f.broker.dispatch(f.session, "same", CAP, panelParams()).ok);
        PluginHostOperationBroker.Response second = f.broker.dispatch(f.session, "same", CAP, panelParams());
        assertFalse(second.ok);
        assertEquals("INVALID_MESSAGE", second.errorCode);
    }

    @Test public void unknownMethodAndUnregisteredHandlerFailClosed() throws Exception {
        Fixture f = new Fixture();
        assertEquals("UNKNOWN_METHOD", f.broker.dispatch(f.session, "r-1", "filesystem.read",
                Collections.emptyMap()).errorCode);
        Map<String,Object> diagnosticsParams = new HashMap<>();
        diagnosticsParams.put("detailLevel", "detailed");
        assertEquals("UNKNOWN_METHOD", f.broker.dispatch(f.session, "r-diagnostics",
                "diagnostics.report.present", diagnosticsParams).errorCode);
        assertEquals("HOST_UNAVAILABLE", f.broker.dispatch(f.session, "r-2", "storage.get",
                Collections.emptyMap()).errorCode);
    }

    @Test public void invalidRequestIdsAndParametersAreRejected() throws Exception {
        Fixture f = new Fixture();
        assertEquals("INVALID_MESSAGE", f.broker.dispatch(f.session, "bad id", CAP,
                Collections.emptyMap()).errorCode);
        Map<String,Object> params = new HashMap<>();
        params.put("unsupported", new Object());
        assertEquals("INVALID_PARAMS", f.broker.dispatch(f.session, "r-1", CAP, params).errorCode);
    }

    @Test public void disablingPluginDeniesNextBrokerRequest() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        f.plugins.record = f.plugins.record.withState(PluginRecord.State.INSTALLED_DISABLED);
        assertEquals("PLUGIN_DISABLED", f.broker.dispatch(f.session, "r-1", CAP,
                panelParams()).errorCode);
    }

    @Test public void directlyClosedSessionTakesPrecedenceOverMalformedRequest() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        f.broker.dispatch(f.session, "admitted-before-close", CAP, panelParams());
        f.session.close();

        PluginHostOperationBroker.Response response = f.broker.dispatch(
                f.session, "invalid request id", CAP, Collections.emptyMap());
        assertFalse(response.ok);
        assertEquals("SESSION_CLOSED", response.errorCode);
    }

    @Test public void closeSessionDeniesFurtherRequests() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        f.broker.closeSession(f.session);
        assertEquals("SESSION_CLOSED", f.broker.dispatch(f.session, "r-1", CAP,
                Collections.emptyMap()).errorCode);
    }


    @Test public void handlerResponseMustMatchExactMethodSchema() throws Exception {
        Fixture f=new Fixture();f.permissions.granted=true;
        PluginHostOperationBroker bad=new PluginHostOperationBroker(f.enforcer,
                Collections.singletonMap(CAP,(pluginId,params,cancellation)->
                        Collections.<String,Object>singletonMap("healthData","not permitted")));
        PluginHostOperationBroker.Response response=bad.dispatch(f.session,"r-schema",CAP,panelParams());
        assertFalse(response.ok);
        assertEquals("INTERNAL_ERROR",response.errorCode);
    }

    @Test public void healthSummaryAcceptsOnlyTheFixedHostHealthContract() throws Exception {
        Plugins plugins=new Plugins();
        Permissions permissions=new Permissions();
        plugins.record=new PluginRecord(ID,"com.example.plugin","Example","1.0.0","","",
                Collections.singletonList("health.summary.read"),PluginRecord.State.ENABLED);
        permissions.granted=true;
        PluginCapabilityEnforcer enforcer=new PluginCapabilityEnforcer(plugins,permissions,
                Collections.singletonMap("health.summary.read",1),record->true);
        PluginCapabilityEnforcer.Session session=enforcer.openSession(ID);
        Map<String,Object> subsystem=new HashMap<>();
        subsystem.put("id","plugin_runtime");subsystem.put("status","unknown");
        Map<String,Object> summary=new HashMap<>();
        summary.put("schemaVersion",1);
        summary.put("checkedAt","2026-12-27T18:00:00Z");
        summary.put("overallStatus","unknown");
        summary.put("subsystems",Collections.singletonList(subsystem));
        PluginHostOperationBroker good=new PluginHostOperationBroker(enforcer,
                Collections.singletonMap("health.summary.read",(pluginId,params,cancellation)->summary));
        assertTrue(good.dispatch(session,"health-1","health.summary.read",Collections.emptyMap()).ok);

        // A regex-shaped timestamp is not enough: reject impossible dates and out-of-range time.
        Map<String,Object> impossibleDate=new HashMap<>(summary);
        impossibleDate.put("checkedAt","2026-02-31T18:00:00Z");
        PluginHostOperationBroker invalidDateBroker=new PluginHostOperationBroker(enforcer,
                Collections.singletonMap("health.summary.read",
                        (pluginId,params,cancellation)->impossibleDate));
        PluginHostOperationBroker.Response invalidDate=invalidDateBroker.dispatch(
                session,"health-invalid-date","health.summary.read",Collections.emptyMap());
        assertFalse(invalidDate.ok);
        assertEquals("INTERNAL_ERROR",invalidDate.errorCode);

        Map<String,Object> invalidTime=new HashMap<>(summary);
        invalidTime.put("checkedAt","2026-12-27T25:61:00Z");
        PluginHostOperationBroker invalidTimeBroker=new PluginHostOperationBroker(enforcer,
                Collections.singletonMap("health.summary.read",
                        (pluginId,params,cancellation)->invalidTime));
        PluginHostOperationBroker.Response invalidClock=invalidTimeBroker.dispatch(
                session,"health-invalid-clock","health.summary.read",Collections.emptyMap());
        assertFalse(invalidClock.ok);
        assertEquals("INTERNAL_ERROR",invalidClock.errorCode);

        Map<String,Object> unsafe=new HashMap<>(summary);
        unsafe.put("personalHealthData","must-not-cross-host-boundary");
        PluginHostOperationBroker bad=new PluginHostOperationBroker(enforcer,
                Collections.singletonMap("health.summary.read",(pluginId,params,cancellation)->unsafe));
        PluginHostOperationBroker.Response rejected=bad.dispatch(session,"health-2",
                "health.summary.read",Collections.emptyMap());
        assertFalse(rejected.ok);
        assertEquals("INTERNAL_ERROR",rejected.errorCode);
    }

    @Test public void concurrentRequestsAreCappedAtSixteenPerSession() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        CountDownLatch entered = new CountDownLatch(16);
        CountDownLatch release = new CountDownLatch(1);
        PluginHostOperationBroker blocking = new PluginHostOperationBroker(f.enforcer,
                Collections.singletonMap(CAP, (pluginId, params, cancellation) -> {
                    entered.countDown();
                    if (!release.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("test handler release timeout");
                    }
                    cancellation.throwIfCancelled();
                    Map<String,Object> result = new HashMap<>();
                    result.put("panelId", "panel-1");
                    result.put("presentation", "accepted");
                    return result;
                }));
        ExecutorService workers = Executors.newFixedThreadPool(16);
        List<Future<PluginHostOperationBroker.Response>> pending = new ArrayList<>();
        try {
            for (int i = 0; i < 16; i++) {
                final int request = i;
                pending.add(workers.submit(() ->
                        blocking.dispatch(f.session, "parallel-" + request, CAP, panelParams())));
            }
            assertTrue("All sixteen bounded handler slots should become occupied",
                    entered.await(5, TimeUnit.SECONDS));
            PluginHostOperationBroker.Response overflow =
                    blocking.dispatch(f.session, "parallel-overflow", CAP, panelParams());
            assertFalse(overflow.ok);
            assertEquals("RESOURCE_LIMIT", overflow.errorCode);
            release.countDown();
            for (Future<PluginHostOperationBroker.Response> result : pending) {
                assertTrue(result.get(5, TimeUnit.SECONDS).ok);
            }
        } finally {
            release.countDown();
            workers.shutdownNow();
        }
    }

    @Test public void lifetimeRequestCountIsCappedAt1024PerSession() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        for (int i = 0; i < 1024; i++) {
            PluginHostOperationBroker.Response response =
                    f.broker.dispatch(f.session, "bounded-" + i, CAP, panelParams());
            assertTrue("Request " + i + " should fit within the lifetime cap", response.ok);
        }
        PluginHostOperationBroker.Response overflow =
                f.broker.dispatch(f.session, "bounded-overflow", CAP, panelParams());
        assertFalse(overflow.ok);
        assertEquals("RESOURCE_LIMIT", overflow.errorCode);
    }

    @Test public void closingSessionCancelsInFlightCooperativeHandler() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        CountDownLatch entered = new CountDownLatch(1);
        PluginHostOperationBroker blocking = new PluginHostOperationBroker(f.enforcer,
                Collections.singletonMap(CAP, (pluginId, params, cancellation) -> {
                    entered.countDown();
                    while (true) {
                        cancellation.throwIfCancelled();
                        try {
                            Thread.sleep(5);
                        } catch (InterruptedException interrupted) {
                            Thread.currentThread().interrupt();
                            cancellation.throwIfCancelled();
                            throw interrupted;
                        }
                    }
                }));
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<PluginHostOperationBroker.Response> pending = worker.submit(() ->
                    blocking.dispatch(f.session, "in-flight-close", CAP, panelParams()));
            assertTrue("host handler did not start", entered.await(5, TimeUnit.SECONDS));
            blocking.closeSession(f.session);
            PluginHostOperationBroker.Response response = pending.get(5, TimeUnit.SECONDS);
            assertFalse(response.ok);
            assertEquals("REQUEST_TIMEOUT", response.errorCode);
        } finally {
            blocking.closeSession(f.session);
            worker.shutdownNow();
        }
    }

    @Test public void revokingPermissionCancelsInFlightCooperativeHandler() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        CountDownLatch entered = new CountDownLatch(1);
        PluginHostOperationBroker blocking = new PluginHostOperationBroker(f.enforcer,
                Collections.singletonMap(CAP, (pluginId, params, cancellation) -> {
                    entered.countDown();
                    while (true) {
                        cancellation.throwIfCancelled();
                        try {
                            Thread.sleep(5);
                        } catch (InterruptedException interrupted) {
                            Thread.currentThread().interrupt();
                            cancellation.throwIfCancelled();
                            throw interrupted;
                        }
                    }
                }));
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<PluginHostOperationBroker.Response> pending = worker.submit(() ->
                    blocking.dispatch(f.session, "in-flight-revoke", CAP, panelParams()));
            assertTrue("host handler did not start", entered.await(5, TimeUnit.SECONDS));
            f.permissions.granted = false;
            PluginHostOperationBroker.Response response = pending.get(5, TimeUnit.SECONDS);
            assertFalse(response.ok);
            assertEquals("REQUEST_TIMEOUT", response.errorCode);
        } finally {
            blocking.closeSession(f.session);
            worker.shutdownNow();
        }
    }


    @Test public void activeSessionCountIsCappedAndReleasedSlotsCanBeReused() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        List<PluginCapabilityEnforcer.Session> admitted = new ArrayList<>();
        for (int i = 0; i < 128; i++) {
            PluginCapabilityEnforcer.Session session = f.enforcer.openSession(ID);
            assertNotNull(session);
            admitted.add(session);
            PluginHostOperationBroker.Response response = f.broker.dispatch(
                    session, "session-" + i, CAP, panelParams());
            assertTrue("Session " + i + " should fit within the host session cap", response.ok);
        }

        PluginCapabilityEnforcer.Session overflowSession = f.enforcer.openSession(ID);
        assertNotNull(overflowSession);
        PluginHostOperationBroker.Response overflow = f.broker.dispatch(
                overflowSession, "session-overflow", CAP, panelParams());
        assertFalse(overflow.ok);
        assertEquals("RESOURCE_LIMIT", overflow.errorCode);

        f.broker.closeSession(admitted.get(0));
        PluginCapabilityEnforcer.Session replacement = f.enforcer.openSession(ID);
        assertNotNull(replacement);
        PluginHostOperationBroker.Response reused = f.broker.dispatch(
                replacement, "session-replacement", CAP, panelParams());
        assertTrue(reused.ok);
    }


    @Test public void closedSessionRetainsAdmissionSlotUntilInFlightHandlerDrains() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        PluginHostOperationBroker bounded = new PluginHostOperationBroker(f.enforcer,
                Collections.singletonMap(CAP, (pluginId, params, cancellation) -> {
                    if ("hold".equals(params.get("title"))) {
                        entered.countDown();
                        if (!release.await(5, TimeUnit.SECONDS)) {
                            throw new IllegalStateException("test handler release timeout");
                        }
                        cancellation.throwIfCancelled();
                    }
                    Map<String,Object> result = new HashMap<>();
                    result.put("panelId", "panel-1");
                    result.put("presentation", "accepted");
                    return result;
                }));

        for (int i = 0; i < 127; i++) {
            PluginCapabilityEnforcer.Session filler = f.enforcer.openSession(ID);
            assertTrue(bounded.dispatch(filler, "filler-" + i, CAP, panelParams()).ok);
        }

        PluginCapabilityEnforcer.Session draining = f.enforcer.openSession(ID);
        Map<String,Object> heldParams = panelParams();
        heldParams.put("title", "hold");
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<PluginHostOperationBroker.Response> pending = worker.submit(() ->
                    bounded.dispatch(draining, "draining-request", CAP, heldParams));
            assertTrue("in-flight handler did not start", entered.await(5, TimeUnit.SECONDS));
            bounded.closeSession(draining);

            PluginCapabilityEnforcer.Session replacement = f.enforcer.openSession(ID);
            PluginHostOperationBroker.Response blocked = bounded.dispatch(
                    replacement, "replacement-before-drain", CAP, panelParams());
            assertFalse("closed but still draining session must retain its slot", blocked.ok);
            assertEquals("RESOURCE_LIMIT", blocked.errorCode);

            release.countDown();
            PluginHostOperationBroker.Response cancelled = pending.get(5, TimeUnit.SECONDS);
            assertFalse(cancelled.ok);
            assertEquals("REQUEST_TIMEOUT", cancelled.errorCode);

            PluginHostOperationBroker.Response admitted = bounded.dispatch(
                    replacement, "replacement-after-drain", CAP, panelParams());
            assertTrue("slot should be reusable after in-flight handler exits", admitted.ok);
        } finally {
            release.countDown();
            bounded.closeSession(draining);
            worker.shutdownNow();
        }
    }

    @Test public void directSessionCloseReclaimsAdmissionSlotAfterInFlightHandlerDrains()
            throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        PluginHostOperationBroker bounded = new PluginHostOperationBroker(f.enforcer,
                Collections.singletonMap(CAP, (pluginId, params, cancellation) -> {
                    if ("hold".equals(params.get("title"))) {
                        entered.countDown();
                        if (!release.await(5, TimeUnit.SECONDS)) {
                            throw new IllegalStateException("test handler release timeout");
                        }
                        cancellation.throwIfCancelled();
                    }
                    Map<String,Object> result = new HashMap<>();
                    result.put("panelId", "panel-1");
                    result.put("presentation", "accepted");
                    return result;
                }));

        for (int i = 0; i < 127; i++) {
            PluginCapabilityEnforcer.Session filler = f.enforcer.openSession(ID);
            assertTrue(bounded.dispatch(filler, "direct-filler-" + i, CAP, panelParams()).ok);
        }

        PluginCapabilityEnforcer.Session closing = f.enforcer.openSession(ID);
        Map<String,Object> heldParams = panelParams();
        heldParams.put("title", "hold");
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<PluginHostOperationBroker.Response> pending = worker.submit(() ->
                    bounded.dispatch(closing, "direct-close-request", CAP, heldParams));
            assertTrue("in-flight handler did not start", entered.await(5, TimeUnit.SECONDS));

            // Exercise the public Session.close() path rather than broker.closeSession().
            closing.close();
            release.countDown();
            PluginHostOperationBroker.Response cancelled = pending.get(5, TimeUnit.SECONDS);
            assertFalse(cancelled.ok);
            assertEquals("REQUEST_TIMEOUT", cancelled.errorCode);

            PluginCapabilityEnforcer.Session replacement = f.enforcer.openSession(ID);
            assertNotNull(replacement);
            PluginHostOperationBroker.Response admitted = bounded.dispatch(
                    replacement, "direct-close-replacement", CAP, panelParams());
            assertTrue("directly closed session leaked its broker admission slot", admitted.ok);
        } finally {
            release.countDown();
            bounded.closeSession(closing);
            worker.shutdownNow();
        }
    }

    @Test public void handlerExceptionsAreSanitized() throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        PluginHostOperationBroker broker = new PluginHostOperationBroker(f.enforcer,
                Collections.singletonMap(CAP, (pluginId, params, cancellation) -> {
                    throw new IllegalStateException("secret internal detail");
                }));
        PluginHostOperationBroker.Response response = broker.dispatch(f.session, "r-1", CAP,
                panelParams());
        assertFalse(response.ok);
        assertEquals("INTERNAL_ERROR", response.errorCode);
        assertFalse(response.errorMessage.contains("secret"));
    }

    @Test public void concurrentFirstDispatchAndSessionCloseDoNotLeakAdmissionSlots()
            throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        ExecutorService workers = Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < 64; i++) {
                PluginCapabilityEnforcer.Session raced = f.enforcer.openSession(ID);
                assertNotNull(raced);
                CountDownLatch start = new CountDownLatch(1);
                final String requestId = "close-race-" + i;
                Future<PluginHostOperationBroker.Response> dispatch = workers.submit(() -> {
                    start.await();
                    return f.broker.dispatch(raced, requestId, CAP, panelParams());
                });
                Future<?> close = workers.submit(() -> {
                    start.await();
                    f.broker.closeSession(raced);
                    return null;
                });
                start.countDown();
                dispatch.get(5, TimeUnit.SECONDS);
                close.get(5, TimeUnit.SECONDS);
            }

            // All raced sessions are closed. The broker must have reclaimed every slot,
            // including when close wins between dispatch's outer check and admission lock.
            for (int i = 0; i < 128; i++) {
                PluginCapabilityEnforcer.Session admitted = f.enforcer.openSession(ID);
                assertNotNull(admitted);
                PluginHostOperationBroker.Response response = f.broker.dispatch(
                        admitted, "post-race-" + i, CAP, panelParams());
                assertTrue("Admission slot " + i + " leaked by close race: " + response.errorCode,
                        response.ok);
            }
        } finally {
            workers.shutdownNow();
        }
    }
    @Test public void panelPresentationGateRejectsQueuedWorkAfterSessionCloseAndTimeout()
            throws Exception {
        Fixture f = new Fixture();
        f.permissions.granted = true;
        java.util.concurrent.atomic.AtomicReference<PluginHostPanelRequestGate> gateRef =
                new java.util.concurrent.atomic.AtomicReference<>();
        CountDownLatch queued = new CountDownLatch(1);
        PluginHostOperationBroker blocking = new PluginHostOperationBroker(f.enforcer,
                Collections.singletonMap(CAP, (pluginId, params, cancellation) -> {
                    gateRef.set(new PluginHostPanelRequestGate(cancellation));
                    queued.countDown();
                    while (!cancellation.isCancelled()) Thread.sleep(5);
                    cancellation.throwIfCancelled();
                    return Collections.emptyMap();
                }));
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<PluginHostOperationBroker.Response> pending = worker.submit(() ->
                    blocking.dispatch(f.session, "queued-panel-close", CAP, panelParams()));
            assertTrue("Panel request did not reach its queued presentation gate",
                    queued.await(5, TimeUnit.SECONDS));
            PluginHostPanelRequestGate gate = gateRef.get();
            assertNotNull(gate);
            assertTrue(gate.isActive());

            blocking.closeSession(f.session);

            assertFalse("A closed plugin session must invalidate queued panel presentation",
                    gate.isActive());
            PluginHostOperationBroker.Response response = pending.get(5, TimeUnit.SECONDS);
            assertFalse(response.ok);
            assertEquals("REQUEST_TIMEOUT", response.errorCode);
        } finally {
            blocking.closeSession(f.session);
            worker.shutdownNow();
        }

        PluginHostPanelRequestGate timedOut = new PluginHostPanelRequestGate(null);
        assertTrue(timedOut.isActive());
        timedOut.invalidate();
        assertFalse("A timed-out presentation must not render when its queued Runnable runs",
                timedOut.isActive());
    }

}
