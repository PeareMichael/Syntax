package com.pearemichael.syntax.plugin;

/**
 * Central resource ceilings for untrusted plugin execution.
 * These limits are intentionally fixed by the host and cannot be raised by plugin metadata.
 */
public final class PluginRuntimeResourcePolicy {
    public static final long MAX_HEAP_BYTES = 32L * 1024L * 1024L;
    public static final int MAX_ENTRY_BYTES = 256 * 1024;
    public static final int MAX_CALLBACK_QUEUE = 32;
    public static final long SANDBOX_CONNECT_TIMEOUT_MS = 15_000L;
    public static final long BOOTSTRAP_TIMEOUT_MS = 5_000L;
    public static final long ENTRYPOINT_TIMEOUT_MS = 10_000L;

    private PluginRuntimeResourcePolicy() {}

    public static boolean isValidEntryLength(int byteLength) {
        return byteLength > 0 && byteLength <= MAX_ENTRY_BYTES;
    }

    public static boolean isCallbackQueueWithinLimit(int queuedCallbacks) {
        return queuedCallbacks >= 0 && queuedCallbacks <= MAX_CALLBACK_QUEUE;
    }

    public static boolean isValidStartupTimeout(long timeoutMs) {
        return timeoutMs > 0 && timeoutMs <= SANDBOX_CONNECT_TIMEOUT_MS;
    }
}
