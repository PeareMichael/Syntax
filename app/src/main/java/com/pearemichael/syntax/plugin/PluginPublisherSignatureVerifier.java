package com.pearemichael.syntax.plugin;

import java.security.PublicKey;
import java.security.Signature;

/**
 * Verifies a publisher's Ed25519 signature against a host-selected public key.
 * Key trust, enrollment, rotation and revocation are deliberately outside this verifier.
 */
public final class PluginPublisherSignatureVerifier {
    public static final class Result {
        public final boolean valid;
        public final String reason;
        private Result(boolean valid, String reason) {
            this.valid = valid;
            this.reason = reason;
        }
    }

    private PluginPublisherSignatureVerifier() {}

    public static Result verify(byte[] statementBytes, byte[] signatureBytes,
            String expectedPublisherId, String expectedKeyId, PublicKey trustedPublicKey) {
        if (statementBytes == null || signatureBytes == null || expectedPublisherId == null
                || expectedPublisherId.isEmpty() || expectedKeyId == null || expectedKeyId.isEmpty()
                || trustedPublicKey == null) return fail("signature-input-invalid");
        if (signatureBytes.length != 64) return fail("signature-length-invalid");
        try {
            org.json.JSONObject statement = PluginPackageManifestValidator.parseStrictJsonObject(
                    statementBytes, PluginStrictZipArchiveInspector.MAX_PUBLISHER_BYTES);
            if (!expectedPublisherId.equals(statement.getString("publisherId"))
                    || !expectedKeyId.equals(statement.getString("keyId"))
                    || !"Ed25519".equals(statement.getString("signatureAlgorithm"))) {
                return fail("signature-key-binding-mismatch");
            }
            byte[] canonical = PluginPublisherStatementValidator.canonicalizeForSignature(statementBytes);
            Signature verifier = Signature.getInstance("Ed25519");
            verifier.initVerify(trustedPublicKey);
            verifier.update(canonical);
            if (!verifier.verify(signatureBytes)) return fail("signature-verification-failed");
            return new Result(true, "signature-valid-trust-policy-still-required");
        } catch (Exception unsupportedOrInvalid) {
            return fail("signature-verification-unavailable-or-invalid");
        }
    }

    /** Resolves the key only from the host-owned trust store; package-supplied keys are ignored. */
    public static Result verifyWithTrustStore(byte[] statementBytes, byte[] signatureBytes,
            String expectedPublisherId, PluginPublisherTrustStore trustStore) {
        if (trustStore == null || expectedPublisherId == null || expectedPublisherId.isEmpty()) {
            return fail("publisher-trust-store-unavailable");
        }
        try {
            org.json.JSONObject statement = PluginPackageManifestValidator.parseStrictJsonObject(
                    statementBytes, PluginStrictZipArchiveInspector.MAX_PUBLISHER_BYTES);
            String keyId = statement.getString("keyId");
            PublicKey key = trustStore.findTrustedKey(expectedPublisherId, keyId);
            if (key == null) return fail("publisher-key-not-trusted");
            return verify(statementBytes, signatureBytes, expectedPublisherId, keyId, key);
        } catch (Exception invalidOrUnavailable) {
            return fail("publisher-trust-lookup-failed");
        }
    }

    private static Result fail(String reason) { return new Result(false, reason); }
}
