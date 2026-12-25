package com.pearemichael.syntax.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class LocalPluginPermissionStoreTest {
    private File directory;
    private LocalPluginPermissionStore store;

    @Before public void setUp() throws Exception {
        directory = Files.createTempDirectory("syntax-pms-permissions").toFile();
        store = new LocalPluginPermissionStore(directory);
    }

    @After public void tearDown() throws Exception {
        File[] children = directory.listFiles();
        if (children != null) for (File child : children) Files.deleteIfExists(child.toPath());
        Files.deleteIfExists(directory.toPath());
    }

    private static PluginPermissionStore.Decision decision(
            String pluginId, String capability, boolean granted, long timestamp) {
        return new PluginPermissionStore.Decision(pluginId, capability, granted, timestamp);
    }

    @Test public void persistsDecisionsAcrossStoreInstances() throws Exception {
        store.put(decision("example.reader", "tabs.read", true, 123456789L));

        PluginPermissionStore.Decision restored =
            new LocalPluginPermissionStore(directory).get("example.reader", "tabs.read");

        assertNotNull(restored);
        assertTrue(restored.granted);
        assertEquals(123456789L, restored.decidedAt);
    }

    @Test public void replacingDecisionKeepsOneEntryAndUpdatesTimestampAndGrant() throws Exception {
        store.put(decision("example.reader", "tabs.read", true, 100L));
        store.put(decision("example.reader", "tabs.read", false, 200L));

        List<PluginPermissionStore.Decision> decisions = store.list("example.reader");
        assertEquals(1, decisions.size());
        assertFalse(decisions.get(0).granted);
        assertEquals(200L, decisions.get(0).decidedAt);
    }

    @Test public void removeAndRemoveAllAreScopedToTheRequestedPlugin() throws Exception {
        store.put(decision("example.reader", "tabs.read", true, 100L));
        store.put(decision("example.reader", "history.read", true, 101L));
        store.put(decision("example.notes", "tabs.read", true, 102L));

        assertTrue(store.remove("example.reader", "tabs.read"));
        assertFalse(store.remove("example.reader", "tabs.read"));
        assertTrue(store.removeAll("example.reader"));
        assertFalse(store.removeAll("example.reader"));
        assertNull(store.get("example.reader", "history.read"));
        assertNotNull(store.get("example.notes", "tabs.read"));
    }

    @Test public void rejectsInvalidPermissionKeysAndDecisionValues() {
        assertThrows(IllegalArgumentException.class, () -> store.get("../escape", "tabs.read"));
        assertThrows(IllegalArgumentException.class, () -> store.list("Bad ID"));
        assertThrows(IllegalArgumentException.class, () -> store.remove("example.reader", "../escape"));
        assertThrows(IllegalArgumentException.class, () -> store.put(null));
        assertThrows(IllegalArgumentException.class,
            () -> store.put(decision("example.reader", "tabs.read", true, 0L)));
    }

    @Test public void corruptAndDuplicateEntriesFailClosed() throws Exception {
        File file = new File(directory, "syntax_plugin_permissions.json");
        Files.write(file.toPath(), "{not-json".getBytes(StandardCharsets.UTF_8));
        assertThrows(IOException.class, () -> store.list("example.reader"));

        String duplicate = "["
            + "{\"pluginId\":\"example.reader\",\"capability\":\"tabs.read\",\"granted\":true,\"decidedAt\":1},"
            + "{\"pluginId\":\"example.reader\",\"capability\":\"tabs.read\",\"granted\":false,\"decidedAt\":2}"
            + "]";
        Files.write(file.toPath(), duplicate.getBytes(StandardCharsets.UTF_8));
        assertThrows(IOException.class, () -> store.get("example.reader", "tabs.read"));
    }

    @Test public void rejectsUnsupportedFieldsAndNonIntegerTimestamps() throws Exception {
        File file = new File(directory, "syntax_plugin_permissions.json");
        String valid = "{\\"pluginId\\":\\"example.reader\\","
            + "\\"capability\\":\\"tabs.read\\",\\"granted\\":true,\\"decidedAt\\":1";
        String[] invalidEntries = {
            valid + ",\\"unexpected\\":\\"value\\"}",
            valid.replace("\\"decidedAt\\":1", "\\"decidedAt\\":\\"1\\"}") ,
            valid.replace("\\"decidedAt\\":1", "\\"decidedAt\\":1.5}"),
            valid.replace("\\"decidedAt\\":1", "\\"decidedAt\\":0}"),
            valid.replace("\\"decidedAt\\":1", "\\"decidedAt\\":-1}"),
            valid.replace("\\"decidedAt\\":1", "\\"decidedAt\\":9223372036854775808}")
        };
        for (String entry : invalidEntries) {
            Files.write(file.toPath(), ("[" + entry + "]").getBytes(StandardCharsets.UTF_8));
            assertThrows(IOException.class, () -> store.list("example.reader"));
        }
    }

    @Test public void returnedDecisionListIsImmutable() throws Exception {
        store.put(decision("example.reader", "tabs.read", true, 100L));
        List<PluginPermissionStore.Decision> decisions = store.list("example.reader");

        assertEquals(1, decisions.size());
        assertThrows(UnsupportedOperationException.class, decisions::clear);
        assertEquals(1, store.list("example.reader").size());
    }
}
