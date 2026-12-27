package com.pearemichael.syntax.plugin;

import android.content.Context;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Production handler registry. UI and health data are supplied only by host-owned adapters. */
public final class PluginHostOperationRegistry {
    public interface PanelPresenter {
        boolean present(String pluginId,String title,String body,String severity)throws Exception;
    }
    public interface HealthSummaryProvider {
        Map<String,Integer> readSummary(String pluginId)throws Exception;
    }
    private final PluginPrivateStorage storage;
    private final PanelPresenter panels;
    private final HealthSummaryProvider health;
    public PluginHostOperationRegistry(Context context,PanelPresenter panels,HealthSummaryProvider health){
        if(context==null||panels==null||health==null)throw new IllegalArgumentException("Host adapters required");
        storage=new PluginPrivateStorage(context);this.panels=panels;this.health=health;
    }
    public Map<String,PluginHostOperationBroker.OperationHandler> createHandlers(){
        Map<String,PluginHostOperationBroker.OperationHandler> out=new LinkedHashMap<>();
        out.put("storage.get",(id,p,c)->{c.throwIfCancelled();Map<String,Object> r=storage.get(id,(String)p.get("key"));c.throwIfCancelled();return r;});
        out.put("storage.put",(id,p,c)->{c.throwIfCancelled();Map<String,Object> r=storage.put(id,(String)p.get("key"),p.get("value"));c.throwIfCancelled();return r;});
        out.put("storage.delete",(id,p,c)->{c.throwIfCancelled();Map<String,Object> r=storage.delete(id,(String)p.get("key"));c.throwIfCancelled();return r;});
        out.put("ui.panel.present",(id,p,c)->{c.throwIfCancelled();boolean shown=panels.present(id,(String)p.get("title"),(String)p.get("body"),(String)p.get("severity"));c.throwIfCancelled();return Collections.<String,Object>singletonMap("presented",shown);});
        out.put("health.summary.read",(id,p,c)->{
            c.throwIfCancelled();Map<String,Integer> summary=health.readSummary(id);c.throwIfCancelled();
            Map<String,Object> result=new LinkedHashMap<>();result.put("available",summary!=null);
            if(summary==null){result.put("summary",null);return result;}
            if(!summary.keySet().equals(new java.util.HashSet<>(java.util.Arrays.asList("steps","sleepMinutes","activeMinutes"))))
                throw new IOException("Health adapter returned unsupported fields");
            for(Integer value:summary.values())if(value==null||value<0)throw new IOException("Health summary invalid");
            result.put("summary",new LinkedHashMap<>(summary));return result;
        });
        return Collections.unmodifiableMap(out);
    }
}
