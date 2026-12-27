package com.pearemichael.syntax.plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.Map;

/**
 * Concrete read-only verifier for installed packages. It resolves the exact host-private
 * package file, rechecks its digest/size/private storage, validates its manifest and payload
 * inventory, and verifies the publisher signature against the current host-owned trust store.
 *
 * It does not enroll keys, change plugin state, grant permissions, or execute package code.
 */
public final class LocalInstalledPluginPackageVerifier
        implements PluginCapabilityEnforcer.InstalledPackageVerifier {
    private static final int MAX_DIRECTORY_ENTRIES = 512;

    private final File packageDirectory;
    private final PluginRepository plugins;
    private final PluginPublisherTrustStore trustStore;
    private final Map<String, Integer> supportedCapabilities;
    private final String hostApiVersion;

    public LocalInstalledPluginPackageVerifier(File packageDirectory, PluginRepository plugins,
            PluginPublisherTrustStore trustStore, Map<String, Integer> supportedCapabilities,
            String hostApiVersion) {
        if (packageDirectory == null || plugins == null || trustStore == null
                || supportedCapabilities == null || hostApiVersion == null
                || hostApiVersion.trim().isEmpty()) {
            throw new IllegalArgumentException("Installed package, repository, trust and compatibility services are required");
        }
        this.packageDirectory = packageDirectory;
        this.plugins = plugins;
        this.trustStore = trustStore;
        this.supportedCapabilities = java.util.Collections.unmodifiableMap(
                new java.util.HashMap<>(supportedCapabilities));
        this.hostApiVersion = hostApiVersion;
    }

    @Override public boolean verifyInstalledPackageAndCurrentPublisherTrust(PluginRecord requested)
            throws IOException {
        if (requested == null || requested.state != PluginRecord.State.ENABLED) return false;

        // Re-read host metadata rather than trusting a stale record supplied by a caller.
        PluginRecord current = plugins.get(requested.id);
        if (current == null || !current.equals(requested)
                || current.state != PluginRecord.State.ENABLED) return false;

        if (Files.isSymbolicLink(packageDirectory.toPath())
                || !Files.isDirectory(packageDirectory.toPath(), LinkOption.NOFOLLOW_LINKS)
                || !packageDirectory.getAbsoluteFile().toPath().normalize()
                        .equals(packageDirectory.getCanonicalFile().toPath())) {
            throw new IOException("Installed package directory is not a private canonical directory");
        }

        File[] entries = packageDirectory.listFiles();
        if (entries == null || entries.length > MAX_DIRECTORY_ENTRIES) {
            throw new IOException("Installed package directory is unavailable or exceeds its entry limit");
        }

        String prefix = current.id + "-" + current.version + "-";
        File candidate = null;
        String digest = null;
        for (File entry : entries) {
            String name = entry.getName();
            if (!name.startsWith(prefix) || !name.endsWith(".zip")) continue;
            String possibleDigest = name.substring(prefix.length(), name.length() - 4);
            if (!possibleDigest.matches("[a-f0-9]{64}")) continue;
            if (candidate != null) {
                throw new IOException("More than one installed package matches the current plugin version");
            }
            candidate = entry;
            digest = possibleDigest;
        }
        if (candidate == null || Files.isSymbolicLink(candidate.toPath())
                || !Files.isRegularFile(candidate.toPath(), LinkOption.NOFOLLOW_LINKS)) return false;

        long size = Files.size(candidate.toPath());
        final PluginPackageDescriptor descriptor;
        try {
            descriptor = new PluginPackageDescriptor(current.id, current.packageName,
                    current.version, digest, size);
        } catch (IllegalArgumentException invalid) {
            return false;
        }

        PluginPackageInstallStore installed = new PluginPackageInstallStore(packageDirectory);
        if (!installed.verifyInstalled(current, descriptor)) return false;

        PluginPackagePreflightService.Result review =
                new PluginPackagePreflightService().inspectInstalledPackage(candidate, descriptor,
                        current, supportedCapabilities, hostApiVersion, trustStore);
        return review.structurallyValid && !review.admitted
                && "publisher-signature-valid-user-consent-required".equals(review.reason);
    }
}
