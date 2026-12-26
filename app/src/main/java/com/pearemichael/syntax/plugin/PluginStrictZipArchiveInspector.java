package com.pearemichael.syntax.plugin;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * Strict, bounded ZIP structure and payload inventory inspector for SYNTAX package candidates.
 *
 * This validates archive structure and byte inventory only. It does not parse the manifest,
 * verify publisher signatures, establish trust, obtain consent, install, or execute a package.
 * Callers must keep those gates separate and must never treat this result as admission approval.
 */
public final class PluginStrictZipArchiveInspector {
    public static final long MAX_ARCHIVE_BYTES = 25L * 1024L * 1024L;
    public static final int MAX_ENTRIES = 205;
    public static final long MAX_FILE_BYTES = 5L * 1024L * 1024L;
    public static final long MAX_TOTAL_PAYLOAD_BYTES = 50L * 1024L * 1024L;
    public static final long MAX_EXPANSION_RATIO = 100L;
    public static final int MAX_MANIFEST_BYTES = 64 * 1024;
    public static final int MAX_PUBLISHER_BYTES = 16 * 1024;
    private static final int EOCD = 0x06054b50;
    private static final int CENTRAL = 0x02014b50;
    private static final int LOCAL = 0x04034b50;
    private static final int DESCRIPTOR = 0x08074b50;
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

    private static final class Entry {
        String name;
        byte[] nameBytes;
        int flags, method, madeBy;
        long crc, compressed, uncompressed, localOffset, externalAttributes;
        boolean directory;
        long dataStart, recordEnd;
    }

    private PluginStrictZipArchiveInspector() {}

