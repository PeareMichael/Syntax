package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginPackageDescriptor;
import com.pearemichael.syntax.plugin.PluginRecord;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

public final class PluginZipAdmissionVerifierTest {
    private static final byte[] SOURCE = "export default 1;".getBytes(StandardCharsets.UTF_8);

    private static PluginRecord record() {
        return new PluginRecord("example.plugin", "com.example.plugin", "Example", "1.0.0",
            "", "", Collections.singletonList("ui.panel.present"),
            PluginRecord.State.INSTALLED_DISABLED);
    }

    private static String sha(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder out = new StringBuilder();
        for (byte b : digest) out.append(String.format("%02x", b & 255));
        return out.toString();
    }

    private static File archive(File directory, String entryPath) throws Exception {
        JSONObject inventoryItem = new JSONObject().put("path", entryPath)
            .put("size", SOURCE.length).put("sha256", sha(SOURCE));
        JSONObject payload = new JSONObject().put("format", "syntax.plugin-package/1")
            .put("pluginId", "example.plugin").put("packageName", "com.example.plugin")
            .put("version", "1.0.0").put("entryPoint", entryPath)
            .put("publisherId", "publisher.example").put("keyId", "key-1")
            .put("capabilities", new JSONArray().put("ui.panel.present"))
            .put("files", new JSONArray().put(inventoryItem));
        JSONObject wrapper = new JSONObject().put("signedPayload", payload.toString())
            .put("signature", java.util.Base64.getEncoder().encodeToString(new byte[64]));
        File zipFile = new File(directory, "plugin.zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(zipFile))) {
            zip.putNextEntry(new ZipEntry(PluginZipAdmissionVerifier.MANIFEST_NAME));
            zip.write(wrapper.toString().getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            zip.putNextEntry(new ZipEntry(entryPath));
            zip.write(SOURCE);
            zip.closeEntry();
        }
        return zipFile;
    }

    private static PluginPackageDescriptor descriptor(File archive) throws Exception {
        byte[] bytes = Files.readAllBytes(archive.toPath());
        return new PluginPackageDescriptor("example.plugin", "com.example.plugin", "1.0.0",
            sha(bytes), bytes.length);
    }

    private static PluginZipAdmissionVerifier accepting() {
        return new PluginZipAdmissionVerifier((publisher, key, payload, signature) ->
            "publisher.example".equals(publisher) && "key-1".equals(key) && signature.length == 64,
            (plugin, publisher, digest) -> true);
    }

    @Test public void defaultTrustAndConsentRejectPackage() throws Exception {
        File root = Files.createTempDirectory("syntax-zip-deny").toFile();
        File zip = archive(root, "main.js");
        try {
            new PluginZipAdmissionVerifier(null, null).admit(zip, descriptor(zip), record(),
                new File(root, "packages"));
            fail("Default trust and consent must deny");
        } catch (SecurityException expected) {
            assertTrue(expected.getMessage().contains("trusted"));
        }
    }

    @Test public void trustedAndExplicitlyApprovedPackageIsAdmitted() throws Exception {
        File root = Files.createTempDirectory("syntax-zip-allow").toFile();
        File zip = archive(root, "main.js");
        File entry = accepting().admit(zip, descriptor(zip), record(), new File(root, "packages"));
        assertTrue(entry.isFile());
        assertEquals("main.js", entry.getName());
        assertArrayEquals(SOURCE, Files.readAllBytes(entry.toPath()));
    }

    @Test public void traversalPathIsRejectedBeforeExtraction() throws Exception {
        File root = Files.createTempDirectory("syntax-zip-traversal").toFile();
        File zip = archive(root, "../escape.js");
        try {
            accepting().admit(zip, descriptor(zip), record(), new File(root, "packages"));
            fail("Traversal path must be rejected");
        } catch (SecurityException expected) {
            assertTrue(expected.getMessage().contains("path"));
        }
        assertFalse(new File(root, "escape.js").exists());
    }

    @Test public void archiveDigestMismatchIsRejected() throws Exception {
        File root = Files.createTempDirectory("syntax-zip-digest").toFile();
        File zip = archive(root, "main.js");
        PluginPackageDescriptor wrong = new PluginPackageDescriptor("example.plugin",
            "com.example.plugin", "1.0.0", repeat('0', 64), zip.length());
        try {
            accepting().admit(zip, wrong, record(), new File(root, "packages"));
            fail("Archive digest mismatch must reject");
        } catch (SecurityException expected) {
            assertTrue(expected.getMessage().contains("digest"));
        }
    }

    @Test public void publisherRejectionAndConsentRejectionPreventExtraction() throws Exception {
        File root = Files.createTempDirectory("syntax-zip-publisher").toFile();
        File zip = archive(root, "main.js");
        PluginZipAdmissionVerifier untrusted = new PluginZipAdmissionVerifier(
            (publisher, key, payload, signature) -> false, (plugin, publisher, digest) -> true);
        try {
            untrusted.admit(zip, descriptor(zip), record(), new File(root, "packages"));
            fail("Untrusted publisher must be rejected");
        } catch (SecurityException expected) {
            assertTrue(expected.getMessage().contains("trusted"));
        }
        PluginZipAdmissionVerifier noConsent = new PluginZipAdmissionVerifier(
            (publisher, key, payload, signature) -> true, (plugin, publisher, digest) -> false);
        try {
            noConsent.admit(zip, descriptor(zip), record(), new File(root, "packages"));
            fail("Missing user consent must be rejected");
        } catch (SecurityException expected) {
            assertTrue(expected.getMessage().contains("approval"));
        }
        assertFalse(new File(root, "packages/example.plugin").exists());
    }

    private static String repeat(char c, int count) {
        StringBuilder value = new StringBuilder();
        for (int i = 0; i < count; i++) value.append(c);
        return value.toString();
    }
}
