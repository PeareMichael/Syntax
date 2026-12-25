package com.pearemichael.syntax.plugin;

import java.io.IOException;

/**
 * Host-owned admission boundary. Implementations must verify package inventory, signature,
 * publisher trust, API compatibility and explicit-consent state before returning an artifact.
 * No permissive implementation is supplied in this milestone.
 */
public interface PluginArtifactVerifier {
    VerifiedPluginArtifact verifyForActivation(String pluginId) throws IOException;
}
