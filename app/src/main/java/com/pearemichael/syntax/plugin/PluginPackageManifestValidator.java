package com.pearemichael.syntax.plugin;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.IOException;
import java.util.ArrayList;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Strict semantic validation for syntax-plugin-zip/1 manifest bytes.
 * The capability allowlist and host API version are supplied by the host, never by the package.
 */
public final class PluginPackageManifestValidator {
    private static final Pattern ID = Pattern.compile(
            "^[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*){2,}$");
    private static final Pattern SEMVER = Pattern.compile(
            "^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)$");
    private static final Pattern PATH = Pattern.compile("^plugin/[A-Za-z0-9._/-]+$");

    public static final class Result {
        public final boolean valid;
        public final String reason;
        public final String pluginId;
        public final String version;
        public final String publisherId;
        public final String entryPath;
        public final Map<String, PluginStrictZipArchiveInspector.ExpectedFile> inventory;
        private Result(boolean valid, String reason, String pluginId, String version,
                String publisherId, String entryPath,
                Map<String, PluginStrictZipArchiveInspector.ExpectedFile> inventory) {
            this.valid = valid;
            this.reason = reason;
            this.pluginId = pluginId;
            this.version = version;
            this.publisherId = publisherId;
            this.entryPath = entryPath;
            this.inventory = inventory;
        }
    }

    private PluginPackageManifestValidator() {}

    public static Result validate(byte[] bytes, PluginRecord record,
            Map<String, Integer> supportedCapabilities, String hostApiVersion) {
        if (bytes == null || record == null || supportedCapabilities == null
                || !isSemver(hostApiVersion)) return fail("manifest-input-invalid");
        if (bytes.length == 0 || bytes.length > PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES) {
            return fail("manifest-size-limit");
        }
        if ((bytes[0] & 255) == 0xef && bytes.length >= 3
                && (bytes[1] & 255) == 0xbb && (bytes[2] & 255) == 0xbf) {
            return fail("manifest-bom-not-allowed");
        }
        final String json;
        try {
            json = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException invalid) {
            return fail("manifest-utf8-invalid");
        }
        try {
            JSONObject root = StrictJson.parseObject(json);
            if (!keys(root, "manifestVersion", "id", "version", "name", "description",
                    "publisher", "entry", "runtime", "hostApi", "requestedCapabilities",
                    "dependencies", "files", "dataSchemaVersion")) return fail("manifest-fields-invalid");
            if (integer(root, "manifestVersion") != 1) return fail("manifest-version-unsupported");
            String id = string(root, "id", 253);
            String version = string(root, "version", 64);
            if (!ID.matcher(id).matches() || !isSemver(version)) return fail("plugin-identity-invalid");
            if (!id.equals(record.id) || !version.equals(record.version)) {
                return fail("plugin-record-binding-mismatch");
            }
            string(root, "name", 80);
            string(root, "description", 256);

            JSONObject publisher = object(root, "publisher");
            if (!keys(publisher, "id", "displayName")) return fail("publisher-fields-invalid");
            String publisherId = string(publisher, "id", 253);
            if (!ID.matcher(publisherId).matches()) return fail("publisher-id-invalid");
            string(publisher, "displayName", 80);

            String entry = string(root, "entry", 240);
            if (!safePayloadPath(entry)) return fail("entry-path-invalid");

            JSONObject runtime = object(root, "runtime");
            if (!keys(runtime, "name", "version")
                    || !"syntax-js-sandbox".equals(string(runtime, "name", 64))
                    || !"1".equals(string(runtime, "version", 16))) {
                return fail("runtime-unsupported");
            }

            JSONObject hostApi = object(root, "hostApi");
            if (!keys(hostApi, "minimum", "maximumExclusive")) return fail("host-api-fields-invalid");
            String minimum = string(hostApi, "minimum", 64);
            String maximum = string(hostApi, "maximumExclusive", 64);
            if (!isSemver(minimum) || !isSemver(maximum)
                    || compareSemver(minimum, maximum) >= 0
                    || compareSemver(minimum, hostApiVersion) > 0
                    || compareSemver(hostApiVersion, maximum) >= 0) {
                return fail("host-api-incompatible");
            }

            JSONArray requested = array(root, "requestedCapabilities");
            if (requested.length() > 16) return fail("capability-count-limit");
            Set<String> seenCapabilities = new HashSet<>();
            for (int i = 0; i < requested.length(); i++) {
                if (!(requested.get(i) instanceof JSONObject)) return fail("capability-entry-invalid");
                JSONObject capability = requested.getJSONObject(i);
                if (!keys(capability, "id", "version", "reason")) return fail("capability-fields-invalid");
                String capId = string(capability, "id", 96);
                int capVersion = integer(capability, "version");
                string(capability, "reason", 160);
                if (!capId.matches("^[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*)+$")
                        || capVersion < 1 || !seenCapabilities.add(capId)) {
                    return fail("capability-request-invalid");
                }
                Integer supported = supportedCapabilities.get(capId);
                if (supported == null || supported != capVersion) return fail("capability-unsupported");
            }
            // Bind the signed package's requests to the host metadata record. A package cannot
            // silently expand or substitute its requested capability set during review.
            if (!seenCapabilities.equals(new HashSet<>(record.declaredCapabilities))) {
                return fail("capability-record-binding-mismatch");
            }

            JSONArray dependencies = array(root, "dependencies");
            if (dependencies.length() != 0) return fail("dependencies-not-supported");

            JSONArray files = array(root, "files");
            if (files.length() < 1 || files.length() > 200) return fail("payload-count-limit");
            Map<String, PluginStrictZipArchiveInspector.ExpectedFile> inventory = new LinkedHashMap<>();
            String previousPath = null;
            for (int i = 0; i < files.length(); i++) {
                if (!(files.get(i) instanceof JSONObject)) return fail("inventory-entry-invalid");
                JSONObject item = files.getJSONObject(i);
                if (!keys(item, "path", "size", "sha256")) return fail("inventory-fields-invalid");
                String path = string(item, "path", 240);
                int size = integer(item, "size");
                String digest = string(item, "sha256", 64);
                if (!safePayloadPath(path) || path.endsWith("/") || size < 0
                        || size > PluginStrictZipArchiveInspector.MAX_FILE_BYTES
                        || !digest.matches("^[a-f0-9]{64}$")) return fail("inventory-entry-invalid");
                if (previousPath != null && previousPath.compareTo(path) >= 0) {
                    return fail("inventory-not-canonically-sorted");
                }
                previousPath = path;
                if (inventory.put(path, new PluginStrictZipArchiveInspector.ExpectedFile(size, digest)) != null) {
                    return fail("inventory-path-duplicate");
                }
            }
            if (!inventory.containsKey(entry)) return fail("entry-not-in-inventory");
            int schemaVersion = integer(root, "dataSchemaVersion");
            if (schemaVersion < 1) return fail("data-schema-version-invalid");
            return new Result(true, "manifest-valid", id, version, publisherId, entry, inventory);
        } catch (JSONException | IllegalArgumentException invalid) {
            return fail("manifest-semantic-validation-failed");
        }
    }

