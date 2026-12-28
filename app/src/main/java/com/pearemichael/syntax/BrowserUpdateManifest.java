package com.pearemichael.syntax;

import java.net.URI;
import java.net.URISyntaxException;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.Locale;

/** Strict, fail-closed parser and verifier for the signed SYNTAX release manifest. */
public final class BrowserUpdateManifest {
    static final long MAX_APK_BYTES = 250L * 1024L * 1024L;
    public static final String EXPECTED_PACKAGE = "com.pearemichael.syntax";
    public final String packageName;
    public final long versionCode;
    public final String versionName;
    public final String apkUrl;
    public final String sha256;
    /** Informational release notes fetched from the official GitHub release API; never used for trust decisions. */
    public final String releaseNotes;

    BrowserUpdateManifest(String packageName, long versionCode, String versionName,
                                  String apkUrl, String sha256) {
        this(packageName, versionCode, versionName, apkUrl, sha256, "");
    }

    BrowserUpdateManifest(String packageName, long versionCode, String versionName,
                          String apkUrl, String sha256, String releaseNotes) {
        this.packageName = packageName;
        this.versionCode = versionCode;
        this.versionName = versionName;
        this.apkUrl = apkUrl;
        this.sha256 = sha256;
        this.releaseNotes = sanitizeReleaseNotes(releaseNotes);
    }

    /** Bounds and removes presentation markup from publisher notes before native UI display. */
    static String sanitizeReleaseNotes(String input) {
        if (input == null || input.trim().isEmpty()) return "";
        String value = input.replace("\r\n", "\n").replace(String.valueOf((char) 13), "\n");
        value = value.replaceAll("(?m)^#{1,6}\\s*", "");
        value = value.replaceAll("\\[([^\\]]+)\\]\\([^\\)]*\\)", "$1");
        value = value.replaceAll("[*_~]", "");
        value = value.replace(String.valueOf((char) 96), "");
        value = value.replaceAll("(?m)^\\s*[-+]\\s+", "• ");
        value = value.replaceAll("[^\\p{L}\\p{N}\\p{P}\\p{Z}\\n\\t]", "");
        value = value.trim();
        return value.length() <= 8000 ? value : value.substring(0, 8000).trim() + "…";
    }
    public static BrowserUpdateManifest parseAndVerify(String json, String pinnedPublicKeyBase64)
            throws JSONException, GeneralSecurityException {
        if (pinnedPublicKeyBase64 == null || pinnedPublicKeyBase64.trim().isEmpty()) {
            throw new GeneralSecurityException("Publisher public key is not configured.");
        }
        JSONObject object = new JSONObject(json);
        java.util.Iterator<String> fields = object.keys();
        while (fields.hasNext()) {
            String field = fields.next();
            if (!"packageName".equals(field) && !"versionCode".equals(field)
                && !"versionName".equals(field) && !"apkUrl".equals(field)
                && !"sha256".equals(field) && !"signature".equals(field)) {
                throw new GeneralSecurityException("Manifest contains an unsupported field.");
            }
        }
        String packageName = object.getString("packageName");
        Object versionCodeValue = object.get("versionCode");
        if (!(versionCodeValue instanceof Number)) {
            throw new GeneralSecurityException("Manifest version code must be a JSON integer.");
        }
        String versionCodeText = versionCodeValue.toString();
        if (!versionCodeText.matches("[1-9][0-9]{0,18}")) {
            throw new GeneralSecurityException("Manifest version code must be a positive integer.");
        }
        final long versionCode;
        try {
            versionCode = Long.parseLong(versionCodeText);
        } catch (NumberFormatException error) {
            throw new GeneralSecurityException("Manifest version code is out of range.", error);
        }
        String versionName = object.getString("versionName");
        String apkUrl = object.getString("apkUrl");
        String sha256 = object.getString("sha256").toLowerCase(Locale.US);
        String signatureText = object.getString("signature");

        if (!EXPECTED_PACKAGE.equals(packageName)) {
            throw new GeneralSecurityException("Manifest package does not match SYNTAX.");
        }
        if (versionCode <= 0L || !versionName.matches("[A-Za-z0-9][A-Za-z0-9._+-]{0,63}")) {
            throw new GeneralSecurityException("Manifest version is invalid.");
        }
        if (!sha256.matches("[0-9a-f]{64}")) {
            throw new GeneralSecurityException("Manifest SHA-256 digest is invalid.");
        }
        validateReleaseUrl(apkUrl);

        byte[] encodedKey;
        byte[] signatureBytes;
        try {
            encodedKey = Base64.getDecoder().decode(pinnedPublicKeyBase64.trim());
            signatureBytes = Base64.getDecoder().decode(signatureText);
        } catch (IllegalArgumentException error) {
            throw new GeneralSecurityException("Manifest key or signature encoding is invalid.", error);
        }
        PublicKey publicKey = KeyFactory.getInstance("RSA")
            .generatePublic(new X509EncodedKeySpec(encodedKey));
        if (!(publicKey instanceof RSAPublicKey)
            || ((RSAPublicKey) publicKey).getModulus().bitLength() < 2048) {
            throw new GeneralSecurityException("Publisher RSA key must be at least 2048 bits.");
        }
        Signature verifier = Signature.getInstance("SHA256withRSA");
        verifier.initVerify(publicKey);
        verifier.update(canonicalPayload(packageName, versionCode, versionName, apkUrl, sha256)
            .getBytes(java.nio.charset.StandardCharsets.UTF_8));
        if (!verifier.verify(signatureBytes)) {
            throw new GeneralSecurityException("Release manifest signature is invalid.");
        }
        return new BrowserUpdateManifest(packageName, versionCode, versionName, apkUrl, sha256);
    }

    public boolean isNewerThan(long installedVersionCode) {
        return versionCode > installedVersionCode;
    }

    public boolean verifyApkDigest(InputStream input) throws GeneralSecurityException, IOException {
        if (input == null) return false;
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[32768];
        int count;
        long total = 0L;
        while ((count = input.read(buffer)) != -1) {
            total += count;
            if (!isWithinApkSizeLimit(total)) return false;
            digest.update(buffer, 0, count);
        }
        StringBuilder actual = new StringBuilder(64);
        for (byte value : digest.digest()) actual.append(String.format(Locale.US, "%02x", value & 0xff));
        return MessageDigest.isEqual(
            sha256.getBytes(java.nio.charset.StandardCharsets.US_ASCII),
            actual.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII));
    }

    static boolean isWithinApkSizeLimit(long bytes) {
        return bytes >= 0L && bytes <= MAX_APK_BYTES;
    }

    public static String canonicalPayload(String packageName, long versionCode, String versionName,
                                          String apkUrl, String sha256) {
        return packageName + "\n" + versionCode + "\n" + versionName + "\n"
            + apkUrl + "\n" + sha256.toLowerCase(Locale.US);
    }

    static void validateReleaseUrl(String input) throws GeneralSecurityException {
        try {
            URI uri = new URI(input);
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
                || !path.matches("/PeareMichael/Syntax/releases/download/[A-Za-z0-9][A-Za-z0-9._-]*/[A-Za-z0-9][A-Za-z0-9._-]*(?i:\\.apk)")) {
                throw new GeneralSecurityException(
                    "APK URL must be an official HTTPS SYNTAX release asset.");
            }
        } catch (URISyntaxException error) {
            throw new GeneralSecurityException("APK release URL is malformed.", error);
        }
    }
}
