package com.pearemichael.syntax.plugin;

/** Immutable entry-point bytes emitted only by a host-owned admission verifier. */
public final class VerifiedPluginArtifact {
    public static final int MAX_ENTRYPOINT_BYTES = 512 * 1024;
    public final String pluginId;
    public final String version;
    public final String entrypoint;

    VerifiedPluginArtifact(String pluginId, String version, String entrypoint) {
        if (pluginId == null || !pluginId.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*")
                || version == null || !version.matches("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)")
                || entrypoint == null || entrypoint.isEmpty()
                || entrypoint.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > MAX_ENTRYPOINT_BYTES) {
            throw new IllegalArgumentException("Invalid verified plugin artifact");
        }
        this.pluginId = pluginId;
        this.version = version;
        this.entrypoint = entrypoint;
    }
}
