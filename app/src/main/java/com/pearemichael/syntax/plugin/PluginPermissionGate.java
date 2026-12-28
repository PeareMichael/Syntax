package com.pearemichael.syntax.plugin;

/**
 * Serializes capability decision changes with plugin lifecycle transitions.
 * All permission-management and lifecycle entry points share this process-wide gate.
 */
final class PluginPermissionGate {
    static final Object LOCK = new Object();

    private PluginPermissionGate() { }
}
