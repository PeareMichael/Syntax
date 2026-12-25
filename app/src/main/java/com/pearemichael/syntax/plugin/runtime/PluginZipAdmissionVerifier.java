package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginPackageDescriptor;
import com.pearemichael.syntax.plugin.PluginRecord;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Strict ZIP admission boundary. It verifies archive digest, signed manifest, exact file
 * inventory and per-file digests before exposing an extracted entry point.
 *
 * PublisherTrustVerifier must validate the signature against a trusted, revocable publisher key
 * store. The default verifier always rejects. ConsentVerifier must represent a foreground,
 * explicit user approval; the default verifier always rejects.
 */
public final class PluginZipAdmissionVerifier {
    public static final String MANIFEST_NAME = "META-INF/syntax-plugin.json";
    private static final int MAX_ARCHIVE_BYTES = 50 * 1024 * 1024;
    private static final int MAX_MANIFEST_BYTES = 64 * 1024;
    private static final int MAX_ENTRIES = 128;
    private static final long MAX_UNCOMPRESSED_BYTES = 20L * 1024L * 1024L;
    private static final long MAX_ENTRY_BYTES = 5L * 1024L * 1024L;
    private static final Pattern SHA256 = Pattern.compile("[a-f0-9]{64}");
    private static final Pattern SAFE_PATH = Pattern.compile(
        "(?!/)(?!.*(?:^|/)\\.\\.?(/|$))[A-Za-z0-9._/-]{1,180}");

    public interface PublisherTrustVerifier {
        boolean verify(String publisherId, String keyId, byte[] signedPayload, byte[] signature)
            throws Exception;
    }

    public interface ConsentVerifier {
        boolean isExplicitlyApproved(PluginRecord record, String publisherId, String archiveSha256);
    }

    public static final class RejectAllPublishers implements PublisherTrustVerifier {
        @Override public boolean verify(String publisherId, String keyId, byte[] payload, byte[] signature) {
            return false;
        }
    }

    public static final class RejectAllConsent implements ConsentVerifier {
        @Override public boolean isExplicitlyApproved(PluginRecord record, String publisherId, String digest) {
            return false;
        }
    }

    private static final class FileSpec {
        final long size;
        final String digest;
        FileSpec(long size, String digest) { this.size = size; this.digest = digest; }
    }

    private final PublisherTrustVerifier publishers;
    private final ConsentVerifier consent;

    public PluginZipAdmissionVerifier(PublisherTrustVerifier publishers, ConsentVerifier consent) {
        this.publishers = publishers == null ? new RejectAllPublishers() : publishers;
        this.consent = consent == null ? new RejectAllConsent() : consent;
    }

    /**
     * Admits a ZIP into a new directory under privatePackageRoot. No existing package is replaced.
     * The caller must persist metadata only after this method succeeds.
     */
    public File admit(File archive, PluginPackageDescriptor expected, PluginRecord record,
            File privatePackageRoot) throws Exception {
        if (archive == null || expected == null || record == null || privatePackageRoot == null)
            throw new IllegalArgumentException("Admission inputs are required");
        if (!archive.isFile() || Files.isSymbolicLink(archive.toPath())
                || archive.length() <= 0 || archive.length() > MAX_ARCHIVE_BYTES
                || archive.length() != expected.sizeBytes) {
            throw new SecurityException("Archive file or size is invalid");
        }
        if (!expected.pluginId.equals(record.id) || !expected.packageName.equals(record.packageName)
                || !expected.version.equals(record.version)) {
            throw new SecurityException("Package metadata does not match installed record");
        }
        String archiveDigest = sha256(archive);
        if (!constantTimeEquals(archiveDigest, expected.sha256))
            throw new SecurityException("Archive digest mismatch");

        File requestedRoot = privatePackageRoot.getAbsoluteFile();
        if (Files.isSymbolicLink(requestedRoot.toPath()))
            throw new SecurityException("Package root symlink rejected");
        File root = requestedRoot.getCanonicalFile();
        if (!root.exists() && !root.mkdirs() && !root.isDirectory())
            throw new IOException("Cannot create private package root");
        if (Files.isSymbolicLink(root.toPath())) throw new SecurityException("Package root symlink rejected");
        File destination = new File(root, record.id);
        if (destination.exists() || Files.isSymbolicLink(destination.toPath()))
            throw new SecurityException("Package destination already exists");

        File staging = new File(root, ".admit-" + record.id + "-" + Long.toHexString(System.nanoTime()));
        if (!staging.mkdir()) throw new IOException("Cannot create package staging directory");
        boolean committed = false;
        try {
            extractAndVerify(archive, staging, expected, record, archiveDigest);
            if (!constantTimeEquals(sha256(archive), archiveDigest))
                throw new SecurityException("Archive changed during admission");
            if (destination.exists()) throw new SecurityException("Package destination appeared during admission");
            Files.move(staging.toPath(), destination.toPath(), StandardCopyOption.ATOMIC_MOVE);
            committed = true;
            return new File(destination, readEntryPoint(new File(destination, MANIFEST_NAME)));
        } finally {
            if (!committed) deleteTree(staging);
        }
    }

