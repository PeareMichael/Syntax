package com.pearemichael.syntax.plugin;

import java.io.IOException;

/** Enforces PMS metadata lifecycle transitions without executing plugin code. */
public final class PluginLifecycle {
    private final PluginRepository repository;

    public PluginLifecycle(PluginRepository repository) {
        if (repository == null) throw new IllegalArgumentException("repository is required");
        this.repository = repository;
    }

    public boolean enable(String id) throws IOException {
        PluginRecord current = repository.get(id);
        if (current == null || current.state != PluginRecord.State.INSTALLED_DISABLED) return false;
        repository.put(current.withState(PluginRecord.State.ENABLED));
        return true;
    }

    public boolean disable(String id) throws IOException {
        PluginRecord current = repository.get(id);
        if (current == null || current.state != PluginRecord.State.ENABLED) return false;
        repository.put(current.withState(PluginRecord.State.INSTALLED_DISABLED));
        return true;
    }

    /** Removes only the PMS record. It never deletes package files or application data. */
    public boolean removeRecord(String id) throws IOException {
        PluginRecord current = repository.get(id);
        if (current == null || current.state == PluginRecord.State.INSTALL_PENDING) return false;
        return repository.remove(id);
    }
}
