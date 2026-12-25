package com.pearemichael.syntax.plugin;

/** Validated metadata about a plugin package; it does not contain or execute package bytes. */
public final class PluginPackageDescriptor {
    public final String pluginId;
    public final String packageName;
    public final String version;
    public final String sha256;
    public final long sizeBytes;

    public PluginPackageDescriptor(String pluginId, String packageName, String version,
            String sha256, long sizeBytes) {
        if (pluginId == null || !pluginId.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*")
                || pluginId.length() > 128) throw new IllegalArgumentException("Invalid plugin ID");
        if (packageName == null || !packageName.matches(
                "[A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z][A-Za-z0-9_]*)+")
                || packageName.length() > 255) throw new IllegalArgumentException("Invalid package name");
        if (version == null || version.isEmpty() || version.length() > 64
                || !version.matches("[A-Za-z0-9][A-Za-z0-9.+_-]*")) {
            throw new IllegalArgumentException("Invalid package version");
        }
        if (sha256 == null || !sha256.matches("[a-f0-9]{64}")) {
            throw new IllegalArgumentException("Invalid SHA-256 metadata");
        }
        if (sizeBytes <= 0L || sizeBytes > 50L * 1024L * 1024L) {
            throw new IllegalArgumentException("Package size is outside the allowed range");
        }
        this.pluginId = pluginId;
        this.packageName = packageName;
        this.version = version;
        this.sha256 = sha256;
        this.sizeBytes = sizeBytes;
    }
}
