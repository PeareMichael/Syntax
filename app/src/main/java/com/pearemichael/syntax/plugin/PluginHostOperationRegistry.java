package com.pearemichael.syntax.plugin;

import android.content.Context;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Production handler registry. UI and health data are supplied only by host-owned adapters. */
public final class PluginHostOperationRegistry {
    public interface PanelPresenter {
        String present(String pluginId,String title,String body,String severity)throws Exception;
        default String present(String pluginId,String title,String body,String severity,
                PluginHostOperationBroker.Cancellation cancellation)throws Exception {
            cancellation.throwIfCancelled();
            String panelId=present(pluginId,title,body,severity);
            cancellation.throwIfCancelled();
            return panelId;
        }
    }
    public interface HealthSummaryProvider {
        Map<String,Object> readSummary(String pluginId)throws Exception;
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
        out.put("ui.panel.present",(id,p,c)->{c.throwIfCancelled();String panelId=panels.present(id,(String)p.get("title"),(String)p.get("body"),(String)p.get("severity"),c);c.throwIfCancelled();
            if(panelId==null||!panelId.matches("[A-Za-z0-9._-]{1,64}"))throw new IOException("Panel presenter did not return a valid panel ID");
            Map<String,Object> result=new LinkedHashMap<>();result.put("panelId",panelId);result.put("presentation","accepted");return result;});
        out.put("health.summary.read",(id,p,c)->{
            c.throwIfCancelled();Map<String,Object> summary=health.readSummary(id);c.throwIfCancelled();
            if(summary==null)throw new IOException("Health summary unavailable");
            return new LinkedHashMap<>(summary);
        });
        return Collections.unmodifiableMap(out);
    }
}
