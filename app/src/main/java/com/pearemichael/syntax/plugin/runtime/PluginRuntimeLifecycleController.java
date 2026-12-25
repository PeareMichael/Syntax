package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginLifecycle;
import com.pearemichael.syntax.plugin.PluginPermissionManager;
import com.pearemichael.syntax.plugin.PluginRecord;
import com.pearemichael.syntax.plugin.PluginRepository;
import java.io.IOException;

/** Coordinates PMS metadata transitions, persisted grants and the executable plugin runtime. */
public final class PluginRuntimeLifecycleController {
    private final PluginRepository plugins;
    private final PluginLifecycle metadata;
    private final PluginPermissionManager permissions;
    private final PluginRuntimeManager runtimes;
    public PluginRuntimeLifecycleController(PluginRepository plugins,PluginLifecycle metadata,
            PluginPermissionManager permissions,PluginRuntimeManager runtimes){
        if(plugins==null||metadata==null||permissions==null||runtimes==null)
            throw new IllegalArgumentException("Lifecycle dependencies required");
        this.plugins=plugins;this.metadata=metadata;this.permissions=permissions;this.runtimes=runtimes;
    }
    public synchronized boolean enableAndStart(String id)throws Exception{
        String active=runtimes.activePluginId();
        if(active!=null)return active.equals(id);
        PluginRecord current=plugins.get(id);
        if(current==null||current.state==PluginRecord.State.INSTALL_PENDING)return false;
        if(current.state==PluginRecord.State.INSTALLED_DISABLED){if(!metadata.enable(id))return false;}
        else if(current.state!=PluginRecord.State.ENABLED)return false;
        try{runtimes.start(id);return true;}
        catch(Exception failure){metadata.disable(id);throw failure;}
    }
    public synchronized boolean disable(String id)throws IOException{
        if(id==null)return false;
        if(id.equals(runtimes.activePluginId()))runtimes.stop("user_disabled");
        return metadata.disable(id);
    }
    public synchronized boolean revoke(String id,String capability)throws IOException{
        boolean removed=permissions.revoke(id,capability);
        if(removed)runtimes.onPermissionRevoked(id,capability);
        return removed;
    }
    public synchronized boolean removeRecord(String id)throws IOException{
        if(id==null)return false;
        if(id.equals(runtimes.activePluginId()))runtimes.stop("uninstall");
        return metadata.removeRecord(id);
    }
    public synchronized void updatePending(String id)throws IOException{
        if(id!=null&&id.equals(runtimes.activePluginId()))runtimes.onUpdatePending(id);
        if(id!=null)metadata.disable(id);
    }
    public synchronized void hostShutdown(){runtimes.onHostShutdown();}
    public synchronized boolean hasActiveRuntime(){return runtimes.hasActiveRuntime();}
    public synchronized String activePluginId(){return runtimes.activePluginId();}
}
