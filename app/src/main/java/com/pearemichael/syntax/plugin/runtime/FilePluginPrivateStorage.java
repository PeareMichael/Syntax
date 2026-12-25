package com.pearemichael.syntax.plugin.runtime;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;

/** App-private plugin namespaces. v1 limits: 16 KiB/value, 256 KiB total, 512 keys. */
public final class FilePluginPrivateStorage implements PluginHostBroker.PrivateStorage {
    private static final int MAX_VALUE=16*1024,MAX_TOTAL=256*1024,MAX_KEYS=512;
    private final File root;
    public FilePluginPrivateStorage(File filesDir){if(filesDir==null)throw new IllegalArgumentException("filesDir required");root=new File(filesDir,"syntax-plugin-data");}
    @Override public synchronized JSONObject get(String id,String key)throws IOException,JSONException{
        File f=file(id,key);if(!f.isFile())return new JSONObject().put("found",false);
        byte[] bytes=Files.readAllBytes(f.toPath());if(bytes.length>MAX_VALUE)throw new IOException("Stored value exceeds limit");
        JSONObject wrapper=new JSONObject(new String(bytes,StandardCharsets.UTF_8));
        if(wrapper.length()!=1||!wrapper.has("value"))throw new IOException("Stored value is invalid");
        return new JSONObject().put("found",true).put("value",wrapper.get("value"));
    }
    @Override public synchronized JSONObject put(String id,String key,Object value)throws IOException,JSONException{
        validateJson(value,0);
        byte[] bytes=new JSONObject().put("value",value).toString().getBytes(StandardCharsets.UTF_8);
        if(bytes.length>MAX_VALUE)throw new IOException("Value exceeds per-item quota");
        File dir=directory(id);if(!dir.exists()&&!dir.mkdirs()&&!dir.isDirectory())throw new IOException("Cannot create plugin storage");
        long total=0;int count=0;File[] all=dir.listFiles();if(all!=null)for(File item:all)if(item.isFile()&&item.getName().endsWith(".json")){total+=item.length();count++;}
        File target=file(id,key);if(!target.exists()&&count>=MAX_KEYS)throw new IOException("Plugin key quota exceeded");
        long old=target.exists()?target.length():0;if(total-old+bytes.length>MAX_TOTAL)throw new IOException("Plugin storage quota exceeded");
        File temp=new File(dir,target.getName()+".tmp");
        try{Files.write(temp.toPath(),bytes);try{Files.move(temp.toPath(),target.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(temp.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING);}}
        finally{Files.deleteIfExists(temp.toPath());}
        return new JSONObject().put("stored",true);
    }
    @Override public synchronized JSONObject delete(String id,String key)throws IOException,JSONException{
        File f=file(id,key);boolean deleted=f.exists()&&Files.deleteIfExists(f.toPath());return new JSONObject().put("deleted",deleted);
    }
    private static void validateJson(Object value,int depth){
        if(depth>16)throw new IllegalArgumentException("JSON nesting limit exceeded");
        if(value==null||value==JSONObject.NULL||value instanceof String||value instanceof Boolean)return;
        if(value instanceof Number){double n=((Number)value).doubleValue();if(Double.isNaN(n)||Double.isInfinite(n))throw new IllegalArgumentException("Invalid JSON number");return;}
        if(value instanceof JSONObject){JSONObject o=(JSONObject)value;if(o.length()>256)throw new IllegalArgumentException("Too many object members");java.util.Iterator<String> it=o.keys();while(it.hasNext())validateJson(o.opt(it.next()),depth+1);return;}
        if(value instanceof org.json.JSONArray){org.json.JSONArray a=(org.json.JSONArray)value;if(a.length()>256)throw new IllegalArgumentException("Too many array members");for(int i=0;i<a.length();i++)validateJson(a.opt(i),depth+1);return;}
        throw new IllegalArgumentException("Value is not JSON data");
    }
    private File directory(String id)throws IOException{
        if(id==null||!id.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*"))throw new IllegalArgumentException("Invalid plugin ID");
        File candidate=new File(root,id).getAbsoluteFile();
        if(Files.isSymbolicLink(candidate.toPath()))throw new SecurityException("Symlinks are not allowed");
        File d=candidate.getCanonicalFile(),r=root.getCanonicalFile();
        if(!d.toPath().startsWith(r.toPath()))throw new SecurityException("Invalid storage path");return d;
    }
    private File file(String id,String key)throws IOException{
        if(key==null||!key.matches("[a-z0-9][a-z0-9._-]{0,127}"))throw new IllegalArgumentException("Invalid key");
        File d=directory(id),candidate=new File(d,key+".json").getAbsoluteFile();
        if(Files.isSymbolicLink(candidate.toPath()))throw new SecurityException("Symlinks are not allowed");
        File f=candidate.getCanonicalFile();
        if(!f.toPath().startsWith(d.toPath()))throw new SecurityException("Invalid storage path");return f;
    }
}
