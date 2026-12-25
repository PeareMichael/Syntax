package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginPermissionManager;
import com.pearemichael.syntax.plugin.PluginRecord;
import com.pearemichael.syntax.plugin.PluginRepository;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Native, deny-by-default SYNTAX protocol broker. Session handles are unforgeable in-process references. */
public final class PluginHostBroker {
    public static final String PROTOCOL = "syntax.plugin/1";
    private static final int MAX_MESSAGE_BYTES = 32 * 1024;
    private static final int MAX_REQUESTS_PER_SESSION = 4096;
    public interface PanelPresenter { String present(String pluginId, String title, String body, String severity) throws Exception; }
    public interface HealthSummaryProvider { JSONObject read(String pluginId) throws Exception; }
    public interface PrivateStorage {
        JSONObject get(String pluginId, String key) throws Exception;
        JSONObject put(String pluginId, String key, Object value) throws Exception;
        JSONObject delete(String pluginId, String key) throws Exception;
    }
    public static final class Session {
        private final PluginHostBroker owner;
        private final String pluginId;
        private final String context;
        private final Set<String> requestIds = new HashSet<>();
        private boolean active = false;
        private boolean closed = false;
        private Session(PluginHostBroker owner, String pluginId) {
            this.owner=owner;this.pluginId=pluginId;this.context=UUID.randomUUID().toString();
        }
        public String pluginId(){return pluginId;}
        public String context(){return context;}
        public synchronized boolean isActive(){return active&&!closed;}
    }
    private final PluginRepository plugins;
    private final PluginPermissionManager permissions;
    private final PanelPresenter panels;
    private final HealthSummaryProvider health;
    private final PrivateStorage storage;

