package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.FileInputStream;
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