    /**
     * Reads only the candidate identity fields needed to stage an update. This is an
     * untrusted hint, not admission: callers must still run the complete manifest, ZIP,
     * publisher-signature, trust and consent checks before any host installation decision.
     */
    static PluginRecord readNewerUpdateCandidate(byte[] bytes, PluginRecord installed)
            throws IOException {
        if (installed == null || bytes == null) throw new IOException("Update candidate input missing");
        if (bytes.length == 0 || bytes.length > PluginStrictZipArchiveInspector.MAX_MANIFEST_BYTES) {
            throw new IOException("Update candidate manifest size is invalid");
        }
        if (bytes.length >= 3 && (bytes[0] & 255) == 0xef
                && (bytes[1] & 255) == 0xbb && (bytes[2] & 255) == 0xbf) {
            throw new IOException("Update candidate manifest BOM is not allowed");
        }
        try {
            String json = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
            JSONObject root = StrictJson.parseObject(json);
            if (!keys(root, "manifestVersion", "id", "version", "name", "description",
                    "publisher", "entry", "runtime", "hostApi", "requestedCapabilities",
                    "dependencies", "files", "dataSchemaVersion")
                    || integer(root, "manifestVersion") != 1) {
                throw new IOException("Update manifest structure is invalid");
            }
            String id = string(root, "id", 253);
            String version = string(root, "version", 64);
            if (!installed.id.equals(id)) {
                throw new IOException("Update candidate plugin ID does not match the installed plugin");
            }
            if (!isSemver(version) || !isSemver(installed.version)
                    || compareSemver(version, installed.version) <= 0) {
                throw new IOException("Update candidate must be a newer version of the installed plugin");
            }
            String name = string(root, "name", 80);
            String description = string(root, "description", 256);
            JSONArray requested = array(root, "requestedCapabilities");
            if (requested.length() > 16) throw new IOException("Update capability count limit");
            Set<String> unique = new LinkedHashSet<>();
            for (int i = 0; i < requested.length(); i++) {
                JSONObject item = requested.getJSONObject(i);
                if (!keys(item, "id", "version", "reason")) {
                    throw new IOException("Update capability declaration is invalid");
                }
                String capability = string(item, "id", 96);
                int capabilityVersion = integer(item, "version");
                string(item, "reason", 160);
                if (!capability.matches("^[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*)+$")
                        || capabilityVersion < 1 || !unique.add(capability)) {
                    throw new IOException("Update capability declaration is invalid");
                }
            }
            return new PluginRecord(installed.id, installed.packageName, name, version,
                    description, installed.compatibility, new ArrayList<>(unique),
                    PluginRecord.State.INSTALLED_DISABLED);
        } catch (CharacterCodingException | JSONException | IllegalArgumentException invalid) {
            throw new IOException("Update candidate manifest is invalid", invalid);
        }
    }

