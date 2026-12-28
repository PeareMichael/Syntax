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
            final boolean revoked;
            try {
                revoked = permissions.revoke(pluginId, capability);
            } catch (IOException | RuntimeException | Error failure) {
                // Preserve the durable permission failure as primary. A secondary
                // stop failure must remain visible without hiding the persistence
                // error that explains why authorization state may be stale.
                stopPreservingFailure(pluginId, "permission_revoked", failure);
                throw failure;
            }
            // Even when revocation succeeds, stop the current runtime before the
            // start fence is released.
            stopper.stop(pluginId, "permission_revoked");
            return revoked;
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
            } catch (IOException | RuntimeException | Error failure) {
                // A failed deny write must not leave an already-running plugin alive.
                // Keep that persistence failure primary if runtime shutdown also fails.
                stopPreservingFailure(pluginId, "permission_revoked", failure);
                throw failure;
            }
            stopper.stop(pluginId, "permission_revoked");
        } finally {
            stopper.endTransition(pluginId);
        }
    }

    private void stopPreservingFailure(String pluginId, String reason, Throwable primary) {
        try {
            stopper.stop(pluginId, reason);
        } catch (RuntimeException | Error stopFailure) {
            if (stopFailure != primary) {
                primary.addSuppressed(stopFailure);
            }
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
