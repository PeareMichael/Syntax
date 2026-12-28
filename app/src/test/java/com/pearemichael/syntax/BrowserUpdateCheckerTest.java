package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BrowserUpdateCheckerTest {
    @Test
    public void updateRequestsDisableHttpCachingAndRequireFreshMetadata() throws Exception {
        java.net.HttpURLConnection connection =
            (java.net.HttpURLConnection) new java.net.URL("https://api.github.com/").openConnection();
        try {
            BrowserUpdateChecker.configureNoCache(connection);
            assertFalse(connection.getUseCaches());
            org.junit.Assert.assertEquals("no-cache, no-store, max-age=0, must-revalidate",
                connection.getRequestProperty("Cache-Control"));
            org.junit.Assert.assertEquals("no-cache", connection.getRequestProperty("Pragma"));
            org.junit.Assert.assertEquals("0", connection.getRequestProperty("Expires"));
        } finally {
            connection.disconnect();
        }
    }

    @Test
    public void missingContextIsRejectedBeforeStartingUpdateCheck() {
        assertThrows(IllegalArgumentException.class,
            () -> BrowserUpdateChecker.checkForUpdate(null));
    }

    @Test
    public void officialHttpsApiEndpointIsTrusted() {
        assertTrue(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://api.github.com/repos/PeareMichael/Syntax/releases/latest", true));
    }

    @Test
    public void officialHttpsReleaseAssetEndpointsAreTrusted() {
        assertTrue(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v1/syntax.apk", false));
        assertTrue(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://release-assets.githubusercontent.com/asset?token=temporary", false));
        assertTrue(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://objects.githubusercontent.com/asset?token=temporary", false));
    }

    @Test
    public void redirectsCannotDowngradeToHttp() {
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "http://api.github.com/repos/PeareMichael/Syntax/releases/latest", true));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "http://release-assets.githubusercontent.com/asset", false));
    }

    @Test
    public void apiRedirectsMustRemainOnTheExactLatestReleaseEndpoint() {
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://api.github.com/repos/attacker/Syntax/releases/latest", true));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://api.github.com/repos/PeareMichael/Syntax/releases/tags/v1", true));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://api.github.com/repos/PeareMichael/Syntax/releases/latest?per_page=1", true));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://api.github.com/repos/PeareMichael/Syntax/releases/latest#fragment", true));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://api.github.com/redirect", true));
    }

    @Test
    public void githubRedirectsMustRemainOnLiteralSyntaxReleaseAssetPaths() {
        assertTrue(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v2/syntax-update.json", false));
        assertTrue(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v2/syntax.apk", false));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://github.com/PeareMichael/Syntax/releases/latest", false));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://github.com/attacker/Syntax/releases/download/v2/syntax.apk", false));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v2/other.apk", false));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v2/syntax.apk?download=1", false));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v2/syntax.apk#fragment", false));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v2%2Fextra/syntax.apk", false));
    }

    @Test
    public void signedManifestMustMatchTheExactPublishedReleaseTagAndApk() throws Exception {
        BrowserUpdateManifest matching = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 8L, "0.2.6",
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2.6/syntax.apk",
            "a".repeat(64));
        BrowserUpdateChecker.validateManifestReleaseBinding(matching, "v0.2.6");
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestReleaseBinding(matching, "v0.2.5"));
        BrowserUpdateManifest wrongApk = new BrowserUpdateManifest(
            BrowserUpdateManifest.EXPECTED_PACKAGE, 8L, "0.2.6",
            "https://github.com/PeareMichael/Syntax/releases/download/v0.2.5/syntax.apk",
            "a".repeat(64));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestReleaseBinding(wrongApk, "v0.2.6"));
    }

    @Test
    public void manifestAssetMustBelongToTheExactLatestReleaseTag() throws Exception {
        BrowserUpdateChecker.validateManifestAssetUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v1.2.3/syntax-update.json",
            "v1.2.3");
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestAssetUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/v1.2.2/syntax-update.json",
                "v1.2.3"));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestAssetUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/v1.2.3/syntax-update.json",
                "../v1.2.3"));
    }

    @Test
    public void redirectsCannotUseUntrustedHostsOrWrongEndpointClass() {
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl("https://github.example/asset", false));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl("https://release-assets.githubusercontent.com/asset", true));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl("https://api.github.com/asset", false));
    }

    @Test
    public void redirectsRejectCredentialsAndUnexpectedPorts() {
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://user@api.github.com/repos/PeareMichael/Syntax/releases/latest", true));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://api.github.com:444/repos/PeareMichael/Syntax/releases/latest", true));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://api.github.com:/repos/PeareMichael/Syntax/releases/latest", true));
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl(
            "https://release-assets.githubusercontent.com:/asset", false));
    }


    @Test
    public void releaseAssetUrlsMustUseOneLiteralTagAndFilenameSegment() throws Exception {
        BrowserUpdateChecker.validateManifestAssetUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v1/syntax-update.json");
        BrowserUpdateManifest.validateReleaseUrl(
            "https://github.com/PeareMichael/Syntax/releases/download/v1/syntax.apk");

        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestAssetUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/v1/extra/syntax-update.json"));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestAssetUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/../syntax-update.json"));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestAssetUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/v1%2Fextra/syntax-update.json"));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestAssetUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/v1/other.json"));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestAssetUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/v1/SYNTAX-UPDATE.JSON"));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateChecker.validateManifestAssetUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/v1/syntax-update.json?download=1"));

        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.validateReleaseUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/v1/../syntax.apk"));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.validateReleaseUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/../syntax.apk"));
        assertThrows(java.security.GeneralSecurityException.class,
            () -> BrowserUpdateManifest.validateReleaseUrl(
                "https://github.com/PeareMichael/Syntax/releases/download/v1%2Fextra/syntax.apk"));
    }

    @Test
    public void manifestAndApkAssetsRejectAuthorityAndSuffixConfusion() throws Exception {
        String[] invalidManifestUrls = {
            "https://user@github.com/PeareMichael/Syntax/releases/download/v1/syntax-update.json",
            "https://github.com.evil.example/PeareMichael/Syntax/releases/download/v1/syntax-update.json",
            "https://github.com./PeareMichael/Syntax/releases/download/v1/syntax-update.json",
            "https://github.com:444/PeareMichael/Syntax/releases/download/v1/syntax-update.json",
            "https://github.com/PeareMichael/Syntax/releases/download/v1/syntax-update.json?download=1",
            "https://github.com/PeareMichael/Syntax/releases/download/v1/syntax-update.json#fragment",
            "https://github.com/PeareMichael/Syntax/releases/download/v1/%2e%2e/syntax-update.json"
        };
        String[] invalidApkUrls = {
            "https://user@github.com/PeareMichael/Syntax/releases/download/v1/syntax.apk",
            "https://github.com.evil.example/PeareMichael/Syntax/releases/download/v1/syntax.apk",
            "https://github.com./PeareMichael/Syntax/releases/download/v1/syntax.apk",
            "https://github.com:444/PeareMichael/Syntax/releases/download/v1/syntax.apk",
            "https://github.com/PeareMichael/Syntax/releases/download/v1/syntax.apk?download=1",
            "https://github.com/PeareMichael/Syntax/releases/download/v1/syntax.apk#fragment",
            "https://github.com/PeareMichael/Syntax/releases/download/v1/%2e%2e/syntax.apk"
        };

        for (String url : invalidManifestUrls) {
            assertThrows("Manifest URL must reject " + url,
                    java.security.GeneralSecurityException.class,
                    () -> BrowserUpdateChecker.validateManifestAssetUrl(url));
        }
        for (String url : invalidApkUrls) {
            assertThrows("APK URL must reject " + url,
                    java.security.GeneralSecurityException.class,
                    () -> BrowserUpdateManifest.validateReleaseUrl(url));
        }

        BrowserUpdateChecker.validateManifestAssetUrl(
                "https://github.com:443/PeareMichael/Syntax/releases/download/v1/syntax-update.json");
        BrowserUpdateManifest.validateReleaseUrl(
                "https://github.com:443/PeareMichael/Syntax/releases/download/v1/syntax.apk");
    }

    @Test
    public void apkSizeLimitIsInclusiveAndRejectsOversizedOrNegativeValues() {
        assertTrue(BrowserUpdateManifest.isWithinApkSizeLimit(0L));
        assertTrue(BrowserUpdateManifest.isWithinApkSizeLimit(
            BrowserUpdateManifest.MAX_APK_BYTES));
        assertFalse(BrowserUpdateManifest.isWithinApkSizeLimit(
            BrowserUpdateManifest.MAX_APK_BYTES + 1L));
        assertFalse(BrowserUpdateManifest.isWithinApkSizeLimit(-1L));
    }

    @Test
    public void malformedRedirectUrlIsRejected() {
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl("not a URL", false));
    }
}
