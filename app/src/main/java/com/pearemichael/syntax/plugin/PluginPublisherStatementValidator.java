package com.pearemichael.syntax.plugin;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Validates publisher-statement structure and its bindings to exact manifest/inventory bytes.
 * It does NOT verify Ed25519 signatures or establish publisher trust.
 */
public final class PluginPublisherStatementValidator {
    private static final Pattern ID = Pattern.compile(
            "^[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*){2,}$");
    private static final Pattern SEMVER = Pattern.compile(
            "^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)$");
    private static final Pattern UTC = Pattern.compile(
            "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\.\\d+)?Z$");

    public static final class Result {
        public final boolean valid;
        public final String reason;
        public final String keyId;
        private Result(boolean valid, String reason, String keyId) {
            this.valid = valid;
            this.reason = reason;
            this.keyId = keyId;
        }
    }

    private PluginPublisherStatementValidator() {}

    public static Result validate(byte[] statementBytes, byte[] manifestBytes,
            PluginPackageManifestValidator.Result manifest) {
        if (statementBytes == null || manifestBytes == null || manifest == null || !manifest.valid) {
            return fail("publisher-statement-input-invalid");
        }
        try {
            JSONObject statement = PluginPackageManifestValidator.parseStrictJsonObject(
                    statementBytes, PluginStrictZipArchiveInspector.MAX_PUBLISHER_BYTES);
            if (!keys(statement, "format", "pluginId", "pluginVersion", "publisherId",
                    "manifestSha256", "payloadInventorySha256", "packageFormat", "keyId",
                    "createdAt", "signatureAlgorithm")) return fail("publisher-statement-fields-invalid");
            if (!"syntax-publisher-statement/1".equals(string(statement, "format", 64))
                    || !"syntax-plugin-zip/1".equals(string(statement, "packageFormat", 64))
                    || !"Ed25519".equals(string(statement, "signatureAlgorithm", 32))) {
                return fail("publisher-statement-format-unsupported");
            }
            String pluginId = string(statement, "pluginId", 253);
            String version = string(statement, "pluginVersion", 64);
            String publisherId = string(statement, "publisherId", 253);
            String manifestDigest = string(statement, "manifestSha256", 64);
            String inventoryDigest = string(statement, "payloadInventorySha256", 64);
            String keyId = string(statement, "keyId", 128);
            String createdAt = string(statement, "createdAt", 64);
            if (!ID.matcher(pluginId).matches() || !SEMVER.matcher(version).matches()
                    || !ID.matcher(publisherId).matches()
                    || !manifestDigest.matches("[a-f0-9]{64}")
                    || !inventoryDigest.matches("[a-f0-9]{64}")
                    || keyId.trim().isEmpty() || hasControl(keyId)
                    || !UTC.matcher(createdAt).matches()) {
                return fail("publisher-statement-value-invalid");
            }
            try { Instant.parse(createdAt); }
            catch (DateTimeParseException invalid) { return fail("publisher-created-at-invalid"); }

            if (!pluginId.equals(manifest.pluginId) || !version.equals(manifest.version)
                    || !publisherId.equals(manifest.publisherId)) {
                return fail("publisher-manifest-identity-mismatch");
            }
            if (!manifestDigest.equals(sha256(manifestBytes))) {
                return fail("publisher-manifest-digest-mismatch");
            }
            String canonicalInventory = canonicalInventory(manifest.inventory);
            if (!inventoryDigest.equals(sha256(canonicalInventory.getBytes(StandardCharsets.UTF_8)))) {
                return fail("publisher-inventory-digest-mismatch");
            }
            return new Result(true, "publisher-statement-bound-signature-and-trust-pending", keyId);
        } catch (JSONException | IllegalArgumentException invalid) {
            return fail("publisher-statement-validation-failed");
        }
    }

    /** Canonical JCS byte representation signed by the publisher (signature is stored separately). */
    public static byte[] canonicalizeForSignature(byte[] statementBytes) throws JSONException {
        JSONObject statement = PluginPackageManifestValidator.parseStrictJsonObject(
                statementBytes, PluginStrictZipArchiveInspector.MAX_PUBLISHER_BYTES);
        String[] names = {"createdAt", "format", "keyId", "manifestSha256", "packageFormat",
                "payloadInventorySha256", "pluginId", "pluginVersion", "publisherId",
                "signatureAlgorithm"};
        if (!keys(statement, names)) throw new JSONException("Publisher statement fields invalid");
        StringBuilder canonical = new StringBuilder("{");
        for (int i = 0; i < names.length; i++) {
            Object value = statement.get(names[i]);
            if (!(value instanceof String)) throw new JSONException("Publisher statement value must be a string");
            if (i > 0) canonical.append(',');
            canonical.append('"').append(names[i]).append("\":")
                    .append(quote((String) value));
        }
        canonical.append('}');
        return canonical.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String quote(String value) {
        StringBuilder out = new StringBuilder(value.length() + 2).append('"');
        final char[] hex = "0123456789abcdef".toCharArray();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '"') out.append("\\\"");
            else if (c == '\\\\') out.append("\\\\\\\\");
            else if (c == '\\b') out.append("\\b");
            else if (c == '\\f') out.append("\\f");
            else if (c == '\\n') out.append("\\n");
            else if (c == '\\r') out.append("\\r");
            else if (c == '\\t') out.append("\\t");
            else if (c < 0x20) {
                out.append("\\u00").append(hex[(c >>> 4) & 15]).append(hex[c & 15]);
            } else out.append(c);
        }
        return out.append('"').toString();
    }

    private static String canonicalInventory(
            Map<String, PluginStrictZipArchiveInspector.ExpectedFile> inventory) {
        StringBuilder out = new StringBuilder("[");
        boolean first = true;
        for (Map.Entry<String, PluginStrictZipArchiveInspector.ExpectedFile> item : inventory.entrySet()) {
            if (!first) out.append(',');
            first = false;
            // Manifest paths are constrained to the ASCII package alphabet; canonical JCS string
            // escaping therefore has no alternate representation for these path values.
            out.append("{\"path\":\"").append(item.getKey())
                    .append("\",\"sha256\":\"").append(item.getValue().sha256)
                    .append("\",\"size\":").append(item.getValue().size).append('}');
        }
        return out.append(']').toString();
    }

    private static boolean keys(JSONObject object, String... expected) {
        if (object.length() != expected.length) return false;
        java.util.Set<String> remaining = new java.util.HashSet<>();
        java.util.Collections.addAll(remaining, expected);
        java.util.Iterator<String> keys = object.keys();
        while (keys.hasNext()) if (!remaining.remove(keys.next())) return false;
        return remaining.isEmpty();
    }

    private static String string(JSONObject object, String key, int max) throws JSONException {
        Object value = object.get(key);
        if (!(value instanceof String)) throw new JSONException("Expected string");
        String text = (String) value;
        if (text.isEmpty() || text.length() > max) throw new JSONException("String bounds");
        return text;
    }

    private static boolean hasControl(String value) {
        for (int i = 0; i < value.length(); i++) if (Character.isISOControl(value.charAt(i))) return true;
        return false;
    }

    private static String sha256(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder out = new StringBuilder(64);
            for (byte value : digest) out.append(String.format(Locale.ROOT, "%02x", value & 255));
            return out.toString();
        } catch (Exception impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static Result fail(String reason) { return new Result(false, reason, ""); }
}
