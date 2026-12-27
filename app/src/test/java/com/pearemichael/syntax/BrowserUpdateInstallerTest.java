package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.security.GeneralSecurityException;

public class BrowserUpdateInstallerTest {
    private static final String APK_URL =
        "https://github.com/PeareMichael/Syntax/releases/download/v0.2.5/syntax.apk";
    private static final String DIGEST =
        "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    @Test
    public void validOfficialReleaseMetadataPassesDownloadGate() throws Exception {
        BrowserUpdateManifest manifest = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 7L, "0.2.5", APK_URL, DIGEST);

        BrowserUpdateInstaller.validateDownloadManifest(manifest);
    }

    @Test
    public void downloadGateRejectsWrongPackageAndNonPositiveVersionCode() {
        BrowserUpdateManifest wrongPackage = new BrowserUpdateManifest(
            "com.example.other", 7L, "0.2.5", APK_URL, DIGEST);
        BrowserUpdateManifest zeroVersion = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 0L, "0.2.5", APK_URL, DIGEST);

        assertThrows(GeneralSecurityException.class,
            () -> BrowserUpdateInstaller.validateDownloadManifest(wrongPackage));
        assertThrows(GeneralSecurityException.class,
            () -> BrowserUpdateInstaller.validateDownloadManifest(zeroVersion));
    }

    @Test
    public void downloadGateRejectsMalformedVersionAndDigest() {
        BrowserUpdateManifest malformedVersion = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 7L, "../0.2.5", APK_URL, DIGEST);
        BrowserUpdateManifest malformedDigest = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 7L, "0.2.5", APK_URL, "not-a-sha256");

        assertThrows(GeneralSecurityException.class,
            () -> BrowserUpdateInstaller.validateDownloadManifest(malformedVersion));
        assertThrows(GeneralSecurityException.class,
            () -> BrowserUpdateInstaller.validateDownloadManifest(malformedDigest));
    }

    @Test
    public void downloadGateRejectsNonReleaseAndNonHttpsApkUrls() {
        BrowserUpdateManifest externalHost = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 7L, "0.2.5",
            "https://example.com/syntax.apk", DIGEST);
        BrowserUpdateManifest insecureUrl = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 7L, "0.2.5",
            "http://github.com/PeareMichael/Syntax/releases/download/v0.2.5/syntax.apk",
            DIGEST);

        assertThrows(GeneralSecurityException.class,
            () -> BrowserUpdateInstaller.validateDownloadManifest(externalHost));
        assertThrows(GeneralSecurityException.class,
            () -> BrowserUpdateInstaller.validateDownloadManifest(insecureUrl));
    }

    @Test
    public void retainedFilenameAcceptsOnlyGeneratedPrivateCacheNames() {
        assertTrue(BrowserUpdateInstaller.isSafeRetainedFilename(
            "syntax-update-7-1735320000000.apk"));
        assertTrue(BrowserUpdateInstaller.isSafeRetainedFilename(
            "syntax-update-123456-abc_DEF-9.apk"));

        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename(null));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("../syntax-update-7-1.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-7-1.apk/other"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-7-.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-x-1.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-7-1.APK"));
    }
}
