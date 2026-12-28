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
import java.util.UUID;

/**
 * Durable, digest-bound journal for replacing an installed plugin package.
 * It stores both metadata snapshots and both immutable package identities so an interrupted
 * update can be restored to its previous disabled version without guessing from filenames.
 * This journal never executes plugin code or restores capability grants.
 */
public final class PluginPackageUpdateJournal {
    public enum State {
        PREPARED, CANDIDATE_STORED, PERMISSIONS_CLEARED, METADATA_SWITCHED,
        COMPLETED, ROLLBACK_PENDING, ROLLED_BACK
    }

    public static final class Transaction {
        public final String id;
        public final PluginRecord previousRecord;
        public final PluginPackageDescriptor previousPackage;
        public final PluginRecord candidateRecord;
        public final PluginPackageDescriptor candidatePackage;
        public final String reviewTransactionId;
        public final State state;
        public final long updatedAt;

        private Transaction(String id, PluginRecord previousRecord,
                PluginPackageDescriptor previousPackage, PluginRecord candidateRecord,
                PluginPackageDescriptor candidatePackage, String reviewTransactionId,
                State state, long updatedAt) {
            this.id = id;
            this.previousRecord = previousRecord;
            this.previousPackage = previousPackage;
            this.candidateRecord = candidateRecord;
            this.candidatePackage = candidatePackage;
            this.reviewTransactionId = reviewTransactionId;
            this.state = state;
            this.updatedAt = updatedAt;
        }
    }

    private interface Io<T> { T run() throws IOException; }
    private static final Object JVM_LOCK = new Object();
    private static final String PREFIX = "syntax-plugin-update-";
    private static final String LOCK = ".syntax-plugin-update.lock";
    private static final int MAX_RECORDS = 128;
    private static final int MAX_DIRECTORY_ENTRIES = 512;
    private static final int MAX_BYTES = 32768;
    private final File directory;

    public PluginPackageUpdateJournal(File privateDirectory) {
        if (privateDirectory == null) throw new IllegalArgumentException("directory required");
        directory = privateDirectory;
    }

    public Transaction begin(PluginRecord previous, PluginPackageDescriptor previousPackage,
            PluginRecord candidate, PluginPackageDescriptor candidatePackage,
            String reviewTransactionId) throws IOException {
        validate(previous, previousPackage, candidate, candidatePackage, reviewTransactionId);
        synchronized (JVM_LOCK) {
            return locked(() -> {
                List<Transaction> existing = readAll();
                for (Transaction tx : existing) {
                    if (tx.reviewTransactionId.equals(reviewTransactionId)) {
                        throw new IOException("Admission review transaction is already bound to an update");
                    }
                    if (tx.state != State.ROLLED_BACK && tx.state != State.COMPLETED
                            && tx.previousRecord.id.equals(previous.id)) {
                        throw new IOException("Another plugin update transaction is still pending");
                    }
                }
                String id = UUID.randomUUID().toString();
                Transaction tx = new Transaction(id, previous, previousPackage, candidate,
                        candidatePackage, reviewTransactionId, State.PREPARED,
                        System.currentTimeMillis());
                write(tx);
                return tx;
            });
        }
    }

    public Transaction get(String id) throws IOException {
        validId(id);
        synchronized (JVM_LOCK) { return locked(() -> read(id)); }
    }

    public List<Transaction> list() throws IOException {
        synchronized (JVM_LOCK) {
            return locked(() -> Collections.unmodifiableList(readAll()));
        }
    }

    /** Blocks uninstall while any update transaction for this plugin is unfinished. */
    public void assertNoPendingForPlugin(String pluginId) throws IOException {
        validPluginId(pluginId);
        synchronized (JVM_LOCK) {
            locked(() -> {
                for (Transaction tx : readAll()) {
                    if (tx.previousRecord.id.equals(pluginId) && !terminal(tx.state)) {
                        throw new IOException("Plugin has an unfinished update transaction");
                    }
                }
                return null;
            });
        }
    }

