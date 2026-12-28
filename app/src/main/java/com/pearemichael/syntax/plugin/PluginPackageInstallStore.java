package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Private immutable storage for admitted-but-disabled packages; never loads or executes code. */
final class PluginPackageInstallStore {
    private final File directory;
    PluginPackageInstallStore(File directory) {
        if (directory == null) throw new IllegalArgumentException("private directory required");
        this.directory = directory;
    }

    File installDisabled(PluginPackageStagingStore.StagedPackage staged,
            PluginPackageDescriptor descriptor, PluginRecord record) throws IOException {
        if (staged == null || descriptor == null || record == null
                || !record.id.equals(descriptor.pluginId)
                || !record.packageName.equals(descriptor.packageName)
                || !record.version.equals(descriptor.version)
                || !staged.sha256.equals(descriptor.sha256)
                || staged.sizeBytes != descriptor.sizeBytes || !staged.isIntact())
            throw new IOException("Staged package does not match verified install evidence");
        ensureDirectory();
        File root = directory.getCanonicalFile();
        File target = new File(root, record.id + "-" + record.version + "-" + descriptor.sha256 + ".zip");
        if (!root.equals(target.getCanonicalFile().getParentFile()))
            throw new IOException("Installed package path escaped private storage");
        if (target.exists() || Files.isSymbolicLink(target.toPath())) {
            verify(target, descriptor);
            if (!ownerOnly(target, false))
                throw new IOException("Cannot confirm private permissions on existing installed package");
            return target;
        }
        File temporary = File.createTempFile("syntax-plugin-install-", ".part", root);
        boolean moved = false;
        try {
            if (!ownerOnly(temporary, false))
                throw new IOException("Cannot restrict temporary package permissions");
            MessageDigest digest = sha256();
            long size = 0L;
            try (InputStream in = Files.newInputStream(staged.fileForHostInstaller().toPath(), LinkOption.NOFOLLOW_LINKS);
                 FileOutputStream out = new FileOutputStream(temporary, false)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    size += count;
                    if (size > descriptor.sizeBytes || size > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES)
                        throw new IOException("Installed package exceeded verified size");
                    digest.update(buffer, 0, count);
                    out.write(buffer, 0, count);
                }
                out.flush();
                out.getFD().sync();
            }
            if (size != descriptor.sizeBytes || !descriptor.sha256.equals(hex(digest.digest()))
                    || !staged.isIntact())
                throw new IOException("Installed package failed final digest/size verification");
            Files.move(temporary.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE);
            moved = true;
            syncDirectory(root);
            if (!ownerOnly(target, false)) throw new IOException("Cannot restrict installed package permissions");
            verify(target, descriptor);
            return target;
        } finally {
            Files.deleteIfExists(temporary.toPath());
        }
    }

    boolean verifyInstalled(PluginRecord record, PluginPackageDescriptor descriptor) throws IOException {
        if (record == null || descriptor == null || !record.id.equals(descriptor.pluginId)
                || !record.packageName.equals(descriptor.packageName)
                || !record.version.equals(descriptor.version)) return false;
        ensureDirectory();
        File root = directory.getCanonicalFile();
        File file = new File(root, record.id + "-" + record.version + "-" + descriptor.sha256 + ".zip");
        if (!root.equals(file.getCanonicalFile().getParentFile())
                || Files.isSymbolicLink(file.toPath())
                || !Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS)) return false;
        if (!ownerOnly(file, false)) throw new IOException("Installed package file is not private");
        verify(file, descriptor);
        return true;
    }

    /** Finds the single current-version package using its filename-bound digest. */
    PluginPackageDescriptor findInstalledDescriptor(PluginRecord record) throws IOException {
        if (record == null) throw new IllegalArgumentException("plugin record is required");
        ensureDirectory();
        File root = directory.getCanonicalFile();
        File[] entries = directory.listFiles();
        if (entries == null || entries.length > 512) {
            throw new IOException("Installed package directory is unavailable or exceeds its entry limit");
        }
        String prefix = record.id + "-" + record.version + "-";
        PluginPackageDescriptor found = null;
        for (File entry : entries) {
            String name = entry.getName();
            if (!name.startsWith(prefix) || !name.endsWith(".zip")) continue;
            String digest = name.substring(prefix.length(), name.length() - 4);
            if (!digest.matches("[a-f0-9]{64}")) {
                throw new IOException("Installed package filename is not digest-bound");
            }
            if (!root.equals(entry.getCanonicalFile().getParentFile())
                    || Files.isSymbolicLink(entry.toPath())
                    || !Files.isRegularFile(entry.toPath(), LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("Installed package candidate is not a regular private file");
            }
            if (found != null) throw new IOException("More than one installed package matches this plugin version");
            long size = Files.size(entry.toPath());
            if (size > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
                throw new IOException("Installed package exceeds the host archive limit");
            }
            found = new PluginPackageDescriptor(record.id, record.packageName, record.version,
                    digest, size);
            if (!ownerOnly(entry, false)) throw new IOException("Installed package file is not private");
            verify(entry, found);
        }
        return found;
    }

    /**
     * Removes every retained immutable version for this exact plugin ID. Validate the complete
     * matching set before deleting anything, so tampered or linked historical bytes block
     * uninstall and remain available for safe retry/investigation.
     */
    int removeAllInstalledVersions(PluginRecord record) throws IOException {
        if (record == null) throw new IllegalArgumentException("plugin record is required");
        ensureDirectory();
        File root = directory.getCanonicalFile();
        File[] entries = directory.listFiles();
        if (entries == null || entries.length > 512)
            throw new IOException("Installed package directory is unavailable or exceeds its entry limit");
        String prefix = record.id + "-";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                java.util.regex.Pattern.quote(record.id)
                + "-((?:0|[1-9][0-9]*)\\.(?:0|[1-9][0-9]*)\\.(?:0|[1-9][0-9]*))-([a-f0-9]{64})\\.zip");
        java.util.List<File> verified = new java.util.ArrayList<>();
        for (File entry : entries) {
            String name = entry.getName();
            if (!name.startsWith(prefix)) continue;
            java.util.regex.Matcher match = pattern.matcher(name);
            if (!match.matches())
                throw new IOException("Installed package filename for this plugin is not version/digest-bound");
            if (!root.equals(entry.getCanonicalFile().getParentFile())
                    || Files.isSymbolicLink(entry.toPath())
                    || !Files.isRegularFile(entry.toPath(), LinkOption.NOFOLLOW_LINKS))
                throw new IOException("Historical installed package is not a private regular file");
            long size = Files.size(entry.toPath());
            if (size <= 0 || size > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES)
                throw new IOException("Historical installed package size is invalid");
            PluginPackageDescriptor descriptor = new PluginPackageDescriptor(
                    record.id, record.packageName, match.group(1), match.group(2), size);
            if (!ownerOnly(entry, false))
                throw new IOException("Historical installed package file is not private");
            verify(entry, descriptor);
            verified.add(entry);
        }
        for (File entry : verified) {
            if (!Files.deleteIfExists(entry.toPath()))
                throw new IOException("Could not remove a verified retained plugin package");
        }
        if (!verified.isEmpty()) syncDirectory(root);
        return verified.size();
    }

    /** Returns the exact verified immutable package file for read-only preflight. */
    File installedFile(PluginRecord record, PluginPackageDescriptor descriptor) throws IOException {
        if (!verifyInstalled(record, descriptor)) {
            throw new IOException("Installed package failed digest verification");
        }
        File root = directory.getCanonicalFile();
        File file = new File(root,
                record.id + "-" + record.version + "-" + descriptor.sha256 + ".zip");
        if (!root.equals(file.getCanonicalFile().getParentFile())
                || Files.isSymbolicLink(file.toPath())
                || !Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Installed package path is not a private regular file");
        }
        return file;
    }

    /**
     * Removes the exact candidate package only when it is absent or its complete digest-bound
     * file verifies. A present but invalid path is a recovery failure, never a silent cleanup skip.
     */
    boolean removeInstalledIfPresentVerified(PluginRecord record,
            PluginPackageDescriptor descriptor) throws IOException {
        ensureDirectory();
        File root = directory.getCanonicalFile();
        File file = new File(root,
                record.id + "-" + record.version + "-" + descriptor.sha256 + ".zip");
        if (!root.equals(file.getCanonicalFile().getParentFile())) {
            throw new IOException("Installed package path escaped its private store");
        }
        if (!Files.exists(file.toPath(), LinkOption.NOFOLLOW_LINKS)
                && !Files.isSymbolicLink(file.toPath())) return false;
        if (!root.equals(file.getCanonicalFile().getParentFile())
                || Files.isSymbolicLink(file.toPath())
                || !Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Installed superseded package path is invalid");
        }
        if (!ownerOnly(file, false))
            throw new IOException("Installed superseded package file is not private");
        verify(file, descriptor);
        if (!Files.deleteIfExists(file.toPath()))
            throw new IOException("Verified superseded package could not be removed");
        syncDirectory(root);
        return true;
    }

    boolean removeInstalled(PluginRecord record, PluginPackageDescriptor descriptor) throws IOException {
        if (!verifyInstalled(record, descriptor)) return false;
        File file = new File(directory.getCanonicalFile(),
                record.id + "-" + record.version + "-" + descriptor.sha256 + ".zip");
        return Files.deleteIfExists(file.toPath());
    }

    private void ensureDirectory() throws IOException {
        if (Files.isSymbolicLink(directory.toPath()))
            throw new IOException("Installed package directory cannot be a symbolic link");
        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory())
            throw new IOException("Cannot create installed package directory");
        if (!Files.isDirectory(directory.toPath(), LinkOption.NOFOLLOW_LINKS)
                || !ownerOnly(directory, true)
                || !directory.getAbsoluteFile().toPath().normalize().equals(directory.getCanonicalFile().toPath()))
            throw new IOException("Installed package directory is not private and canonical");
    }

    private static void verify(File file, PluginPackageDescriptor descriptor) throws IOException {
        if (Files.isSymbolicLink(file.toPath())
                || !Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS)
                || file.length() != descriptor.sizeBytes)
            throw new IOException("Installed package file is invalid");
        MessageDigest digest = sha256();
        try (InputStream in = Files.newInputStream(file.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) digest.update(buffer, 0, count);
        }
        if (!descriptor.sha256.equals(hex(digest.digest())))
            throw new IOException("Installed package digest mismatch");
    }

    private static MessageDigest sha256() throws IOException {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException error) { throw new IOException("SHA-256 unavailable", error); }
    }
    private static String hex(byte[] bytes) {
        StringBuilder value = new StringBuilder(64);
        for (byte b : bytes) value.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
        return value.toString();
    }
    private static boolean ownerOnly(File file, boolean directory) {
        return file.setReadable(false, false) && file.setWritable(false, false)
                && file.setExecutable(false, false) && file.setReadable(true, true)
                && file.setWritable(true, true) && (!directory || file.setExecutable(true, true));
    }
    private static void syncDirectory(File directory) throws IOException {
        try (java.nio.channels.FileChannel channel = java.nio.channels.FileChannel.open(
                directory.toPath(), StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            channel.force(true);
        } catch (UnsupportedOperationException error) {
            throw new IOException("Installed package directory sync unavailable", error);
        }
    }
}
