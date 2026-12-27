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
}
