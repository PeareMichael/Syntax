package com.pearemichael.syntax.plugin;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** App-owned bounded handlers. Plugins cannot choose host objects, storage namespaces or providers. */
public final class PluginHostHandlerRegistry {
    public interface PanelPresenter { void present(String pluginId,String title,String body,String severity); }
    public interface HealthSummaryProvider { Map<String,Object> readApprovedSummary(String pluginId) throws Exception; }
    public static final int MAX_VALUE_BYTES=4096,MAX_PLUGIN_STORAGE_BYTES=256*1024,MAX_PLUGIN_STORAGE_KEYS=128;
    private static final String PREFIX="syntax_plugin_private_v1_";
    private static final Map<String,Object> LOCKS=new HashMap<>();
    private final Context app; private final PanelPresenter panels; private final HealthSummaryProvider health;
    public PluginHostHandlerRegistry(Context context,PanelPresenter panels,HealthSummaryProvider health) {
        if(context==null||panels==null||health==null)throw new IllegalArgumentException("Host services required");
        app=context.getApplicationContext();this.panels=panels;this.health=health;
    }
    public Map<String,PluginHostOperationBroker.OperationHandler> createHandlers() {
        Map<String,PluginHostOperationBroker.OperationHandler> h=new LinkedHashMap<>();
        h.put("storage.get",(id,p,c)->storageGet(id,(String)p.get("key"),c));
        h.put("storage.put",(id,p,c)->storagePut(id,(String)p.get("key"),p.get("value"),c));
        h.put("storage.delete",(id,p,c)->storageDelete(id,(String)p.get("key"),c));
        h.put("ui.panel.present",(id,p,c)->{c.throwIfCancelled();panels.present(id,(String)p.get("title"),(String)p.get("body"),(String)p.get("severity"));c.throwIfCancelled();return Collections.<String,Object>singletonMap("presented",true);});
        h.put("health.summary.read",(id,p,c)->{c.throwIfCancelled();Map<String,Object> v=health.readApprovedSummary(id);c.throwIfCancelled();if(v==null||!v.keySet().equals(Collections.singleton("summary"))||!(v.get("summary") instanceof String)||((String)v.get("summary")).length()>2048)throw new IllegalStateException("Invalid health projection");return Collections.<String,Object>singletonMap("summary",v.get("summary"));});
        return Collections.unmodifiableMap(h);
    }
    private Map<String,Object> storageGet(String id,String key,PluginHostOperationBroker.Cancellation c) throws Exception {
        c.throwIfCancelled();String v=prefs(id).getString(key,null);Map<String,Object> out=new LinkedHashMap<>();out.put("found",v!=null);if(v!=null)out.put("value",fromJson(new JSONTokener(v).nextValue()));c.throwIfCancelled();return Collections.unmodifiableMap(out);
    }
    private Map<String,Object> storagePut(String id,String key,Object value,PluginHostOperationBroker.Cancellation c) {
        c.throwIfCancelled();String encoded=toJson(value);if(encoded.getBytes(StandardCharsets.UTF_8).length>MAX_VALUE_BYTES)throw new IllegalArgumentException("Value quota");
        synchronized(lock(id)){SharedPreferences p=prefs(id);Map<String,String> all=snapshot(p);all.put(key,encoded);if(all.size()>MAX_PLUGIN_STORAGE_KEYS||totalBytes(all)>MAX_PLUGIN_STORAGE_BYTES)throw new IllegalStateException("Plugin storage quota exceeded");c.throwIfCancelled();if(!p.edit().putString(key,encoded).commit())throw new IllegalStateException("Storage commit failed");}
        return Collections.<String,Object>singletonMap("stored",true);
    }
    private Map<String,Object> storageDelete(String id,String key,PluginHostOperationBroker.Cancellation c) {
        c.throwIfCancelled();boolean deleted;synchronized(lock(id)){SharedPreferences p=prefs(id);deleted=p.contains(key)&&p.edit().remove(key).commit();}c.throwIfCancelled();return Collections.<String,Object>singletonMap("deleted",deleted);
    }
    private SharedPreferences prefs(String id){if(id==null||!id.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*"))throw new IllegalArgumentException("Invalid plugin ID");return app.getSharedPreferences(PREFIX+id,Context.MODE_PRIVATE);}
    private static Object lock(String id){synchronized(LOCKS){return LOCKS.computeIfAbsent(id,k->new Object());}}
    private static Map<String,String> snapshot(SharedPreferences p){Map<String,String> m=new HashMap<>();for(Map.Entry<String,?> e:p.getAll().entrySet())if(e.getValue() instanceof String)m.put(e.getKey(),(String)e.getValue());return m;}
    private static int totalBytes(Map<String,String> m){int n=0;for(Map.Entry<String,String> e:m.entrySet())n+=e.getKey().getBytes(StandardCharsets.UTF_8).length+e.getValue().getBytes(StandardCharsets.UTF_8).length;return n;}
    private static String toJson(Object v){try{return new JSONObject(Collections.singletonMap("v",v)).get("v").toString();}catch(JSONException e){throw new IllegalArgumentException("Invalid JSON");}}
    private static Object fromJson(Object v)throws JSONException{if(v==JSONObject.NULL)return null;if(v instanceof JSONObject){Map<String,Object> m=new LinkedHashMap<>();JSONObject o=(JSONObject)v;Iterator<String> i=o.keys();while(i.hasNext()){String k=i.next();m.put(k,fromJson(o.get(k)));}return Collections.unmodifiableMap(m);}if(v instanceof JSONArray){JSONArray a=(JSONArray)v;java.util.List<Object> l=new java.util.ArrayList<>();for(int i=0;i<a.length();i++)l.add(fromJson(a.get(i)));return Collections.unmodifiableList(l);}if(v instanceof Number){double d=((Number)v).doubleValue();if(!Double.isFinite(d))throw new JSONException("Non-finite");return v;}if(v instanceof String||v instanceof Boolean)return v;throw new JSONException("Unsupported JSON");}
}
