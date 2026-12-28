package com.pearemichael.syntax.plugin;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.channels.SeekableByteChannel;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * App-private Ed25519 publisher trust records. No key is trusted unless a caller records an
 * explicit enrollment after independent publisher identity verification.
 */
public final class LocalPluginPublisherTrustStore implements PluginPublisherTrustStore {
    private static final Object LOCK = new Object();
    private static final String FILE_NAME = "syntax_publisher_trust.json";
    private static final int MAX_FILE_BYTES = 256 * 1024;
    private static final int MAX_KEYS = 128;

    private static final class Entry {
        final String publisherId;
        final String keyId;
        final String encodedKey;
        String state;
        Entry(String publisherId, String keyId, String encodedKey, String state) {
            this.publisherId = publisherId;
            this.keyId = keyId;
            this.encodedKey = encodedKey;
            this.state = state;
        }
    }

    public static final class TrustEntrySummary {
        public final String publisherId;
        public final String keyId;
        public final String fingerprint;
        public final boolean active;

        private TrustEntrySummary(String publisherId, String keyId, String fingerprint,
                boolean active) {
            this.publisherId = publisherId;
            this.keyId = keyId;
            this.fingerprint = fingerprint;
            this.active = active;
        }
    }

    private final File dataFile;

    public LocalPluginPublisherTrustStore(Context context) {
        if (context == null) throw new IllegalArgumentException("context is required");
        this.dataFile = new File(context.getApplicationContext().getFilesDir(), FILE_NAME);
    }

    /** Package-private test seam; production callers must use the application-private files directory. */
    LocalPluginPublisherTrustStore(File privateDirectory) {
        if (privateDirectory == null) throw new IllegalArgumentException("directory is required");
        this.dataFile = new File(privateDirectory, FILE_NAME);
    }

    /** Lists identities and fingerprints only; encoded public-key material is never exposed. */
    public List<TrustEntrySummary> listEntries() throws IOException {
        synchronized (LOCK) {
            List<TrustEntrySummary> result = new ArrayList<>();
            for (Entry entry : readAll()) {
                byte[] encoded = Base64.getDecoder().decode(entry.encodedKey);
                result.add(new TrustEntrySummary(entry.publisherId, entry.keyId,
                        fingerprint(encoded), "ACTIVE".equals(entry.state)));
            }
            return Collections.unmodifiableList(result);
        }
    }

