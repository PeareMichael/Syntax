package com.pearemichael.syntax.plugin;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Host-owned, protocol-v1 operation broker foundation.
 *
 * Requests arrive as already-parsed typed values from a future bounded transport adapter.
 * Plugin identity is bound from the host Session; it is never accepted from request parameters.
 * Every dispatch re-authorizes the mapped capability. Handlers are supplied by the host and
 * must be bounded, non-blocking and poll Cancellation during any multi-step work.
 *
 * This is not a transport parser, JavaScript engine, process sandbox or runtime.
 */
public final class PluginHostOperationBroker {
    public interface OperationHandler {
        Map<String, Object> handle(String authenticatedPluginId, Map<String, Object> params,
                Cancellation cancellation) throws Exception;
    }

    public static final class Response {
        public final String requestId;
        public final boolean ok;
        public final Map<String, Object> result;
        public final String errorCode;
        public final String errorMessage;
        private Response(String id, Map<String, Object> result) {
            requestId = id; ok = true; this.result = immutableMap(result);
            errorCode = null; errorMessage = null;
        }
        private Response(String id, String code, String message) {
            requestId = id; ok = false; result = Collections.emptyMap();
            errorCode = code; errorMessage = message;
        }
    }

    public static final class Cancellation {
        private final PluginCapabilityEnforcer enforcer;
        private final PluginCapabilityEnforcer.Session session;
        private final String capability;
        private final int version;
        private final SessionState state;
        private final long deadlineNanos;
        private volatile boolean cancelled;

        private Cancellation(PluginCapabilityEnforcer enforcer,
                PluginCapabilityEnforcer.Session session, String capability, int version,
                SessionState state, long deadlineNanos) {
            this.enforcer = enforcer; this.session = session; this.capability = capability;
            this.version = version; this.state = state; this.deadlineNanos = deadlineNanos;
        }

        /** Handlers must poll this before/after each bounded step. */
        public boolean isCancelled() {
            if (cancelled || state.closed || session.isClosed()
                    || System.nanoTime() >= deadlineNanos) return true;
            try {
                return !enforcer.authorize(session, capability, version).allowed;
            } catch (IOException failure) {
                return true;
            }
        }

        public void throwIfCancelled() {
            if (isCancelled()) throw new java.util.concurrent.CancellationException(
                    "Host operation cancelled or no longer authorized");
        }

        private void cancel() { cancelled = true; }
    }

    private static final class MethodPolicy {
        final String capability;
        final int version;
        MethodPolicy(String capability, int version) {
            this.capability = capability; this.version = version;
        }
    }

    private static final class SessionState {
        final Set<String> requestIds = new HashSet<>();
        int inFlight;
        boolean closed;
    }

    private static final int MAX_SESSIONS = 128;
    private static final int MAX_REQUESTS_PER_SESSION = 1024;
    private static final int MAX_IN_FLIGHT_PER_SESSION = 16;
    private static final long REQUEST_DEADLINE_NANOS = 10_000_000_000L;
    private static final Map<String, MethodPolicy> METHODS;
    static {
        Map<String, MethodPolicy> methods = new LinkedHashMap<>();
        methods.put("ui.panel.present", new MethodPolicy("ui.panel.present", 1));
        methods.put("storage.get", new MethodPolicy("storage.private", 1));
        methods.put("storage.put", new MethodPolicy("storage.private", 1));
        methods.put("storage.delete", new MethodPolicy("storage.private", 1));
        methods.put("health.summary.read", new MethodPolicy("health.summary.read", 1));
        METHODS = Collections.unmodifiableMap(methods);
    }

    private final PluginCapabilityEnforcer enforcer;
    private final Map<String, OperationHandler> handlers;
    private final Map<PluginCapabilityEnforcer.Session, SessionState> sessions =
            new IdentityHashMap<>();

    public PluginHostOperationBroker(PluginCapabilityEnforcer enforcer,
            Map<String, OperationHandler> hostHandlers) {
        if (enforcer == null || hostHandlers == null) {
            throw new IllegalArgumentException("Capability enforcer and host handlers are required");
        }
        Map<String, OperationHandler> copy = new HashMap<>();
        for (Map.Entry<String, OperationHandler> entry : hostHandlers.entrySet()) {
            if (!METHODS.containsKey(entry.getKey()) || entry.getValue() == null) {
                throw new IllegalArgumentException("Handler is not in the protocol-v1 host allowlist");
            }
            copy.put(entry.getKey(), entry.getValue());
        }
        this.enforcer = enforcer;
        this.handlers = Collections.unmodifiableMap(copy);
    }

