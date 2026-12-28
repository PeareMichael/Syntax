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
    private final PluginRuntimeLifecycleController.RuntimeStopper stopper;

    public PluginPackageUninstallCoordinator(File privateInstalledDirectory,
            PluginRepository repository, PluginPermissionStore permissions,
            PluginRuntimeLifecycleController.RuntimeStopper stopper) {
        if (privateInstalledDirectory == null || repository == null
                || permissions == null || stopper == null) {
            throw new IllegalArgumentException("Uninstall stores and runtime stopper are required");
        }
        this.repository = repository;
        this.permissions = permissions;
        this.packages = new PluginPackageInstallStore(privateInstalledDirectory);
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

                PluginPackageDescriptor installed = packages.findInstalledDescriptor(current);
                if (installed != null && !packages.removeInstalled(current, installed)) {
                    throw new IOException("Digest-bound installed package removal could not be confirmed");
                }

                // Only clear grants and metadata after package bytes have been safely removed.
                permissions.removeAll(pluginId);
                return repository.remove(pluginId);
            } finally {
                stopper.endTransition(pluginId);
            }
        }
    }
}
