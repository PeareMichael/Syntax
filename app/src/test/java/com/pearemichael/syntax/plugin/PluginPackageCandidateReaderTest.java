package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class PluginPackageCandidateReaderTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private static PluginRecord installed() {
        return new PluginRecord("com.example.plugin", "org.example.plugin",
                "Example Plugin", "1.2.0", "installed description", "1.0.0",
                Collections.singletonList("storage.private"), PluginRecord.State.INSTALLED_DISABLED);
    }

    private File archive(String... manifests) throws Exception {
        File file = temporary.newFile("candidate-" + System.nanoTime() + ".zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            for (String manifest : manifests) {
                zip.putNextEntry(new ZipEntry("manifest.json"));
                zip.write(manifest.getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return file;
    }

    private static String manifest(String id, String version, String capabilities) {
        return "{"
            + "\"manifestVersion\":1,"
            + "\"id\":\"" + id + "\","
            + "\"version\":\"" + version + "\","
            + "\"name\":\"Updated Plugin\","
            + "\"description\":\"candidate\","
            + "\"publisher\":{\"id\":\"com.example.publisher\",\"displayName\":\"Publisher\"},"
            + "\"entry\":\"plugin/main.js\","
            + "\"runtime\":{\"name\":\"syntax-js-sandbox\",\"version\":\"1\"},"
            + "\"hostApi\":{\"minimum\":\"1.0.0\",\"maximumExclusive\":\"2.0.0\"},"
            + "\"requestedCapabilities\":" + capabilities + ","
            + "\"dependencies\":[],\"files\":[{\"path\":\"plugin/main.js\",\"size\":1,\"sha256\":\""
            + "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" + "\"}],"
            + "\"dataSchemaVersion\":1}";
    }

    @Test public void readsOnlyNewerCandidateAndBuildsDisabledMetadata() throws Exception {
        String candidate = manifest("com.example.plugin", "1.3.0",
                "[{\"id\":\"storage.private\",\"version\":1,\"reason\":\"Store settings\"},"
                + "{\"id\":\"ui.panel.present\",\"version\":1,\"reason\":\"Show panel\"}]");
        PluginRecord record = PluginPackageCandidateReader.readUpdateCandidate(
                archive(candidate), installed());

        assertEquals("1.3.0", record.version);
        assertEquals("Updated Plugin", record.displayName);
        assertEquals("candidate", record.description);
        assertEquals(PluginRecord.State.INSTALLED_DISABLED, record.state);
        assertEquals(2, record.declaredCapabilities.size());
        assertTrue(record.declaredCapabilities.contains("storage.private"));
        assertTrue(record.declaredCapabilities.contains("ui.panel.present"));
    }

    @Test public void rejectsSameOrOlderVersion() throws Exception {
        for (String version : new String[] {"1.2.0", "1.1.9"}) {
            try {
                PluginPackageCandidateReader.readUpdateCandidate(
                        archive(manifest("com.example.plugin", version, "[]")), installed());
                fail("Non-newer version must not be accepted as an update candidate");
            } catch (java.io.IOException expected) {
                assertTrue(expected.getMessage().contains("newer version"));
            }
        }
    }

    @Test public void rejectsDifferentPluginIdentity() throws Exception {
        try {
            PluginPackageCandidateReader.readUpdateCandidate(
                    archive(manifest("com.other.plugin", "1.3.0", "[]")), installed());
            fail("Candidate identity must match the installed plugin");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("plugin ID"));
        }
    }

    @Test public void rejectsDuplicateRequestedCapabilities() throws Exception {
        String duplicate = "[{\"id\":\"storage.private\",\"version\":1,\"reason\":\"One\"},"
                + "{\"id\":\"storage.private\",\"version\":1,\"reason\":\"Two\"}]";
        try {
            PluginPackageCandidateReader.readUpdateCandidate(
                    archive(manifest("com.example.plugin", "1.3.0", duplicate)), installed());
            fail("Duplicate capability declarations must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("capability declaration"));
        }
    }

    @Test public void rejectsManifestWithUtf8Bom() throws Exception {
        String candidate = manifest("com.example.plugin", "1.3.0", "[]");
        File file = temporary.newFile("bom-candidate.zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            zip.putNextEntry(new ZipEntry("manifest.json"));
            zip.write(new byte[] {(byte) 0xef, (byte) 0xbb, (byte) 0xbf});
            zip.write(candidate.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        try {
            PluginPackageCandidateReader.readUpdateCandidate(file, installed());
            fail("Manifest BOM must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("BOM"));
        }
    }

    @Test public void rejectsDuplicateDecodedManifestKeys() throws Exception {
        String candidate = manifest("com.example.plugin", "1.3.0", "[]")
                .replace("\"manifestVersion\":1,", "\"manifestVersion\":1,\"manifestVersion\":1,");
        try {
            PluginPackageCandidateReader.readUpdateCandidate(archive(candidate), installed());
            fail("Duplicate manifest keys must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("invalid"));
        }
    }

    @Test public void rejectsMalformedUtf8Manifest() throws Exception {
        File file = temporary.newFile("invalid-utf8-candidate.zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            zip.putNextEntry(new ZipEntry("manifest.json"));
            zip.write(new byte[] {(byte) 0xc3, (byte) 0x28});
            zip.closeEntry();
        }
        try {
            PluginPackageCandidateReader.readUpdateCandidate(file, installed());
            fail("Malformed UTF-8 must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("invalid"));
        }
    }

    @Test public void rejectsManifestExpandedBeyondLimit() throws Exception {
        File file = temporary.newFile("oversized-manifest.zip");
        byte[] oversized = new byte[PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES + 1];
        java.util.Arrays.fill(oversized, (byte) ' ');
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            zip.putNextEntry(new ZipEntry("manifest.json"));
            zip.write(oversized);
            zip.closeEntry();
        }
        try {
            PluginPackageCandidateReader.readUpdateCandidate(file, installed());
            fail("Expanded manifest over the configured limit must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("size limit"));
        }
    }

    @Test public void rejectsSymbolicLinkArchive() throws Exception {
        File real = archive(manifest("com.example.plugin", "1.3.0", "[]"));
        File link = new File(temporary.getRoot(), "candidate-link.zip");
        try {
            java.nio.file.Files.createSymbolicLink(link.toPath(), real.toPath());
        } catch (UnsupportedOperationException | SecurityException unavailable) {
            return;
        } catch (java.io.IOException unavailable) {
            return;
        }
        try {
            PluginPackageCandidateReader.readUpdateCandidate(link, installed());
            fail("Symbolic-link package archives must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("regular file"));
        }
    }


    @Test public void rejectsArchiveWithTooManyEntries() throws Exception {
        File file = temporary.newFile("too-many-entries.zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            for (int i = 0; i < 1025; i++) {
                zip.putNextEntry(new ZipEntry("payload-" + i + ".txt"));
                zip.write(0);
                zip.closeEntry();
            }
        }
        try {
            PluginPackageCandidateReader.readUpdateCandidate(file, installed());
            fail("Archive entry count above the candidate-reader bound must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("entry limit"));
        }
    }

    @Test public void rejectsMissingManifestEntry() throws Exception {
        try {
            PluginPackageCandidateReader.readUpdateCandidate(archive(), installed());
            fail("Missing manifest entry must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("missing"));
        }
    }
}