    public static Result inspect(File archive, Map<String, ExpectedFile> expected) {
        if (archive == null || expected == null) return fail("missing-input");
        if (!archive.isFile() || !archive.canRead()) return fail("archive-unreadable");
        long length = archive.length();
        if (length < 22 || length > MAX_ARCHIVE_BYTES) return fail("archive-size-limit");
        if (expected.size() > 200) return fail("payload-count-limit");
        try (RandomAccessFile file = new RandomAccessFile(archive, "r")) {
            long eocdOffset = findEocd(file, length);
            if (eocdOffset < 0) return fail("end-record-invalid");
            file.seek(eocdOffset);
            byte[] eocd = read(file, 22);
            if (u32(eocd, 0) != EOCD) return fail("end-record-invalid");
            int disk = u16(eocd, 4), centralDisk = u16(eocd, 6);
            int diskEntries = u16(eocd, 8), totalEntries = u16(eocd, 10);
            long centralSize = u32(eocd, 12), centralOffset = u32(eocd, 16);
            int commentLength = u16(eocd, 20);
            if (disk != 0 || centralDisk != 0 || diskEntries != totalEntries
                    || totalEntries > MAX_ENTRIES) return fail("multi-disk-or-entry-limit");
            if (centralOffset == 0xffffffffL || centralSize == 0xffffffffL
                    || totalEntries == 0xffff) return fail("zip64-not-supported");
            if (eocdOffset + 22L + commentLength != length
                    || centralOffset + centralSize != eocdOffset) return fail("central-directory-bounds");
            List<Entry> entries = readCentral(file, centralOffset, centralSize, totalEntries);
            if (entries == null) return fail("central-directory-invalid");
            Set<String> exact = new HashSet<>(), folded = new HashSet<>();
            Set<String> files = new HashSet<>(), directories = new HashSet<>();
            List<Entry> physical = new ArrayList<>(entries);
            Collections.sort(physical, Comparator.comparingLong(e -> e.localOffset));
            long previousEnd = 0;
            for (Entry entry : physical) {
                if (!safePath(entry.name) || !exact.add(entry.name)
                        || !folded.add(entry.name.toLowerCase(Locale.ROOT))) {
                    return fail("unsafe-or-duplicate-path");
                }
                if (entry.localOffset != previousEnd || entry.localOffset >= centralOffset) {
                    return fail("overlapping-or-unreferenced-local-data");
                }
                String localFailure = inspectLocal(file, entry, centralOffset);
                if (localFailure != null) return fail(localFailure);
                previousEnd = entry.recordEnd;
                if (entry.directory) {
                    if (!entry.name.startsWith("plugin/") || entry.uncompressed != 0
                            || entry.compressed != 0) return fail("unexpected-directory");
                    directories.add(entry.name.substring(0, entry.name.length() - 1));
                } else if (entry.name.equals(MANIFEST) || entry.name.equals(PUBLISHER)
                        || entry.name.equals(SIGNATURE)) {
                    // Required metadata is structurally checked here; semantics and signature
                    // verification belong to separate validators.
                } else {
                    if (!entry.name.startsWith("plugin/") || entry.name.length() <= 7) {
                        return fail("unexpected-archive-entry");
                    }
                    files.add(entry.name);
                }
            }
            if (previousEnd != centralOffset) return fail("local-central-gap-or-overlap");
            for (String path : files) {
                int slash = path.lastIndexOf('/');
                while (slash > 0) {
                    String parent = path.substring(0, slash);
                    if (files.contains(parent)) return fail("file-directory-collision");
                    slash = parent.lastIndexOf('/');
                }
                if (directories.contains(path)) return fail("file-directory-collision");
            }
            for (String path : directories) if (files.contains(path)) return fail("file-directory-collision");

            Map<String, ExpectedFile> remaining = new HashMap<>(expected);
            boolean manifest = false, publisher = false, signature = false;
            long payloadBytes = 0;
            int payloadFiles = 0;
            for (Entry entry : entries) {
                if (entry.directory) continue;
                if (entry.name.equals(MANIFEST)) {
                    if (manifest || entry.uncompressed > MAX_MANIFEST_BYTES) return fail("manifest-invalid");
                    manifest = true;
                    if (readPayload(file, entry, MAX_MANIFEST_BYTES) == null) return fail("manifest-payload-invalid");
                } else if (entry.name.equals(PUBLISHER)) {
                    if (publisher || entry.uncompressed > MAX_PUBLISHER_BYTES) return fail("publisher-statement-invalid");
                    publisher = true;
                    if (readPayload(file, entry, MAX_PUBLISHER_BYTES) == null) return fail("publisher-payload-invalid");
                } else if (entry.name.equals(SIGNATURE)) {
                    if (signature || entry.uncompressed != 64) return fail("publisher-signature-invalid");
                    signature = true;
                    if (readPayload(file, entry, 64) == null) return fail("publisher-signature-payload-invalid");
                } else {
                    ExpectedFile wanted = remaining.remove(entry.name);
                    if (wanted == null) return fail("undeclared-payload-file");
                    if (wanted.size != entry.uncompressed) return fail("payload-size-mismatch");
                    payloadBytes += entry.uncompressed;
                    payloadFiles++;
                    if (payloadBytes > MAX_TOTAL_PAYLOAD_BYTES) return fail("total-payload-size-limit");
                    byte[] payload = readPayload(file, entry, MAX_FILE_BYTES);
                    if (payload == null) return fail("payload-integrity-failed");
                    if (!wanted.sha256.equals(sha256(payload))) return fail("payload-digest-mismatch");
                }
            }
            if (!manifest || !publisher || !signature) return fail("required-metadata-missing");
            if (!remaining.isEmpty()) return fail("missing-payload-file");
            if (payloadFiles != expected.size()) return fail("payload-inventory-mismatch");
            return new Result(true, "strict-zip-structure-and-inventory-valid-not-admitted",
                    payloadBytes, payloadFiles);
        } catch (IOException | RuntimeException invalid) {
            return fail("archive-read-failed");
        }
    }

