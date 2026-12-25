package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginPackageDescriptor;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Arrays;
import static org.junit.Assert.*;

public final class PublisherTrustAndVerifiedStoreTest {
    @Test public void publisherKeysArePinnedPersistedAndRevocable() throws Exception {
        File root=Files.createTempDirectory("syntax-publisher-trust").toFile();
        KeyPairGenerator generator=KeyPairGenerator.getInstance("RSA");generator.initialize(2048);
        KeyPair pair=generator.generateKeyPair();
        byte[] payload="signed package manifest".getBytes(StandardCharsets.UTF_8);
        Signature signer=Signature.getInstance("SHA256withRSA");signer.initSign(pair.getPrivate());signer.update(payload);
        byte[] signature=signer.sign();
        LocalPublisherTrustStore store=new LocalPublisherTrustStore(root,null);
        assertFalse(store.verify("publisher.test","key-1",payload,signature));
        store.pinRsaKey("publisher.test","key-1",pair.getPublic().getEncoded());
        LocalPublisherTrustStore reloaded=new LocalPublisherTrustStore(root,null);
        assertTrue(reloaded.verify("publisher.test","key-1",payload,signature));
        assertFalse(reloaded.verify("publisher.test","unknown",payload,signature));
        assertTrue(reloaded.revoke("publisher.test","key-1"));
        assertFalse(new LocalPublisherTrustStore(root,null).verify("publisher.test","key-1",payload,signature));
        assertFalse(reloaded.revoke("publisher.test","key-1"));
    }

    @Test public void verifiedPackageProvenanceSurvivesReloadAndRemoval() throws Exception {
        File root=Files.createTempDirectory("syntax-verified-store").toFile();
        PluginPackageDescriptor descriptor=new PluginPackageDescriptor("example.plugin",
            "com.example.plugin","1.0.0","a".repeat(64),1234);
        VerifiedPluginPackageStore store=new VerifiedPluginPackageStore(root);
        VerifiedPluginPackageStore.Record record=new VerifiedPluginPackageStore.Record(
            descriptor,"publisher.test","key-1","main.js",System.currentTimeMillis(),
            Arrays.asList(new VerifiedPluginPackageStore.FileDigest("main.js",17,"b".repeat(64))));
        store.put(record);
        VerifiedPluginPackageStore.Record loaded=new VerifiedPluginPackageStore(root).get("example.plugin");
        assertNotNull(loaded);
        assertEquals(descriptor.sha256,loaded.descriptor.sha256);
        assertEquals("publisher.test",loaded.publisherId);
        assertEquals("key-1",loaded.keyId);
        assertEquals("main.js",loaded.entryPoint);
        assertEquals(1,loaded.files.size());
        assertTrue(store.remove("example.plugin"));
        assertNull(store.get("example.plugin"));
    }

    @Test public void duplicatePublisherKeyIdCannotBeSilentlyReplaced() throws Exception {
        File root=Files.createTempDirectory("syntax-publisher-duplicate").toFile();
        KeyPairGenerator generator=KeyPairGenerator.getInstance("RSA");generator.initialize(2048);
        KeyPair first=generator.generateKeyPair(),second=generator.generateKeyPair();
        LocalPublisherTrustStore store=new LocalPublisherTrustStore(root,null);
        store.pinRsaKey("publisher.test","key-1",first.getPublic().getEncoded());
        try{store.pinRsaKey("publisher.test","key-1",second.getPublic().getEncoded());fail("key ID replacement must reject");}
        catch(SecurityException expected){assertTrue(expected.getMessage().contains("already exists"));}
    }
}
