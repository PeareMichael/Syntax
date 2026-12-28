package com.pearemichael.syntax.plugin;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.Signature;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

public final class LocalInstalledPluginPackageVerifierTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private static final String PLUGIN = "com.example.plugin";
    private static final String PACKAGE = "org.example.plugin";
    private static final String VERSION = "1.0.0";
    private static final String PUBLISHER = "com.example.publisher";
    private static final String KEY_ID = "release-2026";

    private static final class MemoryPlugins implements PluginRepository {
        PluginRecord record;
        @Override public void put(PluginRecord value) { record = value; }
        @Override public PluginRecord get(String id) { return record != null && record.id.equals(id) ? record : null; }
        @Override public List<PluginRecord> list() { return record == null ? Collections.emptyList() : Arrays.asList(record); }
        @Override public boolean remove(String id) { if (get(id) == null) return false; record = null; return true; }
    }

    private static final class Fixture {
        final File directory;
        final File archive;
        final MemoryPlugins plugins = new MemoryPlugins();
        final LocalPluginPublisherTrustStore trust;
        final LocalInstalledPluginPackageVerifier verifier;
        final KeyPair publisherKey;
        final PluginRecord record;

        Fixture(File root) throws Exception {
            directory = new File(root, "installed");
            assertTrue(directory.mkdir());
            ownerOnly(directory, true);
            trust = new LocalPluginPublisherTrustStore(new File(root, "trust"));
            publisherKey = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
            trust.recordExplicitEnrollment(PUBLISHER, KEY_ID, publisherKey.getPublic().getEncoded(), true);
            record = new PluginRecord(PLUGIN, PACKAGE, "Example plugin", VERSION, "", "",
                    Collections.emptyList(), PluginRecord.State.ENABLED);
            plugins.record = record;
            byte[] payload = "globalThis.pluginStarted = true;".getBytes(StandardCharsets.UTF_8);
            String manifest = "{"
                    + "\"manifestVersion\":1,\"id\":\"" + PLUGIN + "\","
                    + "\"version\":\"" + VERSION + "\",\"name\":\"Example plugin\","
                    + "\"description\":\"Verifier test\","
                    + "\"publisher\":{\"id\":\"" + PUBLISHER + "\",\"displayName\":\"Example publisher\"},"
                    + "\"entry\":\"plugin/main.js\","
                    + "\"runtime\":{\"name\":\"syntax-js-sandbox\",\"version\":\"1\"},"
                    + "\"hostApi\":{\"minimum\":\"1.0.0\",\"maximumExclusive\":\"2.0.0\"},"
                    + "\"requestedCapabilities\":[],\"dependencies\":[],"
                    + "\"files\":[{\"path\":\"plugin/main.js\",\"size\":" + payload.length
                    + ",\"sha256\":\"" + sha256(payload) + "\"}],\"dataSchemaVersion\":1}";
            String inventory = "[{\"path\":\"plugin/main.js\",\"sha256\":\""
                    + sha256(payload) + "\",\"size\":" + payload.length + "}]";
            String statement = "{"
                    + "\"format\":\"syntax-publisher-statement/1\","
                    + "\"pluginId\":\"" + PLUGIN + "\",\"pluginVersion\":\"" + VERSION + "\","
                    + "\"publisherId\":\"" + PUBLISHER + "\","
                    + "\"manifestSha256\":\"" + sha256(manifest.getBytes(StandardCharsets.UTF_8)) + "\","
                    + "\"payloadInventorySha256\":\"" + sha256(inventory.getBytes(StandardCharsets.UTF_8)) + "\","
                    + "\"packageFormat\":\"syntax-plugin-zip/1\",\"keyId\":\"" + KEY_ID + "\","
                    + "\"createdAt\":\"2026-12-27T00:00:00Z\",\"signatureAlgorithm\":\"Ed25519\"}";
            byte[] statementBytes = statement.getBytes(StandardCharsets.UTF_8);
            Signature signer = Signature.getInstance("Ed25519");
            signer.initSign(publisherKey.getPrivate());
            signer.update(PluginPublisherStatementValidator.canonicalizeForSignature(statementBytes));
            byte[] signature = signer.sign();

            File source = new File(root, "candidate.zip");
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(source))) {
                put(zip, "manifest.json", manifest.getBytes(StandardCharsets.UTF_8));
                put(zip, "META-INF/syntax/publisher.json", statementBytes);
                put(zip, "META-INF/syntax/publisher.sig", signature);
                put(zip, "plugin/main.js", payload);
            }
            byte[] archiveBytes = Files.readAllBytes(source.toPath());
            String digest = sha256(archiveBytes);
            archive = new File(directory, PLUGIN + "-" + VERSION + "-" + digest + ".zip");
            Files.copy(source.toPath(), archive.toPath());
            ownerOnly(archive, false);
            verifier = new LocalInstalledPluginPackageVerifier(directory, plugins, trust,
                    PluginCapabilityCatalog.supportedVersions(), "1.0.0");
        }
    }


    @Test public void managementStatusVerifiesDisabledPackageAndCurrentPublisherTrust()
            throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        PluginRecord disabled = fixture.record.withState(PluginRecord.State.INSTALLED_DISABLED);
        fixture.plugins.record = disabled;

        LocalInstalledPluginPackageVerifier.ManagementStatus status =
                fixture.verifier.inspectInstalledPackageForManagement(disabled);

        assertTrue(status.packageBytesVerified);
        assertTrue(status.publisherTrusted);
        assertEquals(PUBLISHER, status.publisherId);
        assertEquals(KEY_ID, status.publisherKeyId);
        assertEquals(sha256(Files.readAllBytes(fixture.archive.toPath())), status.sha256);
        assertEquals("publisher-signature-valid-user-consent-required", status.reason);
    }



    @Test public void revokingDifferentKeyForSamePublisherDoesNotInvalidateInstalledPackage()
            throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        KeyPairGenerator generator = KeyPairGenerator.getInstance("Ed25519");
        KeyPair rolloverKey = generator.generateKeyPair();
        assertTrue(fixture.trust.recordExplicitEnrollment(PUBLISHER, "rollover-2027",
                rolloverKey.getPublic().getEncoded(), true));
        assertTrue(fixture.trust.revoke(PUBLISHER, "rollover-2027"));

        LocalInstalledPluginPackageVerifier.ManagementStatus status =
                fixture.verifier.inspectInstalledPackageForManagement(fixture.record);

        assertTrue(status.packageBytesVerified);
        assertTrue("The package's own active key remains trusted", status.publisherTrusted);
        assertEquals(KEY_ID, status.publisherKeyId);
    }

    @Test public void managementStatusDoesNotCreateMissingInstalledPackageDirectory()
            throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        assertTrue(Files.deleteIfExists(fixture.archive.toPath()));
        assertTrue(Files.deleteIfExists(fixture.directory.toPath()));

        LocalInstalledPluginPackageVerifier.ManagementStatus status =
                fixture.verifier.inspectInstalledPackageForManagement(fixture.record);

        assertFalse(status.packageBytesVerified);
        assertFalse(status.publisherTrusted);
        assertEquals("installed-package-directory-unavailable", status.reason);
        assertFalse("A read-only PMS inspection must not recreate a missing package directory",
                fixture.directory.exists());
    }

    @Test public void managementStatusSeparatesVerifiedBytesFromRevokedPublisherTrust()
            throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        PluginRecord disabled = fixture.record.withState(PluginRecord.State.INSTALLED_DISABLED);
        fixture.plugins.record = disabled;
        assertTrue(fixture.trust.revoke(PUBLISHER, KEY_ID));

        LocalInstalledPluginPackageVerifier.ManagementStatus status =
                fixture.verifier.inspectInstalledPackageForManagement(disabled);

        assertTrue("The immutable package bytes still match their digest", status.packageBytesVerified);
        assertFalse("A revoked key must not be shown as currently trusted", status.publisherTrusted);
        assertEquals("The publisher identity remains available for a separate consent display",
                PUBLISHER, status.publisherId);
        assertEquals("The exact signing key identity remains available even after revocation",
                KEY_ID, status.publisherKeyId);
        assertNotEquals("publisher-signature-valid-user-consent-required", status.reason);
    }

    @Test public void managementStatusFailsClosedForTamperedPackageBytes() throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        try (FileOutputStream out = new FileOutputStream(fixture.archive, false)) {
            out.write("tampered".getBytes(StandardCharsets.UTF_8));
        }
        try {
            fixture.verifier.inspectInstalledPackageForManagement(fixture.record);
            fail("Tampered package bytes must not be shown as verified");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("digest"));
        }
    }

    @Test public void exactInstalledBytesAndCurrentTrustedPublisherVerify() throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        assertTrue(fixture.verifier.verifyInstalledPackageAndCurrentPublisherTrust(fixture.record));
    }

    @Test public void entrypointSourceIsReturnedOnlyFromVerifiedInstalledPackage() throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        VerifiedPluginEntrypoint entry = fixture.verifier.loadVerifiedEntrypoint(fixture.record);
        assertNotNull(entry);
        assertEquals(PLUGIN, entry.pluginId);
        assertEquals(VERSION, entry.version);
        assertEquals("globalThis.pluginStarted = true;", entry.sourceForRuntime());
        assertTrue(fixture.trust.revoke(PUBLISHER, KEY_ID));
        assertNull(fixture.verifier.loadVerifiedEntrypoint(fixture.record));
    }

    @Test public void revokedPublisherKeyImmediatelyInvalidatesInstalledPackage() throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        assertTrue(fixture.verifier.verifyInstalledPackageAndCurrentPublisherTrust(fixture.record));
        assertTrue(fixture.trust.revoke(PUBLISHER, KEY_ID));
        assertFalse(fixture.verifier.verifyInstalledPackageAndCurrentPublisherTrust(fixture.record));
    }

    @Test public void modifiedInstalledBytesFailDigestAndInventoryVerification() throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        try (FileOutputStream out = new FileOutputStream(fixture.archive, false)) {
            out.write("tampered".getBytes(StandardCharsets.UTF_8));
        }
        try {
            fixture.verifier.verifyInstalledPackageAndCurrentPublisherTrust(fixture.record);
            fail("Tampered installed bytes must fail closed with an integrity error");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("digest"));
        }
    }

    @Test public void missingInstalledPackageDeniesSessionAdmission() throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        assertTrue(fixture.archive.delete());
        assertFalse(fixture.verifier.verifyInstalledPackageAndCurrentPublisherTrust(fixture.record));
    }

    @Test public void staleOrChangedPluginRecordCannotUseInstalledPackage() throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        PluginRecord stale = fixture.record.withState(PluginRecord.State.INSTALLED_DISABLED);
        assertFalse(fixture.verifier.verifyInstalledPackageAndCurrentPublisherTrust(stale));
    }

    @Test public void duplicateMatchingInstalledPackagesFailClosed() throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        File duplicate = new File(fixture.directory, PLUGIN + "-" + VERSION + "-" + repeat('f', 64) + ".zip");
        Files.copy(fixture.archive.toPath(), duplicate.toPath());
        try {
            fixture.verifier.verifyInstalledPackageAndCurrentPublisherTrust(fixture.record);
            fail("Ambiguous installed package candidates must fail closed");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("More than one"));
        }
    }

    @Test public void symbolicLinkInstalledPackageIsRejected() throws Exception {
        Fixture fixture = new Fixture(temporary.newFolder());
        assertTrue(fixture.archive.delete());
        File target = new File(fixture.directory, "external-target");
        Files.write(target.toPath(), "not-a-package".getBytes(StandardCharsets.UTF_8));
        try {
            Files.createSymbolicLink(fixture.archive.toPath(), target.toPath());
        } catch (UnsupportedOperationException | java.io.IOException | SecurityException unavailable) {
            org.junit.Assume.assumeNoException("Symbolic links unavailable", unavailable);
        }
        assertFalse(fixture.verifier.verifyInstalledPackageAndCurrentPublisherTrust(fixture.record));
    }

    private static void put(ZipOutputStream zip, String name, byte[] bytes) throws Exception {
        zip.putNextEntry(new ZipEntry(name)); zip.write(bytes); zip.closeEntry();
    }
    private static String sha256(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder out = new StringBuilder();
        for (byte value : digest) out.append(String.format("%02x", value & 255));
        return out.toString();
    }
    private static String repeat(char value, int count) {
        char[] chars = new char[count]; java.util.Arrays.fill(chars, value); return new String(chars);
    }
    private static void ownerOnly(File file, boolean directory) {
        assertTrue(file.setReadable(false, false));
        assertTrue(file.setWritable(false, false));
        assertTrue(file.setExecutable(false, false));
        assertTrue(file.setReadable(true, true));
        assertTrue(file.setWritable(true, true));
        if (directory) assertTrue(file.setExecutable(true, true));
    }
}
