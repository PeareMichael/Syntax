package com.pearemichael.syntax.plugin.runtime;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Base64;

import static org.junit.Assert.*;

public final class LocalPublisherTrustStoreTest {
    private static final String PUBLISHER = "publisher.example";
    private static final String KEY_ID = "release-key-1";
    private static final byte[] PAYLOAD = "syntax publisher trust test".getBytes(StandardCharsets.UTF_8);

    @Rule public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private static KeyPair rsaKeyPair(int bits) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(bits);
        return generator.generateKeyPair();
    }

    @Test public void acceptsStrongRsaKeyAndRevocationImmediatelyDisablesIt() throws Exception {
        File directory = temporaryFolder.newFolder("strong-key");
        KeyPair pair = rsaKeyPair(2048);
        LocalPublisherTrustStore store = new LocalPublisherTrustStore(directory, null);
        store.pinRsaKey(PUBLISHER, KEY_ID, pair.getPublic().getEncoded());

        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(pair.getPrivate());
        signer.update(PAYLOAD);
        byte[] signature = signer.sign();

        assertTrue(store.verify(PUBLISHER, KEY_ID, PAYLOAD, signature));
        assertTrue(store.revoke(PUBLISHER, KEY_ID));
        assertFalse(store.verify(PUBLISHER, KEY_ID, PAYLOAD, signature));
        assertFalse(store.revoke(PUBLISHER, KEY_ID));
    }

    @Test public void rejectsSub2048BitRsaKeysAtPinAndPersistedStoreBoundaries() throws Exception {
        File directory = temporaryFolder.newFolder("weak-key");
        byte[] weakKey = rsaKeyPair(1984).getPublic().getEncoded();
        assertTrue("Test key must pass the encoded-size floor to exercise modulus validation",
            weakKey.length >= 256);

        LocalPublisherTrustStore store = new LocalPublisherTrustStore(directory, null);
        assertThrows(java.security.GeneralSecurityException.class,
            () -> store.pinRsaKey(PUBLISHER, KEY_ID, weakKey));
        assertFalse(new File(directory, "syntax_publisher_trust.json").exists());

        JSONObject entry = new JSONObject()
            .put("publisherId", PUBLISHER)
            .put("keyId", KEY_ID)
            .put("algorithm", "SHA256withRSA")
            .put("publicKey", Base64.getEncoder().encodeToString(weakKey))
            .put("revoked", false)
            .put("createdAt", 1)
            .put("revokedAt", 0);
        Files.write(new File(directory, "syntax_publisher_trust.json").toPath(),
            new JSONArray().put(entry).toString().getBytes(StandardCharsets.UTF_8));

        assertThrows(IOException.class,
            () -> store.verify(PUBLISHER, KEY_ID, PAYLOAD, new byte[256]));
    }

    @Test public void rejectsMalformedBase64InPersistedTrustStore() throws Exception {
        File directory = temporaryFolder.newFolder("malformed-store");
        JSONObject entry = new JSONObject()
            .put("publisherId", PUBLISHER)
            .put("keyId", KEY_ID)
            .put("algorithm", "SHA256withRSA")
            .put("publicKey", "not-valid-base64%%%")
            .put("revoked", false)
            .put("createdAt", 1)
            .put("revokedAt", 0);
        Files.write(new File(directory, "syntax_publisher_trust.json").toPath(),
            new JSONArray().put(entry).toString().getBytes(StandardCharsets.UTF_8));

        LocalPublisherTrustStore store = new LocalPublisherTrustStore(directory, null);
        assertThrows(IOException.class,
            () -> store.verify(PUBLISHER, KEY_ID, PAYLOAD, new byte[256]));
    }
}
