package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.IOException;

/**
 * Stop-first PMS uninstall. Package bytes are deleted only after exact filename, size, digest,
 * regular-file and private-directory verification. Any failure leaves metadata disabled and
 * preserves grants/record for a safe retry; package removal precedes metadata deletion.
 */
public final class PluginPackageUninstallCoordinator {
    private final PluginRepository repository;
    private final PluginPermissionStore permissions;
    private final PluginPackageInstallStore packages;
    private final PluginPackageUpdateJournal updates;
    private final LocalPluginInstallConsentStore consents;
    private final PluginRuntimeLifecycleController.RuntimeStopper stopper;

    public PluginPackageUninstallCoordinator(File privateInstalledDirectory,
            PluginRepository repository, PluginPermissionStore permissions,
            PluginRuntimeLifecycleController.RuntimeStopper stopper) {
        this(privateInstalledDirectory, null, null, repository, permissions, stopper);
    }

    public PluginPackageUninstallCoordinator(File privateInstalledDirectory,
            File updateJournalDirectory, LocalPluginInstallConsentStore consents,
            PluginRepository repository, PluginPermissionStore permissions,
            PluginRuntimeLifecycleController.RuntimeStopper stopper) {
        if (privateInstalledDirectory == null || repository == null
                || permissions == null || stopper == null) {
            throw new IllegalArgumentException("Uninstall stores and runtime stopper are required");
        }
        this.repository = repository;
        this.permissions = permissions;
        this.packages = new PluginPackageInstallStore(privateInstalledDirectory);
        this.updates = updateJournalDirectory == null ? null
                : new PluginPackageUpdateJournal(updateJournalDirectory);
        this.consents = consents;
        this.stopper = stopper;
    }

    public boolean uninstall(String pluginId) throws IOException {
        if (pluginId == null || pluginId.trim().isEmpty()) {
            throw new IllegalArgumentException("Plugin ID is required");
        }
        synchronized (PluginPermissionGate.LOCK) {
            PluginRecord current = repository.get(pluginId);
            if (current == null || current.state == PluginRecord.State.INSTALL_PENDING) return false;
            stopper.beginTransition(pluginId);
            try {
                // Stop active code and fence new starts before changing metadata or package bytes.
                stopper.stop(pluginId, "uninstall");
                current = repository.get(pluginId);
                if (current == null || current.state == PluginRecord.State.INSTALL_PENDING) return false;
                if (current.state == PluginRecord.State.ENABLED) {
                    repository.put(current.withState(PluginRecord.State.INSTALLED_DISABLED));
                    current = repository.get(pluginId);
                    if (current == null || current.state != PluginRecord.State.INSTALLED_DISABLED) {
                        throw new IOException("Plugin could not be durably disabled before uninstall");
                    }
                }

                // Do not race an unfinished update/rollback transaction. The shared gate
                // also prevents a new update from starting until uninstall completes.
                if (updates != null) updates.assertNoPendingForPlugin(pluginId);

                // Remove the current package and every retained historical/rollback version.
                // The store validates the complete matching set before deleting any bytes.
                packages.removeAllInstalledVersions(current);

                // Uninstall invalidates rollback history and all prior digest-bound install consents.
                // If either durable cleanup fails, metadata remains disabled for a safe retry.
                if (updates != null) updates.removeCompletedForPlugin(pluginId);
                if (consents != null) consents.revokeAllForPlugin(pluginId);

                // Only clear grants and metadata after package bytes and stale consent/history are removed.
                permissions.removeAll(pluginId);
                return repository.remove(pluginId);
            } finally {
                stopper.endTransition(pluginId);
            }
        }
    }
}
