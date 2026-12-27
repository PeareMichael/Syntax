package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import static org.junit.Assert.*;

public final class PluginRuntimeFeatureGateTest {
    @Test public void acceptsOnlyCompleteRequiredFeatureSet() {
        assertTrue(PluginRuntimeFeatureGate.supportsAll(new HashSet<>(Arrays.asList(
                PluginRuntimeFeatureGate.HEAP,PluginRuntimeFeatureGate.TERMINATION,
                PluginRuntimeFeatureGate.MESSAGE_PORTS,PluginRuntimeFeatureGate.PROMISE_RETURN))));
    }
    @Test public void rejectsMissingMemoryLimitFeature() {
        assertFalse(PluginRuntimeFeatureGate.supportsAll(new HashSet<>(Arrays.asList(
                PluginRuntimeFeatureGate.TERMINATION,PluginRuntimeFeatureGate.MESSAGE_PORTS,
                PluginRuntimeFeatureGate.PROMISE_RETURN))));
    }
    @Test public void rejectsMissingTerminationFeature() {
        assertFalse(PluginRuntimeFeatureGate.supportsAll(new HashSet<>(Arrays.asList(
                PluginRuntimeFeatureGate.HEAP,PluginRuntimeFeatureGate.MESSAGE_PORTS,
                PluginRuntimeFeatureGate.PROMISE_RETURN))));
    }
    @Test public void rejectsMissingMessagePortFeature() {
        assertFalse(PluginRuntimeFeatureGate.supportsAll(new HashSet<>(Arrays.asList(
                PluginRuntimeFeatureGate.HEAP,PluginRuntimeFeatureGate.TERMINATION,
                PluginRuntimeFeatureGate.PROMISE_RETURN))));
    }
    @Test public void rejectsMissingPromiseCompletionFeature() {
        assertFalse(PluginRuntimeFeatureGate.supportsAll(new HashSet<>(Arrays.asList(
                PluginRuntimeFeatureGate.HEAP,PluginRuntimeFeatureGate.TERMINATION,
                PluginRuntimeFeatureGate.MESSAGE_PORTS))));
    }
    @Test public void rejectsNullAndEmptyFeatureSets() {
        assertFalse(PluginRuntimeFeatureGate.supportsAll(null));
        assertFalse(PluginRuntimeFeatureGate.supportsAll(Collections.emptySet()));
    }
}
