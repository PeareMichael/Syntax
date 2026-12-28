package com.pearemichael.syntax.plugin;

import java.io.IOException;
import java.security.PublicKey;
import java.util.List;

/** Host-owned publisher key trust boundary. Plugins never receive this store or its key material. */
public interface PluginPublisherTrustStore {
    /** Safe display-only metadata; raw publisher public-key bytes are never exposed to the UI. */
    final class TrustRecord {
        public final String publisherId;
        public final String keyId;
        public final String fingerprint;
        public final String state;
        public TrustRecord(String publisherId, String keyId, String fingerprint, String state) {
            this.publisherId = publisherId;
            this.keyId = keyId;
            this.fingerprint = fingerprint;
            this.state = state;
        }
    }

    /** Returns an immutable snapshot of enrolled and revoked key identities, without key bytes. */
    List<TrustRecord> listRecords() throws IOException;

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
