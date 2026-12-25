package com.pearemichael.syntax.plugin;

import static org.junit.Assert.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;

public final class PluginHostRuntimeTest {
    private File directory;
    private LocalPluginRepository repository;
    private LocalPluginPermissionStore store;
    private PluginPermissionManager permissions;
    private PluginHostBroker broker;

    private static PluginRecord record(String id, PluginRecord.State state) {
        return new PluginRecord(id, "com.example." + id.replace('-', '_').replace('.', '_'),
            "Test " + id, "1.0.0", "", "", Arrays.asList(
                "ui.panel.present", "health.summary.read", "storage.private"), state);
    }
    @Before public void setUp() throws Exception {
        directory=Files.createTempDirectory("syntax-host-runtime").toFile();
        repository=new LocalPluginRepository(directory);
        store=new LocalPluginPermissionStore(directory);
        permissions=new PluginPermissionManager(repository,store);
        broker=new PluginHostBroker(repository,permissions,new Services());
        repository.put(record("test.reader",PluginRecord.State.ENABLED));
    }
    @After public void tearDown() throws Exception {
        File[] children=directory.listFiles();
        if(children!=null) for(File child:children) Files.deleteIfExists(child.toPath());
        Files.deleteIfExists(directory.toPath());
    }
    private static final class Services implements PluginHostServices {
        @Override public JSONObject presentPanel(String id,JSONObject p)throws org.json.JSONException {
            return new JSONObject().put("panelId","panel-1").put("presentation","accepted");
        }
        @Override public JSONObject readHealthSummary(String id)throws org.json.JSONException {
            return new JSONObject().put("schemaVersion",1).put("checkedAt","2026-12-25T12:00:00Z")
                .put("overallStatus","ok").put("subsystems",new JSONArray().put(
                    new JSONObject().put("id","browser").put("status","ok")));
        }
        @Override public JSONObject storageGet(String id,String key)throws org.json.JSONException {
            return new JSONObject().put("found",false);
        }
        @Override public JSONObject storagePut(String id,String key,Object value)throws org.json.JSONException {
            return new JSONObject().put("stored",true);
        }
        @Override public JSONObject storageDelete(String id,String key)throws org.json.JSONException {
            return new JSONObject().put("deleted",true);
        }
    }
    private static String request(String id,String method,JSONObject params)throws Exception {
        return new JSONObject().put("protocol",PluginHostBroker.PROTOCOL).put("type","request")
            .put("id",id).put("method",method).put("params",params).toString();
    }
    private static JSONObject panelParams()throws Exception {
        return new JSONObject().put("title","Diagnostics").put("body","Complete")
            .put("severity","info").put("actions",new JSONArray());
    }

    @Test public void brokerSessionsArePendingUntilRuntimeIsReady()throws Exception {
        String session=broker.openSession("test.reader");
        JSONObject response=new JSONObject(broker.handle(session,request("r-1","health.summary.read",new JSONObject())));
        assertEquals("SESSION_CLOSED",response.getJSONObject("error").getString("code"));
        broker.activateSession(session);
        assertTrue(broker.isSessionActive(session));
        assertThrows(SecurityException.class,()->broker.openSession("missing.plugin"));
    }

    @Test public void brokerDeniesByDefaultAndChecksGrantForEachCall()throws Exception {
        String session=broker.openSession("test.reader"); broker.activateSession(session);
        JSONObject denied=new JSONObject(broker.handle(session,request("r-1","health.summary.read",new JSONObject())));
        assertEquals("PERMISSION_DENIED",denied.getJSONObject("error").getString("code"));
        permissions.recordExplicitDecision("test.reader","ui.panel.present",true);
        JSONObject accepted=new JSONObject(broker.handle(session,request("r-2","ui.panel.present",panelParams())));
        assertTrue(accepted.getBoolean("ok"));
        assertEquals("accepted",accepted.getJSONObject("result").getString("presentation"));
        permissions.revoke("test.reader","ui.panel.present");
        JSONObject revoked=new JSONObject(broker.handle(session,request("r-3","ui.panel.present",panelParams())));
        assertEquals("PERMISSION_DENIED",revoked.getJSONObject("error").getString("code"));
    }

    @Test public void brokerRejectsUnknownMethodsInvalidParamsAndDuplicateRequestIds()throws Exception {
        permissions.recordExplicitDecision("test.reader","health.summary.read",true);
        String session=broker.openSession("test.reader"); broker.activateSession(session);
        JSONObject unknown=new JSONObject(broker.handle(session,request("r-1","host.shell.exec",new JSONObject())));
        assertEquals("UNKNOWN_METHOD",unknown.getJSONObject("error").getString("code"));
        JSONObject invalid=new JSONObject(broker.handle(session,request("r-2","health.summary.read",new JSONObject().put("url","private"))));
        assertEquals("INVALID_PARAMS",invalid.getJSONObject("error").getString("code"));
        JSONObject duplicate=new JSONObject(broker.handle(session,request("r-2","health.summary.read",new JSONObject())));
        assertEquals("INVALID_MESSAGE",duplicate.getJSONObject("error").getString("code"));
    }

