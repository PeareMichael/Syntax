package com.pearemichael.syntax.plugin.runtime;

import static org.junit.Assert.*;
import com.pearemichael.syntax.plugin.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;

public final class PluginHostRuntimeTest {
    private File dir,packageRoot;
    private PluginRepository repository;
    private LocalPluginPermissionStore store;
    private PluginPermissionManager permissions;
    private PluginHostBroker broker;
    private static final String ID="example.diagnostics";

    @Before public void setUp()throws Exception{
        dir=Files.createTempDirectory("syntax-runtime").toFile();
        packageRoot=new File(dir,"packages");assertTrue(packageRoot.mkdirs());
        repository=new MemoryRepository();store=new LocalPluginPermissionStore(dir);
        permissions=new PluginPermissionManager(repository,store);
        repository.put(new PluginRecord(ID,"com.example.diagnostics","Diagnostics","1.0.0","", "",
            Arrays.asList("ui.panel.present","health.summary.read","storage.private"),PluginRecord.State.ENABLED));
        permissions.recordExplicitDecision(ID,"health.summary.read",true);
        permissions.recordExplicitDecision(ID,"ui.panel.present",true);
        permissions.recordExplicitDecision(ID,"storage.private",true);
        broker=new PluginHostBroker(repository,permissions,(plugin,title,body,severity)->"panel-1",
            plugin->new JSONObject().put("schemaVersion",1).put("checkedAt","2026-12-25T12:00:00Z")
                .put("overallStatus","ok").put("subsystems",new JSONArray().put(new JSONObject().put("id","browser").put("status","ok"))),
            new FilePluginPrivateStorage(dir));
    }
    @After public void tearDown()throws Exception{delete(dir);}
    private static void delete(File f)throws Exception{if(f==null)return;if(Files.isSymbolicLink(f.toPath())){Files.deleteIfExists(f.toPath());return;}if(!f.exists())return;File[] c=f.listFiles();if(c!=null)for(File x:c)delete(x);Files.deleteIfExists(f.toPath());}
    private static JSONObject request(String id,String method,JSONObject params)throws Exception{
        return new JSONObject().put("protocol",PluginHostBroker.PROTOCOL).put("type","request").put("id",id).put("method",method).put("params",params);
    }
    private static JSONObject panelParams()throws Exception{return new JSONObject().put("title","Diagnostics").put("body","Done").put("severity","info").put("actions",new JSONArray());}

