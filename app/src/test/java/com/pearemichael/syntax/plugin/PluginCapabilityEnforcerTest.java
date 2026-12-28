package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;

public class PluginCapabilityEnforcerTest {
    private static final String ID = "example.plugin";
    private static final String CAP = "ui.panel.present";

    private static final class MemoryPlugins implements PluginRepository {
        PluginRecord record;
        @Override public void put(PluginRecord value) { record = value; }
        @Override public PluginRecord get(String id) { return record != null && record.id.equals(id) ? record : null; }
        @Override public List<PluginRecord> list() { return record == null ? java.util.Collections.emptyList() : Arrays.asList(record); }
        @Override public boolean remove(String id) { if (get(id) == null) return false; record = null; return true; }
    }

    private static final class MemoryPermissions implements PluginPermissionStore {
        final Map<String, Decision> entries = new HashMap<>();
        private String key(String id, String capability) { return id + ":" + capability; }
        @Override public Decision get(String id, String capability) { return entries.get(key(id, capability)); }
        @Override public void put(Decision decision) { entries.put(key(decision.pluginId, decision.capability), decision); }
        @Override public boolean remove(String id, String capability) { return entries.remove(key(id, capability)) != null; }
        @Override public List<Decision> list(String id) {
            java.util.ArrayList<Decision> result = new java.util.ArrayList<>();
            for (Decision d : entries.values()) if (d.pluginId.equals(id)) result.add(d);
            return result;
        }
        @Override public boolean removeAll(String id) { return entries.entrySet().removeIf(e -> e.getValue().pluginId.equals(id)); }
    }

    private final MemoryPlugins plugins = new MemoryPlugins();
    private final MemoryPermissions permissions = new MemoryPermissions();
    private final PluginCapabilityEnforcer enforcer;
    private boolean packageVerified = true;
    private IOException packageVerifierFailure;

    public PluginCapabilityEnforcerTest() {
        plugins.record = record("1.0.0", PluginRecord.State.ENABLED);
        enforcer = new PluginCapabilityEnforcer(plugins, permissions,
            PluginCapabilityCatalog.supportedVersions(), plugin -> {
                if (packageVerifierFailure != null) throw packageVerifierFailure;
                return packageVerified;
            });
    }

    private static PluginRecord record(String version, PluginRecord.State state) {
        return new PluginRecord(ID, "com.example.plugin", "Example", version, "", "",
            Arrays.asList(CAP), state);
    }

    private PluginCapabilityEnforcer.Session session() throws IOException {
        return enforcer.openSession(ID);
    }

    private void grant() {
        permissions.put(new PluginPermissionStore.Decision(ID, CAP, true, System.currentTimeMillis()));
    }

