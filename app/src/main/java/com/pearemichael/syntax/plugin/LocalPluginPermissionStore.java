package com.pearemichael.syntax.plugin;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** App-private audit store for explicit capability decisions; absent entries mean deny. */
public final class LocalPluginPermissionStore implements PluginPermissionStore {
    private static final Object LOCK = new Object();
    private static final String FILE_NAME = "syntax_plugin_permissions.json";
    private static final String LOCK_NAME = ".syntax-plugin-permissions.lock";
    private static final int MAX_DECISIONS = 8192;
    private static final int MAX_FILE_BYTES = 1024 * 1024;
    private static final int MAX_DIRECTORY_ENTRIES = 1024;
    private final File dataFile;

    public LocalPluginPermissionStore(File privateDirectory) {
        if (privateDirectory == null) throw new IllegalArgumentException("directory is required");
        dataFile = new File(privateDirectory, FILE_NAME);
    }

    @Override public Decision get(String pluginId, String capability) throws IOException {
        validateKey(pluginId, capability);
        synchronized (LOCK) {
            return withFileLock(() -> {
                for (Decision item : readAll()) {
                    if (item.pluginId.equals(pluginId) && item.capability.equals(capability)) return item;
                }
                return null;
            });
        }
    }

    @Override public void put(Decision decision) throws IOException {
        if (decision == null || !validId(decision.pluginId) || !validCapability(decision.capability)
                || decision.decidedAt <= 0L) throw new IllegalArgumentException("Invalid permission decision");
        synchronized (LOCK) {
            withFileLock(() -> {
                List<Decision> all = readAll();
                all.removeIf(item -> item.pluginId.equals(decision.pluginId)
                    && item.capability.equals(decision.capability));
                if (all.size() >= MAX_DECISIONS) throw new IOException("Plugin permission decision limit reached");
                all.add(decision);
                writeAll(all);
                return null;
            });
        }
    }

    @Override public boolean remove(String pluginId, String capability) throws IOException {
        validateKey(pluginId, capability);
        synchronized (LOCK) {
            return withFileLock(() -> {
                List<Decision> all = readAll();
                boolean removed = all.removeIf(item -> item.pluginId.equals(pluginId)
                    && item.capability.equals(capability));
                if (removed) writeAll(all);
                return removed;
            });
        }
    }

    @Override public List<Decision> list(String pluginId) throws IOException {
        if (!validId(pluginId)) throw new IllegalArgumentException("Invalid plugin ID");
        synchronized (LOCK) {
            return withFileLock(() -> {
                List<Decision> selected = new ArrayList<>();
                for (Decision item : readAll()) if (item.pluginId.equals(pluginId)) selected.add(item);
                return Collections.unmodifiableList(selected);
            });
        }
    }

    @Override public boolean removeAll(String pluginId) throws IOException {
        if (!validId(pluginId)) throw new IllegalArgumentException("Invalid plugin ID");
        synchronized (LOCK) {
            return withFileLock(() -> {
                List<Decision> all = readAll();
                boolean removed = all.removeIf(item -> item.pluginId.equals(pluginId));
                if (removed) writeAll(all);
                return removed;
            });
        }
    }

