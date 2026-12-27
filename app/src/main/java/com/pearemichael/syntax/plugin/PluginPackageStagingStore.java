package com.pearemichael.syntax.plugin;

import android.content.Context;

import java.io.File;
import java.io.InputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;

/**
 * Stores a verified, immutable-by-convention copy of an untrusted plugin package in app-private
 * storage. This class does not establish publisher trust, user consent, admission or installation.
 */
public final class PluginPackageStagingStore {
    public static final class StagedPackage {
        public final String stagingId;
        public final String sha256;
        public final long sizeBytes;
        private final File file;
        private final String storeToken;

        private StagedPackage(String stagingId, String sha256, long sizeBytes, File file, String storeToken) {
            this.stagingId = stagingId;
            this.sha256 = sha256;
            this.sizeBytes = sizeBytes;
            this.file = file;
            this.storeToken = storeToken;
        }

        /** Package-private access for the future host-owned installer and same-package tests. */
        File fileForHostInstaller() { return file; }

        /** Rechecks staged bytes immediately before a future consent or install action. */
        public boolean isIntact() throws IOException {
            return !Files.isSymbolicLink(file.toPath())
                    && Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS)
                    && file.length() == sizeBytes && sha256(file).equals(sha256);
        }
    }

    private static final Object LOCK = new Object();
    private final File directory;
    private final String storeToken = UUID.randomUUID().toString();
    private static final String LOCK_FILE = ".syntax-plugin-staging.lock";
    private static final int MAX_DIRECTORY_ENTRIES = 1024;

    public PluginPackageStagingStore(Context context) {
        if (context == null) throw new IllegalArgumentException("context is required");
        this.directory = new File(context.getApplicationContext().getFilesDir(),
                "syntax_plugin_packages/staged");
    }

    /** Package-private test seam; production must pass an app-private directory. */
    PluginPackageStagingStore(File directory) {
        if (directory == null) throw new IllegalArgumentException("directory is required");
        this.directory = directory;
    }

    /**
     * Copies a regular source file to a new private staging object. The source is never installed
     * directly. The final name is unpredictable and the final placement must be atomic.
     */
    public StagedPackage stage(File source, PluginPackageDescriptor descriptor) throws IOException {
        synchronized (LOCK) {
            ensurePrivateDirectory();
            return withCrossProcessLock(() -> stageLocked(source, descriptor));
        }
    }

    private StagedPackage stageLocked(File source, PluginPackageDescriptor descriptor) throws IOException {
        if (source == null || descriptor == null) throw new IllegalArgumentException("inputs are required");
        if (Files.isSymbolicLink(source.toPath())
                || !Files.isRegularFile(source.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Package source must be a regular non-link file");
        }
        if (descriptor.sizeBytes > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
            throw new IOException("Package exceeds archive size limit");
        }
        ensurePrivateDirectory();
        File root = directory.getCanonicalFile();
        File temporary = File.createTempFile("syntax-package-", ".part", root);
        File destination = new File(root, UUID.randomUUID().toString() + ".zip");
        boolean retained = false;
        try {
            MessageDigest digest = sha256Digest();
            long copied = 0L;
            if (!setOwnerOnly(temporary, false)) throw new IOException("Cannot restrict staged file permissions");
            try (InputStream input = Files.newInputStream(source.toPath(), LinkOption.NOFOLLOW_LINKS);
                    FileOutputStream output = new FileOutputStream(temporary, false)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    copied += read;
                    if (copied > descriptor.sizeBytes
                            || copied > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
                        throw new IOException("Package size limit exceeded while staging");
                    }
                    digest.update(buffer, 0, read);
                    output.write(buffer, 0, read);
                }
                output.flush();
                output.getFD().sync();
            }
            String actualDigest = toHex(digest.digest());
            if (copied != descriptor.sizeBytes || temporary.length() != descriptor.sizeBytes) {
                throw new IOException("Package size does not match descriptor");
            }
            if (!descriptor.sha256.equals(actualDigest)) {
                throw new IOException("Package digest does not match descriptor");
            }
            if (!root.equals(temporary.getCanonicalFile().getParentFile())
                    || !root.equals(destination.getCanonicalFile().getParentFile())) {
                throw new IOException("Staging path escaped private directory");
            }
            // Fail closed when the filesystem cannot guarantee atomic publication.
            Files.move(temporary.toPath(), destination.toPath(), StandardCopyOption.ATOMIC_MOVE);
            syncDirectory(root);
            if (Files.isSymbolicLink(destination.toPath())
                    || !Files.isRegularFile(destination.toPath(), LinkOption.NOFOLLOW_LINKS)
                    || destination.length() != descriptor.sizeBytes) {
                throw new IOException("Published staged package failed final validation");
            }
            if (!setOwnerOnly(destination, false)) throw new IOException("Cannot restrict published package permissions");
            StagedPackage result = new StagedPackage(destination.getName(), actualDigest, copied, destination, storeToken);
            writeJournal(result);
            retained = true;
            return result;
        } finally {
            Files.deleteIfExists(temporary.toPath());
            if (!retained) {
                boolean packageRemoved = Files.deleteIfExists(destination.toPath());
                boolean journalRemoved = Files.deleteIfExists(journalFile(destination.getName()).toPath());
                if (packageRemoved || journalRemoved) syncDirectory(root);
            }
        }
    }

    /** Reopens a staged package after process restart using its durable, digest-bound journal. */
    public StagedPackage recover(String stagingId) throws IOException {
        if (stagingId == null || !stagingId.matches("[a-f0-9-]{36}\\.zip")) {
            throw new IOException("Invalid staged package identifier");
        }
        synchronized (LOCK) {
            ensurePrivateDirectory();
            return withCrossProcessLock(() -> {
                File packageFile = new File(directory, stagingId);
                File journal = journalFile(stagingId);
                if (Files.isSymbolicLink(packageFile.toPath())
                        || Files.isSymbolicLink(journal.toPath())
                        || !Files.isRegularFile(packageFile.toPath(), LinkOption.NOFOLLOW_LINKS)
                        || !Files.isRegularFile(journal.toPath(), LinkOption.NOFOLLOW_LINKS)
                        || journal.length() > 128L) {
                    throw new IOException("Staged package journal or payload unavailable");
                }
                String[] fields = new String(readBoundedJournal(journal),
                        java.nio.charset.StandardCharsets.US_ASCII).split("\\n", -1);
                if (fields.length != 4 || !fields[3].isEmpty()
                        || !"SYNTAX-STAGE-1".equals(fields[0])
                        || !fields[1].matches("[a-f0-9]{64}")) {
                    throw new IOException("Staged package journal invalid");
                }
                long size;
                try { size = Long.parseLong(fields[2]); }
                catch (NumberFormatException invalid) { throw new IOException("Staged package journal invalid", invalid); }
                if (size <= 0 || size > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES
                        || packageFile.length() != size || !fields[1].equals(sha256(packageFile))) {
                    throw new IOException("Staged package journal integrity mismatch");
                }
                return new StagedPackage(stagingId, fields[1], size, packageFile, storeToken);
            });
        }
    }

    private void writeJournal(StagedPackage staged) throws IOException {
        File journal = journalFile(staged.stagingId);
        File temporary = File.createTempFile("syntax-package-record-", ".part", directory);
        try {
            if (!setOwnerOnly(temporary, false)) throw new IOException("Cannot restrict staging journal permissions");
            byte[] bytes = ("SYNTAX-STAGE-1\n" + staged.sha256 + "\n"
                    + staged.sizeBytes + "\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII);
            try (FileOutputStream output = new FileOutputStream(temporary, false)) {
                output.write(bytes);
                output.flush();
                output.getFD().sync();
            }
            Files.move(temporary.toPath(), journal.toPath(), StandardCopyOption.ATOMIC_MOVE);
            if (!setOwnerOnly(journal, false)) throw new IOException("Cannot restrict staging journal permissions");
            syncDirectory(directory);
        } finally {
            Files.deleteIfExists(temporary.toPath());
        }
    }

    private static byte[] readBoundedJournal(File journal) throws IOException {
        try (FileChannel channel = FileChannel.open(journal.toPath(),
                StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            ByteBuffer bytes = ByteBuffer.allocate(129);
            while (channel.read(bytes) != -1) {
                if (bytes.position() > 128) throw new IOException("Staging journal size limit exceeded");
            }
            return Arrays.copyOf(bytes.array(), bytes.position());
        }
    }

    private File journalFile(String stagingId) {
        return new File(directory, stagingId + ".record");
    }

    /**
     * Read-only recovery-queue check. Counts payloads and records without following links or
     * treating their presence as proof that either entry is safe to delete.
     */
    public boolean hasStagingArtifacts(String stagingId) throws IOException {
        if (stagingId == null || !stagingId.matches("[a-f0-9-]{36}\\.zip")) {
            throw new IOException("Invalid staged package identifier");
        }
        synchronized (LOCK) {
            ensurePrivateDirectory();
            File payload = new File(directory, stagingId);
            File record = journalFile(stagingId);
            // This is a display-only snapshot. The destructive cleanup path revalidates every
            // entry under the cross-process lock before acting, so a race here can only show
            // a stale queue row, never authorize deletion.
            return Files.exists(payload.toPath(), LinkOption.NOFOLLOW_LINKS)
                    || Files.exists(record.toPath(), LinkOption.NOFOLLOW_LINKS);
        }
    }

    /** Deletes only a staging object issued by this store instance and contained in its directory. */
    public boolean delete(StagedPackage staged) throws IOException {
        synchronized (LOCK) {
            ensurePrivateDirectory();
            return withCrossProcessLock(() -> deleteLocked(staged));
        }
    }

    private boolean deleteLocked(StagedPackage staged) throws IOException {
        if (staged == null) return false;
        if (!storeToken.equals(staged.storeToken)) throw new IOException("Staged package handle belongs to another store instance");
        File root = directory.getCanonicalFile();
        File candidate = staged.fileForHostInstaller().getCanonicalFile();
        if (!root.equals(candidate.getParentFile())
                || !candidate.getName().equals(staged.stagingId)
                || !staged.stagingId.matches("[a-f0-9-]{36}\\.zip")) {
            throw new IOException("Staged package does not belong to this store");
        }
        if (!candidate.exists()) return false;
        if (Files.isSymbolicLink(candidate.toPath())
                || !Files.isRegularFile(candidate.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Staged package file type is invalid");
        }
        boolean removed = Files.deleteIfExists(candidate.toPath());
        boolean journalRemoved = Files.deleteIfExists(journalFile(staged.stagingId).toPath());
        if (removed || journalRemoved) syncDirectory(directory);
        return removed;
    }

    /**
     * Removes a staged object only after its caller has verified a durable ROLLED_BACK
     * transaction. The staging journal is checked against the supplied transaction binding.
     * If a prior cleanup removed the payload but crashed before removing its record, this
     * method safely removes that matching orphan record. It never removes an unjournalled
     * payload or follows links.
     */
    public boolean deleteAfterRollback(String stagingId, String expectedSha256,
            long expectedSizeBytes) throws IOException {
        if (stagingId == null || !stagingId.matches("[a-f0-9-]{36}\\.zip")
                || expectedSha256 == null || !expectedSha256.matches("[a-f0-9]{64}")
                || expectedSizeBytes <= 0
                || expectedSizeBytes > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
            throw new IOException("Invalid rollback cleanup binding");
        }
        synchronized (LOCK) {
            ensurePrivateDirectory();
            return withCrossProcessLock(() -> {
                File payload = new File(directory, stagingId);
                File record = journalFile(stagingId);
                if (Files.isSymbolicLink(payload.toPath()) || Files.isSymbolicLink(record.toPath()))
                    throw new IOException("Rollback cleanup refuses linked staging entries");
                if (!record.exists()) {
                    if (payload.exists()) throw new IOException("Staged payload has no recovery journal");
                    return false;
                }
                if (!Files.isRegularFile(record.toPath(), LinkOption.NOFOLLOW_LINKS)
                        || record.length() > 128L)
                    throw new IOException("Rollback staging journal is invalid");
                String[] fields = new String(readBoundedJournal(record),
                        java.nio.charset.StandardCharsets.US_ASCII).split("\\n", -1);
                if (fields.length != 4 || !fields[3].isEmpty()
                        || !"SYNTAX-STAGE-1".equals(fields[0])
                        || !expectedSha256.equals(fields[1])
                        || !Long.toString(expectedSizeBytes).equals(fields[2]))
                    throw new IOException("Rollback staging journal does not match transaction");
                boolean payloadRemoved = false;
                if (payload.exists()) {
                    if (!Files.isRegularFile(payload.toPath(), LinkOption.NOFOLLOW_LINKS)
                            || payload.length() != expectedSizeBytes
                            || !expectedSha256.equals(sha256(payload)))
                        throw new IOException("Rollback staged payload failed integrity validation");
                    payloadRemoved = Files.deleteIfExists(payload.toPath());
                }
                boolean recordRemoved = Files.deleteIfExists(record.toPath());
                if (payloadRemoved || recordRemoved) syncDirectory(directory);
                return payloadRemoved;
            });
        }
    }

    private void ensurePrivateDirectory() throws IOException {
        if (Files.isSymbolicLink(directory.toPath())) throw new IOException("Staging directory is a link");
        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("Cannot create staging directory");
        }
        if (!Files.isDirectory(directory.toPath(), LinkOption.NOFOLLOW_LINKS)
                || !directory.canWrite()) throw new IOException("Staging directory is invalid");
        if (!setOwnerOnly(directory, true)) throw new IOException("Cannot restrict staging directory permissions");
        File canonical = directory.getCanonicalFile();
        if (!directory.getAbsoluteFile().toPath().normalize().equals(canonical.toPath())) {
            throw new IOException("Staging directory path is not canonical");
        }
    }

    private interface IoOperation<T> { T run() throws IOException; }

    /** Serializes independent app processes and recovers abandoned partial files safely. */
    private <T> T withCrossProcessLock(IoOperation<T> operation) throws IOException {
        File lockFile = new File(directory, LOCK_FILE);
        if (Files.isSymbolicLink(lockFile.toPath())) throw new IOException("Staging lock is a link");
        try (FileChannel channel = FileChannel.open(lockFile.toPath(),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS)) {
            if (!setOwnerOnly(lockFile, false)) throw new IOException("Cannot restrict staging lock permissions");
            channel.force(true);
            syncDirectory(directory);
            try (FileLock ignored = channel.lock()) {
                cleanupAbandonedPartFiles();
                return operation.run();
            }
        }
    }

    /** Recover abandoned partial writes under the OS lock; preserve final orphans for transaction-aware review. */
    private void cleanupAbandonedPartFiles() throws IOException {
        boolean changed = false;
        File[] entries = directory.listFiles();
        if (entries == null) throw new IOException("Cannot enumerate staging directory");
        if (entries.length > MAX_DIRECTORY_ENTRIES)
            throw new IOException("Staging directory entry limit exceeded");
        for (File entry : entries) {
            String name = entry.getName();
            if (name.startsWith("syntax-package-") && name.endsWith(".part")) {
                if (Files.isSymbolicLink(entry.toPath())
                        || !Files.isRegularFile(entry.toPath(), LinkOption.NOFOLLOW_LINKS)) {
                    throw new IOException("Abandoned staging entry has unexpected file type");
                }
                changed |= Files.deleteIfExists(entry.toPath());
            }
        }
        entries = directory.listFiles();
        if (entries == null) throw new IOException("Cannot enumerate staging directory");
        for (File entry : entries) {
            String name = entry.getName();
            if (name.matches("[a-f0-9-]{36}\\.zip")) {
                File journal = journalFile(name);
                if (Files.isSymbolicLink(entry.toPath()) || Files.isSymbolicLink(journal.toPath())) {
                    throw new IOException("Staged package recovery entry is a link");
                }
                if (!journal.isFile()) {
                    // A final payload may still be referenced by the transaction journal.
                    // Only the coordinator can establish that rollback permits deletion.
                    continue;
                }
            } else if (name.matches("[a-f0-9-]{36}\\.zip\\.record")) {
                String packageName = name.substring(0, name.length() - ".record".length());
                File payload = new File(directory, packageName);
                if (Files.isSymbolicLink(entry.toPath())) throw new IOException("Staging journal is a link");
                if (!payload.isFile()) {
                    // Preserve the orphan record as evidence; transaction-aware recovery owns disposition.
                    continue;
                }
            }
        }
        if (changed) syncDirectory(directory);
    }

    /**
     * Persists directory-entry changes after atomic publication/deletion. If the platform cannot
     * open and sync this app-private directory, the operation fails closed rather than claiming
     * crash durability that the filesystem has not confirmed.
     */
    private static void syncDirectory(File directory) throws IOException {
        try (FileChannel channel = FileChannel.open(directory.toPath(), StandardOpenOption.READ,
                LinkOption.NOFOLLOW_LINKS)) {
            channel.force(true);
        } catch (UnsupportedOperationException unsupported) {
            throw new IOException("Filesystem does not support durable directory sync", unsupported);
        }
    }

    /** Restricts app-private staging objects to the current OS account. */
    private static boolean setOwnerOnly(File file, boolean directory) {
        return file.setReadable(false, false) && file.setWritable(false, false)
                && file.setExecutable(false, false)
                && file.setReadable(true, true) && file.setWritable(true, true)
                && (!directory || file.setExecutable(true, true));
    }

    private static String sha256(File file) throws IOException {
        MessageDigest digest = sha256Digest();
        try (InputStream input = Files.newInputStream(file.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) digest.update(buffer, 0, read);
        }
        return toHex(digest.digest());
    }

    private static MessageDigest sha256Digest() throws IOException {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException impossible) { throw new IOException("SHA-256 unavailable", impossible); }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder value = new StringBuilder(bytes.length * 2);
        for (byte item : bytes) value.append(String.format("%02x", item & 0xff));
        return value.toString();
    }
}