    /** Removes completed update/rollback history after all package versions are uninstalled. */
    public int removeCompletedForPlugin(String pluginId) throws IOException {
        validPluginId(pluginId);
        synchronized (JVM_LOCK) {
            return locked(() -> {
                List<Transaction> all = readAll();
                for (Transaction tx : all) {
                    if (tx.previousRecord.id.equals(pluginId) && !terminal(tx.state)) {
                        throw new IOException("Cannot clear history while a plugin update is unfinished");
                    }
                }
                int removed = 0;
                for (Transaction tx : all) {
                    if (tx.previousRecord.id.equals(pluginId)) {
                        if (!Files.deleteIfExists(file(tx.id).toPath())) {
                            throw new IOException("Cannot remove completed plugin update history");
                        }
                        removed++;
                    }
                }
                if (removed > 0) syncDirectory();
                return removed;
            });
        }
    }

    private static boolean terminal(State state) {
        return state == State.COMPLETED || state == State.ROLLED_BACK;
    }

    public Transaction advance(String id, State expected, State next) throws IOException {
        validId(id);
        if (expected == null || next == null || !allowed(expected, next))
            throw new IllegalArgumentException("Invalid update journal transition");
        synchronized (JVM_LOCK) {
            return locked(() -> {
                Transaction current = read(id);
                if (current.state == next) return current;
                if (current.state != expected)
                    throw new IOException("Update journal transition conflict: "
                            + current.state + " -> " + next);
                Transaction updated = copy(current, next);
                write(updated);
                return updated;
            });
        }
    }

    private static boolean allowed(State from, State to) {
        return (from == State.PREPARED && (to == State.CANDIDATE_STORED || to == State.ROLLBACK_PENDING))
                || (from == State.CANDIDATE_STORED && (to == State.PERMISSIONS_CLEARED || to == State.ROLLBACK_PENDING))
                || (from == State.PERMISSIONS_CLEARED && (to == State.METADATA_SWITCHED || to == State.ROLLBACK_PENDING))
                || (from == State.METADATA_SWITCHED && (to == State.COMPLETED || to == State.ROLLBACK_PENDING))
                || (from == State.COMPLETED && to == State.ROLLBACK_PENDING)
                || (from == State.ROLLBACK_PENDING && to == State.ROLLED_BACK);
    }

    private static Transaction copy(Transaction tx, State state) {
        return new Transaction(tx.id, tx.previousRecord, tx.previousPackage, tx.candidateRecord,
                tx.candidatePackage, tx.reviewTransactionId, state, System.currentTimeMillis());
    }

    private List<Transaction> readAll() throws IOException {
        File[] entries = directory.listFiles();
        if (entries == null || entries.length > MAX_DIRECTORY_ENTRIES)
            throw new IOException("Update journal directory unavailable or over entry limit");
        List<Transaction> result = new ArrayList<>();
        for (File entry : entries) {
            String name = entry.getName();
            if (!name.startsWith(PREFIX) || !name.endsWith(".json")) continue;
            if (result.size() >= MAX_RECORDS)
                throw new IOException("Update journal record limit exceeded");
            String id = name.substring(PREFIX.length(), name.length() - 5);
            validId(id);
            result.add(read(id));
        }
        return result;
    }

    private Transaction read(String id) throws IOException {
        File file = file(id);
        if (Files.isSymbolicLink(file.toPath())
                || !Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS))
            throw new IOException("Update journal record unavailable or invalid");
        try (FileChannel channel = FileChannel.open(file.toPath(),
                StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            ByteBuffer bytes = ByteBuffer.allocate(MAX_BYTES + 1);
            while (channel.read(bytes) != -1) {
                if (bytes.position() > MAX_BYTES)
                    throw new IOException("Update journal record size limit exceeded");
            }
            if (bytes.position() == 0) throw new IOException("Update journal record is empty");
            JSONObject root = new JSONObject(new String(bytes.array(), 0, bytes.position(),
                    StandardCharsets.UTF_8));
            if (!"SYNTAX-PLUGIN-UPDATE-1".equals(root.getString("schema"))
                    || !id.equals(root.getString("id")))
                throw new IOException("Update journal identity mismatch");
            PluginRecord previous = recordFromJson(root.getJSONObject("previousRecord"));
            PluginRecord candidate = recordFromJson(root.getJSONObject("candidateRecord"));
            PluginPackageDescriptor oldPackage = descriptorFromJson(root.getJSONObject("previousPackage"));
            PluginPackageDescriptor newPackage = descriptorFromJson(root.getJSONObject("candidatePackage"));
            String reviewId = root.getString("reviewTransactionId");
            validate(previous, oldPackage, candidate, newPackage, reviewId);
            State state = State.valueOf(root.getString("state"));
            long updatedAt = root.getLong("updatedAt");
            if (updatedAt <= 0) throw new IOException("Update journal timestamp invalid");
            return new Transaction(id, previous, oldPackage, candidate, newPackage,
                    reviewId, state, updatedAt);
        } catch (JSONException | IllegalArgumentException error) {
            throw new IOException("Update journal record corrupt", error);
        }
    }

