package com.pearemichael.syntax.plugin;

/**
 * Serializes capability decision changes with plugin lifecycle transitions.
 * All permission-management and lifecycle entry points share this process-wide gate.
 */
public final class PluginPermissionGate {
    static final Object LOCK = new Object();

    public interface ExclusiveOperation {
        void run() throws java.io.IOException;
    }

    /** Runs a cross-component PMS transaction under the same lock as update and permission flows. */
    public static void runExclusive(ExclusiveOperation operation) throws java.io.IOException {
        if (operation == null) throw new IllegalArgumentException("Exclusive operation is required");
        synchronized (LOCK) {
            operation.run();
        }
    }

    private PluginPermissionGate() { }
}
