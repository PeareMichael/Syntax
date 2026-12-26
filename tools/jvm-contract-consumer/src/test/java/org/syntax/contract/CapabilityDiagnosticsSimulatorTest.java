package org.syntax.contract;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class CapabilityDiagnosticsSimulatorTest {
    static final String DIAGNOSTICS = "diagnostics.report.present";
    static final class Session {
        boolean manifestDeclared;
        boolean granted;
        boolean foreground;
        boolean userInitiated;
        boolean active = true;
        int requests;
        Session(boolean declared, boolean grant, boolean foreground, boolean userInitiated) {
            manifestDeclared = declared; granted = grant; this.foreground = foreground; this.userInitiated = userInitiated;
        }
        String dispatch() {
            if (!active) return "SESSION_CLOSED";
            if (!manifestDeclared || !granted) return "PERMISSION_DENIED";
            if (!foreground || !userInitiated) return "FOREGROUND_USER_ACTION_REQUIRED";
            if (requests >= 1) return "RESOURCE_LIMIT";
            requests++;
            return "ACCEPTED";
        }
        void revoke() { granted = false; }
        void close() { active = false; }
    }

    record PluginResponse(String reportId, String presentation) {}

    @Test void defaultDenyAndManifestDeclarationAreRequired() {
        assertEquals("PERMISSION_DENIED", new Session(true, false, true, true).dispatch());
        assertEquals("PERMISSION_DENIED", new Session(false, true, true, true).dispatch());
    }

    @Test void diagnosticsRequiresForegroundExplicitUserLaunch() {
        assertEquals("FOREGROUND_USER_ACTION_REQUIRED", new Session(true, true, false, true).dispatch());
        assertEquals("FOREGROUND_USER_ACTION_REQUIRED", new Session(true, true, true, false).dispatch());
        assertEquals("ACCEPTED", new Session(true, true, true, true).dispatch());
    }

    @Test void onlyOneDiagnosticsRequestPerLaunch() {
        Session session = new Session(true, true, true, true);
        assertEquals("ACCEPTED", session.dispatch());
        assertEquals("RESOURCE_LIMIT", session.dispatch());
    }

    @Test void revocationIsCheckedAtEveryDispatch() {
        Session session = new Session(true, true, true, true);
        assertEquals("ACCEPTED", session.dispatch());
        session.revoke();
        assertEquals("PERMISSION_DENIED", session.dispatch());
    }

    @Test void pluginResponseContainsOpaqueReceiptOnly() {
        PluginResponse response = new PluginResponse("opaque-report-123", "accepted");
        assertNotNull(response.reportId());
        assertEquals("accepted", response.presentation());
        assertFalse(response.toString().toLowerCase(Locale.ROOT).contains("report content"));
    }

    @Test void closedSessionCannotRequestDiagnostics() {
        Session session = new Session(true, true, true, true);
        session.close();
        assertEquals("SESSION_CLOSED", session.dispatch());
    }
}
