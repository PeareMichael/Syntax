package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.LinkOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.Enumeration;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Connects existing PMS descriptor consistency checks to strict ZIP structure/inventory checks.
 * This is a preflight gate only: success is explicitly not package admission, trust or install.
 */
public final class PluginPackagePreflightService {
    public static final class Result {
        public final boolean structurallyValid;
        public final boolean admitted;
        public final String reason;
        public final String publisherId;
        public final String publisherKeyId;
        private Result(boolean valid, String reason) { this(valid, reason, null, null); }
        private Result(boolean valid, String reason, String publisherId) {
            this(valid, reason, publisherId, null);
        }
        private Result(boolean valid, String reason, String publisherId, String publisherKeyId) {
            this.structurallyValid = valid;
            this.admitted = false;
            this.reason = reason;
            this.publisherId = publisherId;
            this.publisherKeyId = publisherKeyId;
        }
    }

    /**
     * Manifest-backed path: derives the expected payload inventory from strict manifest bytes,
     * validates host API/capability compatibility, then runs the independent ZIP byte inspector.
     * Still preflight only; it does not establish publisher trust or consent.
     */
    private Result inspectManifestBacked(File archive, PluginPackageDescriptor descriptor,
            PluginRecord record, Map<String, Integer> supportedCapabilities, String hostApiVersion,
            PluginPublisherTrustStore trustStore) {
        if (archive == null || descriptor == null || record == null || supportedCapabilities == null) {
            return new Result(false, "missing-input");
        }
        if (!archive.isFile() || !archive.canRead() || archive.length() != descriptor.sizeBytes
                || archive.length() > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
            return new Result(false, "package-size-or-file-invalid");
        }
        PluginPackageValidator.Result metadata = PluginPackageValidator.validate(descriptor, record);
        if (!metadata.valid) return new Result(false, metadata.reason);
        try {
            if (!descriptor.sha256.equals(sha256(archive))) {
                return new Result(false, "package-digest-mismatch");
            }
            byte[] manifestBytes = readManifest(archive);
            if (manifestBytes == null) return new Result(false, "manifest-entry-invalid");
            PluginPackageManifestValidator.Result manifest = PluginPackageManifestValidator.validate(
                    manifestBytes, record, supportedCapabilities, hostApiVersion);
            if (!manifest.valid) return new Result(false, manifest.reason);
            byte[] publisherBytes = readUniqueEntry(archive, "META-INF/syntax/publisher.json",
                    PluginStrictZipArchiveInspector.MAX_PUBLISHER_BYTES);
            if (publisherBytes == null) return new Result(false, "publisher-statement-entry-invalid");
            PluginPublisherStatementValidator.Result publisher =
                    PluginPublisherStatementValidator.validate(publisherBytes, manifestBytes, manifest);
            if (!publisher.valid) return new Result(false, publisher.reason);
            boolean signatureTrusted = false;
            if (trustStore != null) {
                byte[] signatureBytes = readUniqueEntry(archive, "META-INF/syntax/publisher.sig", 64);
                if (signatureBytes == null) return new Result(false, "publisher-signature-entry-invalid",\n                        manifest.publisherId, publisher.keyId);
                PluginPublisherSignatureVerifier.Result signature =
                        PluginPublisherSignatureVerifier.verifyWithTrustStore(publisherBytes,
                                signatureBytes, manifest.publisherId, trustStore);
                if (!signature.valid) return new Result(false, signature.reason, manifest.publisherId, publisher.keyId);
                signatureTrusted = true;
            }
            PluginStrictZipArchiveInspector.Result zip =
                    PluginStrictZipArchiveInspector.inspect(archive, manifest.inventory);
            if (!zip.valid) return new Result(false, zip.reason, manifest.publisherId, publisher.keyId);
            return new Result(true, signatureTrusted
                    ? "publisher-signature-valid-user-consent-required"
                    : "manifest-and-publisher-statement-bound-pending-signature-verification-and-trust",
                    manifest.publisherId, publisher.keyId);
        } catch (IOException invalid) {
            return new Result(false, "package-read-failed");
        }
    }

