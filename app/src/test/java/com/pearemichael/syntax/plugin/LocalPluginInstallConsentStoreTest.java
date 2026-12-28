package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class LocalPluginInstallConsentStoreTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private static final String ID = "com.example.plugin";
    private static final String PUBLISHER = "org.example.publisher";
    private static final String VERSION = "1.0.0";
    private static final String DIGEST = repeat('a', 64);

    @Test public void consentPersistsOnlyForExactPackageDigestAndCanBeRevoked() throws Exception {
        File directory = temporary.newFolder("consents");
        LocalPluginInstallConsentStore store = new LocalPluginInstallConsentStore(directory);
        store.recordExplicitConsent(ID, PUBLISHER, VERSION, DIGEST, 1234L);

        LocalPluginInstallConsentStore reopened = new LocalPluginInstallConsentStore(directory);
        assertTrue(reopened.hasConsent(ID, PUBLISHER, VERSION, DIGEST));
        assertFalse(reopened.hasConsent(ID, PUBLISHER, VERSION, repeat('b', 64)));
        assertTrue(reopened.revoke(ID, PUBLISHER, VERSION, DIGEST));
        assertFalse(reopened.hasConsent(ID, PUBLISHER, VERSION, DIGEST));
    }

    @Test public void corruptConsentStoreFailsClosedWithoutBeingOverwritten() throws Exception {
        File directory = temporary.newFolder("corrupt-consents");
        File file = new File(directory, "syntax_plugin_install_consents.json");
        byte[] corrupt = "{not-json".getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), corrupt);
        LocalPluginInstallConsentStore store = new LocalPluginInstallConsentStore(directory);
        try {
            store.recordExplicitConsent(ID, PUBLISHER, VERSION, DIGEST, 1234L);
            fail("Expected corrupt store rejection");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("invalid"));
        }
        assertArrayEquals(corrupt, Files.readAllBytes(file.toPath()));
    }

    @Test public void consentStoreRejectsSymbolicLinkDataFileWithoutTouchingTarget() throws Exception {
        File directory = temporary.newFolder("linked-consent-data");
        File target = temporary.newFile("consent-data-target");
        byte[] sentinel = "preserve-consent-data-target".getBytes(StandardCharsets.UTF_8);
        Files.write(target.toPath(), sentinel);
        File dataFile = new File(directory, "syntax_plugin_install_consents.json");
        try {
            Files.createSymbolicLink(dataFile.toPath(), target.toPath());
        } catch (UnsupportedOperationException | java.io.IOException | SecurityException unavailable) {
            org.junit.Assume.assumeNoException("Symbolic links unavailable in this test environment", unavailable);
        }

        try {
            new LocalPluginInstallConsentStore(directory).hasConsent(ID, PUBLISHER, VERSION, DIGEST);
            fail("Linked consent data file must fail closed");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("invalid"));
        }
        assertTrue(Files.isSymbolicLink(dataFile.toPath()));
        assertArrayEquals(sentinel, Files.readAllBytes(target.toPath()));
    }

    @Test public void oversizedConsentDataFileFailsClosedBeforeParsing() throws Exception {
        File directory = temporary.newFolder("oversized-consent-data");
        File dataFile = new File(directory, "syntax_plugin_install_consents.json");
        byte[] oversized = new byte[256 * 1024 + 1];
        Files.write(dataFile.toPath(), oversized);
        try {
            new LocalPluginInstallConsentStore(directory).hasConsent(ID, PUBLISHER, VERSION, DIGEST);
            fail("Oversized consent store must fail closed");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("invalid")
                    || expected.getMessage().contains("size limit"));
        }
        assertEquals(256 * 1024 + 1, dataFile.length());
    }

    @Test public void consentStoreRejectsSymbolicLinkLockWithoutTouchingTarget() throws Exception {
        File directory = temporary.newFolder("linked-consent-lock");
        File target = temporary.newFile("consent-lock-target");
        byte[] sentinel = "preserve-lock-target".getBytes(StandardCharsets.UTF_8);
        Files.write(target.toPath(), sentinel);
        File lock = new File(directory, ".syntax-plugin-consent.lock");
        try {
            Files.createSymbolicLink(lock.toPath(), target.toPath());
        } catch (UnsupportedOperationException | java.io.IOException | SecurityException unavailable) {
            org.junit.Assume.assumeNoException("Symbolic links unavailable in this test environment", unavailable);
        }

        try {
            new LocalPluginInstallConsentStore(directory).recordExplicitConsent(
                    ID, PUBLISHER, VERSION, DIGEST, 1234L);
            fail("Expected linked consent lock rejection");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().toLowerCase(java.util.Locale.ROOT).contains("lock")
                    || expected.getMessage().toLowerCase(java.util.Locale.ROOT).contains("symbolic"));
        }
        assertArrayEquals(sentinel, Files.readAllBytes(target.toPath()));
    }

    @Test public void consentStoreReclaimsAbandonedTemporaryFileUnderLock() throws Exception {
        File directory = temporary.newFolder("abandoned-consent-temp");
        File abandoned = new File(directory, "syntax_plugin_install_consents.json-crash.tmp");
        byte[] partial = "partial-consent-json".getBytes(StandardCharsets.UTF_8);
        Files.write(abandoned.toPath(), partial);

        LocalPluginInstallConsentStore store = new LocalPluginInstallConsentStore(directory);
        store.recordExplicitConsent(ID, PUBLISHER, VERSION, DIGEST, 1234L);

        assertFalse("A temp file left by process death must be reclaimed under the consent lock",
                abandoned.exists());
        assertTrue(store.hasConsent(ID, PUBLISHER, VERSION, DIGEST));
    }

    @Test public void consentTempRecoveryFailsClosedBeforeScanningOversizedDirectory() throws Exception {
        File directory = temporary.newFolder("oversized-consent-recovery");
        for (int i = 0; i < 1024; i++) {
            assertTrue(new File(directory, "unrelated-" + i).createNewFile());
        }
        File abandoned = new File(directory, "syntax_plugin_install_consents.json-crash.tmp");
        Files.write(abandoned.toPath(), "partial".getBytes(StandardCharsets.UTF_8));

        try {
            new LocalPluginInstallConsentStore(directory).hasConsent(ID, PUBLISHER, VERSION, DIGEST);
            fail("Expected bounded consent recovery to reject an oversized directory");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("directory entry limit"));
        }
        assertTrue("Oversized recovery must not delete an abandoned temp before failing closed",
                abandoned.isFile());
    }

    @Test public void consentStoreRejectsLinkedTemporaryFileWithoutTouchingTarget() throws Exception {
        File directory = temporary.newFolder("linked-consent-temp");
        File target = temporary.newFile("consent-temp-target");
        byte[] sentinel = "preserve-consent-temp-target".getBytes(StandardCharsets.UTF_8);
        Files.write(target.toPath(), sentinel);
        File linked = new File(directory, "syntax_plugin_install_consents.json-attacker.tmp");
        try {
            Files.createSymbolicLink(linked.toPath(), target.toPath());
        } catch (UnsupportedOperationException | java.io.IOException | SecurityException unavailable) {
            org.junit.Assume.assumeNoException("Symbolic links unavailable in this test environment", unavailable);
        }

        try {
            new LocalPluginInstallConsentStore(directory).hasConsent(ID, PUBLISHER, VERSION, DIGEST);
            fail("Linked consent recovery entry must fail closed");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("recovery entry"));
        }
        assertTrue(Files.isSymbolicLink(linked.toPath()));
        assertArrayEquals(sentinel, Files.readAllBytes(target.toPath()));
    }

    @Test public void duplicateExactPackageConsentRecordsFailClosedWithoutMutation() throws Exception {
        File directory = temporary.newFolder("duplicate-consent-records");
        File file = new File(directory, "syntax_plugin_install_consents.json");
        org.json.JSONObject entry = new org.json.JSONObject();
        entry.put("pluginId", ID);
        entry.put("publisherId", PUBLISHER);
        entry.put("version", VERSION);
        entry.put("sha256", DIGEST);
        entry.put("decidedAt", 1234L);
        org.json.JSONArray duplicate = new org.json.JSONArray().put(entry).put(new org.json.JSONObject(entry.toString()));
        byte[] original = duplicate.toString().getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), original);

        try {
            new LocalPluginInstallConsentStore(directory).hasConsent(ID, PUBLISHER, VERSION, DIGEST);
            fail("Duplicate exact-package consent entries must not be accepted");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("Duplicate"));
        }
        assertArrayEquals("Fail-closed reads must not rewrite ambiguous consent evidence",
                original, Files.readAllBytes(file.toPath()));
    }

    @Test public void invalidIdentityCannotBeRecorded() throws Exception {
        LocalPluginInstallConsentStore store =
                new LocalPluginInstallConsentStore(temporary.newFolder("invalid-consents"));
        try {
            store.recordExplicitConsent("../plugin", PUBLISHER, VERSION, DIGEST, 1234L);
            fail("Expected invalid identity rejection");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("identity"));
        }
    }

    private static String repeat(char value, int count) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) result.append(value);
        return result.toString();
    }
    @Test public void revokeAllForPluginClearsEveryVersionAndPreservesOtherPlugins() throws Exception {
        File directory = temporary.newFolder("revoke-all-consents");
        LocalPluginInstallConsentStore store = new LocalPluginInstallConsentStore(directory);
        String oldDigest = repeat('a', 64);
        String newDigest = repeat('b', 64);
        String otherDigest = repeat('c', 64);
        store.recordExplicitConsent(ID, PUBLISHER, "1.0.0", oldDigest, 1234L);
        store.recordExplicitConsent(ID, PUBLISHER, "1.1.0", newDigest, 1235L);
        store.recordExplicitConsent("com.other.plugin", "org.other.publisher",
                "1.0.0", otherDigest, 1236L);

        assertEquals(2, store.revokeAllForPlugin(ID));
        assertFalse(store.hasConsent(ID, PUBLISHER, "1.0.0", oldDigest));
        assertFalse(store.hasConsent(ID, PUBLISHER, "1.1.0", newDigest));
        assertTrue(store.hasConsent("com.other.plugin", "org.other.publisher",
                "1.0.0", otherDigest));
        assertEquals(0, store.revokeAllForPlugin(ID));
    }

}
