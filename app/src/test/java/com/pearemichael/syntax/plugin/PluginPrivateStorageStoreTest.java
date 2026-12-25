package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;
import org.json.JSONObject;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public final class PluginPrivateStorageStoreTest {
    @Test public void storageIsNamespacedAndPersistsWithinPrivateDirectory()throws Exception{
        File root=Files.createTempDirectory("syntax-plugin-store").toFile();
        try{
            PluginPrivateStorageStore store=new PluginPrivateStorageStore(root);
            assertFalse(store.get("plugin.one","prefs.theme").getBoolean("found"));
            store.put("plugin.one","prefs.theme","green");
            assertEquals("green",store.get("plugin.one","prefs.theme").getString("value"));
            assertFalse(store.get("plugin.two","prefs.theme").getBoolean("found"));
            assertTrue(store.delete("plugin.one","prefs.theme").getBoolean("deleted"));
            assertFalse(store.get("plugin.one","prefs.theme").getBoolean("found"));
        }finally{
            File dir=new File(root,"syntax_plugin_data");
            File[] files=dir.listFiles();if(files!=null)for(File f:files)Files.deleteIfExists(f.toPath());
            Files.deleteIfExists(dir.toPath());Files.deleteIfExists(root.toPath());
        }
    }
    @Test public void storageRejectsPathTraversalAndOversizedValues()throws Exception{
        File root=Files.createTempDirectory("syntax-plugin-store").toFile();
        try{
            PluginPrivateStorageStore store=new PluginPrivateStorageStore(root);
            try{store.put("plugin.one","../escape","x");fail("unsafe key accepted");}
            catch(IllegalArgumentException expected){}
            try{store.put("plugin.one","large","x".repeat(PluginPrivateStorageStore.MAX_VALUE_BYTES+1));fail("oversized value accepted");}
            catch(IOException expected){}
        }finally{Files.deleteIfExists(root.toPath());}
    }
}
