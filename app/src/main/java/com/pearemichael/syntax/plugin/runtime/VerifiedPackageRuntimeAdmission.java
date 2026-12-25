package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginRecord;
import com.pearemichael.syntax.plugin.PluginRepository;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;

/** Revalidates durable install proof, current publisher trust and every installed file before execution. */
public final class VerifiedPackageRuntimeAdmission implements PluginRuntimeManager.AdmissionVerifier {
    private final PluginRepository plugins;
    private final VerifiedPluginPackageStore verified;
    private final PluginZipAdmissionVerifier.PublisherTrustVerifier publishers;

    public VerifiedPackageRuntimeAdmission(PluginRepository plugins,VerifiedPluginPackageStore verified,
            PluginZipAdmissionVerifier.PublisherTrustVerifier publishers){
        if(plugins==null||verified==null||publishers==null)throw new IllegalArgumentException("Admission dependencies required");
        this.plugins=plugins;this.verified=verified;this.publishers=publishers;
    }

    @Override public File verifyAndResolveEntryPoint(String pluginId,File directory)throws Exception{
        PluginRecord record=plugins.get(pluginId);
        VerifiedPluginPackageStore.Record proof=verified.get(pluginId);
        if(record==null||proof==null||!record.id.equals(proof.descriptor.pluginId)
                ||!record.packageName.equals(proof.descriptor.packageName)
                ||!record.version.equals(proof.descriptor.version))
            throw new SecurityException("No matching verified package record");
        File root=directory.getCanonicalFile();
        File manifestFile=new File(root,PluginZipAdmissionVerifier.MANIFEST_NAME);
        if(Files.isSymbolicLink(manifestFile.toPath())||!manifestFile.isFile())
            throw new SecurityException("Verified package manifest missing or unsafe");
        JSONObject wrapper=StrictJsonParser.parseObject(
            new String(Files.readAllBytes(manifestFile.toPath()),StandardCharsets.UTF_8),64*1024);
        JSONObject manifest=StrictJsonParser.parseObject(wrapper.getString("signedPayload"),64*1024);
        if(!proof.publisherId.equals(manifest.getString("publisherId"))
                ||!proof.keyId.equals(manifest.getString("keyId"))
                ||!proof.entryPoint.equals(manifest.getString("entryPoint"))
                ||!proof.descriptor.pluginId.equals(manifest.getString("pluginId"))
                ||!proof.descriptor.packageName.equals(manifest.getString("packageName"))
                ||!proof.descriptor.version.equals(manifest.getString("version"))
                ||!proof.descriptor.sha256.matches("[a-f0-9]{64}"))
            throw new SecurityException("Installed manifest differs from verified provenance");
        byte[] payload=wrapper.getString("signedPayload").getBytes(StandardCharsets.UTF_8);
        byte[] signature=java.util.Base64.getDecoder().decode(wrapper.getString("signature"));
        if(!publishers.verify(proof.publisherId,proof.keyId,payload,signature))
            throw new SecurityException("Publisher key is untrusted or revoked");
        if(manifest.getJSONArray("files").length()!=proof.files.size())
            throw new SecurityException("Installed inventory changed");
        java.util.Map<String,VerifiedPluginPackageStore.FileDigest> stored=new java.util.HashMap<>();
        for(VerifiedPluginPackageStore.FileDigest item:proof.files)stored.put(item.path,item);
        org.json.JSONArray manifestFiles=manifest.getJSONArray("files");
        for(int i=0;i<manifestFiles.length();i++){
            JSONObject file=manifestFiles.getJSONObject(i);String path=file.getString("path");
            VerifiedPluginPackageStore.FileDigest item=stored.get(path);
            if(item==null||item.size!=file.getLong("size")||!item.sha256.equals(file.getString("sha256")))
                throw new SecurityException("Installed inventory differs from signed manifest");
        }
        for(VerifiedPluginPackageStore.FileDigest item:proof.files){
            File candidate=new File(root,item.path);
            java.nio.file.Path cursor=root.toPath();
            for(String segment:item.path.split("/")){cursor=cursor.resolve(segment);if(Files.isSymbolicLink(cursor))throw new SecurityException("Installed package symlink rejected");}
            if(!candidate.isFile()
                    ||candidate.length()!=item.size||!item.sha256.equals(sha256(candidate)))
                throw new SecurityException("Installed package file failed integrity check");
            if(!candidate.getCanonicalFile().toPath().startsWith(root.toPath()))
                throw new SecurityException("Installed package path escaped root");
        }
        File entry=new File(root,proof.entryPoint).getCanonicalFile();
        if(!entry.toPath().startsWith(root.toPath())||!entry.isFile())
            throw new SecurityException("Verified entry point missing");
        return entry;
    }

    private static String sha256(File file)throws Exception{
        MessageDigest digest=MessageDigest.getInstance("SHA-256");
        try(InputStream input=new FileInputStream(file)){byte[] buffer=new byte[8192];int n;
            while((n=input.read(buffer))!=-1)digest.update(buffer,0,n);}
        StringBuilder result=new StringBuilder();for(byte b:digest.digest())result.append(String.format("%02x",b&255));
        return result.toString();
    }
}
