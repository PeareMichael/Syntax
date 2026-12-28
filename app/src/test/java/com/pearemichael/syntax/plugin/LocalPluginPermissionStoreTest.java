package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class LocalPluginPermissionStoreTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private static final String ID = "com.example.plugin";
    private static final String CAPABILITY = "storage.private";

    @Test public void decisionsPersistAcrossStoreInstancesAndCanBeRemoved() throws Exception {
        File directory = temporary.newFolder("permissions");
        LocalPluginPermissionStore store = new LocalPluginPermissionStore(directory);
        store.put(new PluginPermissionStore.Decision(ID, CAPABILITY, true, 1234L));

        LocalPluginPermissionStore reopened = new LocalPluginPermissionStore(directory);
        PluginPermissionStore.Decision decision = reopened.get(ID, CAPABILITY);
        assertNotNull(decision);
        assertTrue(decision.granted);
        assertEquals(1234L, decision.decidedAt);
        assertEquals(1, reopened.list(ID).size());
        assertTrue(reopened.remove(ID, CAPABILITY));
        assertNull(reopened.get(ID, CAPABILITY));
    }

    @Test public void removeAllRevokesEveryStoredDecisionForPlugin() throws Exception {
        File directory = temporary.newFolder("remove-all");
        LocalPluginPermissionStore store = new LocalPluginPermissionStore(directory);
        store.put(new PluginPermissionStore.Decision(ID, CAPABILITY, true, 1234L));
        store.put(new PluginPermissionStore.Decision(ID, "ui.panel.present", false, 1235L));
        store.put(new PluginPermissionStore.Decision("com.example.other", CAPABILITY, true, 1236L));

        assertTrue(store.removeAll(ID));
        assertTrue(store.list(ID).isEmpty());
        assertNotNull(store.get("com.example.other", CAPABILITY));
    }

    @Test public void symbolicLinkDataFileFailsClosedWithoutTouchingTarget() throws Exception {
        File directory = temporary.newFolder("linked-data");
        File target = temporary.newFile("permission-target");
        byte[] sentinel = "preserve-permission-target".getBytes(StandardCharsets.UTF_8);
        Files.write(target.toPath(), sentinel);
        File dataFile = new File(directory, "syntax_plugin_permissions.json");
        createLinkOrSkip(dataFile, target);

        try {
            new LocalPluginPermissionStore(directory).get(ID, CAPABILITY);
            fail("Linked permission data file must fail closed");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().toLowerCase(java.util.Locale.ROOT).contains("invalid"));
        }
        assertTrue(Files.isSymbolicLink(dataFile.toPath()));
        assertArrayEquals(sentinel, Files.readAllBytes(target.toPath()));
    }

    @Test public void symbolicLinkLockFailsClosedWithoutTouchingTarget() throws Exception {
        File directory = temporary.newFolder("linked-lock");
        File target = temporary.newFile("permission-lock-target");
        byte[] sentinel = "preserve-lock-target".getBytes(StandardCharsets.UTF_8);
        Files.write(target.toPath(), sentinel);
        File lock = new File(directory, ".syntax-plugin-permissions.lock");
        createLinkOrSkip(lock, target);

        try {
            new LocalPluginPermissionStore(directory).get(ID, CAPABILITY);
            fail("Linked permission lock must fail closed");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().toLowerCase(java.util.Locale.ROOT).contains("link"));
        }
        assertArrayEquals(sentinel, Files.readAllBytes(target.toPath()));
    }

    @Test public void linkedAbandonedTemporaryEntryFailsClosedWithoutTouchingTarget() throws Exception {
        File directory = temporary.newFolder("linked-temp");
        File target = temporary.newFile("permission-temp-target");
        byte[] sentinel = "preserve-temp-target".getBytes(StandardCharsets.UTF_8);
        Files.write(target.toPath(), sentinel);
        File linked = new File(directory, "syntax_plugin_permissions.json-attacker.tmp");
        createLinkOrSkip(linked, target);

        try {
            new LocalPluginPermissionStore(directory).get(ID, CAPABILITY);
            fail("Linked recovery temp must fail closed");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("recovery entry"));
        }
        assertTrue(Files.isSymbolicLink(linked.toPath()));
        assertArrayEquals(sentinel, Files.readAllBytes(target.toPath()));
    }

    @Test public void abandonedRegularTemporaryEntryIsReclaimedUnderLock() throws Exception {
        File directory = temporary.newFolder("abandoned-temp");
        File abandoned = new File(directory, "syntax_plugin_permissions.json-crash.tmp");
        Files.write(abandoned.toPath(), "partial".getBytes(StandardCharsets.UTF_8));

        LocalPluginPermissionStore store = new LocalPluginPermissionStore(directory);
        store.put(new PluginPermissionStore.Decision(ID, CAPABILITY, true, 1234L));

        assertFalse(abandoned.exists());
        assertTrue(store.get(ID, CAPABILITY).granted);
    }

    @Test public void corruptAndOversizedStoresFailClosedWithoutOverwrite() throws Exception {
        File directory = temporary.newFolder("corrupt-store");
        File dataFile = new File(directory, "syntax_plugin_permissions.json");
        byte[] corrupt = "{broken".getBytes(StandardCharsets.UTF_8);
        Files.write(dataFile.toPath(), corrupt);
        LocalPluginPermissionStore store = new LocalPluginPermissionStore(directory);
        try {
            store.put(new PluginPermissionStore.Decision(ID, CAPABILITY, true, 1234L));
            fail("Corrupt permission store must fail closed");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("invalid"));
        }
        assertArrayEquals(corrupt, Files.readAllBytes(dataFile.toPath()));

        byte[] oversized = new byte[1024 * 1024 + 1];
        Files.write(dataFile.toPath(), oversized);
        try {
            store.get(ID, CAPABILITY);
            fail("Oversized permission store must fail closed");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("size limit"));
        }
    }

    private static void createLinkOrSkip(File link, File target) throws IOException {
        try {
            Files.createSymbolicLink(link.toPath(), target.toPath());
        } catch (UnsupportedOperationException | IOException | SecurityException unavailable) {
            org.junit.Assume.assumeNoException("Symbolic links unavailable in this test environment", unavailable);
        }
    }
}
