package com.pearemichael.syntax.plugin;

import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;

/** Concrete host-service adapter. UI and health remain supplied by trusted browser-owned code. */
public final class DefaultPluginHostServices implements PluginHostServices {
    public interface PanelPresenter {
        String present(String pluginId,String title,String body,String severity);
    }
    public interface HealthSummaryProvider {
        JSONObject readPrivacyFilteredSummary(String pluginId) throws JSONException;
    }
    private final PanelPresenter panels;
    private final HealthSummaryProvider health;
    private final PluginPrivateStorageStore storage;
    public DefaultPluginHostServices(PanelPresenter panels,HealthSummaryProvider health,
            PluginPrivateStorageStore storage) {
        if(panels==null || health==null || storage==null) throw new IllegalArgumentException("Host services required");
        this.panels=panels; this.health=health; this.storage=storage;
    }
    @Override public JSONObject presentPanel(String pluginId,JSONObject params)throws JSONException {
        String panelId=panels.present(pluginId,params.getString("title"),params.getString("body"),params.getString("severity"));
        if(panelId==null || !panelId.matches("[A-Za-z0-9._-]{1,64}")) throw new JSONException("Host panel rejected");
        return new JSONObject().put("panelId",panelId).put("presentation","accepted");
    }
    @Override public JSONObject readHealthSummary(String pluginId)throws JSONException {
        return health.readPrivacyFilteredSummary(pluginId);
    }
    @Override public JSONObject storageGet(String pluginId,String key)throws JSONException {
        try{return storage.get(pluginId,key);}catch(IOException|IllegalArgumentException e){throw new JSONException("Storage unavailable");}
    }
    @Override public JSONObject storagePut(String pluginId,String key,Object value)throws JSONException {
        try{return storage.put(pluginId,key,value);}
        catch(PluginPrivateStorageStore.StorageQuotaExceededException quota){throw new StorageQuotaExceededException();}
        catch(IOException|IllegalArgumentException e){throw new JSONException("Storage unavailable");}
    }
    @Override public JSONObject storageDelete(String pluginId,String key)throws JSONException {
        try{return storage.delete(pluginId,key);}catch(IOException|IllegalArgumentException e){throw new JSONException("Storage unavailable");}
    }
}
