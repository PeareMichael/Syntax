package com.pearemichael.syntax;

import java.net.URI;

/** Central HTTPS-only navigation policy shared by production WebView and regression tests. */
public final class BrowserNavigationPolicy {
    private BrowserNavigationPolicy() {
    }

    public static boolean isAllowed(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }

        try {
            URI uri = new URI(url);
            int port = uri.getPort();
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && uri.getUserInfo() == null
                    && !hasExplicitEmptyPort(uri)
                    && (port == -1 || (port >= 0 && port <= 65535));
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean hasExplicitEmptyPort(URI uri) {
        String authority = uri.getRawAuthority();
        return authority != null && authority.endsWith(":");
    }
}
