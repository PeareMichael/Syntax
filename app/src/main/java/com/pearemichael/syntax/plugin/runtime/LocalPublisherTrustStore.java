package com.pearemichael.syntax.plugin.runtime;



import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.interfaces.RSAKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * App-private publisher key registry. Trust is explicit, publisher-scoped and revocable.
 * No key is trusted by default. Provisioning/revocation are privileged host-owner operations,
 * not plugin-callable APIs. This class intentionally does not implement remote key discovery.
 */
public final class LocalPublisherTrustStore implements PluginZipAdmissionVerifier.PublisherTrustVerifier {
    private static final String FILE = "syntax_publisher_trust.json";
    private static final int MAX_BYTES = 256 * 1024;
    private static final int MAX_KEYS = 256;
    private static final Object LOCK = new Object();

    public interface AuditSink {
        void record(String publisherId, String keyId, String action, long timestamp) throws IOException;
    }

    private final File file;
    private final AuditSink audit;

    public LocalPublisherTrustStore(File appPrivateDirectory, AuditSink audit) {
        if (appPrivateDirectory == null) throw new IllegalArgumentException("private directory required");
        this.file = new File(appPrivateDirectory, FILE);
        this.audit = audit;
    }

    /** Owner-controlled key pinning. Input is an X.509 SubjectPublicKeyInfo RSA public key. */
    public void pinRsaKey(String publisherId, String keyId, byte[] x509PublicKey) throws Exception {
        validateId(publisherId); validateId(keyId);
        if (x509PublicKey == null || x509PublicKey.length < 256 || x509PublicKey.length > 8192)
            throw new IllegalArgumentException("Invalid publisher public key size");
        PublicKey key = parseRsaPublicKey(x509PublicKey);
        synchronized (LOCK) {
            JSONArray entries = read();
            for (int i=0;i<entries.length();i++) {
                JSONObject item=entries.getJSONObject(i);
                if (publisherId.equals(item.getString("publisherId")) && keyId.equals(item.getString("keyId")))
                    throw new SecurityException("Publisher key ID already exists; rotate using a new key ID");
            }
            if(entries.length()>=MAX_KEYS) throw new IOException("Publisher trust store is full");
            entries.put(new JSONObject().put("publisherId",publisherId).put("keyId",keyId)
                .put("algorithm","SHA256withRSA").put("publicKey",java.util.Base64.getEncoder().encodeToString(x509PublicKey))
                .put("revoked",false).put("createdAt",System.currentTimeMillis()).put("revokedAt",0));
            write(entries);
            record(publisherId,keyId,"key_pinned");
        }
    }

    /** Revocation is permanent for a key ID; pin a rotated key under a new ID. */
    public boolean revoke(String publisherId,String keyId) throws Exception {
        validateId(publisherId); validateId(keyId);
        synchronized (LOCK) {
            JSONArray entries=read(); boolean changed=false;
            for(int i=0;i<entries.length();i++) {
                JSONObject item=entries.getJSONObject(i);
                if(publisherId.equals(item.getString("publisherId"))&&keyId.equals(item.getString("keyId"))) {
                    if(item.getBoolean("revoked")) return false;
                    item.put("revoked",true).put("revokedAt",System.currentTimeMillis()); changed=true; break;
                }
            }
            if(changed){write(entries);record(publisherId,keyId,"key_revoked");}
            return changed;
        }
    }

    @Override public boolean verify(String publisherId,String keyId,byte[] payload,byte[] signatureBytes) throws Exception {
        if(!validId(publisherId)||!validId(keyId)||payload==null||payload.length==0
                ||payload.length>64*1024||signatureBytes==null||signatureBytes.length<256||signatureBytes.length>1024)
            return false;
        synchronized (LOCK) {
            JSONArray entries=read();
            for(int i=0;i<entries.length();i++) {
                JSONObject item=entries.getJSONObject(i);
                if(!publisherId.equals(item.getString("publisherId"))||!keyId.equals(item.getString("keyId"))) continue;
                if(item.getBoolean("revoked")||!"SHA256withRSA".equals(item.getString("algorithm"))) return false;
                PublicKey key=decodeStoredPublicKey(item.getString("publicKey"));
                Signature verifier=Signature.getInstance("SHA256withRSA");
                verifier.initVerify(key); verifier.update(payload);
                return verifier.verify(signatureBytes);
            }
            return false;
        }
    }

    private JSONArray read() throws IOException,JSONException {
        if(!file.exists()) return new JSONArray();
        if(file.length()>MAX_BYTES) throw new IOException("Publisher trust store exceeds size limit");
        JSONArray array=new JSONArray(new String(Files.readAllBytes(file.toPath()),StandardCharsets.UTF_8));
        if(array.length()>MAX_KEYS) throw new IOException("Publisher trust store exceeds key limit");
        Set<String> ids=new HashSet<>();
        for(int i=0;i<array.length();i++){
            JSONObject item=array.getJSONObject(i);
            String publisher=item.getString("publisherId"),key=item.getString("keyId");
            if(!validId(publisher)||!validId(key)||!ids.add(publisher+"\n"+key)
                    ||!"SHA256withRSA".equals(item.getString("algorithm"))
                    ||item.getLong("createdAt")<=0||item.getLong("revokedAt")<0
                    ||(item.getBoolean("revoked")!=(item.getLong("revokedAt")>0)))
                throw new IOException("Publisher trust store is invalid");
            decodeStoredPublicKey(item.getString("publicKey"));
        }
        return array;
    }

    private void write(JSONArray array) throws IOException {
        byte[] bytes=array.toString().getBytes(StandardCharsets.UTF_8);
        if(bytes.length>MAX_BYTES) throw new IOException("Publisher trust store exceeds size limit");
        File parent=file.getParentFile();
        if(parent==null||(!parent.exists()&&!parent.mkdirs()&&!parent.isDirectory()))
            throw new IOException("Cannot create trust store directory");
        File temp=new File(parent,FILE+".tmp");
        try{
            Files.write(temp.toPath(),bytes);
            try{Files.move(temp.toPath(),file.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(temp.toPath(),file.toPath(),StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temp.toPath());}
    }
    private static PublicKey decodeStoredPublicKey(String value) throws IOException {
        try {
            return parseRsaPublicKey(java.util.Base64.getDecoder().decode(value));
        } catch (IllegalArgumentException | GeneralSecurityException error) {
            throw new IOException("Publisher RSA key encoding or strength is invalid", error);
        }
    }

    private static PublicKey parseRsaPublicKey(byte[] encoded) throws GeneralSecurityException {
        if (encoded == null || encoded.length < 256 || encoded.length > 8192) {
            throw new GeneralSecurityException("Publisher key encoding size is invalid");
        }
        PublicKey key = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(encoded));
        if (!"RSA".equals(key.getAlgorithm()) || !(key instanceof RSAKey)
                || ((RSAKey) key).getModulus().bitLength() < 2048) {
            throw new GeneralSecurityException("Publisher RSA key must be at least 2048 bits");
        }
        return key;
    }

    private void record(String publisher,String key,String action)throws IOException{
        if(audit!=null)audit.record(publisher,key,action,System.currentTimeMillis());
    }
    private static void validateId(String value){if(!validId(value))throw new IllegalArgumentException("Invalid publisher/key ID");}
    private static boolean validId(String value){return value!=null&&value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}");}
}