    @Test public void brokerRejectsRequestsUntilRuntimePreparationCompletes()throws Exception{
        PluginHostBroker.Session session=broker.openSession(ID);
        JSONObject early=broker.dispatch(session,request("r-000001","health.summary.read",new JSONObject()));
        assertEquals("SESSION_CLOSED",early.getJSONObject("error").getString("code"));
        broker.activateSession(session);
        assertTrue(broker.dispatch(session,request("r-000001","health.summary.read",new JSONObject())).getBoolean("ok"));
        broker.closeSession(session);
        assertThrows(IllegalStateException.class,()->broker.activateSession(session));
    }
    @Test public void brokerBindsSessionChecksGrantAndCorrelatesResponses()throws Exception{
        PluginHostBroker.Session session=broker.openSession(ID);broker.activateSession(session);
        JSONObject response=broker.dispatch(session,request("r-000001","health.summary.read",new JSONObject()));
        assertTrue(response.getBoolean("ok"));assertEquals("r-000001",response.getString("id"));
        assertEquals("ok",response.getJSONObject("result").getString("overallStatus"));
        assertFalse(broker.dispatch(session,request("r-000001","health.summary.read",new JSONObject())).getBoolean("ok"));
        broker.closeSession(session);
        assertEquals("SESSION_CLOSED",broker.dispatch(session,request("r-000002","health.summary.read",new JSONObject())).getJSONObject("error").getString("code"));
    }
    @Test public void brokerDeniesMissingUndeclaredAndRevokedCapabilities()throws Exception{
        PluginHostBroker.Session session=broker.openSession(ID);broker.activateSession(session);
        permissions.revoke(ID,"health.summary.read");
        JSONObject denied=broker.dispatch(session,request("r-000001","health.summary.read",new JSONObject()));
        assertEquals("PERMISSION_DENIED",denied.getJSONObject("error").getString("code"));
        JSONObject unknown=broker.dispatch(session,request("r-000002","filesystem.read",new JSONObject()));
        assertEquals("UNKNOWN_METHOD",unknown.getJSONObject("error").getString("code"));
    }
    @Test public void panelIsBoundedAndCannotRequestActions()throws Exception{
        PluginHostBroker.Session session=broker.openSession(ID);broker.activateSession(session);
        JSONObject ok=broker.dispatch(session,request("r-000001","ui.panel.present",panelParams()));
        assertEquals("panel-1",ok.getJSONObject("result").getString("panelId"));
        JSONObject bad=panelParams();bad.put("actions",new JSONArray().put("delete"));
        assertEquals("INVALID_PARAMS",broker.dispatch(session,request("r-000002","ui.panel.present",bad)).getJSONObject("error").getString("code"));
    }
    @Test public void storageIsPluginNamespacedAndQuotaBounded()throws Exception{
        FilePluginPrivateStorage storage=new FilePluginPrivateStorage(dir);
        storage.put(ID,"note",new JSONObject().put("text","hello"));
        assertEquals("hello",storage.get(ID,"note").getJSONObject("value").getString("text"));
        assertFalse(storage.get("another.plugin","note").getBoolean("found"));
        assertEquals(true,storage.delete(ID,"note").getBoolean("deleted"));
        assertThrows(IllegalArgumentException.class,()->storage.put(ID,"../escape","x"));
        char[] large=new char[17000];Arrays.fill(large,'x');
        assertThrows(java.io.IOException.class,()->storage.put(ID,"large",new String(large)));
    }
    @Test public void runtimeManagerStartsOneEnabledPluginAndStopsIt()throws Exception{
        File pkg=new File(packageRoot,ID);assertTrue(pkg.mkdirs());Files.write(new File(pkg,"entry.js").toPath(),"globalThis.__syntaxOnLifecycleEvent = function(e) {};".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        final PluginRuntimeEngine[] engineRef=new PluginRuntimeEngine[1];
        PluginRuntimeManager manager=new PluginRuntimeManager(repository,broker,(id,path)->new File(path,"entry.js"),(id,path,entry)->{
            assertEquals(ID,id);assertEquals(pkg.getCanonicalFile(),path);
            engineRef[0]=new FakeEngine();return engineRef[0];
        },packageRoot,100);
        PluginRuntimeManager.RuntimeHandle handle=manager.start(ID);
        assertEquals(ID,handle.pluginId);assertTrue(manager.hasActiveRuntime());
        assertThrows(IllegalStateException.class,()->manager.start(ID));
        assertTrue(manager.stop("user_disabled"));assertFalse(manager.hasActiveRuntime());
        assertTrue(engineRef[0].isTerminated());assertFalse(manager.stop("user_disabled"));
    }
    @Test public void runtimeManagerRejectsDisabledPluginsAndUnadmittedPaths()throws Exception{
        repository.put(repository.get(ID).withState(PluginRecord.State.INSTALLED_DISABLED));
        PluginRuntimeManager manager=new PluginRuntimeManager(repository,broker,(id,path)->new File(path,"entry.js"),(id,path,entry)->new FakeEngine(),packageRoot,100);
        assertThrows(SecurityException.class,()->manager.start(ID));
    }
    @Test public void runtimeManagerPublishesOnlyExplicitV1Grants()throws Exception{
        File pkg=new File(packageRoot,ID);assertTrue(pkg.mkdirs());Files.write(new File(pkg,"entry.js").toPath(),"globalThis.__syntaxOnLifecycleEvent = function(e) {};".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        final JSONObject[] start=new JSONObject[1];
        PluginRuntimeManager manager=new PluginRuntimeManager(repository,broker,(id,path)->new File(path,"entry.js"),(id,path,entry)->new PluginRuntimeEngine(){
            boolean terminated;
            public void prepare(HostChannel host)throws Exception{} public void start(JSONObject event)throws Exception{start[0]=event;}
            public void stop(JSONObject event){terminated=true;}
            public void terminate(){terminated=true;}
            public boolean isTerminated(){return terminated;}
        },packageRoot,100);
        manager.start(ID);
        JSONArray grants=start[0].getJSONObject("params").getJSONArray("grantedCapabilities");
        assertEquals(3,grants.length());
        java.util.Set<String> grantIds=new java.util.HashSet<>();for(int i=0;i<grants.length();i++)grantIds.add(grants.getJSONObject(i).getString("id"));
        assertTrue(grantIds.contains("health.summary.read"));
        manager.onPermissionRevoked(ID,"health.summary.read");
        assertFalse(manager.hasActiveRuntime());
    }
    private static final class FakeEngine implements PluginRuntimeEngine{
        boolean terminated;HostChannel channel;Runnable terminationListener;
        public void prepare(HostChannel h)throws Exception{
            channel=h;
            JSONObject early=channel.request(request("r-000001","health.summary.read",new JSONObject()));
            assertEquals("SESSION_CLOSED",early.getJSONObject("error").getString("code"));
        }
        public void start(JSONObject event)throws Exception{
            assertEquals("lifecycle.start",event.getString("event"));
            JSONObject response=channel.request(request("r-000001","health.summary.read",new JSONObject()));
            assertTrue(response.getBoolean("ok"));
        }
        public void stop(JSONObject event){terminated=true;}
        public void terminate(){terminated=true;}
        public void setTerminationListener(Runnable listener){terminationListener=listener;}
        void crash(){terminated=true;if(terminationListener!=null)terminationListener.run();}
        public boolean isTerminated(){return terminated;}
    }

    @Test public void strictJsonParserRejectsDuplicateDecodedKeysAndDeepInput()throws Exception{
        assertThrows(org.json.JSONException.class,()->StrictJsonParser.parseObject("{\"id\":1,\"id\":2}",1024));
        assertThrows(org.json.JSONException.class,()->StrictJsonParser.parseObject("{\"id\":1,\"\\u0069d\":2}",1024));
        String deep="{}";for(int i=0;i<18;i++)deep="{\"x\":"+deep+"}";
        final String tooDeep=deep;
        assertThrows(org.json.JSONException.class,()->StrictJsonParser.parseObject(tooDeep,4096));
        assertThrows(org.json.JSONException.class,()->StrictJsonParser.parseObject("{\"ok\":true} trailing",1024));
        assertTrue(StrictJsonParser.parseObject("{\"ok\":true}",1024).getBoolean("ok"));
    }

    private static final class MemoryRepository implements PluginRepository {
        private final java.util.Map<String,PluginRecord> records=new java.util.HashMap<>();
        public void put(PluginRecord record){records.put(record.id,record);}
        public PluginRecord get(String id){return records.get(id);}
        public java.util.List<PluginRecord> list(){return java.util.Collections.unmodifiableList(new java.util.ArrayList<>(records.values()));}
        public boolean remove(String id){return records.remove(id)!=null;}
    }

    @Test public void storageRejectsPluginNamespaceSymlinks()throws Exception{
        File storageRoot=new File(dir,"syntax-plugin-data");File target=new File(storageRoot,ID);
        assertTrue(target.mkdirs()||target.isDirectory());
        File alias=new File(storageRoot,"alias.plugin");
        Files.createSymbolicLink(alias.toPath(),target.toPath());
        FilePluginPrivateStorage storage=new FilePluginPrivateStorage(dir);
        assertThrows(SecurityException.class,()->storage.get("alias.plugin","item"));
    }
    @Test public void runtimeManagerRejectsSymlinkPackageDirectories()throws Exception{
        File outside=Files.createTempDirectory("syntax-outside").toFile();
        Files.createSymbolicLink(new File(packageRoot,ID).toPath(),outside.toPath());
        PluginRuntimeManager manager=new PluginRuntimeManager(repository,broker,(id,path)->new File(path,"entry.js"),(id,path,entry)->new FakeEngine(),packageRoot,100);
        try{assertThrows(SecurityException.class,()->manager.start(ID));}finally{delete(outside);}
    }

    @Test public void runtimeCrashClosesBrokerSessionAndReleasesLifecycleSlot()throws Exception{
        File pkg=new File(packageRoot,ID);assertTrue(pkg.mkdirs()||pkg.isDirectory());
        Files.write(new File(pkg,"entry.js").toPath(),"globalThis.__syntaxOnLifecycleEvent = function(e) {};".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        final FakeEngine[] engine=new FakeEngine[1];
        PluginRuntimeManager manager=new PluginRuntimeManager(repository,broker,(id,path)->new File(path,"entry.js"),(id,path,entry)->{engine[0]=new FakeEngine();return engine[0];},packageRoot,100);
        manager.start(ID);assertTrue(manager.hasActiveRuntime());
        engine[0].crash();assertFalse(manager.hasActiveRuntime());assertNull(manager.activePluginId());
        JSONObject denied=engine[0].channel.request(request("r-000001","health.summary.read",new JSONObject()));
        assertEquals("SESSION_CLOSED",denied.getJSONObject("error").getString("code"));
    }
}
