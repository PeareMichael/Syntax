package com.pearemichael.syntax.plugin;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;

/** Serializes activation to one plugin at a time and binds its runtime to one broker session. */
public final class PluginRuntimeManager {
    private static final String HOST_API_VERSION="1.0.0";
    private static final class Active {
        final String pluginId,session; final PluginRuntime runtime;
        Active(String id,String token,PluginRuntime runtime){pluginId=id;session=token;this.runtime=runtime;}
    }
    private final PluginRepository plugins;
    private final PluginPermissionManager permissions;
    private final PluginHostBroker broker;
    private final PluginRuntimeEngine engine;
    private Active active;
    public PluginRuntimeManager(PluginRepository plugins,PluginPermissionManager permissions,
            PluginHostBroker broker,PluginRuntimeEngine engine){
        if(plugins==null||permissions==null||broker==null||engine==null)throw new IllegalArgumentException("Runtime dependencies required");
        this.plugins=plugins;this.permissions=permissions;this.broker=broker;this.engine=engine;
    }
    public synchronized boolean isRunning(String id){return active!=null&&active.pluginId.equals(id);}
    public synchronized String activePluginId(){return active==null?null:active.pluginId;}
    public synchronized void start(VerifiedPluginArtifact artifact)throws Exception{
        if(artifact==null)throw new IllegalArgumentException("verified artifact required");
        if(active!=null)throw new IllegalStateException("Only one plugin runtime may be active");
        PluginRecord plugin=plugins.get(artifact.pluginId);
        if(plugin==null||plugin.state!=PluginRecord.State.ENABLED||!plugin.version.equals(artifact.version)
                ||!plugin.version.matches("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)"))
            throw new SecurityException("Artifact does not match enabled plugin metadata");
        String session=broker.openSession(plugin.id);PluginRuntime runtime=null;
        try{
            runtime=engine.start(artifact,raw->broker.handle(session,raw));
            String startEvent=buildStartEvent(plugin,session);
            active=new Active(plugin.id,session,runtime);
            broker.activateSession(session);
            runtime.sendHostEvent(startEvent);
        }catch(Exception failure){
            if(runtime!=null)try{runtime.close();}catch(RuntimeException ignored){}
            broker.closeSession(session);active=null;throw failure;
        }
    }
    public synchronized boolean stop(String id,String reason){
        if(active==null||!active.pluginId.equals(id))return false;
        if(!java.util.Arrays.asList("user_disabled","permission_revoked","host_shutdown","update","uninstall","runtime_failure","resource_limit").contains(reason))
            throw new IllegalArgumentException("Unsupported lifecycle stop reason");
        Active current=active;active=null;
        try{current.runtime.sendHostEvent(event("lifecycle.stop",new JSONObject().put("reason",reason)));}
        catch(JSONException|RuntimeException ignored){}
        broker.closeSession(current.session);
        try{current.runtime.close();}catch(RuntimeException ignored){}
        return true;
    }
    public synchronized boolean prepareUpdate(String id,String targetVersion){
        if(active==null||!active.pluginId.equals(id))return false;
        if(targetVersion==null||!targetVersion.matches("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)"))
            throw new IllegalArgumentException("Invalid update target version");
        Active current=active;active=null;
        try{current.runtime.sendHostEvent(event("lifecycle.update_pending",new JSONObject().put("targetVersion",targetVersion)));}
        catch(JSONException|RuntimeException ignored){}
        broker.closeSession(current.session);try{current.runtime.close();}catch(RuntimeException ignored){}
        return true;
    }
    public synchronized void hostStateChanged(String state){
        if(active==null)return;
        if(!java.util.Arrays.asList("ready","degraded","offline","recovering").contains(state))
            throw new IllegalArgumentException("Invalid host state");
        try{active.runtime.sendHostEvent(event("lifecycle.host_state_changed",new JSONObject().put("state",state)));}
        catch(JSONException|RuntimeException ignored){}
        if("offline".equals(state)||"recovering".equals(state)){
            Active current=active;active=null;broker.closeSession(current.session);
            try{current.runtime.close();}catch(RuntimeException ignored){}
        }
    }
    public synchronized void shutdown(){
        if(active!=null)stop(active.pluginId,"host_shutdown");
    }
    public synchronized void permissionChanged(String id,String capability,boolean granted){
        if(active==null||!active.pluginId.equals(id))return;
        try{
            JSONObject params=new JSONObject().put("capabilityId",capability).put("version",1).put("granted",granted);
            active.runtime.sendHostEvent(event("lifecycle.permission_changed",params));
        }catch(JSONException|RuntimeException ignored){}
    }
    private String buildStartEvent(PluginRecord plugin,String session)throws IOException,JSONException{
        JSONArray granted=new JSONArray();
        for(PluginPermissionStore.Decision d:permissions.decisionsFor(plugin.id))
            if(d.granted&&plugin.declaredCapabilities.contains(d.capability))
                granted.put(new JSONObject().put("id",d.capability).put("version",1));
        JSONObject params=new JSONObject().put("hostApiVersion",HOST_API_VERSION)
            .put("pluginVersion",plugin.version).put("grantedCapabilities",granted).put("sessionContext",session);
        return event("lifecycle.start",params);
    }
    private static String event(String name,JSONObject params)throws JSONException{
        return new JSONObject().put("protocol",PluginHostBroker.PROTOCOL).put("type","event")
            .put("event",name).put("params",params).toString();
    }
}
