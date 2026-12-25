package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BrowserUpdateCheckerTest {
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
    public void malformedRedirectUrlIsRejected() {
        assertFalse(BrowserUpdateChecker.isTrustedFinalUrl("not a URL", false));
    }
}
