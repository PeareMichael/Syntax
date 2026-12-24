package com.pearemichael.syntax;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class BrowserNavigationPolicyTest {
    @Test
    public void permitsSecureWebUrl() {
        assertTrue(BrowserNavigationPolicy.isAllowed("https://example.com/path?q=1"));
        assertTrue(BrowserNavigationPolicy.isAllowed("https://example.com:443/"));
    }

    @Test
    public void rejectsCleartextHttp() {
        assertFalse(BrowserNavigationPolicy.isAllowed("http://example.com/"));
    }

    @Test
    public void rejectsFileContentAndJavascriptSchemes() {
        assertFalse(BrowserNavigationPolicy.isAllowed("file:///sdcard/private.txt"));
        assertFalse(BrowserNavigationPolicy.isAllowed("content://provider/item"));
        assertFalse(BrowserNavigationPolicy.isAllowed("javascript:alert(1)"));
    }

    @Test
    public void rejectsIntentAndOtherSchemes() {
        assertFalse(BrowserNavigationPolicy.isAllowed("intent://example.com/#Intent;scheme=https;end"));
        assertFalse(BrowserNavigationPolicy.isAllowed("mailto:user@example.com"));
    }

    @Test
    public void rejectsCredentialsAndMalformedUrls() {
        assertFalse(BrowserNavigationPolicy.isAllowed("https://user:pass@example.com/"));
        assertFalse(BrowserNavigationPolicy.isAllowed("https://"));
        assertFalse(BrowserNavigationPolicy.isAllowed(null));
        assertFalse(BrowserNavigationPolicy.isAllowed(""));
    }

    @Test
    public void rejectsOutOfRangePorts() {
        assertFalse(BrowserNavigationPolicy.isAllowed("https://example.com:65536/"));
    }
}
