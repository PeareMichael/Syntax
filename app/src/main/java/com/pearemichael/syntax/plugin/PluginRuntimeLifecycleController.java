package com.pearemichael.syntax.plugin;

import java.io.IOException;

/** Orders runtime termination and durable metadata/permission transitions fail-closed. */
public final class PluginRuntimeLifecycleController {
    public interface RuntimeStopper {
        void stop(String pluginId, String reason);
        default void beginTransition(String pluginId) { }
        default void endTransition(String pluginId) { }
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
        stopper.beginTransition(pluginId);
        try {
            return lifecycle.enable(pluginId);
        } finally {
            stopper.endTransition(pluginId);
        }
    }

    public boolean disable(String pluginId) throws IOException {
        stopper.beginTransition(pluginId);
        try {
            stopper.stop(pluginId, "user_disabled");
            return lifecycle.disable(pluginId);
        } finally {
            stopper.endTransition(pluginId);
        }
    }

    public boolean revoke(String pluginId, String capability) throws IOException {
        stopper.beginTransition(pluginId);
        try {
            try {
                return permissions.revoke(pluginId, capability);
            } finally {
                // Even if durable revocation fails, stop the current runtime before
                // releasing the start fence. Authorization remains fail-closed while
                // the permission store is unavailable; a later explicit run must
                // re-read the durable grant state.
                stopper.stop(pluginId, "permission_revoked");
            }
        } finally {
            stopper.endTransition(pluginId);
        }
    }

    public void recordExplicitDecision(String pluginId, String capability, boolean granted)
            throws IOException {
        if (granted) {
            permissions.recordExplicitDecision(pluginId, capability, true);
            return;
        }
        stopper.beginTransition(pluginId);
        try {
            try {
                permissions.recordExplicitDecision(pluginId, capability, false);
            } finally {
                // A failed deny write must not leave an already-running plugin alive.
                stopper.stop(pluginId, "permission_revoked");
            }
        } finally {
            stopper.endTransition(pluginId);
        }
    }

    public boolean remove(String pluginId) throws IOException {
        stopper.beginTransition(pluginId);
        try {
            stopper.stop(pluginId, "uninstall");
            return lifecycle.removeRecord(pluginId);
        } finally {
            stopper.endTransition(pluginId);
        }
    }
}
