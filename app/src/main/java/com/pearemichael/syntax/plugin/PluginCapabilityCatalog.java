package com.pearemichael.syntax.plugin;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Host-side immutable snapshot of contracts/plugin-capabilities.json.
 * Contract validation checks this table against the authoritative JSON source on every CI run.
 * This catalogue describes compatibility only; it never grants a capability.
 */
public final class PluginCapabilityCatalog {
    public static final String CATALOGUE_ID = "syntax.plugin-capabilities";
    public static final String VERSION = "1.0.0-draft";

    private static final Map<String, Integer> SUPPORTED;
    static {
        Map<String, Integer> values = new LinkedHashMap<>();
        values.put("ui.panel.present", 1);
        values.put("storage.private", 1);
        values.put("health.summary.read", 1);
        SUPPORTED = Collections.unmodifiableMap(values);
    }

    private PluginCapabilityCatalog() {}

    public static Map<String, Integer> supportedVersions() {
        return SUPPORTED;
    }

    public static boolean isSupported(String capabilityId, int version) {
        Integer supported = SUPPORTED.get(capabilityId);
        return supported != null && supported == version;
    }
}
