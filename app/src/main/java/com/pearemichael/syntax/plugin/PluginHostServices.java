package com.pearemichael.syntax.plugin;

import org.json.JSONException;
import org.json.JSONObject;

/** Trusted browser-owned implementations for the closed protocol v1 method set. */
public interface PluginHostServices {
    final class StorageQuotaExceededException extends RuntimeException {
        public StorageQuotaExceededException(){super("Plugin storage quota exceeded");}
    }

    JSONObject presentPanel(String pluginId, JSONObject params) throws JSONException;
    JSONObject readHealthSummary(String pluginId) throws JSONException;
    JSONObject storageGet(String pluginId, String key) throws JSONException;
    JSONObject storagePut(String pluginId, String key, Object value) throws JSONException;
    JSONObject storageDelete(String pluginId, String key) throws JSONException;
}
