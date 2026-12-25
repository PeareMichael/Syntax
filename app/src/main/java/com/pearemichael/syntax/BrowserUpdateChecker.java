package com.pearemichael.syntax;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

/** Checks the official GitHub latest release and verifies its signed update manifest. */
public final class BrowserUpdateChecker {
    private static final String RELEASE_API =
        "https://api.github.com/repos/PeareMichael/Syntax/releases/latest";
    private static final String MANIFEST_ASSET = "syntax-update.json";
    private static final int MAX_RELEASE_BYTES = 256 * 1024;
    private static final int MAX_MANIFEST_BYTES = 64 * 1024;

    private BrowserUpdateChecker() { }

    /** Returns a verified newer update, or null when no newer official release exists. */
    public static BrowserUpdateManifest checkForUpdate(Context context)
            throws IOException, GeneralSecurityException, org.json.JSONException {
        JSONObject release = new JSONObject(readUrl(RELEASE_API, MAX_RELEASE_BYTES, true));
        JSONArray assets = release.getJSONArray("assets");
        String manifestUrl = null;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject asset = assets.getJSONObject(i);
            if (MANIFEST_ASSET.equals(asset.optString("name"))) {
                manifestUrl = asset.getString("browser_download_url");
                break;
            }
        }
        if (manifestUrl == null) throw new IOException("Latest SYNTAX release does not contain a signed update manifest.");
        validateManifestAssetUrl(manifestUrl);

        String json = readUrl(manifestUrl, MAX_MANIFEST_BYTES, false);
        String pinnedKey = context.getString(R.string.browser_update_public_key);
        BrowserUpdateManifest manifest =
            BrowserUpdateManifest.parseAndVerify(json, pinnedKey);
        if (!manifest.isNewerThan(getInstalledVersionCode(context))) return null;
        return manifest;
    }

    static boolean isTrustedFinalUrl(String address, boolean apiRequest) {
        try {
            java.net.URI uri = new java.net.URI(address);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            int port = uri.getPort();
            if (!"https".equalsIgnoreCase(scheme) || host == null
                || uri.getRawAuthority() == null || uri.getRawAuthority().endsWith(":")
                || uri.getUserInfo() != null || (port != -1 && port != 443)) {
                return false;
            }
            if (apiRequest) return "api.github.com".equalsIgnoreCase(host);
            return "github.com".equalsIgnoreCase(host)
                || "release-assets.githubusercontent.com".equalsIgnoreCase(host)
                || "objects.githubusercontent.com".equalsIgnoreCase(host);
        } catch (java.net.URISyntaxException ignored) {
            return false;
        }
    }

    private static long getInstalledVersionCode(Context context)
            throws org.json.JSONException {
        try {
            PackageInfo info = context.getPackageManager()
                .getPackageInfo(context.getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        } catch (android.content.pm.PackageManager.NameNotFoundException error) {
            throw new org.json.JSONException("Installed SYNTAX package could not be identified.");
        }
    }

    private static void validateManifestAssetUrl(String input) throws GeneralSecurityException {
        try {
            java.net.URI uri = new java.net.URI(input);
            String path = uri.getPath();
            int port = uri.getPort();
            if (!"https".equalsIgnoreCase(uri.getScheme())
                || !"github.com".equalsIgnoreCase(uri.getHost())
                || uri.getRawAuthority() == null || uri.getRawAuthority().endsWith(":")
                || (port != -1 && port != 443)
                || uri.getUserInfo() != null
                || uri.getQuery() != null
                || uri.getFragment() != null
                || path == null
                || !path.startsWith("/PeareMichael/Syntax/releases/download/")
                || !path.toLowerCase(java.util.Locale.US).endsWith(".json")) {
                throw new GeneralSecurityException(
                    "Update manifest is not an official SYNTAX release asset.");
            }
        } catch (java.net.URISyntaxException error) {
            throw new GeneralSecurityException("Update manifest URL is malformed.", error);
        }
    }

    private static String readUrl(String address, int maximumBytes, boolean apiRequest)
            throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(15000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "SYNTAX-Android-Browser");
        connection.setRequestProperty("Accept",
            apiRequest ? "application/vnd.github+json" : "application/json");
        if (apiRequest) connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
        try {
            int status = connection.getResponseCode();
            if (status == HttpURLConnection.HTTP_NOT_FOUND && apiRequest) {
                throw new IOException("No published SYNTAX release was found.");
            }
            if (status < 200 || status >= 300) {
                throw new IOException("GitHub update request failed with HTTP " + status + ".");
            }
            if (!isTrustedFinalUrl(connection.getURL().toExternalForm(), apiRequest)) {
                throw new IOException("GitHub update request redirected to an untrusted HTTPS endpoint.");
            }
            try (InputStream input = connection.getInputStream();
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int count;
                int total = 0;
                while ((count = input.read(buffer)) != -1) {
                    total += count;
                    if (total > maximumBytes) throw new IOException("Update response is too large.");
                    output.write(buffer, 0, count);
                }
                return output.toString(StandardCharsets.UTF_8.name());
            }
        } finally {
            connection.disconnect();
        }
    }
}
