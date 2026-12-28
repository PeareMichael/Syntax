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
            assertTrue(expected.getMessage().contains("newer version"));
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

    @Test public void rejectsDuplicateManifestEntries() throws Exception {
        String candidate = manifest("com.example.plugin", "1.3.0", "[]");
        try {
            PluginPackageCandidateReader.readUpdateCandidate(archive(candidate, candidate), installed());
            fail("Duplicate manifest entries must be rejected");
        } catch (java.io.IOException expected) {
            assertTrue(expected.getMessage().contains("duplicated"));
        }
    }
}
