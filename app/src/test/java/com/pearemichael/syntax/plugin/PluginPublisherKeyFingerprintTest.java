package com.pearemichael.syntax.plugin;

import org.junit.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;

import static org.junit.Assert.*;

public final class PluginPublisherKeyFingerprintTest {
    @Test public void fingerprintIsStableForTheSameEncodedEd25519Key() throws Exception {
        KeyPair pair = generateEd25519();
        String first = PluginPublisherKeyFingerprint.fromX509Ed25519(pair.getPublic().getEncoded());
        String second = PluginPublisherKeyFingerprint.fromX509Ed25519(pair.getPublic().getEncoded());

        assertEquals(first, second);
        assertTrue(first.startsWith("SHA-256:"));
        assertEquals("SHA-256:".length() + 64, first.length());
        assertTrue(first.substring("SHA-256:".length()).matches("[0-9a-f]{64}"));
    }

    @Test public void differentPublisherKeysHaveDifferentFingerprints() throws Exception {
        KeyPair first = generateEd25519();
        KeyPair second = generateEd25519();

        assertNotEquals(
                PluginPublisherKeyFingerprint.fromX509Ed25519(first.getPublic().getEncoded()),
                PluginPublisherKeyFingerprint.fromX509Ed25519(second.getPublic().getEncoded()));
    }

    @Test public void fingerprintRejectsMissingAndMalformedKeyMaterial() throws Exception {
        assertInvalid(null);
        assertInvalid(new byte[0]);
        assertInvalid(new byte[] {1, 2, 3, 4});

        KeyPairGenerator rsa = KeyPairGenerator.getInstance("RSA");
        rsa.initialize(2048);
        assertInvalid(rsa.generateKeyPair().getPublic().getEncoded());
    }

    private static KeyPair generateEd25519() throws Exception {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }

    private static void assertInvalid(byte[] encoded) {
        try {
            PluginPublisherKeyFingerprint.fromX509Ed25519(encoded);
            fail("Invalid Ed25519 key material must be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected: fingerprinting is not a permissive trust decision.
        }
    }
}
