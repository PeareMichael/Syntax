package com.pearemichael.syntax.plugin;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Session-bound protocol v1 broker; grants are checked from host state on every operation. */
public final class PluginHostBroker {
    public static final String PROTOCOL="syntax.plugin/1";
    public static final int MAX_MESSAGE_BYTES=64*1024;
    private static final int MAX_IDS_PER_SESSION=4096;
    private static final Set<String> HEALTH_IDS=new HashSet<>(java.util.Arrays.asList("browser","update","plugin_runtime","plugin_storage","network"));
    private static final Set<String> HEALTH_STATES=new HashSet<>(java.util.Arrays.asList("ok","degraded","unavailable","unknown"));
    private static final Map<String,String> CAPABILITY_BY_METHOD;
    static{
        Map<String,String> map=new HashMap<>();
        map.put("ui.panel.present","ui.panel.present");map.put("health.summary.read","health.summary.read");
        map.put("storage.get","storage.private");map.put("storage.put","storage.private");map.put("storage.delete","storage.private");
        CAPABILITY_BY_METHOD=Collections.unmodifiableMap(map);
    }
    private static final class Session{
        final String pluginId;final Set<String> ids=new HashSet<>();boolean active;
        Session(String id){pluginId=id;}
    }
    private final PluginRepository plugins;private final PluginPermissionManager permissions;
    private final PluginHostServices services;private final Map<String,Session> sessions=new HashMap<>();
    public PluginHostBroker(PluginRepository plugins,PluginPermissionManager permissions,PluginHostServices services){
        if(plugins==null||permissions==null||services==null)throw new IllegalArgumentException("Broker dependencies required");
        this.plugins=plugins;this.permissions=permissions;this.services=services;
    }
    public synchronized String openSession(String pluginId)throws java.io.IOException{
        PluginRecord p=plugins.get(pluginId);
        if(p==null||p.state!=PluginRecord.State.ENABLED)throw new SecurityException("Plugin is not enabled");
        String token;do{token=UUID.randomUUID().toString();}while(sessions.containsKey(token));
        sessions.put(token,new Session(pluginId));return token;
    }
    public synchronized void activateSession(String token){
        Session s=sessions.get(token);if(s==null)throw new SecurityException("Unknown broker session");
        try{PluginRecord p=plugins.get(s.pluginId);if(p==null||p.state!=PluginRecord.State.ENABLED)throw new SecurityException("Plugin is disabled");}
        catch(java.io.IOException e){throw new IllegalStateException("Plugin state unavailable",e);}
        s.active=true;
    }
    public synchronized void closeSession(String token){sessions.remove(token);}
    public synchronized boolean isSessionActive(String token){Session s=sessions.get(token);return s!=null&&s.active;}

