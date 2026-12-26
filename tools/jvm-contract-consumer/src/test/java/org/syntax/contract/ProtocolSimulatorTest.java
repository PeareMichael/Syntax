package org.syntax.contract;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ProtocolSimulatorTest {
    record Request(String session, String id, String method) {}
    record Response(String session, String id, String method) {}
    static final class Pending {
        private final Map<String, Request> pending = new HashMap<>();
        private String key(String session, String id) { return session + "\u0000" + id; }
        void send(Request request) {
            String key = key(request.session(), request.id());
            if (pending.putIfAbsent(key, request) != null) throw new IllegalStateException("duplicate outstanding request ID");
        }
        void accept(Response response) {
            String key = key(response.session(), response.id());
            Request request = pending.get(key);
            if (request == null) throw new IllegalStateException("unsolicited, late or cross-session response");
            if (!request.method().equals(response.method())) throw new IllegalStateException("response method does not match request");
            pending.remove(key);
        }
        int size() { return pending.size(); }
    }

    @Test void pinnedDiagnosticsRequestAndResponseFixturesCorrelate() {
        var request = PinnedContract.json("contracts/fixtures/protocol.request-diagnostics-report.json");
        var response = PinnedContract.json("contracts/fixtures/protocol.response-diagnostics-report.json");
        assertEquals(request.path("id").asText(), response.path("id").asText());
        assertEquals("diagnostics.report.present", request.path("method").asText());
        assertEquals("accepted", response.at("/result/presentation").asText());
        Pending broker = new Pending();
        broker.send(new Request("fixture-session", request.path("id").asText(), request.path("method").asText()));
        broker.accept(new Response("fixture-session", response.path("id").asText(), request.path("method").asText()));
        assertEquals(0, broker.size());
    }

    @Test void correlatesIdMethodAndSessionAndConsumesExactlyOnce() {
        Pending broker = new Pending();
        broker.send(new Request("session-A", "r-1", "diagnostics.report.present"));
        broker.accept(new Response("session-A", "r-1", "diagnostics.report.present"));
        assertEquals(0, broker.size());
        assertThrows(IllegalStateException.class,
            () -> broker.accept(new Response("session-A", "r-1", "diagnostics.report.present")));
    }

    @Test void rejectsDuplicateOutstandingIdsWithinSession() {
        Pending broker = new Pending();
        broker.send(new Request("session-A", "same-id", "ui.panel.present"));
        assertThrows(IllegalStateException.class,
            () -> broker.send(new Request("session-A", "same-id", "storage.get")));
    }

    @Test void rejectsCrossSessionAndUnsolicitedResponses() {
        Pending broker = new Pending();
        broker.send(new Request("session-A", "r-1", "health.summary.read"));
        assertThrows(IllegalStateException.class,
            () -> broker.accept(new Response("session-B", "r-1", "health.summary.read")));
        assertEquals(1, broker.size(), "foreign response must not consume another session's pending request");
    }

    @Test void rejectsResponseForDifferentOriginatingMethod() {
        Pending broker = new Pending();
        broker.send(new Request("session-A", "r-1", "diagnostics.report.present"));
        assertThrows(IllegalStateException.class,
            () -> broker.accept(new Response("session-A", "r-1", "health.summary.read")));
        assertEquals(1, broker.size());
    }
}