    public Response dispatch(PluginCapabilityEnforcer.Session session, String requestId,
            String method, Map<String, Object> rawParams) {
        if (session == null || session.isClosed()) return error(requestId, "SESSION_CLOSED",
                "The plugin session is closed.");
        if (requestId == null || !requestId.matches("[A-Za-z0-9._-]{1,64}")) {
            return error(requestId, "INVALID_MESSAGE", "The request identifier is invalid.");
        }
        MethodPolicy policy = METHODS.get(method);
        if (policy == null) return error(requestId, "UNKNOWN_METHOD", "The requested host method is unavailable.");
        OperationHandler handler = handlers.get(method);
        if (handler == null) return error(requestId, "HOST_UNAVAILABLE", "The host operation is unavailable.");

        final Map<String, Object> params;
        try { params = immutableMap(rawParams); }
        catch (IllegalArgumentException invalid) {
            return error(requestId, "INVALID_PARAMS", "The request parameters are invalid or exceed limits.");
        }

        SessionState state;
        synchronized (sessions) {
            state = sessions.get(session);
            if (state == null) {
                if (sessions.size() >= MAX_SESSIONS) {
                    return error(requestId, "RESOURCE_LIMIT", "The host session limit has been reached.");
                }
                state = new SessionState();
                sessions.put(session, state);
            }
            if (state.closed) return error(requestId, "SESSION_CLOSED", "The plugin session is closed.");
            if (state.requestIds.contains(requestId)) {
                return error(requestId, "INVALID_MESSAGE", "The request identifier has already been used.");
            }
            if (state.requestIds.size() >= MAX_REQUESTS_PER_SESSION
                    || state.inFlight >= MAX_IN_FLIGHT_PER_SESSION) {
                return error(requestId, "RESOURCE_LIMIT", "The session request limit has been reached.");
            }
            state.requestIds.add(requestId);
            state.inFlight++;
        }

        Cancellation cancellation = new Cancellation(enforcer, session, policy.capability,
                policy.version, state, System.nanoTime() + REQUEST_DEADLINE_NANOS);
        try {
            PluginCapabilityEnforcer.Decision authorization =
                    enforcer.authorize(session, policy.capability, policy.version);
            if (!authorization.allowed) {
                return error(requestId, authorization.denial
                        == PluginCapabilityEnforcer.Denial.SESSION_CLOSED ? "SESSION_CLOSED"
                        : authorization.denial == PluginCapabilityEnforcer.Denial.PLUGIN_NOT_ENABLED
                        ? "PLUGIN_DISABLED" : "PERMISSION_DENIED",
                        "The required capability is not available.");
            }
            cancellation.throwIfCancelled();
            Map<String, Object> result = handler.handle(session.pluginId, params, cancellation);
            cancellation.throwIfCancelled();
            if (result == null) throw new IllegalStateException("Host handler returned no result");
            return new Response(requestId, result);
        } catch (java.util.concurrent.CancellationException cancelled) {
            return error(requestId, "REQUEST_TIMEOUT", "The host operation was cancelled or exceeded its deadline.");
        } catch (Exception failure) {
            return error(requestId, "INTERNAL_ERROR", "The host operation could not be completed.");
        } finally {
            synchronized (sessions) {
                state.inFlight--;
            }
        }
    }

    /** Closes the host session and marks all cooperative in-flight work cancelled. */
    public void closeSession(PluginCapabilityEnforcer.Session session) {
        if (session == null) return;
        session.close();
        synchronized (sessions) {
            SessionState state = sessions.get(session);
            if (state != null) state.closed = true;
            sessions.remove(session);
        }
    }

    private static Response error(String id, String code, String message) {
        return new Response(id, code, message);
    }

    private static Map<String, Object> immutableMap(Map<String, Object> source) {
        if (source == null) throw new IllegalArgumentException("params required");
        Object copy = copyValue(source, 0, new int[] {0});
        @SuppressWarnings("unchecked") Map<String, Object> result = (Map<String, Object>) copy;
        return result;
    }

    private static Object copyValue(Object value, int depth, int[] members) {
        if (depth > 16 || ++members[0] > 256) throw new IllegalArgumentException("Value bounds");
        if (value == null || value instanceof String || value instanceof Boolean
                || value instanceof Integer || value instanceof Long || value instanceof Double) return value;
        if (value instanceof Map) {
            Map<?, ?> input = (Map<?, ?>) value;
            if (input.size() > 256) throw new IllegalArgumentException("Object bounds");
            Map<String, Object> output = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : input.entrySet()) {
                if (!(entry.getKey() instanceof String)) throw new IllegalArgumentException("Object key");
                String key = (String) entry.getKey();
                if (key.length() > 128) throw new IllegalArgumentException("Object key bounds");
                output.put(key, copyValue(entry.getValue(), depth + 1, members));
            }
            return Collections.unmodifiableMap(output);
        }
        if (value instanceof List) {
            List<?> input = (List<?>) value;
            if (input.size() > 256) throw new IllegalArgumentException("Array bounds");
            List<Object> output = new ArrayList<>();
            for (Object item : input) output.add(copyValue(item, depth + 1, members));
            return Collections.unmodifiableList(output);
        }
        throw new IllegalArgumentException("Unsupported protocol value");
    }
}
