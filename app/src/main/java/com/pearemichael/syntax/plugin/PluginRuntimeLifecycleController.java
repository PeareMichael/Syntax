package com.pearemichael.syntax.plugin;

import java.io.IOException;

/** Orders runtime termination and durable metadata/permission transitions fail-closed. */
public final class PluginRuntimeLifecycleController {
    public interface RuntimeStopper {
        void stop(String pluginId, String reason);
    }

    private final PluginLifecycle lifecycle;
    private final PluginPermissionManager permissions;
    private final RuntimeStopper stopper;

    public PluginRuntimeLifecycleController(PluginRepository repository,
            PluginPermissionStore permissionStore, RuntimeStopper stopper) {
        if (repository == null || permissionStore == null || stopper == null) {
            throw new IllegalArgumentException("Lifecycle dependencies required");
        }
        lifecycle = new PluginLifecycle(repository, permissionStore);
        permissions = new PluginPermissionManager(repository, permissionStore);
        this.stopper = stopper;
    }

    public boolean enable(String pluginId) throws IOException {
        return lifecycle.enable(pluginId);
    }

    public boolean disable(String pluginId) throws IOException {
        stopper.stop(pluginId, "user_disabled");
        return lifecycle.disable(pluginId);
    }

    public boolean revoke(String pluginId, String capability) throws IOException {
        boolean removed = permissions.revoke(pluginId, capability);
        stopper.stop(pluginId, "permission_revoked");
        return removed;
    }

    public void recordExplicitDecision(String pluginId, String capability, boolean granted)
            throws IOException {
        permissions.recordExplicitDecision(pluginId, capability, granted);
        if (!granted) stopper.stop(pluginId, "permission_revoked");
    }

    public boolean remove(String pluginId) throws IOException {
        stopper.stop(pluginId, "uninstall");
        return lifecycle.removeRecord(pluginId);
    }
}
