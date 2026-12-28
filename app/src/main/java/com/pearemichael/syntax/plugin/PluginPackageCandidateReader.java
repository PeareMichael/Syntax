package com.pearemichael.syntax.plugin;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Extracts only the signed-manifest candidate metadata needed to stage a newer plugin version.
 * The returned record is untrusted input; complete preflight, publisher signature/trust,
 * exact consent and the separate host installation decision remain mandatory.
 */
public final class PluginPackageCandidateReader {
    private static final int MAX_ARCHIVE_ENTRIES = 1024;

    private PluginPackageCandidateReader() {}

    public static PluginRecord readUpdateCandidate(File archive, PluginRecord installed)
            throws IOException {
        if (archive == null || installed == null) throw new IllegalArgumentException("Inputs are required");
        if (Files.isSymbolicLink(archive.toPath())
                || !Files.isRegularFile(archive.toPath(), LinkOption.NOFOLLOW_LINKS)
                || archive.length() <= 0L
                || archive.length() > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
            throw new IOException("Update candidate archive is not a bounded regular file");
        }

        byte[] manifest = null;
        try (ZipFile zip = new ZipFile(archive)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            int count = 0;
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (++count > MAX_ARCHIVE_ENTRIES) throw new IOException("Update archive entry limit exceeded");
                if (!"manifest.json".equals(entry.getName())) continue;
                if (manifest != null || entry.isDirectory() || entry.getSize() <= 0L
                        || entry.getSize() > PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES) {
                    throw new IOException("Update manifest entry is duplicated or outside size limits");
                }
                try (InputStream input = zip.getInputStream(entry);
                        ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[4096];
                    int read;
                    while ((read = input.read(buffer)) != -1) {
                        if (output.size() + read > PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES) {
                            throw new IOException("Update manifest exceeds size limit");
                        }
                        output.write(buffer, 0, read);
                    }
                    if (output.size() != entry.getSize()) throw new IOException("Update manifest length mismatch");
                    manifest = output.toByteArray();
                }
            }
        }
        if (manifest == null) throw new IOException("Update manifest is missing");
        return PluginPackageManifestValidator.readNewerUpdateCandidate(manifest, installed);
    }
}
