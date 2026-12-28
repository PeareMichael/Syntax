package com.pearemichael.syntax.plugin;

import java.util.Set;

/** Pure fail-closed gate for runtime features required by the host contract. */
public final class PluginRuntimeFeatureGate {
    public static final String HEAP = "JS_FEATURE_ISOLATE_MAX_HEAP_SIZE";
    public static final String TERMINATION = "JS_FEATURE_ISOLATE_TERMINATION";
    public static final String MESSAGE_PORTS = "JS_FEATURE_MESSAGE_PORTS";
    public static final String PROMISE_RETURN = "JS_FEATURE_PROMISE_RETURN";
    private PluginRuntimeFeatureGate() {}
    public static boolean supportsAll(Set<String> supported) {
        return supported != null && supported.contains(HEAP)
                && supported.contains(TERMINATION)
                && supported.contains(MESSAGE_PORTS)
                && supported.contains(PROMISE_RETURN);
    }
}