    private static List<Entry> readCentral(RandomAccessFile file, long offset, long size, int count)
            throws IOException {
        List<Entry> entries = new ArrayList<>();
        long cursor = offset, end = offset + size;
        for (int i = 0; i < count; i++) {
            if (cursor + 46 > end) return null;
            file.seek(cursor);
            byte[] header = read(file, 46);
            if (u32(header, 0) != CENTRAL) return null;
            Entry e = new Entry();
            e.madeBy = u16(header, 4);
            int needed = u16(header, 6);
            e.flags = u16(header, 8);
            e.method = u16(header, 10);
            e.crc = u32(header, 16);
            e.compressed = u32(header, 20);
            e.uncompressed = u32(header, 24);
            int nameLength = u16(header, 28), extraLength = u16(header, 30);
            int commentLength = u16(header, 32), diskStart = u16(header, 34);
            e.externalAttributes = u32(header, 38);
            e.localOffset = u32(header, 42);
            long next = cursor + 46L + nameLength + extraLength + commentLength;
            if (next > end || nameLength == 0 || diskStart != 0 || needed > 20
                    || e.compressed == 0xffffffffL || e.uncompressed == 0xffffffffL
                    || e.localOffset == 0xffffffffL || extraLength != 0 || commentLength != 0) return null;
            e.nameBytes = new byte[nameLength];
            file.seek(cursor + 46);
            file.readFully(e.nameBytes);
            e.name = decodeName(e.nameBytes, e.flags);
            if (e.name == null) return null;
            if ((e.flags & ~0x080e) != 0 || (e.flags & 1) != 0 || (e.flags & 0x40) != 0
                    || (e.flags & 0x2000) != 0) return null;
            if (e.method != 0 && e.method != 8) return null;
            if (e.uncompressed > MAX_FILE_BYTES && !e.name.equals(MANIFEST)
                    && !e.name.equals(PUBLISHER)) return null;
            if (e.compressed > MAX_ARCHIVE_BYTES || (e.compressed == 0 && e.uncompressed > 0)
                    || (e.compressed > 0 && e.uncompressed > e.compressed * MAX_EXPANSION_RATIO)) return null;
            if (e.method == 0 && e.compressed != e.uncompressed) return null;
            int host = (e.madeBy >>> 8) & 0xff;
            int unixMode = (int) ((e.externalAttributes >>> 16) & 0xffff);
            int type = unixMode & 0170000;
            e.directory = e.name.endsWith("/");
            if (host == 3 && type != 0 && type != (e.directory ? 0040000 : 0100000)) return null;
            if (e.directory && type == 0100000) return null;
            entries.add(e);
            cursor = next;
        }
        return cursor == end ? entries : null;
    }

    private static String inspectLocal(RandomAccessFile file, Entry e, long centralOffset)
            throws IOException {
        if (e.localOffset + 30 > centralOffset) return "local-header-bounds";
        file.seek(e.localOffset);
        byte[] h = read(file, 30);
        if (u32(h, 0) != LOCAL) return "local-header-invalid";
        int flags = u16(h, 6), method = u16(h, 8);
        long crc = u32(h, 14), compressed = u32(h, 18), uncompressed = u32(h, 22);
        int nameLength = u16(h, 26), extraLength = u16(h, 28);
        long dataStart = e.localOffset + 30L + nameLength + extraLength;
        if (flags != e.flags || method != e.method || nameLength != e.nameBytes.length
                || extraLength != 0 || dataStart + e.compressed > centralOffset) return "local-central-mismatch";
        byte[] localName = new byte[nameLength];
        file.seek(e.localOffset + 30);
        file.readFully(localName);
        if (!MessageDigest.isEqual(localName, e.nameBytes)) return "local-name-mismatch";
        boolean descriptor = (flags & 8) != 0;
        if (!descriptor && (crc != e.crc || compressed != e.compressed || uncompressed != e.uncompressed)) {
            return "local-size-or-crc-mismatch";
        }
        if (descriptor && !((crc == 0 && compressed == 0 && uncompressed == 0)
                || (crc == e.crc && compressed == e.compressed && uncompressed == e.uncompressed))) {
            return "local-descriptor-header-mismatch";
        }
        long recordEnd = dataStart + e.compressed;
        if (descriptor) {
            file.seek(recordEnd);
            long first = readU32(file);
            if (first == DESCRIPTOR) {
                long dcrc = readU32(file), dcomp = readU32(file), duncomp = readU32(file);
                if (dcrc != e.crc || dcomp != e.compressed || duncomp != e.uncompressed) {
                    return "data-descriptor-mismatch";
                }
                recordEnd += 16;
            } else {
                long dcomp = readU32(file), duncomp = readU32(file);
                if (first != e.crc || dcomp != e.compressed || duncomp != e.uncompressed) {
                    return "data-descriptor-mismatch";
                }
                recordEnd += 12;
            }
        }
        if (recordEnd > centralOffset) return "local-record-bounds";
        e.dataStart = dataStart;
        e.recordEnd = recordEnd;
        return null;
    }

