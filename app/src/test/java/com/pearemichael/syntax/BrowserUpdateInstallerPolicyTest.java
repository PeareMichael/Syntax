package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class BrowserUpdateInstallerPolicyTest {
    @Test
    public void acceptsGeneratedPrivateCacheFilenames() {
        assertTrue(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-a1b2c.apk"));
        assertTrue(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-ABCDE.apk"));
        assertTrue(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-a_b-c.apk"));
    }

    @Test
    public void onlyAcceptsStrictlyNewerVersionCodes() {
        assertTrue(BrowserUpdateInstaller.isStrictUpgrade(43L, 42L));
        assertFalse(BrowserUpdateInstaller.isStrictUpgrade(42L, 42L));
        assertFalse(BrowserUpdateInstaller.isStrictUpgrade(41L, 42L));
        assertFalse(BrowserUpdateInstaller.isStrictUpgrade(0L, 0L));
        assertFalse(BrowserUpdateInstaller.isStrictUpgrade(-1L, 0L));
    }

    @Test
    public void acceptsOnlyCompleteOfficialReleaseManifestMetadataBeforeDownload() throws Exception {
        BrowserUpdateManifest valid = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 42L, "0.2.3",
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk",
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
        BrowserUpdateInstaller.validateDownloadManifest(valid);
    }

    @Test
    public void rejectsWrongPackageAndMalformedManifestBeforeDownload() {
        BrowserUpdateManifest wrongPackage = new BrowserUpdateManifest(
            "com.example.other", 42L, "0.2.3",
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk",
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
        try {
            BrowserUpdateInstaller.validateDownloadManifest(wrongPackage);
            throw new AssertionError("Wrong package must be rejected.");
        } catch (java.security.GeneralSecurityException expected) { }

        BrowserUpdateManifest unsafeUrl = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 42L, "0.2.3",
            "https://attacker.example/syntax.apk",
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
        try {
            BrowserUpdateInstaller.validateDownloadManifest(unsafeUrl);
            throw new AssertionError("Non-official download URL must be rejected.");
        } catch (java.security.GeneralSecurityException expected) { }

        BrowserUpdateManifest missingUrl = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 42L, "0.2.3", null,
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
        try {
            BrowserUpdateInstaller.validateDownloadManifest(missingUrl);
            throw new AssertionError("Missing asset URL must be rejected.");
        } catch (java.security.GeneralSecurityException expected) { }

        BrowserUpdateManifest malformedDigest = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 42L, "0.2.3",
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk",
            "not-a-sha256");
        try {
            BrowserUpdateInstaller.validateDownloadManifest(malformedDigest);
            throw new AssertionError("Malformed digest must be rejected.");
        } catch (java.security.GeneralSecurityException expected) { }
    }

    @Test
    public void rejectsUnsafeOrUnexpectedCacheFilenames() {
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename(null));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("../syntax-update-42-a1b2c.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-../escape.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-x-a1b2c.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("other-update-42-a1b2c.apk"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-a1b2c.apk/extra"));
        assertFalse(BrowserUpdateInstaller.isSafeRetainedFilename("syntax-update-42-a1b2c .apk"));
    }

    @Test
    public void rejectsAmbiguousOrUntrustedOfficialReleaseUrlVariants() throws Exception {
        String prefix = "https://github.com/PeareMichael/Syntax/releases/download/v0.2.3/";
        String[] rejected = {
            "http://github.com/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk",
            "https://github.com.evil.example/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk",
            "https://github.com@attacker.example/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk",
            "https://attacker.example@github.com/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk",
            "https://github.com:444/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk",
            prefix + "syntax.apk?download=1",
            prefix + "syntax.apk#asset",
            prefix + "%2e%2e.apk",
            "https://github.com/OtherOwner/Syntax/releases/download/v0.2.3/syntax.apk",
            "https://github.com/PeareMichael/OtherRepo/releases/download/v0.2.3/syntax.apk"
        };
        for (String url : rejected) {
            BrowserUpdateManifest candidate = new BrowserUpdateManifest(
                BrowserUpdateManifest.EXPECTED_PACKAGE, 42L, "0.2.3", url,
                "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
            org.junit.Assert.assertThrows(
                "Unsafe release URL must be rejected: " + url,
                java.security.GeneralSecurityException.class,
                () -> BrowserUpdateInstaller.validateDownloadManifest(candidate));
        }
    }

    @Test
    public void enforcesApkSizeLimitAtAndAroundTheBoundary() {
        assertTrue(BrowserUpdateManifest.isWithinApkSizeLimit(0L));
        assertTrue(BrowserUpdateManifest.isWithinApkSizeLimit(BrowserUpdateManifest.MAX_APK_BYTES));
        assertFalse(BrowserUpdateManifest.isWithinApkSizeLimit(-1L));
        assertFalse(BrowserUpdateManifest.isWithinApkSizeLimit(BrowserUpdateManifest.MAX_APK_BYTES + 1L));
    }

    @Test
    public void rejectsMissingOrMalformedVersionMetadataBeforeDownload() {
        String officialUrl =
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2.3/syntax.apk";
        String digest =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        BrowserUpdateManifest[] invalid = {
            null,
            new BrowserUpdateManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 0L,
                "0.2.3", officialUrl, digest),
            new BrowserUpdateManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, -1L,
                "0.2.3", officialUrl, digest),
            new BrowserUpdateManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 42L,
                null, officialUrl, digest),
            new BrowserUpdateManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 42L,
                "", officialUrl, digest),
            new BrowserUpdateManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 42L,
                "../0.2.3", officialUrl, digest),
            new BrowserUpdateManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 42L,
                "0.2.3", "   ", digest),
            new BrowserUpdateManifest(BrowserUpdateManifest.EXPECTED_PACKAGE, 42L,
                "0.2.3", officialUrl, null)
        };

        for (BrowserUpdateManifest candidate : invalid) {
            org.junit.Assert.assertThrows(
                "Incomplete or malformed update metadata must be rejected before download.",
                java.security.GeneralSecurityException.class,
                () -> BrowserUpdateInstaller.validateDownloadManifest(candidate));
        }
    }
    @Test
    public void operationDeadlineExpiresAtTheExactBoundary() {
        assertFalse(BrowserUpdateInstaller.isDeadlineExceeded(100L, 99L));
        assertTrue(BrowserUpdateInstaller.isDeadlineExceeded(100L, 100L));
        assertTrue(BrowserUpdateInstaller.isDeadlineExceeded(100L, 101L));
    }

}
