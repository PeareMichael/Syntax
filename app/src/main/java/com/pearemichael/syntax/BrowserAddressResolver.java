package com.pearemichael.syntax;

import java.net.IDN;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Resolves user-entered addresses without passing non-web schemes to WebView. */
public final class BrowserAddressResolver {
    public static final String HOME_URL = "https://duckduckgo.com/";

    private BrowserAddressResolver() {
    }

    public static String resolve(String input) {
        if (input == null || input.trim().isEmpty()) {
            return HOME_URL;
        }

        String value = input.trim();
        if (containsWhitespace(value)) {
            return search(value);
        }

        String candidate = value;
        if (candidate.matches("(?i)^[a-z][a-z0-9+.-]*:.*")) {
            if (candidate.regionMatches(true, 0, "http://", 0, 7)) {
                candidate = "https://" + candidate.substring(7);
            } else if (!candidate.matches("(?i)^https://.*")) {
                if (isBareHostWithPort(candidate)) {
                    candidate = "https://" + candidate;
                } else {
                    return search(value);
                }
            }
        } else {
            candidate = "https://" + candidate;
        }

        try {
            URI uri = normalizeInternationalHost(new URI(candidate));
            if ("https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && uri.getUserInfo() == null
                    && !hasExplicitEmptyPort(uri)
                    && (uri.getPort() == -1 || (uri.getPort() >= 1 && uri.getPort() <= 65535))) {
                return uri.toASCIIString();
            }
        } catch (Exception ignored) {
            // Invalid input becomes a search query.
        }
        return search(value);
    }

    private static boolean isBareHostWithPort(String value) {
        try {
            URI uri = new URI("https://" + value);
            return uri.getHost() != null
                    && uri.getUserInfo() == null
                    && uri.getPort() >= 1
                    && uri.getPort() <= 65535
                    && !hasExplicitEmptyPort(uri);
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * Converts a Unicode DNS name to IDN ASCII without decoding or re-encoding
     * the URL's raw path, query, or fragment.
     */
    private static URI normalizeInternationalHost(URI uri) throws URISyntaxException {
        String authority = uri.getRawAuthority();
        if (uri.getHost() != null || authority == null
                || authority.indexOf('@') >= 0 || authority.startsWith("[")) {
            return uri;
        }

        String host = authority;
        String portSuffix = "";
        int colon = authority.lastIndexOf(':');
        if (colon >= 0) {
            String portText = authority.substring(colon + 1);
            if (!portText.matches("[0-9]+")) {
                return uri;
            }
            int port = Integer.parseInt(portText);
            if (port > 65535) {
                return uri;
            }
            host = authority.substring(0, colon);
            portSuffix = ":" + portText;
        }

        String asciiHost = IDN.toASCII(host, IDN.USE_STD3_ASCII_RULES);
        StringBuilder normalized = new StringBuilder()
                .append(uri.getScheme())
                .append("://")
                .append(asciiHost)
                .append(portSuffix);

        String rawPath = uri.getRawPath();
        if (rawPath == null || rawPath.isEmpty()) {
            normalized.append('/');
        } else {
            normalized.append(rawPath);
        }
        if (uri.getRawQuery() != null) {
            normalized.append('?').append(uri.getRawQuery());
        }
        if (uri.getRawFragment() != null) {
            normalized.append('#').append(uri.getRawFragment());
        }
        return new URI(normalized.toString());
    }

    private static boolean hasExplicitEmptyPort(URI uri) {
        String authority = uri.getRawAuthority();
        return authority != null && authority.endsWith(":");
    }

    private static boolean containsWhitespace(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static String search(String query) {
        return "https://duckduckgo.com/?q="
                + URLEncoder.encode(query, StandardCharsets.UTF_8);
    }
}
