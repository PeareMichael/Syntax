package com.pearemichael.syntax.plugin;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * App-private JSON metadata repository. Package bytes are deliberately outside this store.
 * Writes use a temporary sibling and atomic replacement where the filesystem supports it.
 */
public final class LocalPluginRepository implements PluginRepository {
    private static final Object LOCK = new Object();
    private static final String FILE_NAME = "syntax_plugins.json";
    private static final int MAX_FILE_BYTES = 512 * 1024;

    private final File dataFile;

    public LocalPluginRepository(Context context) {
        if (context == null) throw new IllegalArgumentException("context is required");
        this.dataFile = new File(context.getApplicationContext().getFilesDir(), FILE_NAME);
    }

    /** Package-private test seam: the supplied directory must be app-private in production. */
    LocalPluginRepository(File privateDirectory) {
        if (privateDirectory == null) throw new IllegalArgumentException("directory is required");
        this.dataFile = new File(privateDirectory, FILE_NAME);
    }

    @Override public void put(PluginRecord record) throws IOException {
        if (record == null) throw new IllegalArgumentException("record is required");
        synchronized (LOCK) {
            List<PluginRecord> records = readAll();
            boolean replaced = false;
            for (int i = 0; i < records.size(); i++) {
                if (records.get(i).id.equals(record.id)) {
                    records.set(i, record);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                if (records.size() >= PluginRecord.MAX_RECORDS) {
                    throw new IOException("Plugin record limit reached");
                }
                records.add(record);
            }
            writeAll(records);
        }
    }

    /**
     * Atomically creates a new metadata record only when its plugin ID is absent.
     * This prevents two concurrent first-import flows from replacing each other's candidate.
     */
    public boolean putIfAbsent(PluginRecord record) throws IOException {
        if (record == null) throw new IllegalArgumentException("record is required");
        synchronized (LOCK) {
            List<PluginRecord> records = readAll();
            for (PluginRecord current : records) {
                if (current.id.equals(record.id)) return false;
            }
            if (records.size() >= PluginRecord.MAX_RECORDS) {
                throw new IOException("Plugin record limit reached");
            }
            records.add(record);
            writeAll(records);
            return true;
        }
    }

    @Override public PluginRecord get(String id) throws IOException {
        validateId(id);
        synchronized (LOCK) {
            for (PluginRecord record : readAll()) {
                if (record.id.equals(id)) return record;
            }
            return null;
        }
    }

    @Override public List<PluginRecord> list() throws IOException {
        synchronized (LOCK) {
            List<PluginRecord> records = readAll();
            Collections.sort(records, Comparator.comparing(record -> record.id));
            return Collections.unmodifiableList(records);
        }
    }

    @Override public boolean remove(String id) throws IOException {
        validateId(id);
        synchronized (LOCK) {
            List<PluginRecord> records = readAll();
            boolean removed = records.removeIf(record -> record.id.equals(id));
            if (removed) writeAll(records);
            return removed;
        }
    }

    private List<PluginRecord> readAll() throws IOException {
        if (!dataFile.exists()) return new ArrayList<>();
        long length = dataFile.length();
        if (length < 0 || length > MAX_FILE_BYTES) {
            throw new IOException("Plugin metadata store exceeds size limit");
        }
        try {
            String text = new String(Files.readAllBytes(dataFile.toPath()), StandardCharsets.UTF_8);
            JSONArray array = new JSONArray(text);
            if (array.length() > PluginRecord.MAX_RECORDS) {
                throw new IOException("Plugin metadata store exceeds record limit");
            }
            List<PluginRecord> records = new ArrayList<>();
            java.util.HashSet<String> ids = new java.util.HashSet<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) throw new IOException("Invalid plugin metadata entry");
                PluginRecord record = fromJson(item);
                if (!ids.add(record.id)) throw new IOException("Duplicate plugin ID in metadata store");
                records.add(record);
            }
            return records;
        } catch (JSONException | IllegalArgumentException error) {
            throw new IOException("Plugin metadata store is invalid", error);
        }
    }

    private void writeAll(List<PluginRecord> records) throws IOException {
        JSONArray array = new JSONArray();
        for (PluginRecord record : records) array.put(toJson(record));
        byte[] bytes = array.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_FILE_BYTES) throw new IOException("Plugin metadata store exceeds size limit");
        File parent = dataFile.getParentFile();
        if (parent == null || (!parent.exists() && !parent.mkdirs() && !parent.isDirectory())) {
            throw new IOException("Cannot create plugin metadata directory");
        }
        File temporary = new File(parent, FILE_NAME + ".tmp");
        try {
            Files.write(temporary.toPath(), bytes);
            try {
                Files.move(temporary.toPath(), dataFile.toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporary.toPath(), dataFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary.toPath());
        }
    }

    private static JSONObject toJson(PluginRecord record) throws IOException {
        try {
            JSONObject item = new JSONObject();
            item.put("id", record.id);
            item.put("packageName", record.packageName);
            item.put("displayName", record.displayName);
            item.put("version", record.version);
            item.put("description", record.description);
            item.put("compatibility", record.compatibility);
            item.put("declaredCapabilities", new JSONArray(record.declaredCapabilities));
            item.put("invalidatedCapabilities", new JSONArray(record.invalidatedCapabilities));
            item.put("state", record.state.name());
            return item;
        } catch (JSONException impossible) {
            throw new IOException("Could not encode plugin metadata", impossible);
        }
    }

    private static PluginRecord fromJson(JSONObject item) throws JSONException {
        JSONArray capabilitiesJson = item.optJSONArray("declaredCapabilities");
        if (capabilitiesJson == null) throw new IllegalArgumentException("Invalid capabilities");
        List<String> capabilities = new ArrayList<>();
        for (int i = 0; i < capabilitiesJson.length(); i++) {
            Object value = capabilitiesJson.get(i);
            if (!(value instanceof String)) throw new IllegalArgumentException("Invalid capability");
            capabilities.add((String) value);
        }
        List<String> invalidated = new ArrayList<>();
        // Absence is the legacy schema. A present malformed value must never be
        // mistaken for absence, or a durable deny marker could be silently lost.
        if (item.has("invalidatedCapabilities")) {
            JSONArray invalidatedJson = item.optJSONArray("invalidatedCapabilities");
            if (invalidatedJson == null) {
                throw new IllegalArgumentException("Invalid invalidatedCapabilities");
            }
            for (int i = 0; i < invalidatedJson.length(); i++) {
                Object value = invalidatedJson.get(i);
                if (!(value instanceof String)) {
                    throw new IllegalArgumentException("Invalid invalidated capability");
                }
                invalidated.add((String) value);
            }
        }
        PluginRecord.State state = PluginRecord.State.valueOf(item.getString("state"));
        return new PluginRecord(item.getString("id"), item.getString("packageName"),
            item.getString("displayName"), item.getString("version"),
            item.optString("description", ""), item.optString("compatibility", ""),
            capabilities, invalidated, state);
    }

    private static void validateId(String id) {
        if (id == null || id.length() == 0 || id.length() > 128
                || !id.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*")) {
            throw new IllegalArgumentException("Invalid plugin ID");
        }
    }
}
