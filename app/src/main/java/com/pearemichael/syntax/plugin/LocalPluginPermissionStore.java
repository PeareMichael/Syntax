package com.pearemichael.syntax.plugin;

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
import java.util.List;

/** App-private audit store for explicit capability decisions; absent entries mean deny. */
public final class LocalPluginPermissionStore implements PluginPermissionStore {
    private static final Object LOCK = new Object();
    private static final String FILE_NAME = "syntax_plugin_permissions.json";
    private static final int MAX_DECISIONS = 8192;
    private final File dataFile;

    public LocalPluginPermissionStore(File privateDirectory) {
        if (privateDirectory == null) throw new IllegalArgumentException("directory is required");
        dataFile = new File(privateDirectory, FILE_NAME);
    }

    @Override public Decision get(String pluginId, String capability) throws IOException {
        if (!validId(pluginId) || !validCapability(capability)) {
            throw new IllegalArgumentException("Invalid permission key");
        }
        synchronized (LOCK) {
            for (Decision item : readAll()) {
                if (item.pluginId.equals(pluginId) && item.capability.equals(capability)) return item;
            }
            return null;
        }
    }

    @Override public void put(Decision decision) throws IOException {
        synchronized (LOCK) {
            if (decision == null || !validId(decision.pluginId) || !validCapability(decision.capability)
                    || decision.decidedAt <= 0L) throw new IllegalArgumentException("Invalid permission decision");
            List<Decision> all = readAll();
            all.removeIf(item -> item.pluginId.equals(decision.pluginId)
                && item.capability.equals(decision.capability));
            if (all.size() >= MAX_DECISIONS) throw new IOException("Plugin permission decision limit reached");
            all.add(decision);
            writeAll(all);
        }
    }

    @Override public boolean remove(String pluginId, String capability) throws IOException {
        synchronized (LOCK) {
            if (!validId(pluginId) || !validCapability(capability)) {
                throw new IllegalArgumentException("Invalid permission key");
            }
            List<Decision> all = readAll();
            boolean removed = all.removeIf(item -> item.pluginId.equals(pluginId)
                && item.capability.equals(capability));
            if (removed) writeAll(all);
            return removed;
        }
    }

    @Override public List<Decision> list(String pluginId) throws IOException {
        synchronized (LOCK) {
            if (!validId(pluginId)) throw new IllegalArgumentException("Invalid plugin ID");
            List<Decision> selected = new ArrayList<>();
            for (Decision item : readAll()) if (item.pluginId.equals(pluginId)) selected.add(item);
            return Collections.unmodifiableList(selected);
        }
    }

    @Override public boolean removeAll(String pluginId) throws IOException {
        synchronized (LOCK) {
            if (!validId(pluginId)) throw new IllegalArgumentException("Invalid plugin ID");
            List<Decision> all = readAll();
            boolean removed = all.removeIf(item -> item.pluginId.equals(pluginId));
            if (removed) writeAll(all);
            return removed;
        }
    }

    private List<Decision> readAll() throws IOException {
        if (!dataFile.exists()) return new ArrayList<>();
        if (dataFile.length() > 1024 * 1024) throw new IOException("Permission store exceeds size limit");
        try {
            JSONArray array = new JSONArray(new String(Files.readAllBytes(dataFile.toPath()), StandardCharsets.UTF_8));
            if (array.length() > MAX_DECISIONS) throw new IOException("Permission store exceeds decision limit");
            List<Decision> result = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) throw new IOException("Invalid permission decision entry");
                java.util.Iterator<String> fields = item.keys();
                while (fields.hasNext()) {
                    String field = fields.next();
                    if (!"pluginId".equals(field) && !"capability".equals(field)
                            && !"granted".equals(field) && !"decidedAt".equals(field)) {
                        throw new IOException("Permission decision contains an unsupported field");
                    }
                }
                String id = item.getString("pluginId");
                String capability = item.getString("capability");
                Object grantedValue = item.get("granted");
                Object decidedAtValue = item.get("decidedAt");
                if (!(decidedAtValue instanceof Number)) {
                    throw new IOException("Permission decision timestamp must be a JSON integer");
                }
                String timestampText = decidedAtValue.toString();
                if (!timestampText.matches("[1-9][0-9]{0,18}")) {
                    throw new IOException("Permission decision timestamp is invalid");
                }
                final long decidedAt;
                try {
                    decidedAt = Long.parseLong(timestampText);
                } catch (NumberFormatException error) {
                    throw new IOException("Permission decision timestamp is out of range", error);
                }
                if (!validId(id) || !validCapability(capability)
                        || !(grantedValue instanceof Boolean)) {
                    throw new IOException("Invalid permission decision entry");
                }
                for (Decision existing : result) {
                    if (existing.pluginId.equals(id) && existing.capability.equals(capability)) {
                        throw new IOException("Duplicate permission decision entry");
                    }
                }
                result.add(new Decision(id, capability, (Boolean) grantedValue, decidedAt));
            }
            return result;
        } catch (JSONException | IllegalArgumentException error) {
            throw new IOException("Permission store is invalid", error);
        }
    }

    private void writeAll(List<Decision> decisions) throws IOException {
        JSONArray array = new JSONArray();
        for (Decision decision : decisions) {
            JSONObject item = new JSONObject();
            try {
                item.put("pluginId", decision.pluginId);
                item.put("capability", decision.capability);
                item.put("granted", decision.granted);
                item.put("decidedAt", decision.decidedAt);
            } catch (JSONException impossible) {
                throw new IOException("Could not encode permission decision", impossible);
            }
            array.put(item);
        }
        byte[] bytes = array.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > 1024 * 1024) throw new IOException("Permission store exceeds size limit");
        File parent = dataFile.getParentFile();
        if (parent == null || (!parent.exists() && !parent.mkdirs() && !parent.isDirectory())) {
            throw new IOException("Cannot create permission store directory");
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

    private static boolean validId(String id) {
        return id != null && id.length() <= 128
            && id.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*");
    }

    private static boolean validCapability(String capability) {
        return capability != null && capability.length() <= 64
            && capability.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*");
    }
}
