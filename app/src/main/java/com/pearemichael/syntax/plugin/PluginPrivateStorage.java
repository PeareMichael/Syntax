package com.pearemichael.syntax.plugin;

import android.content.Context;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Per-plugin app-private JSON storage, bounded to 256 KiB per plugin. */
final class PluginPrivateStorage {
    static final int MAX_BYTES=256*1024;
    private final File root;
    PluginPrivateStorage(Context context) {
        if(context==null)throw new IllegalArgumentException("context required");
        root=new File(context.getApplicationContext().getFilesDir(),"plugin-private-data");
    }
    synchronized Map<String,Object> get(String plugin,String key)throws IOException{
        JSONObject data=read(plugin);
        if(!data.has(key))return Collections.<String,Object>singletonMap("found",false);
        try{Map<String,Object> out=new LinkedHashMap<>();out.put("found",true);out.put("value",toJavaValue(data.get(key)));return out;}
        catch(JSONException e){throw new IOException("Invalid plugin data",e);}
    }
    synchronized Map<String,Object> put(String plugin,String key,Object value)throws IOException{
        JSONObject data=read(plugin);
        try{
            Object jsonValue = toJsonValue(value);
            if(new org.json.JSONArray().put(jsonValue).toString()
                    .getBytes(StandardCharsets.UTF_8).length>16*1024)
                throw new IOException("Storage value quota exceeded");
            if(!data.has(key)&&data.length()>=512)throw new IOException("Storage key quota exceeded");
            data.put(key,jsonValue);
        }catch(JSONException e){throw new IOException("Invalid plugin data",e);}
        write(plugin,data);return Collections.<String,Object>singletonMap("stored",true);
    }
    synchronized Map<String,Object> delete(String plugin,String key)throws IOException{
        JSONObject data=read(plugin);boolean removed=data.has(key);data.remove(key);
        if(removed)write(plugin,data);
        return Collections.<String,Object>singletonMap("deleted",removed);
    }
    private JSONObject read(String plugin)throws IOException{
        if(Files.isSymbolicLink(root.toPath()))throw new IOException("Plugin storage root cannot be a symbolic link");
        File f=file(plugin);if(!f.exists())return new JSONObject();
        if(Files.isSymbolicLink(f.toPath())||!Files.isRegularFile(f.toPath(),java.nio.file.LinkOption.NOFOLLOW_LINKS)||f.length()>MAX_BYTES)
            throw new IOException("Plugin storage file invalid or over quota");
        try{return new JSONObject(new String(Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8));}
        catch(JSONException e){throw new IOException("Plugin storage corrupt",e);}
    }
    private static Object toJsonValue(Object value)throws JSONException {
        if(value==null||value==JSONObject.NULL)return JSONObject.NULL;
        if(value instanceof JSONObject||value instanceof org.json.JSONArray
                ||value instanceof String||value instanceof Number||value instanceof Boolean)
            return value;
        if(value instanceof Map<?,?>){
            JSONObject object=new JSONObject();
            for(Map.Entry<?,?> entry:((Map<?,?>)value).entrySet()){
                if(!(entry.getKey() instanceof String))
                    throw new JSONException("Plugin storage object keys must be strings");
                object.put((String)entry.getKey(),toJsonValue(entry.getValue()));
            }
            return object;
        }
        if(value instanceof Iterable<?>){
            org.json.JSONArray array=new org.json.JSONArray();
            for(Object item:(Iterable<?>)value)array.put(toJsonValue(item));
            return array;
        }
        if(value.getClass().isArray()){
            org.json.JSONArray array=new org.json.JSONArray();
            int length=java.lang.reflect.Array.getLength(value);
            for(int i=0;i<length;i++)array.put(toJsonValue(java.lang.reflect.Array.get(value,i)));
            return array;
        }
        throw new JSONException("Unsupported plugin storage value type");
    }

    private static Object toJavaValue(Object value)throws JSONException {
        if(value==JSONObject.NULL)return null;
        if(value instanceof JSONObject){
            JSONObject object=(JSONObject)value;Map<String,Object> result=new LinkedHashMap<>();
            java.util.Iterator<String> keys=object.keys();
            while(keys.hasNext()){String key=keys.next();result.put(key,toJavaValue(object.get(key)));}
            return result;
        }
        if(value instanceof org.json.JSONArray){
            org.json.JSONArray array=(org.json.JSONArray)value;java.util.List<Object> result=new java.util.ArrayList<>();
            for(int i=0;i<array.length();i++)result.add(toJavaValue(array.get(i)));
            return result;
        }
        return value;
    }
    private void write(String plugin,JSONObject data)throws IOException{
        byte[] bytes=data.toString().getBytes(StandardCharsets.UTF_8);
        if(bytes.length>MAX_BYTES)throw new IOException("Plugin storage quota exceeded");
        if(Files.isSymbolicLink(root.toPath())||(!root.exists()&&!root.mkdirs()&&!root.isDirectory())||!root.isDirectory())
            throw new IOException("Private plugin storage unavailable");
        if(!root.setReadable(false,false)||!root.setWritable(false,false)||!root.setExecutable(false,false)
                ||!root.setReadable(true,true)||!root.setWritable(true,true)||!root.setExecutable(true,true))
            throw new IOException("Cannot restrict private plugin storage directory");
        File target=file(plugin),tmp=new File(root,plugin+".tmp");
        try{
            // Remove only the directory entry; CREATE_NEW + NOFOLLOW_LINKS below
            // prevents a replacement symlink from being followed during file creation.
            Files.deleteIfExists(tmp.toPath());
            try(FileChannel channel=FileChannel.open(tmp.toPath(),
                    StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS)){
                ByteBuffer buffer=ByteBuffer.wrap(bytes);
                while(buffer.hasRemaining())channel.write(buffer);
                channel.force(true);
            }
            if(!tmp.setReadable(false,false)||!tmp.setWritable(false,false)
                    ||!tmp.setReadable(true,true)||!tmp.setWritable(true,true))
                throw new IOException("Cannot restrict temporary plugin data");
            try{
                Files.move(tmp.toPath(),target.toPath(),
                        StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            }catch(java.nio.file.AtomicMoveNotSupportedException e){
                throw new IOException("Atomic plugin storage replacement is unavailable",e);
            }
            if(!target.setReadable(false,false)||!target.setWritable(false,false)
                    ||!target.setReadable(true,true)||!target.setWritable(true,true))
                throw new IOException("Cannot restrict plugin data");
        }finally{Files.deleteIfExists(tmp.toPath());}
    }
    private File file(String plugin)throws IOException{
        if(plugin==null||!plugin.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*"))throw new IOException("Invalid plugin identity");
        File f=new File(root,plugin+".json");
        if(!f.getCanonicalFile().getParentFile().equals(root.getCanonicalFile()))throw new IOException("Storage path escaped");
        return f;
    }
}
