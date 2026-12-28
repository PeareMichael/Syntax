package com.pearemichael.syntax.plugin;

import java.io.IOException;
import java.security.PublicKey;

/** Host-owned publisher key trust boundary. Plugins never receive this store or its key material. */
public interface PluginPublisherTrustStore {
    /** Returns an active host-enrolled key, or null (deny by default). */
    PublicKey findTrustedKey(String publisherId, String keyId) throws IOException;

    /**
     * Records a key only after a separate explicit user enrollment action and out-of-band
     * publisher identity verification. This method never imports trust from a plugin package.
     */
    void recordExplicitEnrollment(String publisherId, String keyId, byte[] x509PublicKey,
            boolean userConfirmed) throws IOException;

    /** Revocation immediately returns this publisher/key pair to deny-by-default. */
    boolean revoke(String publisherId, String keyId) throws IOException;
}