    static JSONObject parseStrictJsonObject(byte[] bytes, int maxBytes) throws JSONException {
        if (bytes == null || bytes.length == 0 || bytes.length > maxBytes) {
            throw new JSONException("JSON size limit");
        }
        if (bytes.length >= 3 && (bytes[0] & 255) == 0xef
                && (bytes[1] & 255) == 0xbb && (bytes[2] & 255) == 0xbf) {
            throw new JSONException("UTF-8 BOM not allowed");
        }
        final String source;
        try {
            source = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException invalid) {
            throw new JSONException("Invalid UTF-8");
        }
        return StrictJson.parseObject(source);
    }

    private static boolean safePayloadPath(String path) {
        if (path == null || path.length() < 8 || !PATH.matcher(path).matches()
                || path.startsWith("/") || path.indexOf('\\') >= 0 || path.indexOf(':') >= 0) return false;
        String[] parts = path.split("/", -1);
        if (!"plugin".equals(parts[0]) || parts.length < 2) return false;
        for (int i = 1; i < parts.length; i++) {
            String part = parts[i];
            if (part.isEmpty() || part.equals(".") || part.equals("..")
                    || part.endsWith(".") || part.endsWith(" ")) return false;
            String base = part.toUpperCase(Locale.ROOT).split("\\.", 2)[0];
            if (base.matches("CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]")) return false;
        }
        return true;
    }

    private static boolean isSemver(String value) { return value != null && SEMVER.matcher(value).matches(); }

    private static int compareSemver(String left, String right) {
        Matcher a = SEMVER.matcher(left), b = SEMVER.matcher(right);
        if (!a.matches() || !b.matches()) throw new IllegalArgumentException("Invalid semantic version");
        for (int i = 1; i <= 3; i++) {
            int compared = new BigInteger(a.group(i)).compareTo(new BigInteger(b.group(i)));
            if (compared != 0) return compared;
        }
        return 0;
    }

    private static boolean keys(JSONObject object, String... expected) {
        if (object.length() != expected.length) return false;
        Set<String> names = new HashSet<>();
        for (String key : expected) names.add(key);
        java.util.Iterator<String> it = object.keys();
        while (it.hasNext()) if (!names.remove(it.next())) return false;
        return names.isEmpty();
    }

    private static JSONObject object(JSONObject root, String key) throws JSONException {
        Object value = root.get(key);
        if (!(value instanceof JSONObject)) throw new JSONException("Expected object");
        return (JSONObject) value;
    }

    private static JSONArray array(JSONObject root, String key) throws JSONException {
        Object value = root.get(key);
        if (!(value instanceof JSONArray)) throw new JSONException("Expected array");
        return (JSONArray) value;
    }

    private static String string(JSONObject object, String key, int max) throws JSONException {
        Object value = object.get(key);
        if (!(value instanceof String)) throw new JSONException("Expected string");
        String text = (String) value;
        if (text.trim().isEmpty() || text.length() > max) throw new JSONException("String bounds");
        return text;
    }

    private static int integer(JSONObject object, String key) throws JSONException {
        Object value = object.get(key);
        if (!(value instanceof Number)) throw new JSONException("Expected integer");
        Number number = (Number) value;
        long exact = number.longValue();
        if (number.doubleValue() != (double) exact || exact < Integer.MIN_VALUE
                || exact > Integer.MAX_VALUE) throw new JSONException("Integer bounds");
        return (int) exact;
    }

    private static Result fail(String reason) {
        return new Result(false, reason, "", "", "", "", java.util.Collections.emptyMap());
    }

    /** JSON syntax scanner rejects duplicate decoded keys before JSONObject can overwrite them. */
    private static final class StrictJson {
        private final String source;
        private int at;
        private StrictJson(String source) { this.source = source; }

