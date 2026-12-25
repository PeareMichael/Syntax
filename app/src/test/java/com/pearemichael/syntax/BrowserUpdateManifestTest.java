package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Base64;

import org.json.JSONObject;
import org.junit.BeforeClass;
import org.junit.Test;

public final class BrowserUpdateManifestTest {
    private static KeyPair publisher;

    @BeforeClass
    public static void createEphemeralTestPublisher() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        publisher = generator.generateKeyPair();
    }

    private static String publicKey() {
        return Base64.getEncoder().encodeToString(publisher.getPublic().getEncoded());
    }

    private static String signedManifest(String packageName, Object versionCode,
                                         String versionName, String apkUrl,
                                         String sha256) throws Exception {
        String canonical = BrowserUpdateManifest.canonicalPayload(
            packageName, ((Number) versionCode).longValue(), versionName, apkUrl, sha256);
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(publisher.getPrivate());
        signer.update(canonical.getBytes(StandardCharsets.UTF_8));
        String signature = Base64.getEncoder().encodeToString(signer.sign());
        return new JSONObject()
            .put("packageName", packageName)
            .put("versionCode", versionCode)
            .put("versionName", versionName)
            .put("apkUrl", apkUrl)
            .put("sha256", sha256)
            .put("signature", signature)
            .toString();
    }

    private static String validManifest() throws Exception {
        return signedManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 2,
            "0.2.0", "https://github.com/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk",
            "a".repeat(64));
    }

    @Test
    public void acceptsValidSignedManifestAndExtractsFields() throws Exception {
        BrowserUpdateManifest manifest =
            BrowserUpdateManifest.parseAndVerify(validManifest(), publicKey());
        assertEquals(2L, manifest.versionCode);
        assertEquals("0.2.0", manifest.versionName);
        assertTrue(manifest.isNewerThan(1L));
        assertFalse(manifest.isNewerThan(2L));
    }

    @Test
    public void rejectsMissingPublisherTrustAnchor() throws Exception {
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(validManifest(), ""));
    }

    @Test
    public void rejectsUnknownUnsignedManifestFields() throws Exception {
        JSONObject object = new JSONObject(validManifest());
        object.put("downloadPage", "https://example.com/");
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(object.toString(), publicKey()));
    }

    @Test
    public void rejectsTamperedVersionAfterSignatureCreation() throws Exception {
        JSONObject object = new JSONObject(validManifest());
        object.put("versionName", "0.2.1");
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(object.toString(), publicKey()));
    }

    @Test
    public void rejectsSignatureFromDifferentPublisherKey() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        String otherKey = Base64.getEncoder().encodeToString(
            generator.generateKeyPair().getPublic().getEncoded());
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(validManifest(), otherKey));
    }

    @Test
    public void rejectsWrongPackageAndUntrustedReleaseUrl() throws Exception {
        String wrongPackage = signedManifest("com.example.other", 2, "0.2.0",
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk",
            "a".repeat(64));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(wrongPackage, publicKey()));

        String wrongUrl = signedManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 2, "0.2.0",
            "https://example.com/syntax.apk", "a".repeat(64));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(wrongUrl, publicKey()));
    }

    @Test
    public void rejectsNonIntegerVersionCode() throws Exception {
        String decimal = signedManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 2.5,
            "0.2.0", "https://github.com/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk",
            "a".repeat(64));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(decimal, publicKey()));
    }

    @Test
    public void verifiesApkDigestAndRejectsModifiedBytes() throws Exception {
        BrowserUpdateManifest manifest =
            BrowserUpdateManifest.parseAndVerify(validManifest(), publicKey());
        byte[] bytes = "test apk bytes".getBytes(StandardCharsets.UTF_8);
        java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
        StringBuilder hex = new StringBuilder();
        for (byte value : digest.digest(bytes)) {
            hex.append(String.format(java.util.Locale.US, "%02x", value & 0xff));
        }
        String matchingJson = signedManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 2,
            "0.2.0", "https://github.com/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk",
            hex.toString());
        BrowserUpdateManifest matching =
            BrowserUpdateManifest.parseAndVerify(matchingJson, publicKey());
        assertTrue(matching.verifyApkDigest(new ByteArrayInputStream(bytes)));
        assertFalse(manifest.verifyApkDigest(new ByteArrayInputStream(bytes)));
    }

    @Test
    public void acceptsApkSizeLimitBoundary() {
        assertTrue(BrowserUpdateManifest.isWithinApkSizeLimit(0L));
        assertTrue(BrowserUpdateManifest.isWithinApkSizeLimit(BrowserUpdateManifest.MAX_APK_BYTES));
    }

    @Test
    public void rejectsNegativeAndOversizedApkLengths() {
        assertFalse(BrowserUpdateManifest.isWithinApkSizeLimit(-1L));
        assertFalse(BrowserUpdateManifest.isWithinApkSizeLimit(
            BrowserUpdateManifest.MAX_APK_BYTES + 1L));
    }

    @Test
    public void rejectsStringEncodedVersionCode() throws Exception {
        JSONObject object = new JSONObject(validManifest());
        object.put("versionCode", "2");
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(object.toString(), publicKey()));
    }

    @Test
    public void rejectsVersionCodeOutsideSignedLongRange() throws Exception {
        String oversized = signedManifest(BrowserUpdateManifest.EXPECTED_PACKAGE,
            new java.math.BigInteger("9223372036854775808"), "0.2.0",
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk",
            "a".repeat(64));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(oversized, publicKey()));
    }

    @Test
    public void rejectsNonPositiveVersionCodesEvenWhenSigned() throws Exception {
        String zero = signedManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 0,
            "0.0.0", "https://github.com/PeareMichael/Syntax/releases/download/v0/syntax.apk",
            "a".repeat(64));
        String negative = signedManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, -1,
            "0.0.0", "https://github.com/PeareMichael/Syntax/releases/download/v0/syntax.apk",
            "a".repeat(64));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(zero, publicKey()));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(negative, publicKey()));
    }

    @Test
    public void rejectsInvalidDigestAndCredentialBearingReleaseUrl() throws Exception {
        String invalidDigest = signedManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 2,
            "0.2.0", "https://github.com/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk",
            "z".repeat(64));
        String credentialUrl = signedManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 2,
            "0.2.0", "https://user@github.com/PeareMichael/Syntax/releases/download/v0.2.0/syntax.apk",
            "a".repeat(64));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(invalidDigest, publicKey()));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(credentialUrl, publicKey()));
    }

    @Test
    public void rejectsMalformedSignatureEncoding() throws Exception {
        JSONObject object = new JSONObject(validManifest());
        object.put("signature", "%%%not-base64%%%");
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(object.toString(), publicKey()));
    }

    @Test
    public void rejectsWeakRsaPublisherKey() throws Exception {
        KeyPairGenerator weakGenerator = KeyPairGenerator.getInstance("RSA");
        weakGenerator.initialize(1024);
        String weakKey = Base64.getEncoder().encodeToString(
            weakGenerator.generateKeyPair().getPublic().getEncoded());
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.parseAndVerify(validManifest(), weakKey));
    }
}
