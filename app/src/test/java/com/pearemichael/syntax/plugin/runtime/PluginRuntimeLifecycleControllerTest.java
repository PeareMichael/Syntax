package com.pearemichael.syntax.plugin.runtime;

import static org.junit.Assert.*;
import com.pearemichael.syntax.plugin.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;

public final class PluginRuntimeLifecycleControllerTest {
    private static final String ID="example.plugin";
    private static final class MemoryRepository implements PluginRepository{
        final java.util.Map<String,PluginRecord> records=new java.util.HashMap<>();
        public void put(PluginRecord p){records.put(p.id,p);}
        public PluginRecord get(String id){return records.get(id);}
        public java.util.List<PluginRecord> list(){return new java.util.ArrayList<>(records.values());}
        public boolean remove(String id){return records.remove(id)!=null;}
    }
    private static final class FakeEngine implements PluginRuntimeEngine{
        boolean prepared,started,terminated;
        public void prepare(HostChannel host){prepared=true;}
        public void start(JSONObject event){assertTrue(prepared);assertEquals("lifecycle.start",event.optString("event"));started=true;}
        public void stop(JSONObject event){assertTrue(started);}
        public void terminate(){terminated=true;}
        public boolean isTerminated(){return terminated;}
    }
    @Test public void metadataEnablePermissionBrokerAndRuntimeAreCoordinated()throws Exception{
        File dir=Files.createTempDirectory("syntax-runtime-lifecycle").toFile();
        try{
            File packages=new File(dir,"packages"),pkg=new File(packages,ID);assertTrue(pkg.mkdirs());
            File entry=new File(pkg,"entry.js");Files.write(entry.toPath(),"void 0;".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            MemoryRepository repo=new MemoryRepository();
            repo.put(new PluginRecord(ID,"com.example.plugin","Example","1.0.0","","",
                Arrays.asList("health.summary.read","ui.panel.present"),PluginRecord.State.INSTALLED_DISABLED));
            LocalPluginPermissionStore store=new LocalPluginPermissionStore(dir);
            PluginPermissionManager permissions=new PluginPermissionManager(repo,store);
            permissions.recordExplicitDecision(ID,"health.summary.read",true);
            PluginLifecycle metadata=new PluginLifecycle(repo,store);
            PluginHostBroker broker=new PluginHostBroker(repo,permissions,(p,t,b,s)->"panel-1",
                p->new JSONObject().put("schemaVersion",1).put("checkedAt","2026-12-25T12:00:00Z")
                    .put("overallStatus","ok").put("subsystems",new JSONArray().put(new JSONObject().put("id","browser").put("status","ok"))),
                new FilePluginPrivateStorage(dir));
            final FakeEngine[] engine={null};
            PluginRuntimeManager runtimes=new PluginRuntimeManager(repo,broker,(id,d)->entry,
                (id,d,e)->{engine[0]=new FakeEngine();return engine[0];},packages,500);
            PluginRuntimeLifecycleController lifecycle=new PluginRuntimeLifecycleController(repo,metadata,permissions,runtimes);
            assertTrue(lifecycle.enableAndStart(ID));
            assertEquals(PluginRecord.State.ENABLED,repo.get(ID).state);
            assertEquals(ID,lifecycle.activePluginId());
            assertTrue(engine[0].prepared&&engine[0].started);
            assertTrue(lifecycle.revoke(ID,"health.summary.read"));
            assertFalse(lifecycle.hasActiveRuntime());
            assertTrue(engine[0].terminated);
            assertTrue(lifecycle.disable(ID));
            assertEquals(PluginRecord.State.INSTALLED_DISABLED,repo.get(ID).state);
            assertTrue(lifecycle.removeRecord(ID));
            assertNull(repo.get(ID));
        }finally{delete(dir);}
    }
    @Test public void failedRuntimeStartRollsMetadataStateBackToDisabled()throws Exception{
        File dir=Files.createTempDirectory("syntax-runtime-rollback").toFile();
        try{
            File packages=new File(dir,"packages"),pkg=new File(packages,ID);assertTrue(pkg.mkdirs());
            File entry=new File(pkg,"entry.js");Files.write(entry.toPath(),"void 0;".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            MemoryRepository repo=new MemoryRepository();
            repo.put(new PluginRecord(ID,"com.example.plugin","Example","1.0.0","","",
                Arrays.asList("health.summary.read"),PluginRecord.State.INSTALLED_DISABLED));
            LocalPluginPermissionStore store=new LocalPluginPermissionStore(dir);
            PluginPermissionManager permissions=new PluginPermissionManager(repo,store);
            PluginLifecycle metadata=new PluginLifecycle(repo,store);
            PluginHostBroker broker=new PluginHostBroker(repo,permissions,(p,t,b,s)->"panel-1",
                p->new JSONObject(),new FilePluginPrivateStorage(dir));
            PluginRuntimeManager runtimes=new PluginRuntimeManager(repo,broker,(id,d)->entry,
                (id,d,e)->{throw new IllegalStateException("sandbox unavailable");},packages,500);
            PluginRuntimeLifecycleController lifecycle=new PluginRuntimeLifecycleController(repo,metadata,permissions,runtimes);
            assertThrows(IllegalStateException.class,()->lifecycle.enableAndStart(ID));
            assertEquals(PluginRecord.State.INSTALLED_DISABLED,repo.get(ID).state);
            assertFalse(lifecycle.hasActiveRuntime());
        }finally{delete(dir);}
    }
    private static void delete(File f)throws Exception{
        if(f==null||!f.exists())return;
        if(Files.isSymbolicLink(f.toPath())){Files.deleteIfExists(f.toPath());return;}
        File[] children=f.listFiles();if(children!=null)for(File child:children)delete(child);
        Files.deleteIfExists(f.toPath());
    }
}