    /** SHA-256 fingerprint of a validated Ed25519 X.509 public key, formatted as colon-separated hex. */
    public static String fingerprint(byte[] x509PublicKey) throws IOException {
        if (x509PublicKey == null || x509PublicKey.length == 0 || x509PublicKey.length > 256)
            throw new IllegalArgumentException("Invalid Ed25519 public key encoding");
        decode(Base64.getEncoder().encodeToString(x509PublicKey));
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(x509PublicKey);
            StringBuilder value = new StringBuilder(digest.length * 3 - 1);
            for (int i = 0; i < digest.length; i++) {
                if (i > 0) value.append(':');
                value.append(String.format(java.util.Locale.ROOT, "%02X", digest[i] & 0xff));
            }
            return value.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IOException("SHA-256 is unavailable", impossible);
        }
    }

    @Override public PublicKey findTrustedKey(String publisherId, String keyId) throws IOException {
        validateIdentity(publisherId, keyId);
        synchronized (LOCK) {
            for (Entry entry : readAll()) {
                if (entry.publisherId.equals(publisherId) && entry.keyId.equals(keyId)) {
                    if (!"ACTIVE".equals(entry.state)) return null;
                    return decode(entry.encodedKey);
                }
            }
            return null;
        }
    }

    @Override public void recordExplicitEnrollment(String publisherId, String keyId,
            byte[] x509PublicKey, boolean userConfirmed) throws IOException {
        validateIdentity(publisherId, keyId);
        if (!userConfirmed) throw new SecurityException("Explicit user enrollment is required");
        if (x509PublicKey == null || x509PublicKey.length == 0 || x509PublicKey.length > 256) {
            throw new IllegalArgumentException("Invalid Ed25519 public key encoding");
        }
        String encoded = Base64.getEncoder().encodeToString(x509PublicKey);
        // Parse before persisting so malformed or non-Ed25519 material can never enter the store.
        decode(encoded);
        synchronized (LOCK) {
            List<Entry> entries = readAll();
            for (Entry entry : entries) {
                if (entry.publisherId.equals(publisherId) && entry.keyId.equals(keyId)) {
                    if (!entry.encodedKey.equals(encoded)) {
                        throw new IOException("Publisher key ID is already bound to different key material");
                    }
                    if ("REVOKED".equals(entry.state)) {
                        throw new IOException("Revoked key IDs cannot be re-enrolled");
                    }
                    return;
                }
                if (entry.encodedKey.equals(encoded)) {
                    if (entry.publisherId.equals(publisherId)
                            && "REVOKED".equals(entry.state)) {
                        throw new IOException("Revoked public keys cannot be re-enrolled under another key ID");
                    }
                    if (entry.publisherId.equals(publisherId)) {
                        throw new IOException("Public key material is already bound to another key ID");
                    }
                    throw new IOException("Publisher public keys cannot be shared across publisher identities");
                }
            }
            if (entries.size() >= MAX_KEYS) throw new IOException("Publisher trust key limit reached");
            entries.add(new Entry(publisherId, keyId, encoded, "ACTIVE"));
            writeAll(entries);
        }
    }

    @Override public boolean revoke(String publisherId, String keyId) throws IOException {
        validateIdentity(publisherId, keyId);
        synchronized (LOCK) {
            List<Entry> entries = readAll();
            for (Entry entry : entries) {
                if (entry.publisherId.equals(publisherId) && entry.keyId.equals(keyId)
                        && "ACTIVE".equals(entry.state)) {
                    entry.state = "REVOKED";
                    writeAll(entries);
                    return true;
                }
            }
            return false;
        }
    }

    private List<Entry> readAll() throws IOException {
        if (!dataFile.exists()) return new ArrayList<>();
        if (Files.isSymbolicLink(dataFile.toPath()) || !dataFile.isFile()) {
            throw new IOException("Publisher trust store file type is invalid");
        }
        byte[] persisted = readBounded(dataFile);
        try {
            String json = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(persisted)).toString();
            JSONArray array = new JSONArray(json);
            if (array.length() > MAX_KEYS) throw new IOException("Publisher trust key limit reached");
            List<Entry> entries = new ArrayList<>();
            java.util.HashSet<String> identities = new java.util.HashSet<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null || item.length() != 4) throw new IOException("Invalid publisher trust entry");
                String publisher = item.getString("publisherId");
                String keyId = item.getString("keyId");
                String encoded = item.getString("publicKey");
                String state = item.getString("state");
                validateIdentity(publisher, keyId);
                if (!"ACTIVE".equals(state) && !"REVOKED".equals(state)) {
                    throw new IOException("Invalid publisher trust state");
                }
                if (encoded.length() > 512) throw new IOException("Public key encoding size limit");
                decode(encoded);
                String identity = publisher.length() + ":" + publisher + keyId;
                if (!identities.add(identity)) throw new IOException("Duplicate publisher trust identity");
                entries.add(new Entry(publisher, keyId, encoded, state));
            }
            return entries;
        } catch (JSONException | IllegalArgumentException error) {
            throw new IOException("Publisher trust store is invalid", error);
        }
    }


    /** Opens without following links and reads at most MAX_FILE_BYTES, including file-growth races. */
    private static byte[] readBounded(File file) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (SeekableByteChannel input = Files.newByteChannel(file.toPath(),
                StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            ByteBuffer buffer = ByteBuffer.allocate(8192);
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (count == 0) continue;
                if (bytes.size() + (long) count > MAX_FILE_BYTES) {
                    throw new IOException("Publisher trust store size limit");
                }
                bytes.write(buffer.array(), 0, count);
                buffer.clear();
            }
        }
        return bytes.toByteArray();
    }

    private void writeAll(List<Entry> entries) throws IOException {
        Collections.sort(entries, Comparator.comparing((Entry e) -> e.publisherId)
                .thenComparing(e -> e.keyId));
        JSONArray array = new JSONArray();
        for (Entry entry : entries) {
            JSONObject item = new JSONObject();
            try {
                item.put("publisherId", entry.publisherId);
                item.put("keyId", entry.keyId);
                item.put("publicKey", entry.encodedKey);
                item.put("state", entry.state);
            } catch (JSONException impossible) {
                throw new IOException("Could not encode publisher trust entry", impossible);
            }
            array.put(item);
        }
        byte[] bytes = array.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_FILE_BYTES) throw new IOException("Publisher trust store size limit");
        File parent = dataFile.getParentFile();
        if (parent == null || (!parent.exists() && !parent.mkdirs() && !parent.isDirectory())) {
            throw new IOException("Cannot create publisher trust directory");
        }
        File temporary = new File(parent, FILE_NAME + ".tmp");
        try {
            // CREATE_NEW prevents a pre-existing temporary symlink from redirecting trust data.
            // NOFOLLOW_LINKS is an additional explicit guard for providers that support it.
            try (FileChannel out = FileChannel.open(temporary.toPath(),
                    StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS)) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) out.write(buffer);
                out.force(true);
            }
            try {
                Files.move(temporary.toPath(), dataFile.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporary.toPath(), dataFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary.toPath());
        }
    }

    private static PublicKey decode(String encoded) throws IOException {
        try {
            byte[] bytes = Base64.getDecoder().decode(encoded);
            if (bytes.length == 0 || bytes.length > 256) throw new IOException("Public key size invalid");
            return KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(bytes));
        } catch (Exception invalid) {
            if (invalid instanceof IOException) throw (IOException) invalid;
            throw new IOException("Invalid Ed25519 public key", invalid);
        }
    }

    private static void validateIdentity(String publisherId, String keyId) {
        if (publisherId == null || publisherId.length() < 5 || publisherId.length() > 253
                || !publisherId.matches("[a-z][a-z0-9]*(?:\\.[a-z][a-z0-9-]*){2,}")) {
            throw new IllegalArgumentException("Invalid publisher ID");
        }
        if (keyId == null || keyId.isEmpty() || keyId.length() > 128
                || hasControl(keyId)) throw new IllegalArgumentException("Invalid publisher key ID");
    }

    private static boolean hasControl(String value) {
        for (int i = 0; i < value.length(); i++) if (Character.isISOControl(value.charAt(i))) return true;
        return false;
    }
}