        static JSONObject parseObject(String source) throws JSONException {
            StrictJson parser = new StrictJson(source);
            parser.value(0);
            parser.space();
            if (parser.at != source.length()) throw new JSONException("Trailing JSON content");
            Object parsed = new JSONTokener(source).nextValue();
            if (!(parsed instanceof JSONObject)) throw new JSONException("Manifest root must be object");
            return (JSONObject) parsed;
        }

        private void value(int depth) throws JSONException {
            if (depth > 16) throw new JSONException("JSON nesting limit");
            space();
            if (at >= source.length()) throw new JSONException("Unexpected end");
            char c = source.charAt(at);
            if (c == '{') { object(depth); return; }
            if (c == '[') { array(depth); return; }
            if (c == '"') { string(); return; }
            if (c == 't') { literal("true"); return; }
            if (c == 'f') { literal("false"); return; }
            if (c == 'n') { literal("null"); return; }
            number();
        }

        private void object(int depth) throws JSONException {
            at++; space();
            if (take('}')) return;
            Set<String> keys = new HashSet<>();
            int count = 0;
            while (true) {
                space();
                if (at >= source.length() || source.charAt(at) != '"') throw new JSONException("Object key");
                String key = string();
                if (!keys.add(key) || ++count > 256) throw new JSONException("Duplicate/too many keys");
                space(); expect(':'); value(depth + 1); space();
                if (take('}')) return;
                expect(',');
            }
        }

        private void array(int depth) throws JSONException {
            at++; space();
            if (take(']')) return;
            int count = 0;
            while (true) {
                if (++count > 256) throw new JSONException("Too many array items");
                value(depth + 1); space();
                if (take(']')) return;
                expect(',');
            }
        }

        private String string() throws JSONException {
            int start = at;
            expect('"');
            while (at < source.length()) {
                char c = source.charAt(at++);
                if (c == '"') {
                    Object decoded = new JSONTokener(source.substring(start, at)).nextValue();
                    if (!(decoded instanceof String)) throw new JSONException("Invalid string");
                    return (String) decoded;
                }
                if (c < 0x20) throw new JSONException("Control character");
                if (c == '\\') {
                    if (at >= source.length()) throw new JSONException("Incomplete escape");
                    char e = source.charAt(at++);
                    if (e == 'u') {
                        for (int i = 0; i < 4; i++) {
                            if (at >= source.length() || Character.digit(source.charAt(at++), 16) < 0) {
                                throw new JSONException("Invalid unicode escape");
                            }
                        }
                    } else if (e != '"' && e != '\\' && e != '/' && e != 'b'
                            && e != 'f' && e != 'n' && e != 'r' && e != 't') {
                        throw new JSONException("Invalid escape");
                    }
                }
            }
            throw new JSONException("Unterminated string");
        }

        private void number() throws JSONException {
            int start = at;
            if (take('-') && at >= source.length()) throw new JSONException("Invalid number");
            if (take('0')) {
                if (at < source.length() && Character.isDigit(source.charAt(at))) {
                    throw new JSONException("Leading zero");
                }
            } else {
                if (at >= source.length() || source.charAt(at) < '1' || source.charAt(at) > '9') {
                    throw new JSONException("Invalid number");
                }
                while (at < source.length() && Character.isDigit(source.charAt(at))) at++;
            }
            if (take('.')) {
                int digits = at;
                while (at < source.length() && Character.isDigit(source.charAt(at))) at++;
                if (digits == at) throw new JSONException("Invalid fraction");
            }
            if (at < source.length() && (source.charAt(at) == 'e' || source.charAt(at) == 'E')) {
                at++;
                if (at < source.length() && (source.charAt(at) == '+' || source.charAt(at) == '-')) at++;
                int digits = at;
                while (at < source.length() && Character.isDigit(source.charAt(at))) at++;
                if (digits == at) throw new JSONException("Invalid exponent");
            }
            if (start == at) throw new JSONException("Invalid number");
        }

        private void literal(String value) throws JSONException {
            if (!source.startsWith(value, at)) throw new JSONException("Invalid literal");
            at += value.length();
        }
        private void space() {
            while (at < source.length()) {
                char c = source.charAt(at);
                if (c == ' ' || c == '\n' || c == '\r' || c == '\t') at++;
                else break;
            }
        }
        private boolean take(char c) {
            if (at < source.length() && source.charAt(at) == c) { at++; return true; }
            return false;
        }
        private void expect(char c) throws JSONException {
            if (!take(c)) throw new JSONException("Expected delimiter");
        }
    }
}