    @Test public void absentPermissionDeniesByDefault() throws Exception {
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session(), CAP, 1);
        assertFalse(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.PERMISSION_NOT_GRANTED, result.denial);
    }

    @Test public void explicitGrantAllowsSupportedDeclaredCapability() throws Exception {
        grant();
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session(), CAP, 1);
        assertTrue(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.NONE, result.denial);
    }

    @Test public void undeclaredCapabilityIsDeniedEvenWhenHostSupportsIt() throws Exception {
        grant();
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session(), "storage.private", 1);
        assertFalse(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.CAPABILITY_NOT_DECLARED, result.denial);
    }

    @Test public void unsupportedCapabilityVersionIsDenied() throws Exception {
        grant();
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session(), CAP, 2);
        assertFalse(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.CAPABILITY_UNSUPPORTED, result.denial);
    }

    @Test public void unverifiedInstalledPackageCannotOpenSession() throws Exception {
        packageVerified = false;
        assertNull(enforcer.openSession(ID));
    }

    @Test public void currentPublisherTrustIsRecheckedForEveryActiveSessionOperation() throws Exception {
        grant();
        PluginCapabilityEnforcer.Session session = session();
        assertTrue(enforcer.authorize(session, CAP, 1).allowed);
        packageVerified = false;
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session, CAP, 1);
        assertFalse(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.PLUGIN_UNAVAILABLE, result.denial);
    }

    @Test public void trustStoreFailureFailsClosedForAnAlreadyOpenSession() throws Exception {
        grant();
        PluginCapabilityEnforcer.Session session = session();
        packageVerifierFailure = new IOException("trust store unavailable");
        try {
            enforcer.authorize(session, CAP, 1);
            fail("An active session must not continue when current publisher trust cannot be checked");
        } catch (IOException expected) {
            assertEquals("trust store unavailable", expected.getMessage());
        }
    }

    @Test public void lifecycleGrantSnapshotRechecksCurrentPublisherTrust() throws Exception {
        grant();
        PluginCapabilityEnforcer.Session session = session();
        assertTrue(enforcer.grantedCapabilities(session).containsKey(CAP));
        packageVerified = false;
        try {
            enforcer.grantedCapabilities(session);
            fail("A stale publisher trust state must not be exposed to runtime startup");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("Installed package"));
        }
    }

    @Test public void lifecycleGrantSnapshotRejectsUnsupportedDeclaredCapability()
            throws Exception {
        plugins.record = new PluginRecord(ID, "com.example.plugin", "Example", "1.0.0",
                "", "", Arrays.asList(CAP, "diagnostics.report.present"),
                PluginRecord.State.ENABLED);
        grant();
        permissions.put(new PluginPermissionStore.Decision(
                ID, "diagnostics.report.present", true, System.currentTimeMillis()));

        PluginCapabilityEnforcer.Session session = session();
        try {
            enforcer.grantedCapabilities(session);
            fail("A host must not start a plugin whose manifest requests an unsupported capability");
        } catch (IOException expected) {
            assertEquals("Plugin declares an unsupported host capability", expected.getMessage());
        }
    }

    @Test public void alternateGrantSnapshotRejectsUnsupportedDeclaredCapability()
            throws Exception {
        plugins.record = new PluginRecord(ID, "com.example.plugin", "Example", "1.0.0",
                "", "", Arrays.asList(CAP, "diagnostics.report.present"),
                PluginRecord.State.ENABLED);
        grant();
        permissions.put(new PluginPermissionStore.Decision(
                ID, "diagnostics.report.present", true, System.currentTimeMillis()));

        PluginCapabilityEnforcer.Session session = session();
        try {
            enforcer.getGrantedCapabilities(session);
            fail("Every runtime grant snapshot entry point must fail closed");
        } catch (IOException expected) {
            assertEquals("Plugin declares an unsupported host capability", expected.getMessage());
        }
    }

    @Test public void packageTrustVerificationFailurePropagatesAndCannotOpenSession() throws Exception {
        packageVerifierFailure = new IOException("trust store unavailable");
        try {
            enforcer.openSession(ID);
            fail("A package/trust verification error must not open a session");
        } catch (IOException expected) {
            assertEquals("trust store unavailable", expected.getMessage());
        }
    }

    @Test public void disabledPluginCannotOpenSession() throws Exception {
        plugins.record = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        assertNull(enforcer.openSession(ID));
    }

    @Test public void disablingPluginInvalidatesExistingSessionOnNextOperation() throws Exception {
        grant();
        PluginCapabilityEnforcer.Session session = session();
        plugins.record = record("1.0.0", PluginRecord.State.INSTALLED_DISABLED);
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session, CAP, 1);
        assertFalse(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.PLUGIN_NOT_ENABLED, result.denial);
    }

    @Test public void revocationTakesEffectWithoutReopeningSession() throws Exception {
        grant();
        PluginCapabilityEnforcer.Session session = session();
        assertTrue(enforcer.authorize(session, CAP, 1).allowed);
        permissions.remove(ID, CAP);
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session, CAP, 1);
        assertFalse(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.PERMISSION_NOT_GRANTED, result.denial);
    }

    @Test public void versionChangeInvalidatesExistingSession() throws Exception {
        grant();
        PluginCapabilityEnforcer.Session session = session();
        plugins.record = record("2.0.0", PluginRecord.State.ENABLED);
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session, CAP, 1);
        assertFalse(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.PLUGIN_VERSION_CHANGED, result.denial);
    }

    @Test public void closedSessionCannotAuthorize() throws Exception {
        grant();
        PluginCapabilityEnforcer.Session session = session();
        session.close();
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session, CAP, 1);
        assertFalse(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.SESSION_CLOSED, result.denial);
    }

    @Test public void missingPluginCannotAuthorize() throws Exception {
        grant();
        PluginCapabilityEnforcer.Session session = session();
        plugins.record = null;
        PluginCapabilityEnforcer.Decision result = enforcer.authorize(session, CAP, 1);
        assertFalse(result.allowed);
        assertEquals(PluginCapabilityEnforcer.Denial.PLUGIN_UNAVAILABLE, result.denial);
    }

    @Test public void closeNotifiesEveryListenerEvenWhenOneFails() throws Exception {
        PluginCapabilityEnforcer.Session session = session();
        java.util.concurrent.atomic.AtomicInteger notifications =
                new java.util.concurrent.atomic.AtomicInteger();

        session.addCloseListener(() -> {
            throw new IllegalStateException("simulated cleanup failure");
        });
        session.addCloseListener(notifications::incrementAndGet);

        session.close();
        assertTrue(session.isClosed());
        assertEquals(1, notifications.get());

        // Repeated closure is idempotent; a late listener is still notified immediately.
        session.close();
        assertEquals(1, notifications.get());
        session.addCloseListener(notifications::incrementAndGet);
        assertEquals(2, notifications.get());
    }
    @Test public void closeRunsRemainingListenersBeforeRethrowingFatalListenerError()
            throws Exception {
        PluginCapabilityEnforcer.Session session = session();
        java.util.concurrent.atomic.AtomicInteger notifications =
                new java.util.concurrent.atomic.AtomicInteger();
        AssertionError fatal = new AssertionError("simulated fatal cleanup failure");

        session.addCloseListener(() -> { throw fatal; });
        session.addCloseListener(notifications::incrementAndGet);

        try {
            session.close();
            fail("The first fatal callback error must remain observable");
        } catch (AssertionError expected) {
            assertSame(fatal, expected);
        }
        assertTrue(session.isClosed());
        assertEquals("Later cleanup listeners must still run", 1, notifications.get());
        session.close();
        assertEquals("Repeated close must not replay listeners", 1, notifications.get());
    }

}
