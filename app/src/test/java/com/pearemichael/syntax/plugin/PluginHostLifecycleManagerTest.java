package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;

public final class PluginHostLifecycleManagerTest {
    @Test public void activationFailsClosedWithoutTrustedPackageVerifier()throws Exception{
        File dir=Files.createTempDirectory("syntax-plugin-lifecycle").toFile();
        try{
            PluginRepository repo=new LocalPluginRepository(dir);
            PluginPermissionStore store=new LocalPluginPermissionStore(dir);
            PluginPermissionManager permissions=new PluginPermissionManager(repo,store);
            repo.put(new PluginRecord("test.safe","com.example.test_safe","Test Safe","1.0.0","","",
                Arrays.asList("health.summary.read"),PluginRecord.State.INSTALLED_DISABLED));
            PluginLifecycle metadata=new PluginLifecycle(repo,store);
            PluginHostBroker broker=new PluginHostBroker(repo,permissions,new PluginHostServices(){
                @Override public org.json.JSONObject presentPanel(String id,org.json.JSONObject p){return null;}
                @Override public org.json.JSONObject readHealthSummary(String id){return null;}
                @Override public org.json.JSONObject storageGet(String id,String key){return null;}
                @Override public org.json.JSONObject storagePut(String id,String key,Object value){return null;}
                @Override public org.json.JSONObject storageDelete(String id,String key){return null;}
            });
            PluginRuntimeManager runtimes=new PluginRuntimeManager(repo,permissions,broker,(artifact,handler)->{
                throw new AssertionError("unverified plugin must never reach runtime engine");
            });
            PluginHostLifecycleManager lifecycle=new PluginHostLifecycleManager(repo,metadata,permissions,
                new RejectUnverifiedPluginArtifactVerifier(),runtimes);
            assertThrows(IOException.class,()->lifecycle.enableAndStart("test.safe"));
            assertEquals(PluginRecord.State.INSTALLED_DISABLED,repo.get("test.safe").state);
            assertNull(runtimes.activePluginId());
        }finally{
            File[] files=dir.listFiles();if(files!=null)for(File f:files)Files.deleteIfExists(f.toPath());
            Files.deleteIfExists(dir.toPath());
        }
    }
}