    public String handle(String token,String raw){
        JSONObject request;String id="";
        try{
            if(raw==null||raw.getBytes(StandardCharsets.UTF_8).length>MAX_MESSAGE_BYTES||!safeNesting(raw))
                return error(id,"RESOURCE_LIMIT","Message exceeds protocol limits.");
            request=new JSONObject(raw);
            if(!exact(request,"protocol","type","id","method","params")
                    ||!PROTOCOL.equals(request.getString("protocol"))||!"request".equals(request.getString("type")))
                return error(id,"INVALID_MESSAGE","Invalid request envelope.");
            id=request.getString("id");
            if(!id.matches("[A-Za-z0-9._-]{1,64}"))return error("","INVALID_MESSAGE","Invalid request identifier.");
            validateJsonValue(request.getJSONObject("params"),0);
            return dispatch(token,id,request.getString("method"),request.getJSONObject("params"));
        }catch(JSONException|RuntimeException invalid){return error(id,"INVALID_PARAMS","Request could not be validated.");}
    }
    private synchronized String dispatch(String token,String id,String method,JSONObject params){
        Session session=sessions.get(token);
        if(session==null||!session.active)return error(id,"SESSION_CLOSED","Plugin session is not active.");
        if(session.ids.contains(id))return error(id,"INVALID_MESSAGE","Duplicate request identifier.");
        if(session.ids.size()>=MAX_IDS_PER_SESSION){sessions.remove(token);return error(id,"RESOURCE_LIMIT","Session request limit reached.");}
        session.ids.add(id);
        String capability=CAPABILITY_BY_METHOD.get(method);
        if(capability==null)return error(id,"UNKNOWN_METHOD","Method is not available.");
        try{
            PluginRecord plugin=plugins.get(session.pluginId);
            if(plugin==null||plugin.state!=PluginRecord.State.ENABLED)return error(id,"PLUGIN_DISABLED","Plugin is not enabled.");
            if(!plugin.declaredCapabilities.contains(capability)||!permissions.isGranted(session.pluginId,capability))
                return error(id,"PERMISSION_DENIED","The required capability is not granted.");
            validateParams(method,params);
            JSONObject result;
            switch(method){
                case "ui.panel.present":result=services.presentPanel(session.pluginId,params);break;
                case "health.summary.read":result=services.readHealthSummary(session.pluginId);break;
                case "storage.get":result=services.storageGet(session.pluginId,params.getString("key"));break;
                case "storage.put":result=services.storagePut(session.pluginId,params.getString("key"),params.get("value"));break;
                case "storage.delete":result=services.storageDelete(session.pluginId,params.getString("key"));break;
                default:return error(id,"UNKNOWN_METHOD","Method is not available.");
            }
            validateResult(method,result);
            if(result.toString().getBytes(StandardCharsets.UTF_8).length>MAX_MESSAGE_BYTES)
                return error(id,"RESOURCE_LIMIT","Host response exceeds protocol limit.");
            return new JSONObject().put("protocol",PROTOCOL).put("type","response").put("id",id)
                .put("ok",true).put("result",result).toString();
        }catch(SecurityException denied){return error(id,"PERMISSION_DENIED","The required capability is not granted.");}
        catch(PluginHostServices.StorageQuotaExceededException quota){return error(id,"STORAGE_QUOTA_EXCEEDED","Plugin storage quota exceeded.");}
        catch(JSONException invalid){return error(id,"INVALID_PARAMS","Method parameters or host result are invalid.");}
        catch(Exception failure){return error(id,"INTERNAL_ERROR","Host operation failed.");}
    }
    private static void validateParams(String method,JSONObject p)throws JSONException{
        if("ui.panel.present".equals(method)){
            if(!exact(p,"title","body","severity","actions")||p.getString("title").trim().isEmpty()
                    ||p.getString("title").length()>80||p.getString("body").length()>8192
                    ||!java.util.Arrays.asList("info","success","warning","error").contains(p.getString("severity"))
                    ||p.getJSONArray("actions").length()!=0)throw new JSONException("Invalid panel params");
        }else if("health.summary.read".equals(method)){
            if(p.length()!=0)throw new JSONException("Health method takes no params");
        }else if("storage.get".equals(method)||"storage.delete".equals(method)){
            if(!exact(p,"key")||!validKey(p.getString("key")))throw new JSONException("Invalid storage key");
        }else if("storage.put".equals(method)){
            if(!exact(p,"key","value")||!validKey(p.getString("key")))throw new JSONException("Invalid storage params");
            validateJsonValue(p.get("value"),0);
            if(p.get("value").toString().getBytes(StandardCharsets.UTF_8).length>16*1024)throw new JSONException("Storage value too large");
        }else throw new JSONException("Unknown method");
    }
    private static void validateResult(String method,JSONObject r)throws JSONException{
        if(r==null)throw new JSONException("Missing host result");
        if("ui.panel.present".equals(method)){
            if(!exact(r,"panelId","presentation")||!r.getString("panelId").matches("[A-Za-z0-9._-]{1,64}")
                    ||!"accepted".equals(r.getString("presentation")))throw new JSONException("Invalid panel result");
        }else if("health.summary.read".equals(method)){
            if(!exact(r,"schemaVersion","checkedAt","overallStatus","subsystems")||r.getInt("schemaVersion")!=1
                    ||!r.getString("checkedAt").matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\.\\d+)?Z")
                    ||!HEALTH_STATES.contains(r.getString("overallStatus")))throw new JSONException("Invalid health result");
            JSONArray rows=r.getJSONArray("subsystems");if(rows.length()<1||rows.length()>HEALTH_IDS.size())throw new JSONException("Invalid health rows");
            Set<String> seen=new HashSet<>();
            for(int i=0;i<rows.length();i++){JSONObject row=rows.getJSONObject(i);
                if(!exact(row,"id","status")||!HEALTH_IDS.contains(row.getString("id"))
                    ||!HEALTH_STATES.contains(row.getString("status"))||!seen.add(row.getString("id")))throw new JSONException("Invalid health row");
            }
        }else if("storage.get".equals(method)){
            if(Boolean.TRUE.equals(r.opt("found"))){
                if(!exact(r,"found","value"))throw new JSONException("Invalid storage result");
                validateJsonValue(r.get("value"),0);
                if(r.get("value").toString().getBytes(StandardCharsets.UTF_8).length>16*1024)throw new JSONException("Storage value too large");
            }else if(!exact(r,"found")||!Boolean.FALSE.equals(r.opt("found")))throw new JSONException("Invalid storage result");
        }else if("storage.put".equals(method)){
            if(!exact(r,"stored")||!r.getBoolean("stored"))throw new JSONException("Invalid storage result");
        }else if("storage.delete".equals(method)){
            if(!exact(r,"deleted")||!(r.get("deleted") instanceof Boolean))throw new JSONException("Invalid storage result");
        }
    }
    private static void validateJsonValue(Object v,int depth)throws JSONException{
        if(depth>16)throw new JSONException("JSON nesting limit exceeded");
        if(v==JSONObject.NULL||v instanceof Boolean)return;
        if(v instanceof String){if(((String)v).getBytes(StandardCharsets.UTF_8).length>16*1024)throw new JSONException("String too large");return;}
        if(v instanceof Number){double d=((Number)v).doubleValue();if(Double.isNaN(d)||Double.isInfinite(d))throw new JSONException("Non-finite number");return;}
        if(v instanceof JSONObject){JSONObject o=(JSONObject)v;if(o.length()>256)throw new JSONException("Too many object members");java.util.Iterator<String> it=o.keys();while(it.hasNext())validateJsonValue(o.get(it.next()),depth+1);return;}
        if(v instanceof JSONArray){JSONArray a=(JSONArray)v;if(a.length()>256)throw new JSONException("Too many array items");for(int i=0;i<a.length();i++)validateJsonValue(a.get(i),depth+1);return;}
        throw new JSONException("Unsupported JSON value");
    }
    private static boolean safeNesting(String raw){
        int depth=0;boolean quoted=false,escaped=false;
        for(int i=0;i<raw.length();i++){char c=raw.charAt(i);
            if(quoted){if(escaped)escaped=false;else if(c=='\\')escaped=true;else if(c=='"')quoted=false;continue;}
            if(c=='"'){quoted=true;continue;}
            if(c=='{'||c=='['){if(++depth>16)return false;}
            else if(c=='}'||c==']'){if(--depth<0)return false;}
        }
        return !quoted&&depth==0;
    }
    private static boolean validKey(String key){return key!=null&&key.matches("[a-z0-9][a-z0-9._-]{0,127}");}
    private static boolean exact(JSONObject o,String...keys){if(o==null||o.length()!=keys.length)return false;for(String k:keys)if(!o.has(k))return false;return true;}
    private static String error(String id,String code,String message){
        String safeId=id!=null&&id.matches("[A-Za-z0-9._-]{1,64}")?id:"host-error";
        try{return new JSONObject().put("protocol",PROTOCOL).put("type","response").put("id",safeId).put("ok",false)
            .put("error",new JSONObject().put("code",code).put("message",message)).toString();}
        catch(JSONException impossible){return "";}
    }
}