    public PluginHostBroker(PluginRepository plugins,PluginPermissionManager permissions,
            PanelPresenter panels,HealthSummaryProvider health,PrivateStorage storage){
        if(plugins==null||permissions==null||panels==null||health==null||storage==null)
            throw new IllegalArgumentException("Broker dependencies are required");
        this.plugins=plugins;this.permissions=permissions;this.panels=panels;this.health=health;this.storage=storage;
    }
    public Session openSession(String pluginId)throws IOException{
        PluginRecord plugin=plugins.get(pluginId);
        if(plugin==null||plugin.state!=PluginRecord.State.ENABLED)throw new SecurityException("Plugin is not enabled");
        return new Session(this,pluginId);
    }
    public void activateSession(Session session)throws IOException{
        if(session==null||session.owner!=this)throw new SecurityException("Foreign session");
        synchronized(session){
            if(session.closed||session.active)throw new IllegalStateException("Session cannot be activated");
            PluginRecord current=plugins.get(session.pluginId);
            if(current==null||current.state!=PluginRecord.State.ENABLED)throw new SecurityException("Plugin is not enabled");
            session.active=true;
        }
    }
    public JSONArray grantedCapabilities(String pluginId)throws IOException,JSONException{
        PluginRecord plugin=plugins.get(pluginId);JSONArray grants=new JSONArray();
        if(plugin==null||plugin.state!=PluginRecord.State.ENABLED)return grants;
        for(String capability:plugin.declaredCapabilities){
            if(isV1Capability(capability)&&permissions.isGranted(pluginId,capability))
                grants.put(new JSONObject().put("id",capability).put("version",1));
        }
        return grants;
    }
    public JSONObject dispatch(Session session,JSONObject request){
        String id="r-000000";
        try{
            if(session==null||session.owner!=this)throw new SecurityException("Foreign session");
            synchronized(session){
                if(!session.active||session.closed)throw new ClosedSessionException();
                if(request==null||request.toString().getBytes(StandardCharsets.UTF_8).length>MAX_MESSAGE_BYTES)
                    throw new IllegalArgumentException("Message exceeds protocol limit");
                request=StrictJsonParser.parseObject(request.toString(),MAX_MESSAGE_BYTES);
                requireKeys(request,"protocol","type","id","method","params");
                if(!PROTOCOL.equals(request.getString("protocol"))||!"request".equals(request.getString("type")))
                    throw new IllegalArgumentException("Unsupported protocol envelope");
                id=request.getString("id");
                if(!id.matches("r-[0-9]{6}"))throw new IllegalArgumentException("Invalid request ID");
                if(session.requestIds.size()>=MAX_REQUESTS_PER_SESSION)throw new IllegalStateException("Session request limit reached");
                if(!session.requestIds.add(id))throw new IllegalArgumentException("Duplicate request ID");
            }
            String method=request.getString("method");JSONObject params=request.getJSONObject("params");
            PluginRecord plugin=plugins.get(session.pluginId);
            if(plugin==null||plugin.state!=PluginRecord.State.ENABLED)throw new SecurityException("Plugin disabled");
            String capability=capabilityFor(method);
            if(!plugin.declaredCapabilities.contains(capability)||!permissions.isGranted(session.pluginId,capability))
                throw new SecurityException("Capability denied");
            if(!session.isActive())throw new ClosedSessionException();
            JSONObject result=invoke(session.pluginId,method,params);
            validateResult(method,result);
            if(result.toString().getBytes(StandardCharsets.UTF_8).length>MAX_MESSAGE_BYTES)
                throw new IllegalArgumentException("Host result exceeds protocol limit");
            return success(id,result);
        }catch(ClosedSessionException closed){return failure(id,"SESSION_CLOSED","The plugin session is closed.");}
        catch(SecurityException denied){return failure(id,"PERMISSION_DENIED","The requested capability is not available.");}
        catch(UnsupportedOperationException unknown){return failure(id,"UNKNOWN_METHOD","The method is not supported.");}
        catch(IllegalArgumentException invalid){return failure(id,"INVALID_PARAMS","The request is invalid.");}
        catch(Exception failure){return failure(id,"INTERNAL_ERROR","The host operation could not be completed.");}
    }
    private JSONObject invoke(String pluginId,String method,JSONObject p)throws Exception{
        if("ui.panel.present".equals(method)){
            requireKeys(p,"title","body","severity","actions");
            String title=bounded(p.getString("title"),1,80),body=bounded(p.getString("body"),0,8192),severity=p.getString("severity");
            if(!("info".equals(severity)||"success".equals(severity)||"warning".equals(severity)||"error".equals(severity))
                    ||!(p.opt("actions") instanceof JSONArray)||p.getJSONArray("actions").length()!=0)throw new IllegalArgumentException("Invalid panel");
            String panelId=panels.present(pluginId,title,body,severity);
            if(panelId==null||!panelId.matches("[A-Za-z0-9._-]{1,64}"))throw new IllegalStateException("Invalid panel ID");
            return new JSONObject().put("panelId",panelId).put("presentation","accepted");
        }
        if("health.summary.read".equals(method)){requireKeys(p);JSONObject value=health.read(pluginId);validateHealth(value);return value;}
        if("storage.get".equals(method)||"storage.delete".equals(method)){
            requireKeys(p,"key");String key=storageKey(p.getString("key"));
            return "storage.get".equals(method)?storage.get(pluginId,key):storage.delete(pluginId,key);
        }
        if("storage.put".equals(method)){
            requireKeys(p,"key","value");
            Object value=p.get("value");
            if(value.toString().getBytes(StandardCharsets.UTF_8).length>16*1024)throw new IllegalArgumentException("Storage value exceeds 16 KiB");
            return storage.put(pluginId,storageKey(p.getString("key")),value);
        }
        throw new UnsupportedOperationException("Unknown method");
    }
    public void closeSession(Session session){if(session==null||session.owner!=this)return;synchronized(session){session.active=false;session.closed=true;}}
    private static String capabilityFor(String method){
        if("ui.panel.present".equals(method))return "ui.panel.present";
        if("health.summary.read".equals(method))return "health.summary.read";
        if("storage.get".equals(method)||"storage.put".equals(method)||"storage.delete".equals(method))return "storage.private";
        throw new UnsupportedOperationException("Unknown method");
    }
    private static boolean isV1Capability(String id){return "ui.panel.present".equals(id)||"health.summary.read".equals(id)||"storage.private".equals(id);}
    private static String storageKey(String key){if(key==null||!key.matches("[a-z0-9][a-z0-9._-]{0,127}"))throw new IllegalArgumentException("Invalid key");return key;}
    private static String bounded(String s,int min,int max){if(s==null||s.length()<min||s.length()>max)throw new IllegalArgumentException("Invalid text");return s;}
    private static void requireKeys(JSONObject o,String...keys){if(o==null||o.length()!=keys.length)throw new IllegalArgumentException("Unexpected fields");for(String k:keys)if(!o.has(k))throw new IllegalArgumentException("Missing field");}
    private static void validateResult(String method,JSONObject result)throws JSONException{
        if(result==null)throw new IllegalArgumentException("Host returned no result");
        StrictJsonParser.parseObject(result.toString(),MAX_MESSAGE_BYTES);
        if("ui.panel.present".equals(method)){
            requireKeys(result,"panelId","presentation");
            if(!result.getString("panelId").matches("[A-Za-z0-9._-]{1,64}")||!"accepted".equals(result.getString("presentation")))
                throw new IllegalArgumentException("Invalid panel result");
        }else if("health.summary.read".equals(method))validateHealth(result);
        else if("storage.get".equals(method)){
            if(Boolean.TRUE.equals(result.opt("found"))){
                requireKeys(result,"found","value");
                if(result.get("value").toString().getBytes(StandardCharsets.UTF_8).length>16*1024)
                    throw new IllegalArgumentException("Storage result exceeds 16 KiB");
            }else if(!Boolean.FALSE.equals(result.opt("found"))||result.length()!=1)
                throw new IllegalArgumentException("Invalid storage read result");
        }else if("storage.put".equals(method)){
            requireKeys(result,"stored");if(!result.getBoolean("stored"))throw new IllegalArgumentException("Invalid storage write result");
        }else if("storage.delete".equals(method)){
            requireKeys(result,"deleted");if(!(result.get("deleted") instanceof Boolean))throw new IllegalArgumentException("Invalid storage delete result");
        }
    }
    private static void validateHealth(JSONObject v)throws JSONException{
        requireKeys(v,"schemaVersion","checkedAt","overallStatus","subsystems");
        if(v.getInt("schemaVersion")!=1||!v.getString("checkedAt").matches("[0-9T:.Z-]{20,40}")
          ||!oneOf(v.getString("overallStatus"),"ok","degraded","unavailable","unknown"))throw new IllegalArgumentException("Invalid health summary");
        JSONArray a=v.getJSONArray("subsystems");if(a.length()<1||a.length()>5)throw new IllegalArgumentException("Invalid health summary");
        Set<String> seen=new HashSet<>();for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);requireKeys(x,"id","status");String id=x.getString("id");
            if(!oneOf(id,"browser","update","plugin_runtime","plugin_storage","network")||!oneOf(x.getString("status"),"ok","degraded","unavailable","unknown")||!seen.add(id))throw new IllegalArgumentException("Invalid subsystem");}
    }
    private static boolean oneOf(String v,String...values){for(String x:values)if(x.equals(v))return true;return false;}
    private static final class ClosedSessionException extends SecurityException { }
    private static JSONObject success(String id,JSONObject result)throws JSONException{return new JSONObject().put("protocol",PROTOCOL).put("type","response").put("id",id).put("ok",true).put("result",result);}
    private static JSONObject failure(String id,String code,String message){try{return new JSONObject().put("protocol",PROTOCOL).put("type","response").put("id",id).put("ok",false).put("error",new JSONObject().put("code",code).put("message",message));}catch(JSONException ignored){return new JSONObject();}}
}
