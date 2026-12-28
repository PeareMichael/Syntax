package com.pearemichael.syntax.plugin;

import java.io.IOException;

/** Coordinates PMS metadata state with a PMS-owned package adapter. */
public final class PluginInstallCoordinator {
    public static final class Outcome {
        public final PluginInstallAdapter.Status status;
        public final String requestId;
        public final String errorCode;
        private Outcome(PluginInstallAdapter.Result result) {
            status = result.status;
            requestId = result.requestId;
            errorCode = result.errorCode;
        }
    }

    private final PluginRepository repository;
    private final PluginInstallAdapter adapter;

    public PluginInstallCoordinator(PluginRepository repository, PluginInstallAdapter adapter) {
        if (repository == null || adapter == null) throw new IllegalArgumentException("dependencies are required");
        this.repository = repository;
        this.adapter = adapter;
    }

    public Outcome install(PluginPackageDescriptor descriptor) throws IOException {
        if (descriptor == null) throw new IllegalArgumentException("descriptor is required");
        PluginRecord current = repository.get(descriptor.pluginId);
        PluginPackageValidator.Result validation = PluginPackageValidator.validate(descriptor, current);
        if (!validation.valid) {
            return new Outcome(new PluginInstallAdapter.Result(
                PluginInstallAdapter.Status.FAILED, "", validation.reason));
        }
        if (current.state != PluginRecord.State.AVAILABLE
                && current.state != PluginRecord.State.INSTALL_FAILED) {
            return new Outcome(new PluginInstallAdapter.Result(
                PluginInstallAdapter.Status.FAILED, "", "invalid-lifecycle-state"));
        }

        repository.put(current.withState(PluginRecord.State.INSTALL_PENDING));
        PluginInstallAdapter.Result result;
        try {
            result = adapter.install(descriptor);
            if (result == null) throw new IllegalStateException("Adapter returned no result");
        } catch (RuntimeException failure) {
            result = new PluginInstallAdapter.Result(
                PluginInstallAdapter.Status.FAILED, "", "adapter-error");
        }
        applyResult(descriptor.pluginId, result.status);
        return new Outcome(result);
    }

    public boolean cancel(String pluginId, String requestId) throws IOException {
        PluginRecord current = repository.get(pluginId);
        if (current == null || current.state != PluginRecord.State.INSTALL_PENDING
                || requestId == null || requestId.isEmpty()) return false;
        if (!adapter.cancel(requestId)) return false;
        repository.put(current.withState(PluginRecord.State.AVAILABLE));
        return true;
    }

    private void applyResult(String pluginId, PluginInstallAdapter.Status status) throws IOException {
        PluginRecord current = repository.get(pluginId);
        if (current == null || current.state != PluginRecord.State.INSTALL_PENDING) return;
        if (status == PluginInstallAdapter.Status.SUCCEEDED) {
            repository.put(current.withState(PluginRecord.State.INSTALLED_DISABLED));
        } else if (status == PluginInstallAdapter.Status.FAILED) {
            repository.put(current.withState(PluginRecord.State.INSTALL_FAILED));
        } else if (status == PluginInstallAdapter.Status.CANCELLED) {
            repository.put(current.withState(PluginRecord.State.AVAILABLE));
        }
    }
}
