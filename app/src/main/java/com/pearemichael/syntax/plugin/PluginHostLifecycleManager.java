package com.pearemichael.syntax.plugin;

import java.io.IOException;

/** Host-owned lifecycle coordinator; activation requires a real host package verifier. */
public final class PluginHostLifecycleManager {
    private final PluginRepository plugins;
    private final PluginLifecycle metadata;
    private final PluginPermissionManager permissions;
    private final PluginArtifactVerifier verifier;
    private final PluginRuntimeManager runtimes;
    public PluginHostLifecycleManager(PluginRepository plugins,PluginLifecycle metadata,
            PluginPermissionManager permissions,PluginArtifactVerifier verifier,PluginRuntimeManager runtimes){
        if(plugins==null||metadata==null||permissions==null||verifier==null||runtimes==null)
            throw new IllegalArgumentException("Lifecycle dependencies required");
        this.plugins=plugins;this.metadata=metadata;this.permissions=permissions;this.verifier=verifier;this.runtimes=runtimes;
    }
    public synchronized boolean enableAndStart(String id)throws Exception{
        if(runtimes.activePluginId()!=null)return false;
        PluginRecord current=plugins.get(id);
        if(current==null||current.state!=PluginRecord.State.INSTALLED_DISABLED)return false;
        VerifiedPluginArtifact artifact=verifier.verifyForActivation(id);
        if(artifact==null||!id.equals(artifact.pluginId)||!current.version.equals(artifact.version))
            throw new SecurityException("Package verifier returned a mismatched artifact");
        if(!metadata.enable(id))return false;
        try{runtimes.start(artifact);return true;}
        catch(Exception failure){metadata.disable(id);throw failure;}
    }
    public synchronized boolean disable(String id)throws IOException{
        runtimes.stop(id,"user_disabled");return metadata.disable(id);
    }
    public synchronized boolean revoke(String id,String capability)throws IOException{
        boolean removed=permissions.revoke(id,capability);
        if(removed)runtimes.permissionChanged(id,capability,false);
        return removed;
    }
    public synchronized void recordExplicitDecision(String id,String capability,boolean granted)throws IOException{
        permissions.recordExplicitDecision(id,capability,granted);
        runtimes.permissionChanged(id,capability,granted);
    }
    public synchronized boolean prepareUpdate(String id,String targetVersion)throws IOException{
        boolean stopped=runtimes.prepareUpdate(id,targetVersion);
        if(stopped)metadata.disable(id);
        return stopped;
    }
    public synchronized boolean removeRecord(String id)throws IOException{
        runtimes.stop(id,"uninstall");return metadata.removeRecord(id);
    }
    public synchronized void hostStateChanged(String state){runtimes.hostStateChanged(state);}
    public synchronized void shutdown(){runtimes.shutdown();}
}