    private static byte[] readPayload(RandomAccessFile file, Entry e, long limit)
            throws IOException {
        if (e.uncompressed > limit || e.compressed > MAX_ARCHIVE_BYTES) return null;
        byte[] compressed = new byte[(int) e.compressed];
        file.seek(e.dataStart);
        file.readFully(compressed);
        byte[] output;
        if (e.method == 0) {
            output = compressed;
        } else {
            Inflater inflater = new Inflater(true);
            inflater.setInput(compressed);
            ByteArrayOutputStream out = new ByteArrayOutputStream((int) Math.min(e.uncompressed, 8192));
            byte[] buffer = new byte[8192];
            try {
                while (!inflater.finished()) {
                    int n = inflater.inflate(buffer);
                    if (n > 0) {
                        if ((long) out.size() + n > limit || (long) out.size() + n > e.uncompressed) return null;
                        out.write(buffer, 0, n);
                    } else if (inflater.needsDictionary() || inflater.needsInput()) {
                        break;
                    } else {
                        return null;
                    }
                }
                if (!inflater.finished() || inflater.getRemaining() != 0) return null;
                output = out.toByteArray();
            } catch (DataFormatException invalid) {
                return null;
            } finally {
                inflater.end();
            }
        }
        if (output.length != e.uncompressed) return null;
        CRC32 crc = new CRC32();
        crc.update(output);
        if (crc.getValue() != e.crc) return null;
        return output;
    }

    private static long findEocd(RandomAccessFile file, long length) throws IOException {
        int tailLength = (int) Math.min(length, 65557);
        byte[] tail = new byte[tailLength];
        file.seek(length - tailLength);
        file.readFully(tail);
        for (int i = tail.length - 22; i >= 0; i--) {
            if (u32(tail, i) == EOCD) {
                int comment = u16(tail, i + 20);
                if (i + 22 + comment == tail.length) return length - tailLength + i;
            }
        }
        return -1;
    }

    private static String decodeName(byte[] bytes, int flags) {
        if ((flags & 0x0800) == 0) {
            for (byte value : bytes) if ((value & 0x80) != 0) return null;
            return new String(bytes, StandardCharsets.US_ASCII);
        }
        try {
            return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException invalid) {
            return null;
        }
    }

    private static boolean safePath(String name) {
        if (name == null || name.isEmpty() || name.length() > 240 || name.startsWith("/")
                || name.indexOf('\\') >= 0 || name.indexOf(':') >= 0 || name.indexOf(0) >= 0) return false;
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

    private static byte[] read(RandomAccessFile file, int count) throws IOException {
        byte[] bytes = new byte[count];
        file.readFully(bytes);
        return bytes;
    }
    private static int u16(byte[] b, int o) {
        return (b[o] & 255) | ((b[o + 1] & 255) << 8);
    }
    private static long u32(byte[] b, int o) {
        return ((long) b[o] & 255) | (((long) b[o + 1] & 255) << 8)
                | (((long) b[o + 2] & 255) << 16) | (((long) b[o + 3] & 255) << 24);
    }
    private static long readU32(RandomAccessFile file) throws IOException {
        return u32(read(file, 4), 0);
    }
    private static String sha256(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder hex = new StringBuilder(64);
            for (byte value : digest) hex.append(String.format(Locale.ROOT, "%02x", value & 255));
            return hex.toString();
        } catch (Exception impossible) {
            throw new IllegalStateException(impossible);
        }
    }
    private static Result fail(String reason) { return new Result(false, reason, 0, 0); }
}
