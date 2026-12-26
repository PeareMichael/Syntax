package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Non-authoritative ZIP payload inventory preflight.
 *
 * This class is deliberately NOT an admission or trust verifier: java.util.zip.ZipFile does
 * not expose enough local-header, external-attribute, overlap, encryption-flag or multi-disk
 * metadata to establish the complete SYNTAX ZIP security profile. Callers must not extract,
 * install, trust or execute a package based on this result. A future strict parser must replace
 * this preflight before production admission is enabled.
 */
public final class PluginZipInventoryPreflight {
    public static final long MAX_ARCHIVE_BYTES = 25L * 1024L * 1024L;
    public static final int MAX_ENTRIES = 205; // 200 payloads plus three metadata files and directories
    public static final long MAX_FILE_BYTES = 5L * 1024L * 1024L;
    public static final long MAX_TOTAL_PAYLOAD_BYTES = 50L * 1024L * 1024L;
    public static final long MAX_EXPANSION_RATIO = 100L;
    public static final int MAX_MANIFEST_BYTES = 64 * 1024;
    public static final int MAX_PUBLISHER_BYTES = 16 * 1024;
    private static final String MANIFEST = "manifest.json";
    private static final String PUBLISHER = "META-INF/syntax/publisher.json";
    private static final String SIGNATURE = "META-INF/syntax/publisher.sig";

    public static final class ExpectedFile {
        public final long size;
        public final String sha256;
        public ExpectedFile(long size, String sha256) {
            if (size < 0 || size > MAX_FILE_BYTES || sha256 == null
                    || !sha256.matches("[a-f0-9]{64}")) {
                throw new IllegalArgumentException("Invalid expected payload inventory entry");
            }
            this.size = size;
            this.sha256 = sha256;
        }
    }

    public static final class Result {
        public final boolean valid;
        public final String reason;
        public final long payloadBytes;
        public final int payloadFiles;
        private Result(boolean valid, String reason, long payloadBytes, int payloadFiles) {
            this.valid = valid;
            this.reason = reason;
            this.payloadBytes = payloadBytes;
            this.payloadFiles = payloadFiles;
        }
    }

    private PluginZipInventoryPreflight() {}

