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
        volatile boolean closed;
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

    boolean isBoundTo(PluginCapabilityEnforcer candidate) { return enforcer == candidate; }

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
        if (session == null) return error(requestId, "SESSION_CLOSED",
                "The plugin session is closed.");
        synchronized (sessions) {
            // A closed session takes precedence over request validation and is reaped
            // even when the caller submits a malformed follow-up request.
            if (session.isClosed()) {
                SessionState closedState = sessions.get(session);
                if (closedState != null) {
                    closedState.closed = true;
                    if (closedState.inFlight == 0) sessions.remove(session);
                }
                return error(requestId, "SESSION_CLOSED", "The plugin session is closed.");
            }
        }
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
        if (!validParams(method, params)) {
            return error(requestId, "INVALID_PARAMS", "The request parameters do not match the protocol method.");
        }

        SessionState state;
        synchronized (sessions) {
            // Recheck under the same lock used by closeSession so close and first admission
            // have a single ordering; otherwise a close between the outer check and this
            // block can leave a closed session state permanently occupying an admission slot.
            if (session.isClosed()) {
                SessionState closedState = sessions.get(session);
                if (closedState != null) {
                    closedState.closed = true;
                    if (closedState.inFlight == 0) sessions.remove(session);
                }
                return error(requestId, "SESSION_CLOSED", "The plugin session is closed.");
            }
            state = sessions.get(session);
            if (state == null) {
                if (sessions.size() >= MAX_SESSIONS) {
                    return error(requestId, "RESOURCE_LIMIT", "The host session limit has been reached.");
                }
                state = new SessionState();
                sessions.put(session, state);
                session.addCloseListener(() -> closeSession(session));
            }
            if (state.closed || session.isClosed()) {
                state.closed = true;
                if (state.inFlight == 0 && sessions.get(session) == state) sessions.remove(session);
                return error(requestId, "SESSION_CLOSED", "The plugin session is closed.");
            }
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
            if (result == null || !validResult(method,result))
                throw new IllegalStateException("Host handler returned an invalid method result");
            return new Response(requestId, result);
        } catch (java.util.concurrent.CancellationException cancelled) {
            return error(requestId, "REQUEST_TIMEOUT", "The host operation was cancelled or exceeded its deadline.");
        } catch (Exception failure) {
            return error(requestId, "INTERNAL_ERROR", "The host operation could not be completed.");
        } finally {
            synchronized (sessions) {
                state.inFlight--;
                // A closed session continues consuming its admission slot until all
                // cooperative in-flight handlers have actually returned.
                if (session.isClosed()) state.closed = true;
                if (state.closed && state.inFlight == 0 && sessions.get(session) == state) {
                    sessions.remove(session);
                }
            }
        }
    }

    /** Lifecycle start payload uses only current host-owned grants; no plugin-supplied identity. */
    public Map<String,Object> lifecycleStartParams(PluginCapabilityEnforcer.Session session,
            String hostApiVersion,String sessionContext) throws IOException {
        if(hostApiVersion==null||!hostApiVersion.matches("[0-9]+\\.[0-9]+\\.[0-9]+")
                ||sessionContext==null||!sessionContext.matches("[A-Za-z0-9._-]{16,96}"))
            throw new IllegalArgumentException("Invalid lifecycle context");
        Map<String,Integer> granted=enforcer.grantedCapabilities(session);
        List<Map<String,Object>> capabilities=new ArrayList<>();
        for(Map.Entry<String,Integer> item:granted.entrySet()){
            Map<String,Object> value=new LinkedHashMap<>();
            value.put("id",item.getKey());value.put("version",item.getValue());capabilities.add(value);
        }
        Map<String,Object> params=new LinkedHashMap<>();
        params.put("hostApiVersion",hostApiVersion);
        params.put("pluginVersion",session.getPluginVersion());
        params.put("grantedCapabilities",capabilities);
        params.put("sessionContext",sessionContext);
        return Collections.unmodifiableMap(params);
    }

    /** Closes the host session and marks all cooperative in-flight work cancelled. */
    public void closeSession(PluginCapabilityEnforcer.Session session) {
        if (session == null) return;
        synchronized (sessions) {
            // Linearize session closure with admission and in-flight accounting.
            session.close();
            SessionState state = sessions.get(session);
            if (state != null) {
                state.closed = true;
                if (state.inFlight == 0) sessions.remove(session);
            }
        }
    }

    private static Response error(String id, String code, String message) {
        return new Response(id, code, message);
    }

    /** Exact method-specific parameter allowlists from syntax.plugin/1. */

    /** Exact response contracts prevent one host handler from returning another method's data. */
    private static boolean validResult(String method,Map<String,Object> result) {
        if("storage.put".equals(method))
            return result.keySet().equals(Collections.singleton("stored"))&&Boolean.TRUE.equals(result.get("stored"));
        if("storage.delete".equals(method))
            return result.keySet().equals(Collections.singleton("deleted"))&&result.get("deleted") instanceof Boolean;
        if("storage.get".equals(method)) {
            Object found=result.get("found");
            if(!(found instanceof Boolean))return false;
            if(Boolean.TRUE.equals(found))
                return result.keySet().equals(new HashSet<>(java.util.Arrays.asList("found","value")))
                        &&validJsonValue(result.get("value"),0);
            return result.keySet().equals(Collections.singleton("found"));
        }
        if("ui.panel.present".equals(method))
            return result.keySet().equals(new HashSet<>(java.util.Arrays.asList("panelId","presentation")))
                &&result.get("panelId") instanceof String&&((String)result.get("panelId")).matches("[A-Za-z0-9._-]{1,64}")
                &&"accepted".equals(result.get("presentation"));
        if("health.summary.read".equals(method)) {
            if(!result.keySet().equals(new HashSet<>(java.util.Arrays.asList("schemaVersion","checkedAt","overallStatus","subsystems")))
                    ||!Integer.valueOf(1).equals(result.get("schemaVersion"))
                    ||!(result.get("checkedAt") instanceof String)
                    ||!((String)result.get("checkedAt")).matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z")
                    ||!java.util.Arrays.asList("ok","degraded","unavailable","unknown").contains(result.get("overallStatus"))
                    ||!(result.get("subsystems") instanceof List))return false;
            Set<String> ids=new HashSet<>();
            for(Object item:(List<?>)result.get("subsystems")) {
                if(!(item instanceof Map))return false;
                Map<?,?> sub=(Map<?,?>)item;
                if(!sub.keySet().equals(new HashSet<>(java.util.Arrays.asList("id","status")))
                        ||!(sub.get("id") instanceof String)
                        ||!java.util.Arrays.asList("browser","update","plugin_runtime","plugin_storage","network").contains(sub.get("id"))
                        ||!ids.add((String)sub.get("id"))
                        ||!java.util.Arrays.asList("ok","degraded","unavailable","unknown").contains(sub.get("status")))return false;
            }
            return !ids.isEmpty()&&ids.size()<=5;
        }
        return false;
    }

    private static boolean validParams(String method, Map<String, Object> params) {
        if ("ui.panel.present".equals(method)) {
            if (!params.keySet().equals(new HashSet<>(java.util.Arrays.asList(
                    "title", "body", "severity", "actions")))) return false;
            Object title = params.get("title"), body = params.get("body");
            Object severity = params.get("severity"), actions = params.get("actions");
            return title instanceof String && !((String) title).isEmpty()
                    && ((String) title).length() <= 80
                    && body instanceof String && ((String) body).length() <= 8192
                    && severity instanceof String && java.util.Arrays.asList(
                            "info", "success", "warning", "error").contains(severity)
                    && actions instanceof List && ((List<?>) actions).isEmpty();
        }
        if ("storage.get".equals(method) || "storage.delete".equals(method)) {
            return params.keySet().equals(Collections.singleton("key"))
                    && validStorageKey(params.get("key"));
        }
        if ("storage.put".equals(method)) {
            return params.keySet().equals(new HashSet<>(java.util.Arrays.asList("key", "value")))
                    && validStorageKey(params.get("key")) && validJsonValue(params.get("value"), 0);
        }
        return "health.summary.read".equals(method) && params.isEmpty();
    }

    private static boolean validStorageKey(Object value) {
        return value instanceof String && ((String) value).matches("[a-z0-9][a-z0-9._-]{0,127}");
    }

    private static boolean validJsonValue(Object value, int depth) {
        if (depth > 16) return false;
        if (value == null || value instanceof Boolean || value instanceof Integer || value instanceof Long) return true;
        if (value instanceof Double) return Double.isFinite((Double) value);
        if (value instanceof String) return ((String) value).length() <= 16384;
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            if (list.size() > 256) return false;
            for (Object item : list) if (!validJsonValue(item, depth + 1)) return false;
            return true;
        }
        if (value instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) value;
            if (map.size() > 256) return false;
            for (Map.Entry<?, ?> item : map.entrySet()) {
                if (!(item.getKey() instanceof String) || !validJsonValue(item.getValue(), depth + 1)) return false;
            }
            return true;
        }
        return false;
    }

    private static Map<String, Object> immutableMap(Map<String, Object> source) {
        if (source == null) throw new IllegalArgumentException("params required");
        Object copy = copyValue(source, 0, new int[] {0},
                Collections.newSetFromMap(new IdentityHashMap<>()));
        @SuppressWarnings("unchecked") Map<String, Object> result = (Map<String, Object>) copy;
        return result;
    }

    /**
     * Copies only bounded JSON-shaped values. The active-container identity set rejects
     * cyclic in-process object graphs instead of recursing until the host stack is exhausted.
     * Repeated references in separate branches remain valid because each container is removed
     * from the active set after its own copy completes.
     */
    private static Object copyValue(Object value, int depth, int[] members, Set<Object> active) {
        if (depth > 16 || ++members[0] > 256) throw new IllegalArgumentException("Value bounds");
        if (value instanceof String) {
            if (((String) value).length() > 16384) throw new IllegalArgumentException("String bounds");
            return value;
        }
        if (value == null || value instanceof Boolean || value instanceof Integer || value instanceof Long
                || (value instanceof Double && Double.isFinite((Double) value))) return value;
        if (value instanceof Map) {
            if (!active.add(value)) throw new IllegalArgumentException("Cyclic protocol value");
            try {
                Map<?, ?> input = (Map<?, ?>) value;
                if (input.size() > 256) throw new IllegalArgumentException("Object bounds");
                Map<String, Object> output = new LinkedHashMap<>();
                for (Map.Entry<?, ?> entry : input.entrySet()) {
                    if (!(entry.getKey() instanceof String)) throw new IllegalArgumentException("Object key");
                    String key = (String) entry.getKey();
                    if (key.length() > 128) throw new IllegalArgumentException("Object key bounds");
                    output.put(key, copyValue(entry.getValue(), depth + 1, members, active));
                }
                return Collections.unmodifiableMap(output);
            } finally {
                active.remove(value);
            }
        }
        if (value instanceof List) {
            if (!active.add(value)) throw new IllegalArgumentException("Cyclic protocol value");
            try {
                List<?> input = (List<?>) value;
                if (input.size() > 256) throw new IllegalArgumentException("Array bounds");
                List<Object> output = new ArrayList<>();
                for (Object item : input) output.add(copyValue(item, depth + 1, members, active));
                return Collections.unmodifiableList(output);
            } finally {
                active.remove(value);
            }
        }
        throw new IllegalArgumentException("Unsupported protocol value");
    }
}
