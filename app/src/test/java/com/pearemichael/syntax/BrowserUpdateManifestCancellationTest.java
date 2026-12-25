package com.pearemichael.syntax;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.security.MessageDigest;
import java.util.Base64;
import org.junit.Test;

public class BrowserUpdateManifestCancellationTest {
    private BrowserUpdateManifest manifestFor(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder hex = new StringBuilder();
        for (byte value : digest) hex.append(String.format("%02x", value & 0xff));
        Constructor<BrowserUpdateManifest> constructor = BrowserUpdateManifest.class
            .getDeclaredConstructor(String.class, long.class, String.class, String.class, String.class);
        constructor.setAccessible(true);
        return constructor.newInstance(BrowserUpdateManifest.EXPECTED_PACKAGE, 2L, "0.2",
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2/syntax.apk",
            hex.toString());
    }

    @Test public void matchingDigestStillVerifies() throws Exception {
        byte[] apk = "small-test-apk".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(manifestFor(apk).verifyApkDigest(new ByteArrayInputStream(apk), () -> false));
    }

    @Test public void cancellationBeforeDigestReadStopsImmediately() throws Exception {
        byte[] apk = "small-test-apk".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        BrowserUpdateManifest manifest = manifestFor(apk);
        assertThrows(InterruptedException.class,
            () -> manifest.verifyApkDigest(new ByteArrayInputStream(apk), () -> true));
    }

    @Test public void cancellationAfterReadIsObservedBeforeDigestCompletes() throws Exception {
        byte[] apk = "small-test-apk".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        BrowserUpdateManifest manifest = manifestFor(apk);
        final boolean[] cancelled = {false};
        InputStream input = new ByteArrayInputStream(apk) {
            @Override public synchronized int read(byte[] buffer, int offset, int length) {
                int count = super.read(buffer, offset, length);
                if (count > 0) cancelled[0] = true;
                return count;
            }
        };
        assertThrows(InterruptedException.class,
            () -> manifest.verifyApkDigest(input, () -> cancelled[0]));
    }

    @Test public void interruptedWorkerStopsDigest() throws Exception {
        byte[] apk = "small-test-apk".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        BrowserUpdateManifest manifest = manifestFor(apk);
        Thread.currentThread().interrupt();
        try {
            assertThrows(InterruptedException.class,
                () -> manifest.verifyApkDigest(new ByteArrayInputStream(apk), () -> false));
        } finally {
            Thread.interrupted();
        }
    }
}
