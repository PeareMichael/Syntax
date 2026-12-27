package com.pearemichael.syntax.plugin;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Durable record of an explicit user decision to install one exact package identity.
 * This store does not grant capabilities, establish publisher trust, or perform installation.
 */
public final class LocalPluginInstallConsentStore {
    private static final Object LOCK = new Object();
    private static final String FILE_NAME = "syntax_plugin_install_consents.json";
    private static final int MAX_FILE_BYTES = 256 * 1024;
    private static final int MAX_RECORDS = 512;
    private final File dataFile;

    public LocalPluginInstallConsentStore(File privateDirectory) {
        if (privateDirectory == null) throw new IllegalArgumentException("directory is required");
        this.dataFile = new File(privateDirectory, FILE_NAME);
    }

    /** Must be called only from an explicit user-confirmation action, never from preflight. */
    public void recordExplicitConsent(String pluginId, String publisherId, String version,
            String sha256, long decidedAt) throws IOException {
        validate(pluginId, publisherId, version, sha256, decidedAt);
        synchronized (LOCK) {
            List<Consent> all = readAll();
            all.removeIf(item -> item.matches(pluginId, publisherId, version, sha256));
            if (all.size() >= MAX_RECORDS) throw new IOException("Install consent record limit reached");
            all.add(new Consent(pluginId, publisherId, version, sha256, decidedAt));
            writeAll(all);
        }
    }

    /** Exact digest binding prevents consent for one package build authorizing another. */
    public boolean hasConsent(String pluginId, String publisherId, String version, String sha256)
            throws IOException {
        validate(pluginId, publisherId, version, sha256, 1L);
        synchronized (LOCK) {
            for (Consent item : readAll()) {
                if (item.matches(pluginId, publisherId, version, sha256)) return true;
            }
            return false;
        }
    }

    public boolean revoke(String pluginId, String publisherId, String version, String sha256)
            throws IOException {
        validate(pluginId, publisherId, version, sha256, 1L);
        synchronized (LOCK) {
            List<Consent> all = readAll();
            boolean removed = all.removeIf(item -> item.matches(pluginId, publisherId, version, sha256));
            if (removed) writeAll(all);
            return removed;
        }
    }

    private List<Consent> readAll() throws IOException {
        if (!dataFile.exists()) return new ArrayList<>();
        if (Files.isSymbolicLink(dataFile.toPath())
                || !Files.isRegularFile(dataFile.toPath(), LinkOption.NOFOLLOW_LINKS)
                || dataFile.length() > MAX_FILE_BYTES) {
            throw new IOException("Install consent store file invalid");
        }
        try {
            JSONArray array = new JSONArray(new String(Files.readAllBytes(dataFile.toPath()),
                    StandardCharsets.UTF_8));
            if (array.length() > MAX_RECORDS) throw new IOException("Install consent store record limit");
            List<Consent> result = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) throw new IOException("Invalid install consent entry");
                String id = item.getString("pluginId");
                String publisher = item.getString("publisherId");
                String version = item.getString("version");
                String digest = item.getString("sha256");
                long decidedAt = item.getLong("decidedAt");
                validate(id, publisher, version, digest, decidedAt);
                for (Consent previous : result) {
                    if (previous.matches(id, publisher, version, digest)) {
                        throw new IOException("Duplicate install consent entry");
                    }
                }
                result.add(new Consent(id, publisher, version, digest, decidedAt));
            }
            return result;
        } catch (JSONException | IllegalArgumentException invalid) {
            throw new IOException("Install consent store is invalid", invalid);
        }
    }

    private void writeAll(List<Consent> all) throws IOException {
        JSONArray array = new JSONArray();
        for (Consent item : all) {
            JSONObject json = new JSONObject();
            try {
                json.put("pluginId", item.pluginId);
                json.put("publisherId", item.publisherId);
                json.put("version", item.version);
                json.put("sha256", item.sha256);
                json.put("decidedAt", item.decidedAt);
            } catch (JSONException impossible) {
                throw new IOException("Could not encode install consent", impossible);
            }
            array.put(json);
        }
        byte[] bytes = array.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_FILE_BYTES) throw new IOException("Install consent store size limit");
        File parent = dataFile.getParentFile();
        if (parent == null || (!parent.exists() && !parent.mkdirs() && !parent.isDirectory())) {
            throw new IOException("Cannot create install consent directory");
        }
        if (Files.isSymbolicLink(parent.toPath())
                || !Files.isDirectory(parent.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Install consent directory invalid");
        }
        File temporary = new File(parent, FILE_NAME + ".tmp");
        try {
            Files.write(temporary.toPath(), bytes);
            try {
                Files.move(temporary.toPath(), dataFile.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
                throw new IOException("Atomic install consent persistence unavailable", unsupported);
            }
        } finally {
            Files.deleteIfExists(temporary.toPath());
        }
    }

    private static void validate(String id, String publisher, String version, String digest, long time) {
        if (!validId(id) || !validId(publisher) || version == null || version.length() > 64
                || !version.matches("[A-Za-z0-9][A-Za-z0-9.+_-]*")
                || digest == null || !digest.matches("[a-f0-9]{64}") || time <= 0L) {
            throw new IllegalArgumentException("Invalid install consent identity");
        }
    }

    private static boolean validId(String value) {
        return value != null && value.length() <= 253
                && value.matches("[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*){2,}");
    }

    private static final class Consent {
        final String pluginId, publisherId, version, sha256;
        final long decidedAt;
        Consent(String id, String publisher, String version, String sha256, long time) {
            this.pluginId=id; this.publisherId=publisher; this.version=version;
            this.sha256=sha256; this.decidedAt=time;
        }
        boolean matches(String id, String publisher, String version, String digest) {
            return pluginId.equals(id) && publisherId.equals(publisher)
                    && this.version.equals(version) && sha256.equals(digest);
        }
    }
}