    private List<Decision> readAll() throws IOException {
        if (Files.isSymbolicLink(dataFile.toPath())) throw new IOException("Permission store file is invalid");
        if (!dataFile.exists()) return new ArrayList<>();
        if (!Files.isRegularFile(dataFile.toPath(), LinkOption.NOFOLLOW_LINKS))
            throw new IOException("Permission store file is invalid");
        if (dataFile.length() > MAX_FILE_BYTES) throw new IOException("Permission store exceeds size limit");
        byte[] content;
        try (FileChannel channel = FileChannel.open(dataFile.toPath(),
                StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            ByteBuffer buffer = ByteBuffer.allocate(MAX_FILE_BYTES + 1);
            while (channel.read(buffer) != -1) {
                if (buffer.position() > MAX_FILE_BYTES) throw new IOException("Permission store size limit exceeded");
            }
            content = new byte[buffer.position()];
            System.arraycopy(buffer.array(), 0, content, 0, content.length);
        }
        try {
            JSONArray array = new JSONArray(new String(content, StandardCharsets.UTF_8));
            if (array.length() > MAX_DECISIONS) throw new IOException("Permission store exceeds decision limit");
            List<Decision> result = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) throw new IOException("Invalid permission decision entry");
                String id = item.getString("pluginId");
                String capability = item.getString("capability");
                Object grantedValue = item.get("granted");
                long decidedAt = item.getLong("decidedAt");
                if (!validId(id) || !validCapability(capability)
                        || !(grantedValue instanceof Boolean) || decidedAt <= 0L) {
                    throw new IOException("Invalid permission decision entry");
                }
                for (Decision existing : result) {
                    if (existing.pluginId.equals(id) && existing.capability.equals(capability))
                        throw new IOException("Duplicate permission decision entry");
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
        if (bytes.length > MAX_FILE_BYTES) throw new IOException("Permission store exceeds size limit");
        File parent = dataFile.getParentFile();
        ensurePrivateDirectory(parent);
        File temporary = File.createTempFile(FILE_NAME + "-", ".tmp", parent);
        try {
            if (!ownerOnly(temporary, false)) throw new IOException("Cannot restrict permission temp permissions");
            try (FileOutputStream output = new FileOutputStream(temporary, false)) {
                output.write(bytes);
                output.flush();
                output.getFD().sync();
            }
            try {
                Files.move(temporary.toPath(), dataFile.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
                throw new IOException("Atomic permission persistence unavailable", unsupported);
            }
            if (!ownerOnly(dataFile, false)) throw new IOException("Cannot restrict permission store permissions");
            syncDirectory(parent);
        } finally {
            Files.deleteIfExists(temporary.toPath());
        }
    }

    private interface IoOperation<T> { T run() throws IOException; }

    private <T> T withFileLock(IoOperation<T> operation) throws IOException {
        File parent = dataFile.getParentFile();
        ensurePrivateDirectory(parent);
        File lockFile = new File(parent, LOCK_NAME);
        if (Files.isSymbolicLink(lockFile.toPath())) throw new IOException("Permission lock is a link");
        try (FileChannel channel = FileChannel.open(lockFile.toPath(),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS)) {
            if (!ownerOnly(lockFile, false)) throw new IOException("Cannot restrict permission lock permissions");
            channel.force(true);
            syncDirectory(parent);
            try (FileLock ignored = channel.lock()) {
                File[] files = parent.listFiles();
                if (files == null) throw new IOException("Cannot enumerate permission directory");
                if (files.length > MAX_DIRECTORY_ENTRIES)
                    throw new IOException("Permission directory entry limit exceeded");
                boolean cleaned = false;
                for (File candidate : files) {
                    if (candidate.getName().startsWith(FILE_NAME + "-")
                            && candidate.getName().endsWith(".tmp")) {
                        if (Files.isSymbolicLink(candidate.toPath())
                                || !Files.isRegularFile(candidate.toPath(), LinkOption.NOFOLLOW_LINKS))
                            throw new IOException("Permission recovery entry has invalid type");
                        cleaned |= Files.deleteIfExists(candidate.toPath());
                    }
                }
                if (cleaned) syncDirectory(parent);
                return operation.run();
            }
        }
    }

    private static void ensurePrivateDirectory(File directory) throws IOException {
        if (directory == null) throw new IOException("Permission directory unavailable");
        if (Files.isSymbolicLink(directory.toPath())) throw new IOException("Permission directory is a link");
        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory())
            throw new IOException("Cannot create permission directory");
        if (!Files.isDirectory(directory.toPath(), LinkOption.NOFOLLOW_LINKS)
                || !ownerOnly(directory, true)
                || !directory.getAbsoluteFile().toPath().normalize().equals(directory.getCanonicalFile().toPath()))
            throw new IOException("Permission directory invalid");
    }

    private static void syncDirectory(File directory) throws IOException {
        try (FileChannel channel = FileChannel.open(directory.toPath(),
                StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            channel.force(true);
        } catch (UnsupportedOperationException unsupported) {
            throw new IOException("Filesystem does not support durable permission directory sync", unsupported);
        }
    }

    private static boolean ownerOnly(File file, boolean directory) {
        return file.setReadable(false, false) && file.setWritable(false, false)
                && file.setExecutable(false, false) && file.setReadable(true, true)
                && file.setWritable(true, true) && (!directory || file.setExecutable(true, true));
    }

    private static void validateKey(String pluginId, String capability) {
        if (!validId(pluginId) || !validCapability(capability))
            throw new IllegalArgumentException("Invalid permission key");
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
