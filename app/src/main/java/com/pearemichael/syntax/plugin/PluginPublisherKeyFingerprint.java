package com.pearemichael.syntax.plugin;

import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;

/**
 * Stable SHA-256 fingerprint for an Ed25519 SubjectPublicKeyInfo public key.
 *
 * <p>This is a display/verification primitive only. It does not establish publisher identity,
 * enroll trust, change trust-store state, or make a package eligible for admission.</p>
 */
public final class PluginPublisherKeyFingerprint {
    private static final String PREFIX = "SHA-256:";

    private PluginPublisherKeyFingerprint() { }

    /**
     * Validates an X.509-encoded Ed25519 public key and returns the SHA-256 digest of its
     * encoded SubjectPublicKeyInfo bytes as 64 lowercase hexadecimal characters.
     *
     * @throws IllegalArgumentException when the input is absent, malformed, or not Ed25519
     * @throws IllegalStateException when the platform does not provide SHA-256
     */
    public static String fromX509Ed25519(byte[] encodedPublicKey) {
        if (encodedPublicKey == null || encodedPublicKey.length == 0
                || encodedPublicKey.length > 256) {
            throw new IllegalArgumentException("Invalid Ed25519 public key encoding");
        }

        final PublicKey publicKey;
        try {
            publicKey = KeyFactory.getInstance("Ed25519")
                    .generatePublic(new X509EncodedKeySpec(encodedPublicKey));
        } catch (Exception invalid) {
            throw new IllegalArgumentException("Invalid Ed25519 public key encoding", invalid);
        }
        // Some JCA providers expose a key parsed by the Ed25519 KeyFactory with the
        // generic algorithm label "EdDSA". The requested factory and successful SPKI
        // parsing establish the Ed25519 key profile; accept both standard labels.
        String algorithm = publicKey.getAlgorithm();
        if (!"Ed25519".equalsIgnoreCase(algorithm)
                && !"EdDSA".equalsIgnoreCase(algorithm)) {
            throw new IllegalArgumentException("Public key must use Ed25519");
        }

        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(publicKey.getEncoded());
            StringBuilder fingerprint = new StringBuilder(PREFIX.length() + digest.length * 2);
            fingerprint.append(PREFIX);
            for (byte value : digest) {
                fingerprint.append(Character.forDigit((value >>> 4) & 0x0f, 16));
                fingerprint.append(Character.forDigit(value & 0x0f, 16));
            }
            return fingerprint.toString();
        } catch (java.security.NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA-256 is unavailable", unavailable);
        }
    }
}
