package com.pearemichael.syntax.plugin;

import java.io.IOException;

/** Enforces PMS metadata lifecycle transitions without executing plugin code. */
public final class PluginLifecycle {
    private final PluginRepository repository;
    private final PluginPermissionStore permissions;

    public PluginLifecycle(PluginRepository repository, PluginPermissionStore permissions) {
        if (repository == null || permissions == null) {
            throw new IllegalArgumentException("repository and permission store are required");
        }
        this.repository = repository;
        this.permissions = permissions;
    }

    public boolean enable(String id) throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            PluginRecord current = repository.get(id);
            if (current == null || current.state != PluginRecord.State.INSTALLED_DISABLED) return false;

            // The shared gate makes the complete grant-check and state-write atomic relative
            // to explicit grant, denial, revocation and record removal operations.
            for (String capability : current.declaredCapabilities) {
                if (current.isCapabilityInvalidated(capability)) return false;
                PluginPermissionStore.Decision decision = permissions.get(id, capability);
                if (decision == null || !decision.granted) return false;
            }

            repository.put(current.withState(PluginRecord.State.ENABLED));
            return true;
        }
    }

    public boolean disable(String id) throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            PluginRecord current = repository.get(id);
            if (current == null || current.state != PluginRecord.State.ENABLED) return false;
            repository.put(current.withState(PluginRecord.State.INSTALLED_DISABLED));
            return true;
        }
    }

    /** Removes only the PMS record. It never deletes package files or application data. */
    public boolean removeRecord(String id) throws IOException {
        synchronized (PluginPermissionGate.LOCK) {
            PluginRecord current = repository.get(id);
            if (current == null || current.state == PluginRecord.State.INSTALL_PENDING) return false;
            // If metadata removal fails, never leave an enabled record after its grants
            // have been cleared. The operation remains fail-safe and can be retried.
            if (current.state == PluginRecord.State.ENABLED) {
                repository.put(current.withState(PluginRecord.State.INSTALLED_DISABLED));
            }
            permissions.removeAll(id);
            return repository.remove(id);
        }
    }
}