    private void write(Transaction tx) throws IOException {
        JSONObject root = new JSONObject();
        try {
            root.put("schema", "SYNTAX-PLUGIN-UPDATE-1");
            root.put("id", tx.id);
            root.put("state", tx.state.name());
            root.put("updatedAt", tx.updatedAt);
            root.put("reviewTransactionId", tx.reviewTransactionId);
            root.put("previousRecord", recordToJson(tx.previousRecord));
            root.put("candidateRecord", recordToJson(tx.candidateRecord));
            root.put("previousPackage", descriptorToJson(tx.previousPackage));
            root.put("candidatePackage", descriptorToJson(tx.candidatePackage));
        } catch (JSONException error) {
            throw new IOException("Cannot encode update journal record", error);
        }
        byte[] bytes = root.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) throw new IOException("Update journal record size limit exceeded");
        File temporary = File.createTempFile(PREFIX, ".tmp", directory);
        try {
            if (!ownerOnly(temporary, false))
                throw new IOException("Cannot restrict update journal temporary file");
            try (FileOutputStream output = new FileOutputStream(temporary, false)) {
                output.write(bytes);
                output.flush();
                output.getFD().sync();
            }
            Files.move(temporary.toPath(), file(tx.id).toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            if (!ownerOnly(file(tx.id), false))
                throw new IOException("Cannot restrict update journal record");
            syncDirectory();
        } finally {
            Files.deleteIfExists(temporary.toPath());
        }
    }

    private <T> T locked(Io<T> operation) throws IOException {
        ensureDirectory();
        File lockFile = new File(directory, LOCK);
        if (Files.isSymbolicLink(lockFile.toPath()))
            throw new IOException("Update journal lock cannot be a symbolic link");
        try (FileChannel channel = FileChannel.open(lockFile.toPath(),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS)) {
            if (!ownerOnly(lockFile, false))
                throw new IOException("Cannot restrict update journal lock");
            try (FileLock ignored = channel.lock()) {
                cleanupTemporaryFiles();
                return operation.run();
            }
        }
    }

    private void cleanupTemporaryFiles() throws IOException {
        File[] entries = directory.listFiles();
        if (entries == null || entries.length > MAX_DIRECTORY_ENTRIES)
            throw new IOException("Cannot enumerate update journal directory");
        boolean removed = false;
        for (File entry : entries) {
            if (!entry.getName().startsWith(PREFIX) || !entry.getName().endsWith(".tmp")) continue;
            if (Files.isSymbolicLink(entry.toPath())
                    || !Files.isRegularFile(entry.toPath(), LinkOption.NOFOLLOW_LINKS))
                throw new IOException("Invalid update journal temporary file");
            if (!Files.deleteIfExists(entry.toPath()))
                throw new IOException("Cannot reclaim update journal temporary file");
            removed = true;
        }
        if (removed) syncDirectory();
    }

