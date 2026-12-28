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
            if (plugin == null || !plugin.declaredCapabilities.contains(capability)
                    || plugin.isCapabilityInvalidated(capability)) return false;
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
            if (!granted) {
                // The metadata tombstone is durable before touching the permission store.
                // If writing the Deny fails, a stale Allow remains unusable after restart.
                PluginRecord invalidated = plugin.withInvalidatedCapability(capability);
                if (plugin.state == PluginRecord.State.ENABLED) {
                    invalidated = invalidated.withState(PluginRecord.State.INSTALLED_DISABLED);
                }
                plugins.put(invalidated);
                decisions.put(new PluginPermissionStore.Decision(pluginId, capability, false,
                    System.currentTimeMillis()));
                // A persisted Deny now supersedes the old Allow, so the marker can be cleared.
                plugins.put(invalidated.withoutInvalidatedCapability(capability));
            } else {
                // Write a fresh explicit Allow before clearing any prior invalidation marker.
                decisions.put(new PluginPermissionStore.Decision(pluginId, capability, true,
                    System.currentTimeMillis()));
                if (plugin.isCapabilityInvalidated(capability)) {
                    plugins.put(plugin.withoutInvalidatedCapability(capability));
                }
            }
        }
    }

    /** Revocation removes the grant; absence returns to deny-by-default. */
    public boolean revoke(String pluginId, String capability) throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            PluginRecord plugin = plugins.get(pluginId);
            if (plugin == null || !plugin.declaredCapabilities.contains(capability)) {
                throw new IllegalArgumentException("Capability is not declared by this plugin");
            }

            // Serialize disable-before-revoke with enable's grant-check-and-state-write.
            // Otherwise enable could publish ENABLED using a grant that revoke just removed.
            if (plugin.state == PluginRecord.State.ENABLED) {
                plugins.put(plugin.withState(PluginRecord.State.INSTALLED_DISABLED));
            }
            return decisions.remove(pluginId, capability);
        }
    }

    public List<PluginPermissionStore.Decision> decisionsFor(String pluginId) throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            return decisions.list(pluginId);
        }
    }
}