    public static Result inspect(File archive, Map<String, ExpectedFile> expected) {
        if (archive == null || expected == null) return fail("missing-input");
        if (!archive.isFile() || !archive.canRead()) return fail("archive-unreadable");
        long archiveBytes = archive.length();
        if (archiveBytes <= 0 || archiveBytes > MAX_ARCHIVE_BYTES) return fail("archive-size-limit");
        if (expected.size() > 200) return fail("payload-count-limit");

        Map<String, ExpectedFile> remaining = new HashMap<>(expected);
        Set<String> names = new HashSet<>();
        Set<String> folded = new HashSet<>();
        Set<String> filePaths = new HashSet<>();
        Set<String> directoryPaths = new HashSet<>();
        long payloadBytes = 0;
        int payloadFiles = 0;
        boolean manifest = false, publisher = false, signature = false;
        try (ZipFile zip = new ZipFile(archive)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            int count = 0;
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (++count > MAX_ENTRIES) return fail("entry-count-limit");
                String name = entry.getName();
                if (!safePath(name)) return fail("unsafe-entry-path");
                if (!names.add(name) || !folded.add(name.toLowerCase(Locale.ROOT))) {
                    return fail("duplicate-entry-path");
                }
                if (entry.isDirectory()) {
                    if (!name.startsWith("plugin/") || entry.getSize() != 0
                            || entry.getCompressedSize() != 0) return fail("unexpected-directory");
                    directoryPaths.add(name.substring(0, name.length() - 1));
                    continue;
                }
                if (entry.getMethod() != ZipEntry.STORED && entry.getMethod() != ZipEntry.DEFLATED) {
                    return fail("unsupported-compression");
                }
                long declaredSize = entry.getSize();
                long compressedSize = entry.getCompressedSize();
                if (declaredSize < 0 || compressedSize < 0) return fail("unknown-entry-size");
                if (declaredSize > MAX_FILE_BYTES && !name.equals(MANIFEST) && !name.equals(PUBLISHER)) {
                    return fail("entry-size-limit");
                }
                if (compressedSize == 0 && declaredSize > 0) return fail("invalid-expansion-ratio");
                if (compressedSize > 0 && declaredSize > compressedSize * MAX_EXPANSION_RATIO) {
                    return fail("expansion-ratio-limit");
                }

                if (name.equals(MANIFEST)) {
                    if (manifest || declaredSize > MAX_MANIFEST_BYTES) return fail("manifest-invalid");
                    manifest = true;
                } else if (name.equals(PUBLISHER)) {
                    if (publisher || declaredSize > MAX_PUBLISHER_BYTES) return fail("publisher-statement-invalid");
                    publisher = true;
                } else if (name.equals(SIGNATURE)) {
                    if (signature || declaredSize != 64) return fail("publisher-signature-invalid");
                    signature = true;
                } else {
                    if (!name.startsWith("plugin/") || name.length() <= "plugin/".length()) {
                        return fail("unexpected-archive-entry");
                    }
                    filePaths.add(name);
                    ExpectedFile wanted = remaining.remove(name);
                    if (wanted == null) return fail("undeclared-payload-file");
                    if (wanted.size != declaredSize) return fail("payload-size-mismatch");
                    payloadBytes += declaredSize;
                    payloadFiles++;
                    if (payloadBytes > MAX_TOTAL_PAYLOAD_BYTES) return fail("total-payload-size-limit");
                    String digest = digest(zip, entry, MAX_FILE_BYTES);
                    if (!wanted.sha256.equals(digest)) return fail("payload-digest-mismatch");
                    continue;
                }
                // Read bounded metadata fully so truncation/CRC failures are surfaced by ZipFile.
                consume(zip, entry, name.equals(MANIFEST) ? MAX_MANIFEST_BYTES
                        : name.equals(PUBLISHER) ? MAX_PUBLISHER_BYTES : 64);
            }
            if (!manifest || !publisher || !signature) return fail("required-metadata-missing");
            for (String filePath : filePaths) {
                if (directoryPaths.contains(filePath)) return fail("file-directory-collision");
                int slash = filePath.lastIndexOf('/');
                while (slash > 0) {
                    String parent = filePath.substring(0, slash);
                    if (filePaths.contains(parent)) return fail("file-directory-collision");
                    slash = parent.lastIndexOf('/');
                }
            }
            for (String directoryPath : directoryPaths) {
                if (filePaths.contains(directoryPath)) return fail("file-directory-collision");
            }
            if (!remaining.isEmpty()) return fail("missing-payload-file");
            if (payloadFiles != expected.size()) return fail("payload-inventory-mismatch");
            return new Result(true, "inventory-preflight-only-not-admitted", payloadBytes, payloadFiles);
        } catch (IOException | NoSuchAlgorithmException | RuntimeException invalid) {
            return fail("archive-read-failed");
        }
    }

    private static String digest(ZipFile zip, ZipEntry entry, long limit)
            throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = zip.getInputStream(entry)) {
            byte[] buffer = new byte[8192];
            long total = 0;
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > limit) throw new IOException("entry limit exceeded");
                digest.update(buffer, 0, read);
            }
            if (total != entry.getSize()) throw new IOException("entry size mismatch");
        }
        return hex(digest.digest());
    }

    private static void consume(ZipFile zip, ZipEntry entry, long limit) throws IOException {
        try (InputStream in = zip.getInputStream(entry)) {
            byte[] buffer = new byte[4096];
            long total = 0;
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > limit) throw new IOException("metadata limit exceeded");
            }
            if (total != entry.getSize()) throw new IOException("metadata size mismatch");
        }
    }

    private static boolean safePath(String name) {
        if (name == null || name.isEmpty() || name.length() > 240 || name.startsWith("/")
                || name.indexOf('\\\\') >= 0 || name.indexOf(':') >= 0
                || name.indexOf(0) >= 0) return false;
        String candidate = name.endsWith("/") ? name.substring(0, name.length() - 1) : name;
        if (candidate.isEmpty()) return false;
        for (String segment : candidate.split("/", -1)) {
            if (segment.isEmpty() || segment.equals(".") || segment.equals("..")
                    || segment.endsWith(".") || segment.endsWith(" ")
                    || !segment.matches("[A-Za-z0-9._-]+")) return false;
            String upper = segment.toUpperCase(Locale.ROOT);
            String deviceBase = upper.split("\\.", 2)[0];
            if (deviceBase.matches("CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]")) return false;
        }
        return true;
    }

    private static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) out.append(String.format(Locale.ROOT, "%02x", value & 0xff));
        return out.toString();
    }

    private static Result fail(String reason) { return new Result(false, reason, 0, 0); }
}