    private void ensureDirectory() throws IOException {
        if (Files.isSymbolicLink(directory.toPath()))
            throw new IOException("Update journal directory cannot be a symbolic link");
        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory())
            throw new IOException("Cannot create update journal directory");
        if (!Files.isDirectory(directory.toPath(), LinkOption.NOFOLLOW_LINKS)
                || !ownerOnly(directory, true)
                || !directory.getAbsoluteFile().toPath().normalize().equals(directory.getCanonicalFile().toPath()))
            throw new IOException("Update journal directory is not private and canonical");
    }

    private void syncDirectory() throws IOException {
        try (FileChannel channel = FileChannel.open(directory.toPath(),
                StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            channel.force(true);
        } catch (UnsupportedOperationException error) {
            throw new IOException("Durable update journal directory sync unavailable", error);
        }
    }

    private File file(String id) { return new File(directory, PREFIX + id + ".json"); }

    private static JSONObject recordToJson(PluginRecord record) throws JSONException {
        JSONObject json = new JSONObject();
        JSONArray capabilities = new JSONArray();
        for (String capability : record.declaredCapabilities) capabilities.put(capability);
        json.put("id", record.id);
        json.put("packageName", record.packageName);
        json.put("displayName", record.displayName);
        json.put("version", record.version);
        json.put("description", record.description);
        json.put("compatibility", record.compatibility);
        json.put("state", record.state.name());
        JSONArray invalidated = new JSONArray();
        for (String capability : record.invalidatedCapabilities) invalidated.put(capability);
        json.put("declaredCapabilities", capabilities);
        json.put("invalidatedCapabilities", invalidated);
        return json;
    }

    private static PluginRecord recordFromJson(JSONObject json) throws JSONException {
        JSONArray array = json.getJSONArray("declaredCapabilities");
        List<String> capabilities = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) capabilities.add(array.getString(i));
        List<String> invalidated = new ArrayList<>();
        if (json.has("invalidatedCapabilities")) {
            Object markerValue = json.get("invalidatedCapabilities");
            if (!(markerValue instanceof JSONArray)) throw new JSONException("invalidatedCapabilities must be an array");
            JSONArray markers = (JSONArray) markerValue;
            for (int i = 0; i < markers.length(); i++) invalidated.add(markers.getString(i));
        }
        return new PluginRecord(json.getString("id"), json.getString("packageName"),
                json.getString("displayName"), json.getString("version"),
                json.getString("description"), json.getString("compatibility"),
                capabilities, invalidated, PluginRecord.State.valueOf(json.getString("state")));
    }

    private static JSONObject descriptorToJson(PluginPackageDescriptor descriptor) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("pluginId", descriptor.pluginId);
        json.put("packageName", descriptor.packageName);
        json.put("version", descriptor.version);
        json.put("sha256", descriptor.sha256);
        json.put("sizeBytes", descriptor.sizeBytes);
        return json;
    }

    private static PluginPackageDescriptor descriptorFromJson(JSONObject json) throws JSONException {
        return new PluginPackageDescriptor(json.getString("pluginId"), json.getString("packageName"),
                json.getString("version"), json.getString("sha256"), json.getLong("sizeBytes"));
    }

    private static void validate(PluginRecord previous, PluginPackageDescriptor oldPackage,
            PluginRecord candidate, PluginPackageDescriptor newPackage, String reviewId)
            throws IOException {
        if (previous == null || oldPackage == null || candidate == null || newPackage == null
                || reviewId == null || !reviewId.matches("[a-f0-9-]{36}")
                || previous.state != PluginRecord.State.INSTALLED_DISABLED
                || candidate.state != PluginRecord.State.INSTALLED_DISABLED
                || !previous.id.equals(candidate.id)
                || !previous.packageName.equals(candidate.packageName)
                || !previous.id.equals(oldPackage.pluginId)
                || !previous.packageName.equals(oldPackage.packageName)
                || !previous.version.equals(oldPackage.version)
                || !candidate.id.equals(newPackage.pluginId)
                || !candidate.packageName.equals(newPackage.packageName)
                || !candidate.version.equals(newPackage.version)
                || oldPackage.sha256 == null || !oldPackage.sha256.matches("[a-f0-9]{64}")
                || newPackage.sha256 == null || !newPackage.sha256.matches("[a-f0-9]{64}")
                || oldPackage.sizeBytes <= 0 || newPackage.sizeBytes <= 0)
            throw new IOException("Invalid digest-bound plugin update journal evidence");
    }

    private static boolean ownerOnly(File file, boolean directory) {
        return file.setReadable(false, false) && file.setWritable(false, false)
                && file.setExecutable(false, false) && file.setReadable(true, true)
                && file.setWritable(true, true) && (!directory || file.setExecutable(true, true));
    }

    private static void validId(String id) throws IOException {
        if (id == null || !id.matches("[a-f0-9-]{36}"))
            throw new IOException("Invalid update journal identifier");
    }

    private static void validPluginId(String pluginId) throws IOException {
        if (pluginId == null || pluginId.length() > 128
                || !pluginId.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*"))
            throw new IOException("Invalid plugin identifier");
    }
}
