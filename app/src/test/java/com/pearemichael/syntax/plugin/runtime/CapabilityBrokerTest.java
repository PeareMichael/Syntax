package com.pearemichael.syntax.plugin.runtime;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.*;

public final class CapabilityBrokerTest {
    private static final class Services implements CapabilityBroker.HostServices {
        int panels;
        int writes;
        @Override public JSONObject storageGet(String pluginId, String key) throws Exception {
            return new JSONObject().put("value", "saved");
        }
        @Override public void storagePut(String pluginId, String key, JSONObject value) {
            writes++;
        }
        @Override public void storageDelete(String pluginId, String key) {}
        @Override public JSONObject readPrivacyFilteredHealthSummary() throws Exception {
            return new JSONObject().put("status", "ok");
        }
        @Override public void presentInformationPanel(String pluginId, String title,
                String body, String severity) { panels++; }
    }

    private static String request(String id, String method, String params) {
        return "{\"protocol\":\"syntax.plugin/1\",\"type\":\"request\","
            + "\"id\":\"" + id + "\",\"method\":\"" + method
            + "\",\"params\":" + params + "}";
    }

    @Test public void capabilitiesAreDeniedUntilExplicitGrant() throws Exception {
        CapabilityBroker broker = new CapabilityBroker();
        String session = broker.openSession("com.example.test", java.util.Collections.singleton("storage.private"));
        JSONObject response = new JSONObject(broker.dispatch("com.example.test", session, true,
            request("r1", "storage.put", "{\"key\":\"k\",\"value\":\"v\"}"), new Services()));
        assertFalse(response.getBoolean("ok"));
        assertEquals("PERMISSION_DENIED", response.getJSONObject("error").getString("code"));
    }

    @Test public void grantIsBoundToPluginAndSession() throws Exception {
        CapabilityBroker broker = new CapabilityBroker();
        broker.grantAfterUserApproval("com.example.test", "storage.private", 1);
        String session = broker.openSession("com.example.test", java.util.Collections.singleton("storage.private"));
        Services services = new Services();
        JSONObject response = new JSONObject(broker.dispatch("com.example.test", session, true,
            request("r2", "storage.put", "{\"key\":\"k\",\"value\":\"v\"}"), services));
        assertTrue(response.getBoolean("ok"));
        assertEquals(1, services.writes);
        JSONObject otherPlugin = new JSONObject(broker.dispatch("com.example.other", session, true,
            request("r3", "storage.put", "{\"key\":\"k\",\"value\":\"v\"}"), services));
        assertFalse(otherPlugin.getBoolean("ok"));
        assertEquals("SESSION_CLOSED", otherPlugin.getJSONObject("error").getString("code"));
    }

    @Test public void revocationImmediatelyRemovesActiveSessionGrant() throws Exception {
        CapabilityBroker broker = new CapabilityBroker();
        broker.grantAfterUserApproval("com.example.test", "storage.private", 1);
        String session = broker.openSession("com.example.test", java.util.Collections.singleton("storage.private"));
        broker.revoke("com.example.test", "storage.private");
        JSONObject response = new JSONObject(broker.dispatch("com.example.test", session, true,
            request("r4", "storage.get", "{\"key\":\"k\"}"), new Services()));
        assertFalse(response.getBoolean("ok"));
        assertEquals("PERMISSION_DENIED", response.getJSONObject("error").getString("code"));
    }

    @Test public void disabledPluginCannotCallGrantedCapability() throws Exception {
        CapabilityBroker broker = new CapabilityBroker();
        broker.grantAfterUserApproval("com.example.test", "health.summary.read", 1);
        String session = broker.openSession("com.example.test", java.util.Collections.singleton("health.summary.read"));
        JSONObject response = new JSONObject(broker.dispatch("com.example.test", session, false,
            request("r5", "health.summary.read", "{}"), new Services()));
        assertEquals("PLUGIN_DISABLED", response.getJSONObject("error").getString("code"));
    }

    @Test public void unknownMethodsAndExtraParametersAreRejected() throws Exception {
        CapabilityBroker broker = new CapabilityBroker();
        String session = broker.openSession("com.example.test", java.util.Collections.emptySet());
        Services services = new Services();
        JSONObject unknown = new JSONObject(broker.dispatch("com.example.test", session, true,
            request("r6", "tabs.read", "{}"), services));
        assertEquals("UNKNOWN_METHOD", unknown.getJSONObject("error").getString("code"));
        JSONObject extra = new JSONObject(broker.dispatch("com.example.test", session, true,
            request("r7", "health.summary.read", "{\"unexpected\":true}"), services));
        assertEquals("INVALID_PARAMS", extra.getJSONObject("error").getString("code"));
    }

    @Test public void panelRequiresEmptyActionsAndExplicitGrant() throws Exception {
        CapabilityBroker broker = new CapabilityBroker();
        broker.grantAfterUserApproval("com.example.test", "ui.panel.present", 1);
        String session = broker.openSession("com.example.test", java.util.Collections.singleton("ui.panel.present"));
        Services services = new Services();
        JSONObject invalid = new JSONObject(broker.dispatch("com.example.test", session, true,
            request("r8", "ui.panel.present", "{\"title\":\"Hi\",\"body\":\"Body\","
                + "\"severity\":\"info\",\"actions\":[{\"label\":\"run\"}]}"), services));
        assertEquals("INVALID_PARAMS", invalid.getJSONObject("error").getString("code"));
        JSONObject valid = new JSONObject(broker.dispatch("com.example.test", session, true,
            request("r9", "ui.panel.present", "{\"title\":\"Hi\",\"body\":\"Body\","
                + "\"severity\":\"info\",\"actions\":[]}"), services));
        assertTrue(valid.getBoolean("ok"));
        assertEquals(1, services.panels);
    }

    @Test public void closedSessionRejectsFurtherRequests() throws Exception {
        CapabilityBroker broker = new CapabilityBroker();
        String session = broker.openSession("com.example.test", java.util.Collections.emptySet());
        broker.closeSession("com.example.test", session);
        JSONObject response = new JSONObject(broker.dispatch("com.example.test", session, true,
            request("r10", "health.summary.read", "{}"), new Services()));
        assertEquals("SESSION_CLOSED", response.getJSONObject("error").getString("code"));
    }
}
