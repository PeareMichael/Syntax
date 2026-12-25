package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginPackageDescriptor;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Durable app-private record binding an admitted package to its publisher and exact file inventory. */
public final class VerifiedPluginPackageStore {
    private static final String FILE="syntax_verified_plugin_packages.json";
    private static final int MAX_BYTES=1024*1024, MAX_RECORDS=256;
    private static final Object LOCK=new Object();
    public static final class Record {
        public final PluginPackageDescriptor descriptor;
        public final String publisherId,keyId,entryPoint;
        public final long verifiedAt;
        public final List<FileDigest> files;
        Record(PluginPackageDescriptor d,String publisher,String key,String entry,long at,List<FileDigest> inventory){
            descriptor=d;publisherId=publisher;keyId=key;entryPoint=entry;verifiedAt=at;
            files=Collections.unmodifiableList(new ArrayList<>(inventory));
        }
    }
    public static final class FileDigest {
        public final String path,sha256; public final long size;
        public FileDigest(String p,long s,String d){path=p;size=s;sha256=d;}
    }
    private final File file;
    public VerifiedPluginPackageStore(File appPrivateDirectory){
        if(appPrivateDirectory==null)throw new IllegalArgumentException("private directory required");
        file=new File(appPrivateDirectory,FILE);
    }
    public void put(Record record)throws IOException{
        if(record==null)throw new IllegalArgumentException("record required");
        synchronized(LOCK){
            JSONArray all=read(); boolean replaced=false;
            for(int i=0;i<all.length();i++)try{
                if(record.descriptor.pluginId.equals(all.getJSONObject(i).getString("pluginId"))){
                    all.put(i,toJson(record));replaced=true;break;
                }
            }catch(JSONException e){throw new IOException("Verified package store corrupt",e);}
            if(!replaced){if(all.length()>=MAX_RECORDS)throw new IOException("Verified package store full");all.put(toJson(record));}
            write(all);
        }
    }
    public Record get(String pluginId)throws IOException{
        synchronized(LOCK){JSONArray all=read();for(int i=0;i<all.length();i++)try{
            JSONObject item=all.getJSONObject(i);if(pluginId.equals(item.getString("pluginId")))return fromJson(item);
        }catch(JSONException|IllegalArgumentException e){throw new IOException("Verified package record invalid",e);}return null;}
    }
    public boolean remove(String pluginId)throws IOException{
        synchronized(LOCK){JSONArray all=read(),next=new JSONArray();boolean removed=false;
            for(int i=0;i<all.length();i++)try{JSONObject item=all.getJSONObject(i);
                if(pluginId.equals(item.getString("pluginId")))removed=true;else next.put(item);
            }catch(JSONException e){throw new IOException("Verified package store corrupt",e);}
            if(removed)write(next);return removed;}
    }
    private JSONArray read()throws IOException{
        if(!file.exists())return new JSONArray();
        if(file.length()>MAX_BYTES)throw new IOException("Verified package store too large");
        try{JSONArray a=new JSONArray(new String(Files.readAllBytes(file.toPath()),StandardCharsets.UTF_8));
            if(a.length()>MAX_RECORDS)throw new IOException("Verified package record limit exceeded");
            java.util.HashSet<String> ids=new java.util.HashSet<>();
            for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);String id=o.getString("pluginId");
                if(!id.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*")||!ids.add(id))throw new IOException("Invalid/duplicate verified package ID");
                fromJson(o);
            }return a;
        }catch(JSONException|IllegalArgumentException e){throw new IOException("Verified package store invalid",e);}
    }
    private void write(JSONArray a)throws IOException{
        byte[] b=a.toString().getBytes(StandardCharsets.UTF_8);if(b.length>MAX_BYTES)throw new IOException("Verified package store too large");
        File parent=file.getParentFile();if(parent==null||(!parent.exists()&&!parent.mkdirs()&&!parent.isDirectory()))throw new IOException("Cannot create verified package directory");
        File tmp=new File(parent,FILE+".tmp");try{Files.write(tmp.toPath(),b);
            try{Files.move(tmp.toPath(),file.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp.toPath(),file.toPath(),StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp.toPath());}
    }
    private static JSONObject toJson(Record r)throws IOException{
        try{JSONArray inventory=new JSONArray();for(FileDigest f:r.files)inventory.put(new JSONObject().put("path",f.path).put("size",f.size).put("sha256",f.sha256));
            return new JSONObject().put("pluginId",r.descriptor.pluginId).put("packageName",r.descriptor.packageName)
                .put("version",r.descriptor.version).put("archiveSha256",r.descriptor.sha256).put("archiveSize",r.descriptor.sizeBytes)
                .put("publisherId",r.publisherId).put("keyId",r.keyId).put("entryPoint",r.entryPoint)
                .put("verifiedAt",r.verifiedAt).put("files",inventory);
        }catch(JSONException e){throw new IOException("Cannot encode verified package",e);}
    }
    private static Record fromJson(JSONObject o)throws JSONException{
        String id=o.getString("pluginId"),pkg=o.getString("packageName"),version=o.getString("version");
        PluginPackageDescriptor d=new PluginPackageDescriptor(id,pkg,version,o.getString("archiveSha256"),o.getLong("archiveSize"));
        String publisher=o.getString("publisherId"),key=o.getString("keyId"),entry=o.getString("entryPoint");
        if(!publisher.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")||!key.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
            ||!entry.matches("(?!/)(?!.*(?:^|/)\\.\\.?(/|$))[A-Za-z0-9._/-]{1,180}")||entry.contains("\\")||entry.contains("//")
            ||o.getLong("verifiedAt")<=0)throw new IllegalArgumentException("Invalid verified package metadata");
        JSONArray a=o.getJSONArray("files");if(a.length()<1||a.length()>127)throw new IllegalArgumentException("Invalid verified inventory");
        List<FileDigest> inventory=new ArrayList<>();java.util.HashSet<String> paths=new java.util.HashSet<>();
        for(int i=0;i<a.length();i++){JSONObject f=a.getJSONObject(i);String path=f.getString("path"),digest=f.getString("sha256");long size=f.getLong("size");
            if(!path.matches("(?!/)(?!.*(?:^|/)\\.\\.?(/|$))[A-Za-z0-9._/-]{1,180}")||path.contains("//")||path.contains("\\")
                ||size<1||size>5L*1024*1024||!digest.matches("[a-f0-9]{64}")||!paths.add(path))
                throw new IllegalArgumentException("Invalid verified file digest");
            inventory.add(new FileDigest(path,size,digest));
        }
        if(!paths.contains(entry))throw new IllegalArgumentException("Entry point not in verified inventory");
        return new Record(d,publisher,key,entry,o.getLong("verifiedAt"),inventory);
    }
}
