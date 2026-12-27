package com.pearemichael.syntax.plugin;

import java.io.IOException;
import java.util.List;

/** Deny-by-default capability decisions for plugin metadata. */
public final class PluginPermissionManager {
    private final PluginRepository plugins;
    private final PluginPermissionStore decisions;

    public PluginPermissionManager(PluginRepository plugins, PluginPermissionStore decisions) {
        if (plugins == null || decisions == null) throw new IllegalArgumentException("stores are required");
        this.plugins = plugins;
        this.decisions = decisions;
    }

    public boolean isGranted(String pluginId, String capability) throws IOException {
        PluginRecord plugin = plugins.get(pluginId);
        if (plugin == null || !plugin.declaredCapabilities.contains(capability)) return false;
        PluginPermissionStore.Decision decision = decisions.get(pluginId, capability);
        return decision != null && decision.granted;
    }

    /** Call only in response to an explicit user Allow or Deny action. */
    public void recordExplicitDecision(String pluginId, String capability, boolean granted)
            throws IOException {
        PluginRecord plugin = plugins.get(pluginId);
        if (plugin == null || !plugin.declaredCapabilities.contains(capability)) {
            throw new IllegalArgumentException("Capability is not declared by this plugin");
        }
        decisions.put(new PluginPermissionStore.Decision(pluginId, capability, granted,
            System.currentTimeMillis()));
    }

    /** Revocation removes the grant; absence returns to deny-by-default. */
    public boolean revoke(String pluginId, String capability) throws IOException {
        PluginRecord plugin = plugins.get(pluginId);
        if (plugin == null || !plugin.declaredCapabilities.contains(capability)) {
            throw new IllegalArgumentException("Capability is not declared by this plugin");
        }

        // A running/enabled plugin must not remain enabled after one of its required
        // capability grants is withdrawn. Disable first so a store failure cannot leave
        // the plugin in an enabled lifecycle state with a partially revoked permission set.
        if (plugin.state == PluginRecord.State.ENABLED) {
            plugins.put(plugin.withState(PluginRecord.State.INSTALLED_DISABLED));
        }
        return decisions.remove(pluginId, capability);
    }

    public List<PluginPermissionStore.Decision> decisionsFor(String pluginId) throws IOException {
        return decisions.list(pluginId);
    }
}
