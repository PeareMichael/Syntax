package com.pearemichael.syntax.plugin.runtime;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Fail-closed syntax.plugin/1 capability broker.
 *
 * Grants are volatile and session-bound in this first implementation. No plugin receives
 * Android Context, filesystem, network, WebView, shell, or arbitrary Java object access.
 * The host must call grantAfterUserApproval only after a foreground consent decision.
 */
public final class CapabilityBroker {
    public static final String PROTOCOL = "syntax.plugin/1";
    private static final int MAX_MESSAGE_BYTES = 16 * 1024;
    private static final int MAX_VALUE_BYTES = 8 * 1024;
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9._-]{1,64}");
    private static final Pattern KEY = Pattern.compile("[A-Za-z0-9._-]{1,64}");

    public interface HostServices {
        JSONObject storageGet(String pluginId, String key) throws Exception;
        void storagePut(String pluginId, String key, JSONObject value) throws Exception;
        void storageDelete(String pluginId, String key) throws Exception;
        JSONObject readPrivacyFilteredHealthSummary() throws Exception;
        void presentInformationPanel(String pluginId, String title, String body, String severity)
            throws Exception;
    }

    private static final class Session {
        final String pluginId;
        final Set<String> capabilities;
        boolean active = true;
        Session(String pluginId, Set<String> capabilities) {
            this.pluginId = pluginId;
            this.capabilities = new HashSet<>(capabilities);
        }
    }

    private final Map<String, Set<String>> approved = new HashMap<>();
    private final Map<String, Session> sessions = new HashMap<>();

    /** Explicit consent entry point. Call only after the user approves the displayed request. */
    public synchronized void grantAfterUserApproval(String pluginId, String capabilityId, int version) {
        requireId(pluginId);
        if (version != 1 || !isKnownCapability(capabilityId)) {
            throw new IllegalArgumentException("Unsupported capability grant");
        }
        approved.computeIfAbsent(pluginId, ignored -> new HashSet<>()).add(capabilityId);
    }

    public synchronized void revoke(String pluginId, String capabilityId) {
        requireId(pluginId);
        Set<String> grants = approved.get(pluginId);
        if (grants != null) {
            grants.remove(capabilityId);
            if (grants.isEmpty()) approved.remove(pluginId);
        }
        for (Session session : sessions.values()) {
            if (session.pluginId.equals(pluginId)) session.capabilities.remove(capabilityId);
        }
    }

    public synchronized String openSession(String pluginId, Set<String> declaredCapabilities) {
        requireId(pluginId);
        if (declaredCapabilities == null || declaredCapabilities.size() > 16) {
            throw new IllegalArgumentException("Invalid declared capabilities");
        }
        Set<String> grants = approved.getOrDefault(pluginId, Collections.emptySet());
        Set<String> effective = new HashSet<>();
        for (String capability : declaredCapabilities) {
            if (!isKnownCapability(capability)) {
                throw new IllegalArgumentException("Unknown capability");
            }
            if (grants.contains(capability)) effective.add(capability);
        }
        String id = UUID.randomUUID().toString();
        sessions.put(id, new Session(pluginId, effective));
        return id;
    }

    public synchronized void closeSession(String pluginId, String sessionId) {
        Session session = sessions.get(sessionId);
        if (session != null && session.pluginId.equals(pluginId)) {
            session.active = false;
            sessions.remove(sessionId);
        }
    }

    public synchronized boolean hasGrant(String pluginId, String capabilityId) {
        Set<String> grants = approved.get(pluginId);
        return grants != null && grants.contains(capabilityId);
    }

    public String dispatch(String pluginId, String sessionId, boolean pluginEnabled,
            String rawRequest, HostServices services) {
        if (services == null) throw new IllegalArgumentException("Host services are required");
        if (rawRequest == null || rawRequest.getBytes(StandardCharsets.UTF_8).length > MAX_MESSAGE_BYTES) {
            return error("invalid", "RESOURCE_LIMIT", "Request exceeds size limit");
        }
        JSONObject request;
        String requestId = "invalid";
        try {
            request = new JSONObject(rawRequest);
            requestId = request.optString("id", "invalid");
            requireOnly(request, "protocol", "type", "id", "method", "params");
            if (!PROTOCOL.equals(request.optString("protocol"))
                    || !"request".equals(request.optString("type"))
                    || !ID.matcher(requestId).matches()) {
                return error(requestId, "INVALID_MESSAGE", "Invalid request envelope");
            }
            if (!pluginEnabled) return error(requestId, "PLUGIN_DISABLED", "Plugin is disabled");
            Session session;
            synchronized (this) {
                session = sessions.get(sessionId);
                if (session == null || !session.active || !session.pluginId.equals(pluginId)) {
                    return error(requestId, "SESSION_CLOSED", "Plugin session is not active");
                }
            }
            String method = request.optString("method", "");
            JSONObject params = request.optJSONObject("params");
            if (params == null) return error(requestId, "INVALID_PARAMS", "Params must be an object");
            String capability = capabilityFor(method);
            if (capability == null) return error(requestId, "UNKNOWN_METHOD", "Method is not supported");
            synchronized (this) {
                if (!session.capabilities.contains(capability)) {
                    return error(requestId, "PERMISSION_DENIED", "Capability has not been granted");
                }
            }
            JSONObject result;
            switch (method) {
                case "storage.get": {
                    requireOnly(params, "key");
                    String key = requireKey(params);
                    result = services.storageGet(pluginId, key);
                    if (result == null) result = new JSONObject().put("value", JSONObject.NULL);
                    break;
                }
                case "storage.put": {
                    requireOnly(params, "key", "value");
                    String key = requireKey(params);
                    Object value = params.get("value");
                    JSONObject wrapped = new JSONObject().put("value", value);
                    if (wrapped.toString().getBytes(StandardCharsets.UTF_8).length > MAX_VALUE_BYTES) {
                        return error(requestId, "RESOURCE_LIMIT", "Storage value exceeds size limit");
                    }
                    services.storagePut(pluginId, key, wrapped);
                    result = new JSONObject().put("stored", true);
                    break;
                }
                case "storage.delete": {
                    requireOnly(params, "key");
                    services.storageDelete(pluginId, requireKey(params));
                    result = new JSONObject().put("deleted", true);
                    break;
                }
                case "health.summary.read": {
                    requireOnly(params);
                    result = services.readPrivacyFilteredHealthSummary();
                    if (result == null) result = new JSONObject();
                    break;
                }
                case "ui.panel.present": {
                    requireOnly(params, "title", "body", "severity", "actions");
                    String title = boundedText(params, "title", 80, false);
                    String body = boundedText(params, "body", 8192, true);
                    String severity = params.optString("severity", "");
                    if (!("info".equals(severity) || "success".equals(severity)
                            || "warning".equals(severity) || "error".equals(severity))) {
                        return error(requestId, "INVALID_PARAMS", "Invalid panel severity");
                    }
                    if (!params.has("actions") || params.getJSONArray("actions").length() != 0) {
                        return error(requestId, "INVALID_PARAMS", "Panel actions are not supported");
                    }
                    services.presentInformationPanel(pluginId, title, body, severity);
                    result = new JSONObject().put("presented", true);
                    break;
                }
                default:
                    return error(requestId, "UNKNOWN_METHOD", "Method is not supported");
            }
            String response = new JSONObject().put("protocol", PROTOCOL).put("type", "response")
                .put("id", requestId).put("ok", true).put("result", result).toString();
            if (response.getBytes(StandardCharsets.UTF_8).length > MAX_MESSAGE_BYTES) {
                return error(requestId, "RESOURCE_LIMIT", "Response exceeds size limit");
            }
            return response;
        } catch (JSONException | IllegalArgumentException exception) {
            return error(requestId, "INVALID_PARAMS", "Request parameters are invalid");
        } catch (Exception exception) {
            return error(requestId, "HOST_UNAVAILABLE", "Host service is unavailable");
        }
    }

    private static String capabilityFor(String method) {
        switch (method) {
            case "ui.panel.present": return "ui.panel.present";
            case "storage.get":
            case "storage.put":
            case "storage.delete": return "storage.private";
            case "health.summary.read": return "health.summary.read";
            default: return null;
        }
    }

    private static boolean isKnownCapability(String id) {
        return "ui.panel.present".equals(id) || "storage.private".equals(id)
            || "health.summary.read".equals(id);
    }

    private static String requireKey(JSONObject params) throws JSONException {
        String key = params.getString("key");
        if (!KEY.matcher(key).matches()) throw new IllegalArgumentException("Invalid storage key");
        return key;
    }

    private static String boundedText(JSONObject params, String key, int max, boolean allowEmpty)
            throws JSONException {
        String value = params.getString(key);
        if (value.length() > max || (!allowEmpty && value.trim().isEmpty())) {
            throw new IllegalArgumentException("Invalid text");
        }
        return value;
    }

    private static void requireOnly(JSONObject params, String... allowed) {
        Set<String> names = new HashSet<>();
        Collections.addAll(names, allowed);
        Iterator<String> keys = params.keys();
        while (keys.hasNext()) if (!names.contains(keys.next())) {
            throw new IllegalArgumentException("Unknown parameter");
        }
        for (String name : allowed) {
            if (!params.has(name)) throw new IllegalArgumentException("Missing parameter");
        }
    }

    private static String error(String id, String code, String message) {
        try {
            return new JSONObject().put("protocol", PROTOCOL).put("type", "response")
                .put("id", ID.matcher(id).matches() ? id : "invalid").put("ok", false)
                .put("error", new JSONObject().put("code", code).put("message", message)).toString();
        } catch (JSONException impossible) {
            return "{\"protocol\":\"syntax.plugin/1\",\"type\":\"response\",\"id\":\"invalid\",\"ok\":false,\"error\":{\"code\":\"INTERNAL_ERROR\",\"message\":\"Internal error\"}}";
        }
    }

    private static void requireId(String id) {
        if (id == null || !id.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*") || id.length() > 128) {
            throw new IllegalArgumentException("Invalid plugin ID");
        }
    }
}
