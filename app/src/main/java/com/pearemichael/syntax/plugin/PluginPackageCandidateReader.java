package com.pearemichael.syntax.plugin;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Reads a first-import candidate into untrusted AVAILABLE metadata.
 * It validates the manifest and archive inventory, but does not verify publisher trust,
 * record consent, admit, install, grant capabilities, or execute plugin code.
 */
public final class PluginPackageCandidateReader {
    private PluginPackageCandidateReader() { }

    public static PluginRecord readInstallCandidate(File archive,
            Map<String, Integer> supportedCapabilities, String hostApiVersion) throws IOException {
        if (archive == null || supportedCapabilities == null || hostApiVersion == null) {
            throw new IllegalArgumentException("Candidate inputs are required");
        }
        if (Files.isSymbolicLink(archive.toPath())
                || !Files.isRegularFile(archive.toPath(), LinkOption.NOFOLLOW_LINKS)
                || archive.length() < 22L
                || archive.length() > PluginStrictZipArchiveInspector.MAX_ARCHIVE_BYTES) {
            throw new IOException("Candidate archive is not a bounded regular file");
        }

        byte[] manifestBytes = readManifest(archive);
        final JSONObject manifest;
        try {
            manifest = PluginPackageManifestValidator.parseStrictJsonObject(
                    manifestBytes, PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES);
        } catch (org.json.JSONException invalid) {
            throw new IOException("Candidate manifest is invalid", invalid);
        }

        final PluginRecord candidate;
        try {
            String id = manifest.getString("id");
            String version = manifest.getString("version");
            String displayName = manifest.getString("name");
            String description = manifest.getString("description");
            JSONObject hostApi = manifest.getJSONObject("hostApi");
            // The package name is host-owned bookkeeping, deterministically derived from the
            // immutable plugin ID. It is not an Android package install identity or trust claim.
            String packageName = "com.syntax.plugins." + id.replace('-', '_');
            JSONArray requested = manifest.getJSONArray("requestedCapabilities");
            List<String> capabilities = new ArrayList<>();
            for (int i = 0; i < requested.length(); i++) {
                capabilities.add(requested.getJSONObject(i).getString("id"));
            }
            candidate = new PluginRecord(id, packageName, displayName, version, description,
                    "host-api-compatible", capabilities, PluginRecord.State.AVAILABLE);
            // Force the compatibility fields to be present and correctly typed before the
            // validator evaluates their semantic version range.
            hostApi.getString("minimum");
            hostApi.getString("maximumExclusive");
        } catch (org.json.JSONException | IllegalArgumentException invalid) {
            throw new IOException("Candidate manifest identity or metadata is invalid", invalid);
        }

        PluginPackageManifestValidator.Result validation =
                PluginPackageManifestValidator.validate(manifestBytes, candidate,
                        supportedCapabilities, hostApiVersion);
        if (!validation.valid) {
            throw new IOException("Candidate manifest rejected: " + validation.reason);
        }

        PluginStrictZipArchiveInspector.Result inventory =
                PluginStrictZipArchiveInspector.inspect(archive, validation.inventory);
        if (!inventory.valid) {
            throw new IOException("Candidate archive rejected: " + inventory.reason);
        }
        return candidate;
    }

    private static byte[] readManifest(File archive) throws IOException {
        byte[] manifest = null;
        try (ZipFile zip = new ZipFile(archive)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            int count = 0;
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (++count > PluginStrictZipArchiveInspector.MAX_ENTRIES) {
                    throw new IOException("Candidate archive entry limit exceeded");
                }
                if (!"manifest.json".equals(entry.getName())) continue;
                if (manifest != null || entry.isDirectory() || entry.getSize() <= 0L
                        || entry.getSize() > PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES) {
                    throw new IOException("Candidate manifest is duplicated or outside size limits");
                }
                try (InputStream input = zip.getInputStream(entry);
                        ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[4096];
                    int read;
                    while ((read = input.read(buffer)) != -1) {
                        if (output.size() + read > PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES) {
                            throw new IOException("Candidate manifest exceeds size limit");
                        }
                        output.write(buffer, 0, read);
                    }
                    if (output.size() != entry.getSize()) {
                        throw new IOException("Candidate manifest length mismatch");
                    }
                    manifest = output.toByteArray();
                }
            }
        }
        if (manifest == null) throw new IOException("Candidate manifest is missing");
        return manifest;
    }
    /** Reads a strictly newer update candidate while preserving the host-owned package namespace. */
    public static PluginRecord readUpdateCandidate(File archive, PluginRecord installed,
            Map<String, Integer> supportedCapabilities, String hostApiVersion) throws IOException {
        if (installed == null || installed.state != PluginRecord.State.INSTALLED_DISABLED) {
            throw new IOException("Installed plugin must be disabled before update review");
        }
        PluginRecord parsed = readInstallCandidate(archive, supportedCapabilities, hostApiVersion);
        if (!installed.id.equals(parsed.id) || !isStrictlyNewer(parsed.version, installed.version)) {
            throw new IOException("Update candidate identity or version is not strictly newer");
        }
        return new PluginRecord(installed.id, installed.packageName, parsed.displayName,
                parsed.version, parsed.description, parsed.compatibility,
                parsed.declaredCapabilities, PluginRecord.State.INSTALLED_DISABLED);
    }

    /** Uses the current SYNTAX host profile for callers in the built-in manager. */
    public static PluginRecord readUpdateCandidate(File archive, PluginRecord installed)
            throws IOException {
        return readUpdateCandidate(archive, installed,
                PluginCapabilityCatalog.supportedVersions(), "1.0.0");
    }

    private static boolean isStrictlyNewer(String candidate, String installed) {
        java.util.regex.Matcher newer = java.util.regex.Pattern
                .compile("^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)$")
                .matcher(candidate == null ? "" : candidate);
        java.util.regex.Matcher older = java.util.regex.Pattern
                .compile("^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)$")
                .matcher(installed == null ? "" : installed);
        if (!newer.matches() || !older.matches()) return false;
        for (int i = 1; i <= 3; i++) {
            int compared = new java.math.BigInteger(newer.group(i))
                    .compareTo(new java.math.BigInteger(older.group(i)));
            if (compared != 0) return compared > 0;
        }
        return false;
    }

}