    @Test public void brokerRejectsHostHealthDataOutsideThePrivacyAllowlist()throws Exception {
        permissions.recordExplicitDecision("test.reader","health.summary.read",true);
        PluginHostBroker unsafe=new PluginHostBroker(repository,permissions,new PluginHostServices(){
            @Override public JSONObject presentPanel(String id,JSONObject p)throws org.json.JSONException{return new JSONObject().put("panelId","p").put("presentation","accepted");}
            @Override public JSONObject readHealthSummary(String id)throws org.json.JSONException{return new JSONObject().put("schemaVersion",1).put("checkedAt","2026-12-25T12:00:00Z").put("overallStatus","ok").put("visitedUrls",new JSONArray().put("https://private.invalid"));}
            @Override public JSONObject storageGet(String id,String key)throws org.json.JSONException{return new JSONObject().put("found",false);}
            @Override public JSONObject storagePut(String id,String key,Object value)throws org.json.JSONException{return new JSONObject().put("stored",true);}
            @Override public JSONObject storageDelete(String id,String key)throws org.json.JSONException{return new JSONObject().put("deleted",true);}
        });
        String session=unsafe.openSession("test.reader"); unsafe.activateSession(session);
        JSONObject response=new JSONObject(unsafe.handle(session,request("r-1","health.summary.read",new JSONObject())));
        assertEquals("INVALID_PARAMS",response.getJSONObject("error").getString("code"));
    }

    @Test public void brokerRejectsExcessiveJsonNestingBeforeParsing()throws Exception {
        String session=broker.openSession("test.reader");broker.activateSession(session);
        StringBuilder nested=new StringBuilder("{");
        for(int i=0;i<20;i++)nested.append("\"x\":{");
        nested.append("\"leaf\":true");
        for(int i=0;i<20;i++)nested.append("}");
        nested.append("}");
        String raw="{\"protocol\":\""+PluginHostBroker.PROTOCOL+"\",\"type\":\"request\",\"id\":\"r-deep\",\"method\":\"health.summary.read\",\"params\":"+nested+"}";
        JSONObject response=new JSONObject(broker.handle(session,raw));
        assertEquals("RESOURCE_LIMIT",response.getJSONObject("error").getString("code"));
    }

    @Test public void storageRequestsAreBoundedAndRejectTraversalKeys()throws Exception {
        permissions.recordExplicitDecision("test.reader","storage.private",true);
        String session=broker.openSession("test.reader"); broker.activateSession(session);
        JSONObject stored=new JSONObject(broker.handle(session,request("r-1","storage.put",
            new JSONObject().put("key","notes.one").put("value","hello"))));
        assertTrue(stored.getBoolean("ok"));
        JSONObject invalid=new JSONObject(broker.handle(session,request("r-2","storage.put",
            new JSONObject().put("key","../other").put("value","x"))));
        assertEquals("INVALID_PARAMS",invalid.getJSONObject("error").getString("code"));
    }

    @Test public void disabledPluginCannotContinueUsingAnExistingSession()throws Exception {
        permissions.recordExplicitDecision("test.reader","health.summary.read",true);
        String session=broker.openSession("test.reader"); broker.activateSession(session);
        repository.put(repository.get("test.reader").withState(PluginRecord.State.INSTALLED_DISABLED));
        JSONObject response=new JSONObject(broker.handle(session,request("r-1","health.summary.read",new JSONObject())));
        assertEquals("PLUGIN_DISABLED",response.getJSONObject("error").getString("code"));
    }

    @Test public void runtimeManagerSendsStartOnlyAfterRuntimeSetupAndClosesSession()throws Exception {
        final String[] event={null};
        PluginRuntimeEngine engine=(artifact,handler)->new PluginRuntime(){
            @Override public void sendHostEvent(String json){event[0]=json;}
            @Override public void close(){ }
        };
        PluginRuntimeManager manager=new PluginRuntimeManager(repository,permissions,broker,engine);
        manager.start(new VerifiedPluginArtifact("test.reader","1.0.0","void 0;"));
        assertTrue(manager.isRunning("test.reader"));
        assertNotNull(event[0]);
        assertEquals("lifecycle.start",new JSONObject(event[0]).getString("event"));
        assertTrue(manager.stop("test.reader","user_disabled"));
        assertFalse(manager.isRunning("test.reader"));
        assertNull(manager.activePluginId());
    }

    @Test public void runtimeManagerAllowsOnlyOneActivePlugin()throws Exception {
        repository.put(record("test.notes",PluginRecord.State.ENABLED));
        PluginRuntimeEngine engine=(artifact,handler)->new PluginRuntime(){
            @Override public void sendHostEvent(String json){ }
            @Override public void close(){ }
        };
        PluginRuntimeManager manager=new PluginRuntimeManager(repository,permissions,broker,engine);
        manager.start(new VerifiedPluginArtifact("test.reader","1.0.0","void 0;"));
        assertThrows(IllegalStateException.class,
            ()->manager.start(new VerifiedPluginArtifact("test.notes","1.0.0","void 0;")));
        manager.stop("test.reader","user_disabled");
    }
}
