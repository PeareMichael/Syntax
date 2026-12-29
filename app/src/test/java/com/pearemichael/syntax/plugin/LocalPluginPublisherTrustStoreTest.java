package com.pearemichael.syntax.plugin;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

import static org.junit.Assert.*;

public final class LocalPluginPublisherTrustStoreTest {
    private static final String PUBLISHER = "com.example.publisher";
    private static final String KEY_ID = "release-2026";

    @Test public void missingTrustStoreDeniesUnknownPublisherByDefault() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        try {
            LocalPluginPublisherTrustStore store = new LocalPluginPublisherTrustStore(directory);
            assertNull(store.findTrustedKey(PUBLISHER, KEY_ID));
        } finally {
            deleteTree(directory);
        }
    }

    @Test public void corruptTrustStoreFailsClosedInsteadOfReturningTrustedKey() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        try {
            Files.write(new File(directory, "syntax_publisher_trust.json").toPath(),
                    "{ definitely-not-json".getBytes(StandardCharsets.UTF_8));
            LocalPluginPublisherTrustStore store = new LocalPluginPublisherTrustStore(directory);
            try {
                store.findTrustedKey(PUBLISHER, KEY_ID);
                fail("Corrupt trust data must not be treated as an empty or trusted store");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("invalid"));
            }
        } finally {
            deleteTree(directory);
        }
    }

    @Test public void symbolicLinkTrustStoreFailsClosed() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        File external = File.createTempFile("syntax-publisher-trust-target-", ".json");
        try {
            Files.write(external.toPath(), "[]".getBytes(StandardCharsets.UTF_8));
            Files.createSymbolicLink(new File(directory, "syntax_publisher_trust.json").toPath(),
                    external.toPath());
            try {
                new LocalPluginPublisherTrustStore(directory).findTrustedKey(PUBLISHER, KEY_ID);
                fail("A symbolic-link trust store must never be followed");
            } catch (IOException expected) {
                // Expected: host trust data must be a regular app-private file.
            }
        } finally {
            deleteTree(directory);
            if (external.exists() && !external.delete()) throw new IOException("Could not delete target fixture");
        }
    }

    @Test public void symbolicLinkTemporaryFileCannotRedirectTrustStoreWrite() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        File external = File.createTempFile("syntax-publisher-trust-target-", ".json");
        try {
            byte[] sentinel = "leave-this-file-untouched".getBytes(StandardCharsets.UTF_8);
            Files.write(external.toPath(), sentinel);
            Files.createSymbolicLink(new File(directory, "syntax_publisher_trust.json.tmp").toPath(),
                    external.toPath());

            KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
            KeyPair pair = generator.generateKeyPair();
            try {
                new LocalPluginPublisherTrustStore(directory).recordExplicitEnrollment(
                        PUBLISHER, KEY_ID, pair.getPublic().getEncoded(), true);
                fail("A pre-existing temporary symlink must block trust-store writes");
            } catch (IOException expected) {
                // Expected: CREATE_NEW refuses to follow or replace an existing temporary link.
            }
            assertArrayEquals(sentinel, Files.readAllBytes(external.toPath()));
            assertFalse(new File(directory, "syntax_publisher_trust.json").exists());
        } finally {
            deleteTree(directory);
            if (external.exists() && !external.delete()) throw new IOException("Could not delete target fixture");
        }
    }

    @Test public void nonRegularTemporaryPathFailsClosedWithoutWritingTrust() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        try {
            File temporary = new File(directory, "syntax_publisher_trust.json.tmp");
            assertTrue(temporary.mkdir());
            KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
            KeyPair pair = generator.generateKeyPair();
            try {
                new LocalPluginPublisherTrustStore(directory).recordExplicitEnrollment(
                        PUBLISHER, KEY_ID, pair.getPublic().getEncoded(), true);
                fail("A directory at the temporary-file path must be rejected");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("temporary file type"));
            }
            assertTrue("Unexpected directory must be preserved for inspection", temporary.isDirectory());
            assertFalse(new File(directory, "syntax_publisher_trust.json").exists());
        } finally {
            deleteTree(directory);
        }
    }

    @Test public void orphanedRegularTemporaryFileIsRecoveredBeforeNextTrustWrite() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        try {
            File temporary = new File(directory, "syntax_publisher_trust.json.tmp");
            Files.write(temporary.toPath(),
                    "{ interrupted partial write".getBytes(StandardCharsets.UTF_8));

            KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
            KeyPair pair = generator.generateKeyPair();
            LocalPluginPublisherTrustStore store = new LocalPluginPublisherTrustStore(directory);
            store.recordExplicitEnrollment(PUBLISHER, KEY_ID, pair.getPublic().getEncoded(), true);

            assertFalse("Interrupted regular temp file should be reclaimed", temporary.exists());
            assertNotNull("Trust enrollment should succeed after recovery",
                    store.findTrustedKey(PUBLISHER, KEY_ID));
        } finally {
            deleteTree(directory);
        }
    }

    @Test public void malformedUtf8TrustStoreFailsClosed() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        try {
            Files.write(new File(directory, "syntax_publisher_trust.json").toPath(),
                    new byte[] {'[', (byte) 0xC3, (byte) 0x28, ']'});
            try {
                new LocalPluginPublisherTrustStore(directory).findTrustedKey(PUBLISHER, KEY_ID);
                fail("Malformed UTF-8 trust data must be rejected, not replacement-decoded");
            } catch (IOException expected) {
                // Expected: trust records must be valid UTF-8.
            }
        } finally {
            deleteTree(directory);
        }
    }

    @Test public void malformedTrustEntryFailsClosed() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        try {
            String corrupt = "[{\"publisherId\":\"com.example.publisher\","
                    + "\"keyId\":\"release-2026\",\"publicKey\":\"not-base64\","
                    + "\"state\":\"ACTIVE\"}]";
            Files.write(new File(directory, "syntax_publisher_trust.json").toPath(),
                    corrupt.getBytes(StandardCharsets.UTF_8));
            try {
                new LocalPluginPublisherTrustStore(directory).findTrustedKey(PUBLISHER, KEY_ID);
                fail("Malformed key material must not be trusted");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().toLowerCase(java.util.Locale.ROOT).contains("invalid"));
            }
        } finally {
            deleteTree(directory);
        }
    }

    @Test public void enrollmentRequiresExplicitConfirmationAndRevocationDeniesKey() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
            KeyPair pair = generator.generateKeyPair();
            LocalPluginPublisherTrustStore store = new LocalPluginPublisherTrustStore(directory);
            try {
                store.recordExplicitEnrollment(PUBLISHER, KEY_ID, pair.getPublic().getEncoded(), false);
                fail("Enrollment without explicit confirmation must be rejected");
            } catch (SecurityException expected) {
                // Expected: trust remains deny-by-default.
            }
            assertNull(store.findTrustedKey(PUBLISHER, KEY_ID));

            store.recordExplicitEnrollment(PUBLISHER, KEY_ID, pair.getPublic().getEncoded(), true);
            assertNotNull(store.findTrustedKey(PUBLISHER, KEY_ID));
            assertTrue(store.revoke(PUBLISHER, KEY_ID));
            assertNull(store.findTrustedKey(PUBLISHER, KEY_ID));
        } finally {
            deleteTree(directory);
        }
    }

    @Test public void trustManagerSnapshotListsIdentityFingerprintAndState() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
            KeyPair pair = generator.generateKeyPair();
            LocalPluginPublisherTrustStore store = new LocalPluginPublisherTrustStore(directory);
            assertTrue(store.listRecords().isEmpty());

            store.recordExplicitEnrollment(PUBLISHER, KEY_ID, pair.getPublic().getEncoded(), true);
            java.util.List<PluginPublisherTrustStore.TrustRecord> active = store.listRecords();
            assertEquals(1, active.size());
            assertEquals(PUBLISHER, active.get(0).publisherId);
            assertEquals(KEY_ID, active.get(0).keyId);
            assertEquals(PluginPublisherKeyFingerprint.fromX509Ed25519(pair.getPublic().getEncoded()),
                    active.get(0).fingerprint);
            assertEquals("ACTIVE", active.get(0).state);

            assertTrue(store.revoke(PUBLISHER, KEY_ID));
            assertEquals("REVOKED", store.listRecords().get(0).state);
        } finally {
            deleteTree(directory);
        }
    }

    @Test public void revokedKeyIdCannotBeSilentlyReenrolled() throws Exception {
        File directory = Files.createTempDirectory("syntax-publisher-trust-").toFile();
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
            KeyPair pair = generator.generateKeyPair();
            LocalPluginPublisherTrustStore store = new LocalPluginPublisherTrustStore(directory);
            store.recordExplicitEnrollment(PUBLISHER, KEY_ID, pair.getPublic().getEncoded(), true);
            assertTrue(store.revoke(PUBLISHER, KEY_ID));
            try {
                store.recordExplicitEnrollment(PUBLISHER, KEY_ID, pair.getPublic().getEncoded(), true);
                fail("A revoked key ID must not be reactivated");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("Revoked"));
            }
            assertNull(store.findTrustedKey(PUBLISHER, KEY_ID));
        } finally {
            deleteTree(directory);
        }
    }

    private static void deleteTree(File file) throws IOException {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteTree(child);
        }
        if (!file.delete()) throw new IOException("Could not delete test fixture");
    }
}