    public VerifiedPluginPackageStore.Record admitVerifiedRecord(File archive,
            PluginPackageDescriptor expected, PluginRecord record, File privatePackageRoot) throws Exception {
        File entry = admit(archive, expected, record, privatePackageRoot);
        byte[] wrapperBytes = Files.readAllBytes(new File(entry.getParentFile(), MANIFEST_NAME).toPath());
        JSONObject wrapper = StrictJsonParser.parseObject(
            new String(wrapperBytes, StandardCharsets.UTF_8), MAX_MANIFEST_BYTES);
        JSONObject manifest = StrictJsonParser.parseObject(wrapper.getString("signedPayload"), MAX_MANIFEST_BYTES);
        JSONArray files = manifest.getJSONArray("files");
        java.util.List<VerifiedPluginPackageStore.FileDigest> inventory = new java.util.ArrayList<>();
        for (int i=0;i<files.length();i++) {
            JSONObject item=files.getJSONObject(i);
            inventory.add(new VerifiedPluginPackageStore.FileDigest(
                safePath(item.getString("path")),item.getLong("size"),item.getString("sha256")));
        }
        return new VerifiedPluginPackageStore.Record(expected,manifest.getString("publisherId"),
            manifest.getString("keyId"),safePath(manifest.getString("entryPoint")),
            System.currentTimeMillis(),inventory);
    }

