package com.pearemichael.syntax.plugin;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** App-private per-plugin JSON storage, with an authenticated plugin namespace and atomic writes. */
public final class PluginPrivateStorageStore {
    public static final class StorageQuotaExceededException extends IOException {
        public StorageQuotaExceededException(String message){super(message);}
    }
    public static final int MAX_VALUE_BYTES=16*1024;
    public static final int MAX_PLUGIN_BYTES=256*1024;
    public static final int MAX_KEYS=512;
    private static final Object LOCK=new Object();
    private final File privateDirectory;
    public PluginPrivateStorageStore(File privateDirectory){
        if(privateDirectory==null)throw new IllegalArgumentException("private directory required");
        this.privateDirectory=privateDirectory;
    }
    public JSONObject get(String pluginId,String key)throws IOException,JSONException{
        validateIdentity(pluginId,key);
        synchronized(LOCK){JSONObject values=read(pluginId);if(!values.has(key))return new JSONObject().put("found",false);
            return new JSONObject().put("found",true).put("value",values.get(key));}
    }
    public JSONObject put(String pluginId,String key,Object value)throws IOException,JSONException{
        validateIdentity(pluginId,key);
        if(value==null)throw new IllegalArgumentException("Java null is not a JSON value; use JSONObject.NULL");
        validateValue(value,0);
        if(value.toString().getBytes(StandardCharsets.UTF_8).length>MAX_VALUE_BYTES)throw new IllegalArgumentException("Plugin value exceeds 16 KiB");
        synchronized(LOCK){
            JSONObject values=read(pluginId);
            if(!values.has(key)&&values.length()>=MAX_KEYS)throw new StorageQuotaExceededException("Plugin key quota exceeded");
            values.put(key,value);
            byte[] encoded=values.toString().getBytes(StandardCharsets.UTF_8);
            if(encoded.length>MAX_PLUGIN_BYTES)throw new StorageQuotaExceededException("Plugin storage quota exceeded");
            write(pluginId,encoded);return new JSONObject().put("stored",true);
        }
    }
    public JSONObject delete(String pluginId,String key)throws IOException,JSONException{
        validateIdentity(pluginId,key);
        synchronized(LOCK){
            JSONObject values=read(pluginId);boolean deleted=values.has(key);
            if(deleted){values.remove(key);if(values.length()==0)Files.deleteIfExists(file(pluginId).toPath());
                else write(pluginId,values.toString().getBytes(StandardCharsets.UTF_8));}
            return new JSONObject().put("deleted",deleted);
        }
    }
    private JSONObject read(String pluginId)throws IOException{
        File f=file(pluginId);if(!f.exists())return new JSONObject();
        if(f.length()>MAX_PLUGIN_BYTES)throw new IOException("Plugin storage exceeds quota");
        try{
            JSONObject data=new JSONObject(new String(Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8));
            if(data.length()>MAX_KEYS)throw new IOException("Plugin storage key limit exceeded");
            for(java.util.Iterator<String> it=data.keys();it.hasNext();){
                String key=it.next();if(!validKey(key))throw new IOException("Invalid plugin storage key");
                Object value=data.get(key);validateValue(value,0);
                if(value.toString().getBytes(StandardCharsets.UTF_8).length>MAX_VALUE_BYTES)throw new IOException("Plugin value exceeds quota");
            }
            return data;
        }catch(JSONException invalid){throw new IOException("Plugin storage data is invalid",invalid);}
    }
    private void write(String pluginId,byte[] bytes)throws IOException{
        File target=file(pluginId),parent=target.getParentFile();
        if(parent==null||(!parent.exists()&&!parent.mkdirs()&&!parent.isDirectory()))throw new IOException("Cannot create plugin storage directory");
        File temp=new File(parent,target.getName()+".tmp");
        try{
            Files.write(temp.toPath(),bytes);
            try{Files.move(temp.toPath(),target.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException unsupported){Files.move(temp.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temp.toPath());}
    }
    private File file(String pluginId){
        try{
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(pluginId.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex=new StringBuilder();for(byte b:digest)hex.append(String.format(java.util.Locale.ROOT,"%02x",b&0xff));
            return new File(new File(privateDirectory,"syntax_plugin_data"),hex+".json");
        }catch(NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
    }
    private static void validateIdentity(String pluginId,String key){
        if(pluginId==null||!pluginId.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*")||!validKey(key))
            throw new IllegalArgumentException("Invalid plugin storage identity");
    }
    private static boolean validKey(String key){return key!=null&&key.matches("[a-z0-9][a-z0-9._-]{0,127}");}
    private static void validateValue(Object value,int depth)throws IOException{
        if(depth>16)throw new IOException("Plugin value nesting exceeds 16 levels");
        if(value==JSONObject.NULL||value instanceof Boolean)return;
        if(value instanceof String){if(((String)value).getBytes(StandardCharsets.UTF_8).length>MAX_VALUE_BYTES)throw new IOException("Plugin string exceeds quota");return;}
        if(value instanceof Number){double d=((Number)value).doubleValue();if(Double.isNaN(d)||Double.isInfinite(d))throw new IOException("Non-finite plugin number");return;}
        if(value instanceof JSONObject){
            JSONObject object=(JSONObject)value;if(object.length()>256)throw new IOException("Too many object members");
            try{for(java.util.Iterator<String> it=object.keys();it.hasNext();)validateValue(object.get(it.next()),depth+1);}
            catch(JSONException e){throw new IOException("Invalid plugin object",e);}return;
        }
        if(value instanceof JSONArray){
            JSONArray array=(JSONArray)value;if(array.length()>256)throw new IOException("Too many array items");
            try{for(int i=0;i<array.length();i++)validateValue(array.get(i),depth+1);}
            catch(JSONException e){throw new IOException("Invalid plugin array",e);}return;
        }
        throw new IOException("Unsupported plugin JSON value");
    }
}
