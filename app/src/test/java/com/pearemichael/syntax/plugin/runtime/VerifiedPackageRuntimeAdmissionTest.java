package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginPackageDescriptor;
import com.pearemichael.syntax.plugin.PluginRecord;
import com.pearemichael.syntax.plugin.PluginRepository;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.Signature;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public final class VerifiedPackageRuntimeAdmissionTest {
    private static final class Repo implements PluginRepository {
        final PluginRecord record;
        Repo(PluginRecord value){record=value;}
        public void put(PluginRecord r){}
        public PluginRecord get(String id){return record.id.equals(id)?record:null;}
        public List<PluginRecord> list(){return Collections.singletonList(record);}
        public boolean remove(String id){return false;}
    }
    private static String sha(byte[] bytes)throws Exception{
        byte[] d=MessageDigest.getInstance("SHA-256").digest(bytes);StringBuilder s=new StringBuilder();
        for(byte b:d)s.append(String.format("%02x",b&255));return s.toString();
    }
    @Test public void runtimeAdmissionRechecksSignatureInventoryAndRevocation()throws Exception{
        File base=Files.createTempDirectory("syntax-runtime-admit").toFile();
        File dir=new File(base,"example.plugin");assertTrue(dir.mkdir());
        byte[] source="export default 1;".getBytes(StandardCharsets.UTF_8);
        Files.write(new File(dir,"main.js").toPath(),source);
        PluginRecord plugin=new PluginRecord("example.plugin","com.example.plugin","Example","1.0.0",
            "","",Collections.singletonList("ui.panel.present"),PluginRecord.State.ENABLED);
        PluginPackageDescriptor descriptor=new PluginPackageDescriptor(plugin.id,plugin.packageName,
            plugin.version,"a".repeat(64),1234);
        KeyPairGenerator generator=KeyPairGenerator.getInstance("RSA");generator.initialize(2048);
        KeyPair pair=generator.generateKeyPair();
        JSONObject manifest=new JSONObject().put("format","syntax.plugin-package/1")
            .put("pluginId",plugin.id).put("packageName",plugin.packageName).put("version",plugin.version)
            .put("entryPoint","main.js").put("publisherId","publisher.test").put("keyId","key-1")
            .put("capabilities",new JSONArray().put("ui.panel.present"))
            .put("files",new JSONArray().put(new JSONObject().put("path","main.js")
                .put("size",source.length).put("sha256",sha(source))));
        byte[] payload=manifest.toString().getBytes(StandardCharsets.UTF_8);
        Signature signer=Signature.getInstance("SHA256withRSA");signer.initSign(pair.getPrivate());signer.update(payload);
        String sig=java.util.Base64.getEncoder().encodeToString(signer.sign());
        File meta=new File(dir,PluginZipAdmissionVerifier.MANIFEST_NAME);assertTrue(meta.getParentFile().mkdirs());
        Files.write(meta.toPath(),new JSONObject().put("signedPayload",new String(payload,StandardCharsets.UTF_8))
            .put("signature",sig).toString().getBytes(StandardCharsets.UTF_8));
        LocalPublisherTrustStore trust=new LocalPublisherTrustStore(base,null);
        trust.pinRsaKey("publisher.test","key-1",pair.getPublic().getEncoded());
        VerifiedPluginPackageStore store=new VerifiedPluginPackageStore(base);
        store.put(new VerifiedPluginPackageStore.Record(descriptor,"publisher.test","key-1","main.js",
            System.currentTimeMillis(),Collections.singletonList(new VerifiedPluginPackageStore.FileDigest(
                "main.js",source.length,sha(source)))));
        VerifiedPackageRuntimeAdmission admission=new VerifiedPackageRuntimeAdmission(new Repo(plugin),store,trust);
        assertEquals(new File(dir,"main.js").getCanonicalFile(),admission.verifyAndResolveEntryPoint(plugin.id,dir));
        trust.revoke("publisher.test","key-1");
        try{admission.verifyAndResolveEntryPoint(plugin.id,dir);fail("Revoked publisher must not execute");}
        catch(SecurityException expected){assertTrue(expected.getMessage().contains("untrusted or revoked"));}
    }
}