    /**
     * Revalidates a package already in host-private installed storage. This is a read-only
     * verification path: it never changes package state, grants capabilities, or executes code.
     */
    public Result inspectInstalledPackage(File installedArchive, PluginPackageDescriptor descriptor,
            PluginRecord record, Map<String, Integer> supportedCapabilities,
            String hostApiVersion, PluginPublisherTrustStore trustStore) {
        if (installedArchive == null || descriptor == null || record == null
                || supportedCapabilities == null || trustStore == null) {
            return new Result(false, "missing-input");
        }
        if (java.nio.file.Files.isSymbolicLink(installedArchive.toPath())
                || !java.nio.file.Files.isRegularFile(installedArchive.toPath(),
                        java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
            return new Result(false, "installed-package-file-invalid");
        }
        return inspectManifestBacked(installedArchive, descriptor, record,
                supportedCapabilities, hostApiVersion, trustStore);
    }

    /** Runs the complete host preflight against an already durable staged package. */
    public Result inspectStagedPackage(PluginPackageStagingStore.StagedPackage staged,
            PluginPackageDescriptor descriptor, PluginRecord record,
            Map<String, Integer> supportedCapabilities, String hostApiVersion,
            PluginPublisherTrustStore trustStore) {
        if (staged == null || descriptor == null || record == null || trustStore == null) {
            return new Result(false, "missing-input");
        }
        try {
            if (!staged.isIntact()) return new Result(false, "staged-package-integrity-failed");
            return inspectManifestBacked(staged.fileForHostInstaller(), descriptor, record,
                    supportedCapabilities, hostApiVersion, trustStore);
        } catch (IOException invalid) {
            return new Result(false, "staged-package-read-failed");
        }
    }

    /**
     * Copies an untrusted source into a fresh host-private staging file, verifies the copied bytes,
     * and runs all preflight reads against that one stable copy. The caller must supply an app-private
     * directory owned by SYNTAX. The temporary copy is always deleted before this method returns.
     */
    public Result inspectManifestBackedFromPrivateStaging(File source, File stagingDirectory,
            PluginPackageDescriptor descriptor, PluginRecord record,
            Map<String, Integer> supportedCapabilities, String hostApiVersion) {
        return stageAndInspect(source, stagingDirectory, descriptor, record,
                supportedCapabilities, hostApiVersion, null);
    }

    /** Same immutable-copy flow, additionally requiring an active host-enrolled publisher key. */
    public Result inspectManifestBackedWithTrustFromPrivateStaging(File source, File stagingDirectory,
            PluginPackageDescriptor descriptor, PluginRecord record,
            Map<String, Integer> supportedCapabilities, String hostApiVersion,
            PluginPublisherTrustStore trustStore) {
        if (trustStore == null) return new Result(false, "publisher-trust-store-unavailable");
        return stageAndInspect(source, stagingDirectory, descriptor, record,
                supportedCapabilities, hostApiVersion, trustStore);
    }

    private Result stageAndInspect(File source, File stagingDirectory,
            PluginPackageDescriptor descriptor, PluginRecord record,
            Map<String, Integer> supportedCapabilities, String hostApiVersion,
            PluginPublisherTrustStore trustStore) {
        if (source == null || stagingDirectory == null || descriptor == null || record == null
                || supportedCapabilities == null) return new Result(false, "missing-input");
        // Reject links and special files before opening the untrusted package source. The staged
        // copy is still independently size/digest checked; this guard prevents the ordinary
        // symlink-following path from silently changing the source object being copied.
        if (java.nio.file.Files.isSymbolicLink(source.toPath())
                || !java.nio.file.Files.isRegularFile(source.toPath(),
                        java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
            return new Result(false, "package-source-file-invalid");
        }
        if (!stagingDirectory.isDirectory() || !stagingDirectory.canWrite()
                || java.nio.file.Files.isSymbolicLink(stagingDirectory.toPath())) {
            return new Result(false, "private-staging-directory-invalid");
        }
        final File root;
        try {
            root = stagingDirectory.getCanonicalFile();
            if (!stagingDirectory.getAbsoluteFile().toPath().normalize().equals(root.toPath())) {
                return new Result(false, "private-staging-directory-invalid");
            }
        } catch (IOException invalid) {
            return new Result(false, "private-staging-directory-invalid");
        }

        File staged = null;
        Result result = new Result(false, "private-staging-preflight-failed");
        boolean cleanupFailed = false;
        try {
            staged = File.createTempFile("syntax-pms-", ".zip", root);
            if (!root.equals(staged.getCanonicalFile().getParentFile())) {
                result = new Result(false, "staging-path-invalid");
            } else {
                long copied = 0;
                boolean withinLimit = true;
                // NOFOLLOW_LINKS closes the check/open race: even if the source path is
                // replaced with a symlink after the metadata check above, the copy must not
                // follow it. The copied bytes are still checked against the descriptor digest.
                try (FileChannel sourceChannel = FileChannel.open(source.toPath(),
                            StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS);
                        InputStream in = Channels.newInputStream(sourceChannel);
                        java.io.FileOutputStream out = new java.io.FileOutputStream(staged, false)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        copied += read;
                        if (copied > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES
                                || copied > descriptor.sizeBytes) {
                            withinLimit = false;
                            break;
                        }
                        out.write(buffer, 0, read);
                    }
                    out.flush();
                    out.getFD().sync();
                }
                if (!withinLimit || copied != descriptor.sizeBytes
                        || staged.length() != descriptor.sizeBytes) {
                    result = new Result(false, "package-size-or-file-invalid");
                } else {
                    result = inspectManifestBacked(staged, descriptor, record,
                            supportedCapabilities, hostApiVersion, trustStore);
                }
            }
        } catch (IOException | SecurityException failure) {
            result = new Result(false, "private-staging-preflight-failed");
        } finally {
            if (staged != null && staged.exists() && !staged.delete()) cleanupFailed = true;
        }
        return cleanupFailed ? new Result(false, "staging-cleanup-failed") : result;
    }

    private static byte[] readManifest(File archive) throws IOException {
        return readUniqueEntry(archive, "manifest.json",
                PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES);
    }

    private static byte[] readUniqueEntry(File archive, String entryName, int maximumBytes)
            throws IOException {
        try (ZipFile zip = new ZipFile(archive)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            ZipEntry selected = null;
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entryName.equals(entry.getName())) {
                    if (selected != null || entry.isDirectory() || entry.getSize() < 0
                            || entry.getSize() > maximumBytes) return null;
                    selected = entry;
                }
            }
            if (selected == null) return null;
            try (InputStream in = zip.getInputStream(selected);
                    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    if (out.size() + read > maximumBytes) return null;
                    out.write(buffer, 0, read);
                }
                if (out.size() != selected.getSize()) return null;
                return out.toByteArray();
            }
        }
    }

    private static String sha256(File file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (FileInputStream in = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) digest.update(buffer, 0, read);
            }
            StringBuilder out = new StringBuilder(64);
            for (byte value : digest.digest()) out.append(String.format("%02x", value & 255));
            return out.toString();
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
