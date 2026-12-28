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
        if (context == null) {
            throw new IllegalArgumentException("Application context is required to check for updates.");
        }
        JSONObject release = new JSONObject(readUrl(RELEASE_API, MAX_RELEASE_BYTES, true));
        if (release.optBoolean("draft", true) || release.optBoolean("prerelease", true)) {
            throw new IOException("Latest SYNTAX release is not a published stable release.");
        }
        String releaseTag = release.optString("tag_name", "");
        if (!releaseTag.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IOException("Latest SYNTAX release tag is invalid.");
        }
        JSONArray assets = release.getJSONArray("assets");
        String manifestUrl = null;
        int manifestAssetCount = 0;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject asset = assets.getJSONObject(i);
            if (MANIFEST_ASSET.equals(asset.optString("name"))) {
                manifestAssetCount++;
                manifestUrl = asset.getString("browser_download_url");
                long assetSize = asset.optLong("size", -1L);
                if (assetSize <= 0L || assetSize > MAX_MANIFEST_BYTES) {
                    throw new IOException("Latest SYNTAX update manifest asset size is invalid.");
                }
            }
        }
        if (manifestAssetCount != 1 || manifestUrl == null) {
            throw new IOException("Latest SYNTAX release must contain exactly one signed update manifest.");
        }
        validateManifestAssetUrl(manifestUrl, releaseTag);

        String json = readUrl(manifestUrl, MAX_MANIFEST_BYTES, false);
        String pinnedKey = context.getString(R.string.browser_update_public_key);
        BrowserUpdateManifest manifest =
            BrowserUpdateManifest.parseAndVerify(json, pinnedKey);
        validateManifestReleaseBinding(manifest, releaseTag);
        if (!manifest.isNewerThan(getInstalledVersionCode(context))) return null;
        // Release notes are display-only metadata from the official HTTPS release API.
        // They never participate in manifest, APK digest, package or signer trust decisions.
        return new BrowserUpdateManifest(manifest.packageName, manifest.versionCode,
            manifest.versionName, manifest.apkUrl, manifest.sha256,
            release.optString("body", ""));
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
            if (apiRequest) return "api.github.com".equalsIgnoreCase(host)
                && "/repos/PeareMichael/Syntax/releases/latest".equals(uri.getRawPath())
                && uri.getQuery() == null && uri.getFragment() == null;
            if ("github.com".equalsIgnoreCase(host)) {
                String releaseAssetPath = uri.getRawPath();
                return uri.getQuery() == null && uri.getFragment() == null
                    && releaseAssetPath != null
                    && releaseAssetPath.matches(
                        "/PeareMichael/Syntax/releases/download/[A-Za-z0-9][A-Za-z0-9._-]*/(syntax-update\\.json|syntax\\.apk)");
            }
            return "release-assets.githubusercontent.com".equalsIgnoreCase(host)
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

    static void validateManifestAssetUrl(String input) throws GeneralSecurityException {
        try {
            java.net.URI uri = new java.net.URI(input);
            String path = uri.getRawPath();
            int port = uri.getPort();
            if (!"https".equalsIgnoreCase(uri.getScheme())
                || !"github.com".equalsIgnoreCase(uri.getHost())
                || uri.getRawAuthority() == null || uri.getRawAuthority().endsWith(":")
                || (port != -1 && port != 443)
                || uri.getUserInfo() != null
                || uri.getQuery() != null
                || uri.getFragment() != null
                || path == null
                || !path.matches("/PeareMichael/Syntax/releases/download/[A-Za-z0-9][A-Za-z0-9._-]*/syntax-update\\.json")) {
                throw new GeneralSecurityException(
                    "Update manifest is not an official SYNTAX release asset.");
            }
        } catch (java.net.URISyntaxException error) {
            throw new GeneralSecurityException("Update manifest URL is malformed.", error);
        }
    }

    static void validateManifestReleaseBinding(BrowserUpdateManifest manifest, String releaseTag)
            throws GeneralSecurityException {
        if (manifest == null || releaseTag == null
                || !releaseTag.equals("v" + manifest.versionName)
                || !("https://github.com/PeareMichael/Syntax/releases/download/"
                    + releaseTag + "/syntax.apk").equals(manifest.apkUrl)) {
            throw new GeneralSecurityException(
                "Signed update manifest metadata does not match its published release.");
        }
    }

    static void validateManifestAssetUrl(String input, String expectedTag)
            throws GeneralSecurityException {
        validateManifestAssetUrl(input);
        try {
            String expectedPath = "/PeareMichael/Syntax/releases/download/"
                + expectedTag + "/syntax-update.json";
            if (expectedTag == null || !expectedTag.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                    || !expectedPath.equals(new java.net.URI(input).getRawPath())) {
                throw new GeneralSecurityException(
                    "Update manifest asset does not belong to the latest SYNTAX release.");
            }
        } catch (java.net.URISyntaxException error) {
            throw new GeneralSecurityException("Update manifest URL is malformed.", error);
        }
    }

    static void configureNoCache(HttpURLConnection connection) {
        connection.setUseCaches(false);
        connection.setRequestProperty("Cache-Control", "no-cache, no-store, max-age=0, must-revalidate");
        connection.setRequestProperty("Pragma", "no-cache");
        connection.setRequestProperty("Expires", "0");
    }

    private static String readUrl(String address, int maximumBytes, boolean apiRequest)
            throws IOException {
        URL current = new URL(address);
        for (int redirects = 0; redirects <= 5; redirects++) {
            if (!isTrustedFinalUrl(current.toExternalForm(), apiRequest)) {
                throw new IOException("GitHub update request uses an untrusted HTTPS endpoint.");
            }
            HttpURLConnection connection = (HttpURLConnection) current.openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            connection.setInstanceFollowRedirects(false);
            configureNoCache(connection);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "SYNTAX-Android-Browser");
            connection.setRequestProperty("Accept",
                apiRequest ? "application/vnd.github+json" : "application/json");
            if (apiRequest) connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
            try {
                int status = connection.getResponseCode();
                if (status == HttpURLConnection.HTTP_MOVED_PERM
                    || status == HttpURLConnection.HTTP_MOVED_TEMP
                    || status == HttpURLConnection.HTTP_SEE_OTHER
                    || status == 307 || status == 308) {
                    String location = connection.getHeaderField("Location");
                    if (location == null || redirects == 5) {
                        throw new IOException("GitHub update redirect is missing or exceeds the redirect limit.");
                    }
                    URL next = new URL(current, location);
                    if (!isTrustedFinalUrl(next.toExternalForm(), apiRequest)) {
                        throw new IOException("GitHub update request redirected to an untrusted HTTPS endpoint.");
                    }
                    current = next;
                    continue;
                }
                if (status == HttpURLConnection.HTTP_NOT_FOUND && apiRequest) {
                    throw new IOException("No published SYNTAX release was found.");
                }
                if (status < 200 || status >= 300) {
                    throw new IOException("GitHub update request failed with HTTP " + status + ".");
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
        throw new IOException("GitHub update redirect limit was exceeded.");
    }
}
