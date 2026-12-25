package com.pearemichael.syntax.plugin.runtime;
import com.pearemichael.syntax.plugin.PluginRecord;
import com.pearemichael.syntax.plugin.PluginRepository;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** One-at-a-time lifecycle controller. It does not choose or provide an execution engine. */
public final class PluginRuntimeManager {
    public interface AdmissionVerifier { File verifyAndResolveEntryPoint(String pluginId,File admittedPackageDirectory)throws Exception; }
    public interface RuntimeFactory { PluginRuntimeEngine create(String pluginId,File packageDirectory,File entryPoint)throws Exception; }
    public static final class RuntimeHandle {
        public final String pluginId;private final PluginRuntimeEngine engine;private final PluginHostBroker.Session session;
        private RuntimeHandle(String id,PluginRuntimeEngine e,PluginHostBroker.Session s){pluginId=id;engine=e;session=s;}
    }
    private final PluginRepository plugins;private final PluginHostBroker broker;private final RuntimeFactory factory;private final AdmissionVerifier admission;
    private final File packageRoot;private final long stopTimeoutMs;
    private final ExecutorService stopper=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"syntax-plugin-stop");t.setDaemon(true);return t;});
    private RuntimeHandle active;
    public PluginRuntimeManager(PluginRepository p,PluginHostBroker b,AdmissionVerifier admission,RuntimeFactory f,File root,long timeout){
        if(p==null||b==null||admission==null||f==null||root==null||timeout<1||timeout>10000)throw new IllegalArgumentException("Invalid runtime manager dependencies");
        plugins=p;broker=b;this.admission=admission;factory=f;packageRoot=root;stopTimeoutMs=timeout;
    }
    public synchronized RuntimeHandle start(String id)throws Exception{
        if(active!=null)throw new IllegalStateException("Only one plugin runtime may be active");
        PluginRecord record=plugins.get(id);
        if(record==null||record.state!=PluginRecord.State.ENABLED)throw new SecurityException("Plugin must be enabled");
        if(!record.version.matches("(0|[1-9][0-9]*)\\\\.(0|[1-9][0-9]*)\\\\.(0|[1-9][0-9]*)"))
            throw new SecurityException("Plugin version is not valid semantic version");
        File root=packageRoot.getCanonicalFile();
        File candidateDirectory=new File(root,id).getAbsoluteFile();
        if(Files.isSymbolicLink(candidateDirectory.toPath()))throw new SecurityException("Package directory symlink rejected");
        File dir=candidateDirectory.getCanonicalFile();
        if(!dir.toPath().startsWith(root.toPath())||!dir.isDirectory())throw new SecurityException("Package directory is not admitted");
        PluginHostBroker.Session session=broker.openSession(id);PluginRuntimeEngine engine=null;
        try{
            File suppliedEntry=admission.verifyAndResolveEntryPoint(id,dir);
            if(suppliedEntry==null)throw new SecurityException("Package admission returned no entry point");
            java.nio.file.Path entryPath=suppliedEntry.getAbsoluteFile().toPath().normalize();
            if(!entryPath.startsWith(dir.toPath()))throw new SecurityException("Entry point escapes package directory");
            for(java.nio.file.Path cursor=entryPath;cursor!=null&&cursor.startsWith(dir.toPath());cursor=cursor.getParent())
                if(Files.isSymbolicLink(cursor))throw new SecurityException("Package entry path contains a symlink");
            File entry=entryPath.toFile().getCanonicalFile();
            if(!entry.toPath().startsWith(dir.toPath())||!entry.isFile()||entry.length()<1||entry.length()>5L*1024L*1024L)
                throw new SecurityException("Package entry point failed admission checks");
            engine=factory.create(id,dir,entry);if(engine==null)throw new IllegalStateException("No runtime engine");
            RuntimeHandle handle=new RuntimeHandle(id,engine,session);
            engine.setTerminationListener(()->onEngineTerminated(handle));
            engine.prepare(request->broker.dispatch(session,request));
            if(engine.isTerminated())throw new IllegalStateException("Runtime terminated during preparation");
            broker.activateSession(session);
            active=handle;
            engine.start(startEvent(record,broker.grantedCapabilities(id),session));
            if(engine.isTerminated())throw new IllegalStateException("Runtime terminated during startup");
            return handle;
        }catch(Exception failure){
            if(active!=null&&active.engine==engine)active=null;
            broker.closeSession(session);
            if(engine!=null)engine.terminate();
            throw failure;
        }
    }
    public synchronized boolean stop(String reason){
        if(active==null)return false;
        if(!oneOf(reason,"user_disabled","permission_revoked","host_shutdown","update","uninstall","runtime_failure","resource_limit"))throw new IllegalArgumentException("Invalid stop reason");
        RuntimeHandle handle=active;active=null;broker.closeSession(handle.session);
        Future<?> future=stopper.submit(()->{try{handle.engine.stop(stopEvent(reason));}catch(Exception ignored){}});
        try{future.get(stopTimeoutMs,TimeUnit.MILLISECONDS);}catch(Exception failure){future.cancel(true);handle.engine.terminate();}
        if(!handle.engine.isTerminated())handle.engine.terminate();return true;
    }
    public synchronized void onPermissionRevoked(String id,String capability){if(active!=null&&active.pluginId.equals(id))stop("permission_revoked");}
    public synchronized void onHostShutdown(){stop("host_shutdown");}
    public synchronized void onUpdatePending(String id){if(active!=null&&active.pluginId.equals(id))stop("update");}
    private synchronized void onEngineTerminated(RuntimeHandle handle){if(active==handle){active=null;broker.closeSession(handle.session);}}
    public synchronized boolean hasActiveRuntime(){return active!=null;}
    public synchronized String activePluginId(){return active==null?null:active.pluginId;}
    private static JSONObject startEvent(PluginRecord r,org.json.JSONArray grants,PluginHostBroker.Session s)throws JSONException{
        JSONObject p=new JSONObject().put("hostApiVersion","1.0.0").put("pluginVersion",r.version).put("grantedCapabilities",grants).put("sessionContext",s.context());
        return new JSONObject().put("protocol",PluginHostBroker.PROTOCOL).put("type","event").put("event","lifecycle.start").put("params",p);
    }
    private static JSONObject stopEvent(String reason)throws JSONException{return new JSONObject().put("protocol",PluginHostBroker.PROTOCOL).put("type","event").put("event","lifecycle.stop").put("params",new JSONObject().put("reason",reason));}
    private static boolean oneOf(String v,String...values){for(String x:values)if(x.equals(v))return true;return false;}
}
