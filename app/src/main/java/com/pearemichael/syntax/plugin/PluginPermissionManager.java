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
        synchronized (PluginPermissionGate.LOCK) {
            PluginRecord plugin = plugins.get(pluginId);
            if (plugin == null || !isInstalled(plugin)
                    || !plugin.declaredCapabilities.contains(capability)) return false;
            PluginPermissionStore.Decision decision = decisions.get(pluginId, capability);
            return decision != null && decision.granted;
        }
    }

    /** Call only in response to an explicit user Allow or Deny action. */
    public void recordExplicitDecision(String pluginId, String capability, boolean granted)
            throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            PluginRecord plugin = plugins.get(pluginId);
            if (plugin == null || !plugin.declaredCapabilities.contains(capability)) {
                throw new IllegalArgumentException("Capability is not declared by this plugin");
            }
            if (!isInstalled(plugin)) {
                throw new IllegalArgumentException("Plugin must be installed before capability decisions are recorded");
            }
            // An explicit Deny must immediately disable an enabled plugin. Disable first:
            // if persisting the denial fails, the plugin still cannot run with the revoked grant.
            if (!granted && plugin.state == PluginRecord.State.ENABLED) {
                plugins.put(plugin.withState(PluginRecord.State.INSTALLED_DISABLED));
            }
            decisions.put(new PluginPermissionStore.Decision(pluginId, capability, granted,
                System.currentTimeMillis()));
        }
    }

    /** Revocation removes the grant; absence returns to deny-by-default. */
    public boolean revoke(String pluginId, String capability) throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            PluginRecord plugin = plugins.get(pluginId);
            if (plugin == null || !plugin.declaredCapabilities.contains(capability)) {
                throw new IllegalArgumentException("Capability is not declared by this plugin");
            }
            if (!isInstalled(plugin)) {
                throw new IllegalArgumentException("Plugin must be installed before capability decisions are changed");
            }

            // Serialize disable-before-revoke with enable's grant-check-and-state-write.
            // Otherwise enable could publish ENABLED using a grant that revoke just removed.
            if (plugin.state == PluginRecord.State.ENABLED) {
                plugins.put(plugin.withState(PluginRecord.State.INSTALLED_DISABLED));
            }
            return decisions.remove(pluginId, capability);
        }
    }

    private static boolean isInstalled(PluginRecord plugin) {
        return plugin.state == PluginRecord.State.INSTALLED_DISABLED
                || plugin.state == PluginRecord.State.ENABLED;
    }

    public List<PluginPermissionStore.Decision> decisionsFor(String pluginId) throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            return decisions.list(pluginId);
        }
    }
}
