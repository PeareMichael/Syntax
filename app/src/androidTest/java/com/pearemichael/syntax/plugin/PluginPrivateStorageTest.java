package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RunWith(AndroidJUnit4.class)
public final class PluginPrivateStorageTest {
    private Context context;
    private PluginPrivateStorage storage;
    private String pluginA;
    private String pluginB;

    @Before public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        storage = new PluginPrivateStorage(context);
        String suffix = UUID.randomUUID().toString().replace("-", "");
        pluginA = "test.storagea" + suffix;
        pluginB = "test.storageb" + suffix;
    }

    @After public void tearDown() {
        File root = new File(context.getFilesDir(), "plugin-private-data");
        new File(root, pluginA + ".json").delete();
        new File(root, pluginB + ".json").delete();
        new File(root, pluginA + ".tmp").delete();
        new File(root, pluginB + ".tmp").delete();
    }

    @Test public void valuesAreIsolatedByAuthenticatedPluginNamespace() throws Exception {
        storage.put(pluginA, "shared-key", "alpha");
        storage.put(pluginB, "shared-key", "bravo");

        assertEquals("alpha", storage.get(pluginA, "shared-key").get("value"));
        assertEquals("bravo", storage.get(pluginB, "shared-key").get("value"));
    }

    @Test public void deleteRemovesOnlyTheSelectedPluginValue() throws Exception {
        storage.put(pluginA, "one", "first");
        storage.put(pluginA, "two", "second");

        assertEquals(Boolean.TRUE, storage.delete(pluginA, "one").get("deleted"));
        assertEquals(Boolean.FALSE, storage.get(pluginA, "one").get("found"));
        assertEquals("second", storage.get(pluginA, "two").get("value"));
    }

    @Test public void oversizedValueIsRejectedWithoutReplacingExistingData() throws Exception {
        storage.put(pluginA, "stable", "preserve-me");
        StringBuilder oversized = new StringBuilder();
        for (int i = 0; i < 17 * 1024; i++) oversized.append('x');

        try {
            storage.put(pluginA, "oversized", oversized.toString());
            fail("Oversized plugin value must be rejected");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("quota"));
        }
        assertEquals("preserve-me", storage.get(pluginA, "stable").get("value"));
        assertEquals(Boolean.FALSE, storage.get(pluginA, "oversized").get("found"));
    }

    @Test public void invalidPluginIdentityCannotEscapePrivateStorageRoot() throws Exception {
        try {
            storage.get("../outside", "key");
            fail("Path-like plugin identity must be rejected");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("identity"));
        }
    }
    @Test public void nestedJsonValuesAndNullRoundTripAcrossStorageInstances() throws Exception {
        java.util.Map<String, Object> nested = new java.util.LinkedHashMap<>();
        nested.put("enabled", Boolean.TRUE);
        nested.put("count", 3);
        nested.put("items", java.util.Arrays.asList("one", "two"));

        storage.put(pluginA, "nested", nested);
        storage.put(pluginA, "nullable", null);

        PluginPrivateStorage reopened = new PluginPrivateStorage(context);
        Object restored = reopened.get(pluginA, "nested").get("value");
        assertTrue(restored instanceof java.util.Map);
        java.util.Map<?, ?> restoredMap = (java.util.Map<?, ?>) restored;
        assertEquals(Boolean.TRUE, restoredMap.get("enabled"));
        assertEquals(3, restoredMap.get("count"));
        assertEquals(java.util.Arrays.asList("one", "two"), restoredMap.get("items"));
        assertEquals(Boolean.TRUE, reopened.get(pluginA, "nullable").get("found"));
        assertNull(reopened.get(pluginA, "nullable").get("value"));
    }

    @Test public void staleTemporarySymlinkIsRemovedWithoutFollowingItsTarget() throws Exception {
        File root = new File(context.getFilesDir(), "plugin-private-data");
        assertTrue(root.exists() || root.mkdirs());
        File temporary = new File(root, pluginA + ".tmp");
        File outsideTarget = new File(context.getCacheDir(),
                "plugin-storage-symlink-target-" + UUID.randomUUID());
        byte[] sentinel = "must-remain-unchanged".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        java.nio.file.Files.write(outsideTarget.toPath(), sentinel);
        try {
            java.nio.file.Files.createSymbolicLink(temporary.toPath(), outsideTarget.toPath());
            storage.put(pluginA, "safe", "value");

            assertArrayEquals(sentinel, java.nio.file.Files.readAllBytes(outsideTarget.toPath()));
            assertEquals("value", storage.get(pluginA, "safe").get("value"));
            assertFalse(java.nio.file.Files.isSymbolicLink(temporary.toPath()));
        } finally {
            java.nio.file.Files.deleteIfExists(temporary.toPath());
            java.nio.file.Files.deleteIfExists(outsideTarget.toPath());
        }
    }

    @Test public void keyQuotaRejectsNewKeysButAllowsReplacingExistingValues() throws Exception {
        for (int i = 0; i < 512; i++) {
            storage.put(pluginA, String.format(java.util.Locale.US, "key%03d", i), "v");
        }
        storage.put(pluginA, "key000", "updated");

        try {
            storage.put(pluginA, "key512", "must-not-fit");
            fail("A 513th distinct storage key must be rejected");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("key quota"));
        }

        assertEquals("updated", storage.get(pluginA, "key000").get("value"));
        assertEquals(Boolean.FALSE, storage.get(pluginA, "key512").get("found"));
    }

    @Test public void aggregateStorageQuotaRejectsWriteWithoutLosingExistingValues() throws Exception {
        String value = new String(new char[15 * 1024]).replace('\0', 'x');
        for (int i = 0; i < 17; i++) {
            storage.put(pluginA, String.format(java.util.Locale.US, "bulk%02d", i), value);
        }

        try {
            storage.put(pluginA, "bulk17", value);
            fail("Aggregate storage quota must reject an oversized resulting file");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("quota"));
        }

        assertEquals(value, storage.get(pluginA, "bulk00").get("value"));
        assertEquals(Boolean.FALSE, storage.get(pluginA, "bulk17").get("found"));
    }

}
