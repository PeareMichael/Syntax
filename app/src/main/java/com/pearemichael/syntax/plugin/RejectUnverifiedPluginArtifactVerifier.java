package com.pearemichael.syntax.plugin;

import java.io.IOException;

/** Safe default until signature, publisher trust and package admission are implemented. */
public final class RejectUnverifiedPluginArtifactVerifier implements PluginArtifactVerifier {
    @Override public VerifiedPluginArtifact verifyForActivation(String pluginId)throws IOException {
        throw new IOException("Plugin activation blocked: no production package trust verifier is configured");
    }
}
