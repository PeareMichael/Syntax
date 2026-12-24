package com.pearemichael.syntax;

import java.net.URI;

/** Central HTTPS-only navigation policy shared by production WebView and regression tests. */
public final class BrowserNavigationPolicy {
    private BrowserNavigationPolicy() {}

    public static boolean isAllowed(String url) {
        if (url == null || url.isEmpty()) return false;
        try {
            URI uri = new URI(url);
            return "https".equalsIgnoreCase(uri.getScheme())
                && uri.getHost() != null
                && uri.getUserInfo() == null;
        } catch (Exception ignored) {
            return false;
        }
    }
}
