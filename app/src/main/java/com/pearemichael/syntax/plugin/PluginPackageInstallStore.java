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

    /**
     * Resolves the unique immutable package for a specific metadata version. The digest is
     * taken from the host-generated filename and then recomputed from the bytes; callers must
     * still re-run manifest, publisher-signature and current-trust verification before rollback.
     */
    PluginPackageDescriptor findInstalledDescriptor(PluginRecord record) throws IOException {
        if (record == null) throw new IllegalArgumentException("plugin record required");
        ensureDirectory();
        File root = directory.getCanonicalFile();
        File[] entries = root.listFiles();
        if (entries == null || entries.length > 512)
            throw new IOException("Installed package directory unavailable or over entry limit");
        String prefix = record.id + "-" + record.version + "-";
        File match = null;
        String digest = null;
        for (File entry : entries) {
            String name = entry.getName();
            if (!name.startsWith(prefix) || !name.endsWith(".zip")) continue;
            String candidateDigest = name.substring(prefix.length(), name.length() - 4);
            if (!candidateDigest.matches("[a-f0-9]{64}")) continue;
            if (match != null) throw new IOException("Multiple installed packages match the requested version");
            match = entry;
            digest = candidateDigest;
        }
        if (match == null || Files.isSymbolicLink(match.toPath())
                || !Files.isRegularFile(match.toPath(), LinkOption.NOFOLLOW_LINKS)
                || !root.equals(match.getCanonicalFile().getParentFile()))
            throw new IOException("Installed package for requested version is unavailable");
        PluginPackageDescriptor descriptor = new PluginPackageDescriptor(record.id,
                record.packageName, record.version, digest, Files.size(match.toPath()));
        verify(match, descriptor);
        return descriptor;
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

    /** Returns the exact verified immutable package file for host-side read-only inspection. */
    File installedFile(PluginRecord record, PluginPackageDescriptor descriptor) throws IOException {
        if (!verifyInstalled(record, descriptor))
            throw new IOException("Installed package failed integrity verification");
        File root = directory.getCanonicalFile();
        File file = new File(root, record.id + "-" + record.version + "-" + descriptor.sha256 + ".zip");
        if (!root.equals(file.getCanonicalFile().getParentFile())
                || Files.isSymbolicLink(file.toPath())
                || !Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS))
            throw new IOException("Installed package path is invalid");
        return file;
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
