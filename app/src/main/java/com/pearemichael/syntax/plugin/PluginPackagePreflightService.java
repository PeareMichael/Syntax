package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.FileInputStream;\nimport java.io.InputStream;\nimport java.util.Enumeration;\nimport java.util.Map;\nimport java.util.zip.ZipEntry;\nimport java.util.zip.ZipFile;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.Map;

/**
 * Connects existing PMS descriptor consistency checks to strict ZIP structure/inventory checks.
 * This is a preflight gate only: success is explicitly not package admission, trust or install.
 */
public final class PluginPackagePreflightService {
    public static final class Result {
        public final boolean structurallyValid;
        public final boolean admitted;
        public final String reason;
        private Result(boolean valid, String reason) {
            this.structurallyValid = valid;
            this.admitted = false;
            this.reason = reason;
        }
    }

    public Result inspect(File archive, PluginPackageDescriptor descriptor, PluginRecord record,
            Map<String, PluginStrictZipArchiveInspector.ExpectedFile> expectedInventory) {
        if (archive == null || descriptor == null || record == null || expectedInventory == null) {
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
        } catch (IOException invalid) {
            return new Result(false, "package-read-failed");
        }
        PluginStrictZipArchiveInspector.Result zip =
                PluginStrictZipArchiveInspector.inspect(archive, expectedInventory);
        if (!zip.valid) return new Result(false, zip.reason);
        return new Result(true, "structure-valid-pending-manifest-trust-and-user-consent");
    }


    /**
     * Manifest-backed path: derives the expected payload inventory from strict manifest bytes,
     * validates host API/capability compatibility, then runs the independent ZIP byte inspector.
     * Still preflight only; it does not establish publisher trust or consent.
     */
    public Result inspectManifestBacked(File archive, PluginPackageDescriptor descriptor,
            PluginRecord record, Map<String, Integer> supportedCapabilities, String hostApiVersion) {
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
            PluginStrictZipArchiveInspector.Result zip =
                    PluginStrictZipArchiveInspector.inspect(archive, manifest.inventory);
            if (!zip.valid) return new Result(false, zip.reason);
            return new Result(true, "manifest-and-structure-valid-pending-publisher-trust-and-user-consent");
        } catch (IOException invalid) {
            return new Result(false, "package-read-failed");
        }
    }

    private static byte[] readManifest(File archive) throws IOException {
        try (ZipFile zip = new ZipFile(archive)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            ZipEntry manifest = null;
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if ("manifest.json".equals(entry.getName())) {
                    if (manifest != null || entry.isDirectory()
                            || entry.getSize() < 0
                            || entry.getSize() > PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES) {
                        return null;
                    }
                    manifest = entry;
                }
            }
            if (manifest == null) return null;
            try (InputStream in = zip.getInputStream(manifest);
                    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    if (out.size() + read > PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES) return null;
                    out.write(buffer, 0, read);
                }
                if (out.size() != manifest.getSize()) return null;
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
