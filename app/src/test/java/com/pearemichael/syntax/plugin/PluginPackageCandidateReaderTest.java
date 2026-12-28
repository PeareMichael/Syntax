package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class PluginPackageCandidateReaderTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private static final byte[] ENTRY = "/* inert candidate entry */".getBytes(StandardCharsets.UTF_8);
    private static String sha256(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder out = new StringBuilder();
        for (byte value : digest) out.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
        return out.toString();
    }

    private Map<String, Integer> supported() {
        return Collections.singletonMap("storage.private", 1);
    }

    private String manifest(String digest, String capabilities) {
        return "{"
            + "\"manifestVersion\":1,"
            + "\"id\":\"com.example.plugin\","
            + "\"version\":\"1.0.0\","
            + "\"name\":\"Example Plugin\","
            + "\"description\":\"Untrusted first-import candidate\","
            + "\"publisher\":{\"id\":\"org.example.publisher\",\"displayName\":\"Publisher\"},"
            + "\"entry\":\"plugin/main.js\","
            + "\"runtime\":{\"name\":\"syntax-js-sandbox\",\"version\":\"1\"},"
            + "\"hostApi\":{\"minimum\":\"1.0.0\",\"maximumExclusive\":\"2.0.0\"},"
            + "\"requestedCapabilities\":" + capabilities + ","
            + "\"dependencies\":[],"
            + "\"files\":[{\"path\":\"plugin/main.js\",\"size\":" + ENTRY.length
            + ",\"sha256\":\"" + digest + "\"}],"
            + "\"dataSchemaVersion\":1}";
    }

    private File archive(String manifest, boolean includePublisher, boolean includeSignature)
            throws Exception {
        File file = temporary.newFile("candidate-" + System.nanoTime() + ".zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            put(zip, "manifest.json", manifest.getBytes(StandardCharsets.UTF_8));
            if (includePublisher) put(zip, "META-INF/syntax/publisher.json",
                    "{\"statementVersion\":1}".getBytes(StandardCharsets.UTF_8));
            if (includeSignature) put(zip, "META-INF/syntax/publisher.sig", new byte[64]);
            put(zip, "plugin/main.js", ENTRY);
        }
        return file;
    }

    private static void put(ZipOutputStream zip, String name, byte[] bytes) throws Exception {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(bytes);
        zip.closeEntry();
    }

    @Test public void validCandidateCreatesOnlyAvailableUntrustedMetadata() throws Exception {
        String manifest = manifest(sha256(ENTRY),
                "[{\"id\":\"storage.private\",\"version\":1,\"reason\":\"Store private settings\"}]");
        PluginRecord candidate = PluginPackageCandidateReader.readInstallCandidate(
                archive(manifest, true, true), supported(), "1.0.0");

        assertEquals("com.example.plugin", candidate.id);
        assertEquals("1.0.0", candidate.version);
        assertEquals("Example Plugin", candidate.displayName);
        assertEquals("com.syntax.plugins.com.example.plugin", candidate.packageName);
        assertEquals(PluginRecord.State.AVAILABLE, candidate.state);
        assertEquals(Collections.singletonList("storage.private"), candidate.declaredCapabilities);
    }

    @Test public void rejectsUnsupportedCapabilityBeforeCreatingCandidate() throws Exception {
        String manifest = manifest(sha256(ENTRY),
                "[{\"id\":\"network.access\",\"version\":1,\"reason\":\"Network\"}]");
        try {
            PluginPackageCandidateReader.readInstallCandidate(
                    archive(manifest, true, true), supported(), "1.0.0");
            fail("Unsupported capability must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("capability-unsupported"));
        }
    }

    @Test public void rejectsArchiveWithoutPublisherStatementOrSignature() throws Exception {
        String manifest = manifest(sha256(ENTRY), "[]");
        try {
            PluginPackageCandidateReader.readInstallCandidate(
                    archive(manifest, true, false), supported(), "1.0.0");
            fail("Unsigned candidate must not be accepted for manager registration");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("required-metadata-missing"));
        }
    }

    @Test public void rejectsPayloadDigestMismatch() throws Exception {
        String manifest = manifest("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "[]");
        try {
            PluginPackageCandidateReader.readInstallCandidate(
                    archive(manifest, true, true), supported(), "1.0.0");
            fail("Candidate payload must match the manifest inventory");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("payload-digest-mismatch"));
        }
    }

    @Test public void rejectsDuplicateDecodedManifestKeys() throws Exception {
        String manifest = manifest(sha256(ENTRY), "[]")
                .replace("\"manifestVersion\":1,", "\"manifestVersion\":1,\"manifestVersion\":1,");
        try {
            PluginPackageCandidateReader.readInstallCandidate(
                    archive(manifest, true, true), supported(), "1.0.0");
            fail("Duplicate decoded manifest keys must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("invalid"));
        }
    }

    @Test public void rejectsHostApiIncompatibility() throws Exception {
        String manifest = manifest(sha256(ENTRY), "[]")
                .replace("\"minimum\":\"1.0.0\",\"maximumExclusive\":\"2.0.0\"",
                        "\"minimum\":\"2.0.0\",\"maximumExclusive\":\"3.0.0\"");
        try {
            PluginPackageCandidateReader.readInstallCandidate(
                    archive(manifest, true, true), supported(), "1.0.0");
            fail("Incompatible host API range must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("host-api-incompatible"));
        }
    }
    @Test public void acceptsStrictlyNewerUpdateAndPreservesHostOwnedPackageName() throws Exception {
        String manifest = manifest(sha256(ENTRY),
                "[{\"id\":\"storage.private\",\"version\":1,\"reason\":\"Store private settings\"}]")
                .replace("\"version\":\"1.0.0\"", "\"version\":\"1.1.0\"");
        PluginRecord installed = new PluginRecord("com.example.plugin", "org.legacy.namespace",
                "Old Name", "1.0.0", "old description", "host-api-compatible",
                Collections.singletonList("storage.private"), PluginRecord.State.INSTALLED_DISABLED);

        PluginRecord candidate = PluginPackageCandidateReader.readUpdateCandidate(
                archive(manifest, true, true), installed, supported(), "1.0.0");

        assertEquals(installed.id, candidate.id);
        assertEquals("org.legacy.namespace", candidate.packageName);
        assertEquals("1.1.0", candidate.version);
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, candidate.state);
        assertEquals(Collections.singletonList("storage.private"), candidate.declaredCapabilities);
    }

    @Test public void updateCandidateRequiresInstalledPluginToBeDisabled() throws Exception {
        String manifest = manifest(sha256(ENTRY), "[]")
                .replace("\"version\":\"1.0.0\"", "\"version\":\"1.1.0\"");
        PluginRecord enabled = new PluginRecord("com.example.plugin", "org.legacy.namespace",
                "Old Name", "1.0.0", "old description", "host-api-compatible",
                Collections.emptyList(), PluginRecord.State.ENABLED);
        try {
            PluginPackageCandidateReader.readUpdateCandidate(
                    archive(manifest, true, true), enabled, supported(), "1.0.0");
            fail("Enabled plugin must be disabled before update review");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("disabled"));
        }
    }

    @Test public void rejectsSameVersionUpdateCandidate() throws Exception {
        String manifest = manifest(sha256(ENTRY), "[]");
        PluginRecord installed = new PluginRecord("com.example.plugin", "org.legacy.namespace",
                "Old Name", "1.0.0", "old description", "host-api-compatible",
                Collections.emptyList(), PluginRecord.State.INSTALLED_DISABLED);
        try {
            PluginPackageCandidateReader.readUpdateCandidate(
                    archive(manifest, true, true), installed, supported(), "1.0.0");
            fail("Same-version package is not an update");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("strictly newer"));
        }
    }

    @Test public void rejectsUpdateCandidateWithDifferentPluginIdentity() throws Exception {
        String manifest = manifest(sha256(ENTRY), "[]")
                .replace("\"id\":\"com.example.plugin\"", "\"id\":\"com.example.other\"")
                .replace("\"version\":\"1.0.0\"", "\"version\":\"1.1.0\"");
        PluginRecord installed = new PluginRecord("com.example.plugin", "org.legacy.namespace",
                "Old Name", "1.0.0", "old description", "host-api-compatible",
                Collections.emptyList(), PluginRecord.State.INSTALLED_DISABLED);
        try {
            PluginPackageCandidateReader.readUpdateCandidate(
                    archive(manifest, true, true), installed, supported(), "1.0.0");
            fail("Update must retain the exact plugin ID");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("identity"));
        }
    }

}
