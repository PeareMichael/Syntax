package com.pearemichael.syntax.plugin;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.ByteBuffer;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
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
    private static final String LOCK_NAME = ".syntax-plugin-consent.lock";
    private static final int MAX_FILE_BYTES = 256 * 1024;
    private static final int MAX_RECORDS = 512;
    private static final int MAX_DIRECTORY_ENTRIES = 1024;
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
            withFileLock(() -> {
                List<Consent> all = readAll();
                all.removeIf(item -> item.matches(pluginId, publisherId, version, sha256));
                if (all.size() >= MAX_RECORDS) throw new IOException("Install consent record limit reached");
                all.add(new Consent(pluginId, publisherId, version, sha256, decidedAt));
                writeAll(all);
                return null;
            });
        }
    }

    /** Exact digest binding prevents consent for one package build authorizing another. */
    public boolean hasConsent(String pluginId, String publisherId, String version, String sha256)
            throws IOException {
        validate(pluginId, publisherId, version, sha256, 1L);
        synchronized (LOCK) {
            return withFileLock(() -> {
                for (Consent item : readAll()) {
                    if (item.matches(pluginId, publisherId, version, sha256)) return true;
                }
                return false;
            });
        }
    }

    public boolean revoke(String pluginId, String publisherId, String version, String sha256)
            throws IOException {
        validate(pluginId, publisherId, version, sha256, 1L);
        synchronized (LOCK) {
            return withFileLock(() -> {
                List<Consent> all = readAll();
                boolean removed = all.removeIf(item -> item.matches(pluginId, publisherId, version, sha256));
                if (removed) writeAll(all);
                return removed;
            });
        }
    }

    /** Removes every digest-bound consent for one plugin after a confirmed uninstall. */
    public int revokeAllForPlugin(String pluginId) throws IOException {
        if (!validId(pluginId)) throw new IllegalArgumentException("Invalid plugin ID");
        synchronized (LOCK) {
            return withFileLock(() -> {
                List<Consent> all = readAll();
                int before = all.size();
                all.removeIf(item -> item.pluginId.equals(pluginId));
                int removed = before - all.size();
                if (removed > 0) writeAll(all);
                for (Consent item : readAll()) {
                    if (item.pluginId.equals(pluginId)) {
                        throw new IOException("Plugin install consent revocation could not be confirmed");
                    }
                }
                return removed;
            });
        }
    }

    private List<Consent> readAll() throws IOException {
        if (Files.isSymbolicLink(dataFile.toPath())) {
            throw new IOException("Install consent store file invalid");
        }
        if (!dataFile.exists()) return new ArrayList<>();
        if (!Files.isRegularFile(dataFile.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Install consent store file invalid");
        }
        if (dataFile.length() > MAX_FILE_BYTES) {
            throw new IOException("Install consent store size limit exceeded");
        }
        byte[] content;
        try (FileChannel channel = FileChannel.open(dataFile.toPath(),
                java.nio.file.StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            ByteBuffer buffer = ByteBuffer.allocate(MAX_FILE_BYTES + 1);
            while (channel.read(buffer) != -1) {
                if (buffer.position() > MAX_FILE_BYTES) {
                    throw new IOException("Install consent store size limit");
                }
            }
            content = new byte[buffer.position()];
            System.arraycopy(buffer.array(), 0, content, 0, content.length);
        }
        try {
            JSONArray array = new JSONArray(new String(content, StandardCharsets.UTF_8));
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
        ensurePrivateDirectory(parent);
        File temporary = File.createTempFile(FILE_NAME + "-", ".tmp", parent);
        try {
            if (!setOwnerOnly(temporary, false)) throw new IOException("Cannot restrict consent temp permissions");
            try (FileOutputStream output = new FileOutputStream(temporary, false)) {
                output.write(bytes);
                output.flush();
                output.getFD().sync();
            }
            try {
                Files.move(temporary.toPath(), dataFile.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
                throw new IOException("Atomic install consent persistence unavailable", unsupported);
            }
            if (!setOwnerOnly(dataFile, false)) throw new IOException("Cannot restrict consent file permissions");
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
        if (Files.isSymbolicLink(lockFile.toPath())) throw new IOException("Consent lock is a link");
        try (FileChannel channel = FileChannel.open(lockFile.toPath(),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS)) {
            if (!setOwnerOnly(lockFile, false)) throw new IOException("Cannot restrict consent lock permissions");
            channel.force(true);
            syncDirectory(parent);
            try (FileLock ignored = channel.lock()) {
                File[] files = parent.listFiles();
                if (files == null) throw new IOException("Cannot enumerate consent directory");
                if (files.length > MAX_DIRECTORY_ENTRIES)
                    throw new IOException("Consent directory entry limit exceeded");
                boolean cleaned = false;
                for (File candidate : files) {
                    if (candidate.getName().startsWith(FILE_NAME + "-")
                            && candidate.getName().endsWith(".tmp")) {
                        if (Files.isSymbolicLink(candidate.toPath())
                                || !Files.isRegularFile(candidate.toPath(), LinkOption.NOFOLLOW_LINKS)) {
                            throw new IOException("Consent recovery entry has invalid type");
                        }
                        cleaned |= Files.deleteIfExists(candidate.toPath());
                    }
                }
                if (cleaned) syncDirectory(parent);
                return operation.run();
            }
        }
    }

    private static void ensurePrivateDirectory(File directory) throws IOException {
        if (directory == null) throw new IOException("Consent directory unavailable");
        if (Files.isSymbolicLink(directory.toPath())) throw new IOException("Consent directory is a link");
        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("Cannot create consent directory");
        }
        if (!Files.isDirectory(directory.toPath(), LinkOption.NOFOLLOW_LINKS)
                || !setOwnerOnly(directory, true)) throw new IOException("Consent directory invalid");
        if (!directory.getAbsoluteFile().toPath().normalize().equals(
                directory.getCanonicalFile().toPath())) throw new IOException("Consent path is not canonical");
    }

    private static void syncDirectory(File directory) throws IOException {
        try (FileChannel channel = FileChannel.open(directory.toPath(), StandardOpenOption.READ,
                LinkOption.NOFOLLOW_LINKS)) {
            channel.force(true);
        } catch (UnsupportedOperationException unsupported) {
            throw new IOException("Filesystem does not support durable consent directory sync", unsupported);
        }
    }

    private static boolean setOwnerOnly(File file, boolean directory) {
        return file.setReadable(false, false) && file.setWritable(false, false)
                && file.setExecutable(false, false) && file.setReadable(true, true)
                && file.setWritable(true, true) && (!directory || file.setExecutable(true, true));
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
