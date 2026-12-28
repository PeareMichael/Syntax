package com.pearemichael.syntax.plugin;

import org.junit.Test;
import static org.junit.Assert.*;

public final class PluginRuntimeResourcePolicyTest {
    @Test public void entrypointSizeIsBoundedAndRejectsEmptySources() {
        assertFalse(PluginRuntimeResourcePolicy.isValidEntryLength(0));
        assertFalse(PluginRuntimeResourcePolicy.isValidEntryLength(-1));
        assertTrue(PluginRuntimeResourcePolicy.isValidEntryLength(1));
        assertTrue(PluginRuntimeResourcePolicy.isValidEntryLength(
                PluginRuntimeResourcePolicy.MAX_ENTRY_BYTES));
        assertFalse(PluginRuntimeResourcePolicy.isValidEntryLength(
                PluginRuntimeResourcePolicy.MAX_ENTRY_BYTES + 1));
    }

    @Test public void resourceCeilingsRemainFixedAndHostOwned() {
        assertEquals(32L * 1024L * 1024L, PluginRuntimeResourcePolicy.MAX_HEAP_BYTES);
        assertEquals(32, PluginRuntimeResourcePolicy.MAX_CALLBACK_QUEUE);
        assertEquals(256 * 1024, PluginRuntimeResourcePolicy.MAX_ENTRY_BYTES);
    }

    @Test public void callbackQueueNeverExceedsTheFixedCapacity() {
        assertTrue(PluginRuntimeResourcePolicy.isCallbackQueueWithinLimit(0));
        assertTrue(PluginRuntimeResourcePolicy.isCallbackQueueWithinLimit(
                PluginRuntimeResourcePolicy.MAX_CALLBACK_QUEUE));
        assertFalse(PluginRuntimeResourcePolicy.isCallbackQueueWithinLimit(-1));
        assertFalse(PluginRuntimeResourcePolicy.isCallbackQueueWithinLimit(
                PluginRuntimeResourcePolicy.MAX_CALLBACK_QUEUE + 1));
    }

    @Test public void startupTimeoutPolicyRejectsZeroAndUnboundedWaits() {
        assertFalse(PluginRuntimeResourcePolicy.isValidStartupTimeout(0));
        assertFalse(PluginRuntimeResourcePolicy.isValidStartupTimeout(-1));
        assertTrue(PluginRuntimeResourcePolicy.isValidStartupTimeout(1));
        assertTrue(PluginRuntimeResourcePolicy.isValidStartupTimeout(
                PluginRuntimeResourcePolicy.SANDBOX_CONNECT_TIMEOUT_MS));
        assertFalse(PluginRuntimeResourcePolicy.isValidStartupTimeout(
                PluginRuntimeResourcePolicy.SANDBOX_CONNECT_TIMEOUT_MS + 1));
    }

    @Test public void startupStagesHaveIndependentFiniteDeadlines() {
        assertEquals(15_000L, PluginRuntimeResourcePolicy.SANDBOX_CONNECT_TIMEOUT_MS);
        assertEquals(5_000L, PluginRuntimeResourcePolicy.BOOTSTRAP_TIMEOUT_MS);
        assertEquals(10_000L, PluginRuntimeResourcePolicy.ENTRYPOINT_TIMEOUT_MS);
        assertTrue(PluginRuntimeResourcePolicy.SANDBOX_CONNECT_TIMEOUT_MS
                > PluginRuntimeResourcePolicy.BOOTSTRAP_TIMEOUT_MS);
        assertTrue(PluginRuntimeResourcePolicy.ENTRYPOINT_TIMEOUT_MS
                > PluginRuntimeResourcePolicy.BOOTSTRAP_TIMEOUT_MS);
    }
}