    private void extractAndVerify(File archive, File staging, PluginPackageDescriptor expected,
            PluginRecord record, String archiveDigest) throws Exception {
        Map<String, FileSpec> inventory = new HashMap<>();
        String entryPoint;
        String publisherId;
        try (ZipInputStream zip = new ZipInputStream(new FileInputStream(archive))) {
            ZipEntry entry = zip.getNextEntry();
            if (entry == null || !MANIFEST_NAME.equals(entry.getName()) || entry.isDirectory())
                throw new SecurityException("Signed manifest must be the first ZIP entry");
            byte[] wrapperBytes = readBounded(zip, MAX_MANIFEST_BYTES);
            JSONObject wrapper = StrictJsonParser.parseObject(
                new String(wrapperBytes, StandardCharsets.UTF_8), MAX_MANIFEST_BYTES);
            requireKeys(wrapper, "signedPayload", "signature");
            String payloadText = wrapper.getString("signedPayload");
            byte[] payload = payloadText.getBytes(StandardCharsets.UTF_8);
            if (payload.length == 0 || payload.length > MAX_MANIFEST_BYTES)
                throw new SecurityException("Signed manifest payload size is invalid");
            byte[] signature = decodeBase64(wrapper.getString("signature"));
            JSONObject manifest = StrictJsonParser.parseObject(payloadText, MAX_MANIFEST_BYTES);
            requireKeys(manifest, "format", "pluginId", "packageName", "version",
                "entryPoint", "publisherId", "keyId", "capabilities", "files");
            if (!"syntax.plugin-package/1".equals(manifest.getString("format"))
                    || !expected.pluginId.equals(manifest.getString("pluginId"))
                    || !expected.packageName.equals(manifest.getString("packageName"))
                    || !expected.version.equals(manifest.getString("version")))
                throw new SecurityException("Signed manifest metadata mismatch");
            entryPoint = safePath(manifest.getString("entryPoint"));
            publisherId = boundedId(manifest.getString("publisherId"));
            String keyId = boundedId(manifest.getString("keyId"));
            validateCapabilities(manifest.getJSONArray("capabilities"), record);
            if (!publishers.verify(publisherId, keyId, payload, signature))
                throw new SecurityException("Publisher signature is not trusted");
            if (!consent.isExplicitlyApproved(record, publisherId, archiveDigest))
                throw new SecurityException("Explicit user approval is required");
            inventory = parseInventory(manifest.getJSONArray("files"));
            if (!inventory.containsKey(entryPoint)) throw new SecurityException("Entry point is not inventoried");

            Set<String> seen = new HashSet<>();
            long total = 0;
            int count = 0;
            while ((entry = zip.getNextEntry()) != null) {
                if (++count > MAX_ENTRIES) throw new SecurityException("ZIP entry limit exceeded");
                if (entry.isDirectory()) throw new SecurityException("Directory entries are not accepted");
                String path = safePath(entry.getName());
                if (MANIFEST_NAME.equals(path) || !seen.add(path))
                    throw new SecurityException("Duplicate or reserved ZIP entry");
                FileSpec spec = inventory.get(path);
                if (spec == null) throw new SecurityException("Unlisted ZIP entry");
                File target = new File(staging, path);
                File parent = target.getParentFile();
                if (!parent.exists() && !parent.mkdirs() && !parent.isDirectory())
                    throw new IOException("Cannot create package directory");
                File canonical = target.getCanonicalFile();
                if (!canonical.toPath().startsWith(staging.getCanonicalFile().toPath()))
                    throw new SecurityException("ZIP path escapes staging directory");
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                long written = 0;
                try (FileOutputStream output = new FileOutputStream(target)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = zip.read(buffer)) != -1) {
                        written += read;
                        total += read;
                        if (written > MAX_ENTRY_BYTES || total > MAX_UNCOMPRESSED_BYTES
                                || written > spec.size) throw new SecurityException("ZIP expansion limit exceeded");
                        digest.update(buffer, 0, read);
                        output.write(buffer, 0, read);
                    }
                }
                if (written != spec.size || !constantTimeEquals(hex(digest.digest()), spec.digest))
                    throw new SecurityException("Package file size or digest mismatch");
                if (entry.getCompressedSize() > 0 && written / Math.max(1L, entry.getCompressedSize()) > 100)
                    throw new SecurityException("ZIP compression ratio exceeds limit");
                zip.closeEntry();
            }
            if (seen.size() != inventory.size() || !seen.contains(entryPoint))
                throw new SecurityException("ZIP inventory is incomplete");
            File manifestFile = new File(staging, MANIFEST_NAME);
            File manifestParent = manifestFile.getParentFile();
            if (!manifestParent.exists() && !manifestParent.mkdirs() && !manifestParent.isDirectory())
                throw new IOException("Cannot create manifest directory");
            Files.write(manifestFile.toPath(), wrapperBytes);
        } catch (JSONException failure) {
            throw new SecurityException("Package manifest is invalid", failure);
        }
    }

    private static Map<String, FileSpec> parseInventory(JSONArray files) throws JSONException {
        if (files.length() < 1 || files.length() > MAX_ENTRIES - 1)
            throw new SecurityException("Package inventory size is invalid");
        Map<String, FileSpec> result = new HashMap<>();
        for (int i = 0; i < files.length(); i++) {
            JSONObject item = files.getJSONObject(i);
            requireKeys(item, "path", "size", "sha256");
            String path = safePath(item.getString("path"));
            long size = item.getLong("size");
            String digest = item.getString("sha256");
            if (size < 1 || size > MAX_ENTRY_BYTES || !SHA256.matcher(digest).matches()
                    || result.put(path, new FileSpec(size, digest)) != null)
                throw new SecurityException("Invalid or duplicate inventory record");
        }
        return result;
    }

    private static void validateCapabilities(JSONArray values, PluginRecord record) throws JSONException {
        if (values.length() > 32) throw new SecurityException("Too many capabilities");
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < values.length(); i++) {
            String capability = values.getString(i);
            if (!record.declaredCapabilities.contains(capability) || !seen.add(capability))
                throw new SecurityException("Manifest capability mismatch");
        }
        if (seen.size() != record.declaredCapabilities.size())
            throw new SecurityException("Manifest capability inventory mismatch");
    }

    private static String readEntryPoint(File manifestFile) throws Exception {
        JSONObject wrapper = StrictJsonParser.parseObject(
            new String(Files.readAllBytes(manifestFile.toPath()), StandardCharsets.UTF_8), MAX_MANIFEST_BYTES);
        JSONObject manifest = StrictJsonParser.parseObject(wrapper.getString("signedPayload"), MAX_MANIFEST_BYTES);
        return safePath(manifest.getString("entryPoint"));
    }

    private static String safePath(String value) {
        if (value == null || !SAFE_PATH.matcher(value).matches() || value.contains("//")
                || value.endsWith("/") || value.indexOf('\\') >= 0 || value.startsWith("META-INF/"))
            throw new SecurityException("Unsafe package path");
        for (String part : value.split("/")) {
            if (part.isEmpty() || ".".equals(part) || "..".equals(part))
                throw new SecurityException("Unsafe package path segment");
        }
        return value;
    }

    private static String boundedId(String value) {
        if (value == null || value.length() > 128
                || !value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}"))
            throw new SecurityException("Invalid publisher identity");
        return value;
    }

    private static void requireKeys(JSONObject value, String... allowed) {
        Set<String> names = new HashSet<>();
        java.util.Collections.addAll(names, allowed);
        java.util.Iterator<String> keys = value.keys();
        while (keys.hasNext()) if (!names.contains(keys.next()))
            throw new SecurityException("Unknown manifest field");
        for (String name : allowed) if (!value.has(name))
            throw new SecurityException("Missing manifest field");
    }

    private static byte[] readBounded(InputStream input, int max) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = input.read(buffer)) != -1) {
            if (output.size() + read > max) throw new SecurityException("Manifest exceeds size limit");
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    private static byte[] decodeBase64(String value) {
        try {
            byte[] decoded = java.util.Base64.getDecoder().decode(value);
            if (decoded.length < 32 || decoded.length > 512) throw new SecurityException("Invalid signature size");
            return decoded;
        } catch (IllegalArgumentException invalid) {
            throw new SecurityException("Invalid publisher signature encoding", invalid);
        }
    }

    private static String sha256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) digest.update(buffer, 0, read);
        }
        return hex(digest.digest());
    }

    private static String hex(byte[] bytes) {
        StringBuilder value = new StringBuilder(bytes.length * 2);
        for (byte item : bytes) value.append(String.format(Locale.ROOT, "%02x", item & 0xff));
        return value.toString();
    }

    private static boolean constantTimeEquals(String left, String right) {
        return MessageDigest.isEqual(left.getBytes(StandardCharsets.US_ASCII),
            right.getBytes(StandardCharsets.US_ASCII));
    }

    private static void deleteTree(File root) {
        if (root == null || !root.exists()) return;
        File[] children = root.listFiles();
        if (children != null) for (File child : children) deleteTree(child);
        root.delete();
    }
}
