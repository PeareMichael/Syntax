package com.pearemichael.syntax.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.Test;

public final class PluginPackageValidatorTest {
    private static final String DIGEST =
        "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    private static PluginRecord record() {
        return new PluginRecord("example.reader", "com.example.reader", "Reader",
            "1.2.3", "Test plugin", "syntax>=0.2",
            Collections.singletonList("tabs.read"), PluginRecord.State.AVAILABLE);
    }

    private static PluginPackageDescriptor descriptor(
            String pluginId, String packageName, String version) {
        return new PluginPackageDescriptor(pluginId, packageName, version, DIGEST, 1024L);
    }

    @Test public void acceptsDescriptorMatchingDeclaredPluginRecord() {
        PluginPackageValidator.Result result = PluginPackageValidator.validate(
            descriptor("example.reader", "com.example.reader", "1.2.3"), record());

        assertTrue(result.valid);
        assertEquals("descriptor-consistent", result.reason);
    }

    @Test public void rejectsMissingDescriptor() {
        PluginPackageValidator.Result result =
            PluginPackageValidator.validate(null, record());

        assertFalse(result.valid);
        assertEquals("missing-metadata", result.reason);
    }

    @Test public void rejectsMissingPluginRecord() {
        PluginPackageValidator.Result result = PluginPackageValidator.validate(
            descriptor("example.reader", "com.example.reader", "1.2.3"), null);

        assertFalse(result.valid);
        assertEquals("missing-metadata", result.reason);
    }

    @Test public void rejectsPluginIdMismatch() {
        PluginPackageValidator.Result result = PluginPackageValidator.validate(
            descriptor("example.other", "com.example.reader", "1.2.3"), record());

        assertFalse(result.valid);
        assertEquals("plugin-id-mismatch", result.reason);
    }

    @Test public void rejectsPackageNameMismatch() {
        PluginPackageValidator.Result result = PluginPackageValidator.validate(
            descriptor("example.reader", "com.example.other", "1.2.3"), record());

        assertFalse(result.valid);
        assertEquals("package-name-mismatch", result.reason);
    }

    @Test public void rejectsVersionMismatch() {
        PluginPackageValidator.Result result = PluginPackageValidator.validate(
            descriptor("example.reader", "com.example.reader", "1.2.4"), record());

        assertFalse(result.valid);
        assertEquals("version-mismatch", result.reason);
    }
}
