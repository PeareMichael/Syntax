package com.pearemichael.syntax;

import static org.junit.Assert.*;
import android.content.Context;
import android.os.Build;
import androidx.javascriptengine.JavaScriptSandbox;
import androidx.javascriptengine.JavaScriptIsolate;
import androidx.javascriptengine.Message;
import androidx.javascriptengine.MessagePort;
import androidx.javascriptengine.MessagePortClient;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.pearemichael.syntax.plugin.runtime.AndroidXJavaScriptRuntimeFactory;
import com.pearemichael.syntax.plugin.runtime.PluginRuntimeEngine;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.Assume;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public final class PluginRuntimeSandboxTest {
    @Test public void androidXSandboxMessagePortRoundTripsOnSupportedDevice() throws Exception {
        Assume.assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q);
        Assume.assumeTrue(JavaScriptSandbox.isSupported());
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        JavaScriptSandbox sandbox=JavaScriptSandbox.createDedicatedSandboxAsync(context).get(15,TimeUnit.SECONDS);
        ExecutorService executor=Executors.newSingleThreadExecutor();
        JavaScriptIsolate isolate=null;MessagePort port=null;
        try{
            Assume.assumeTrue(sandbox.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_MESSAGE_PORTS));
            Assume.assumeTrue(sandbox.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN));
            Assume.assumeTrue(sandbox.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_ISOLATE_TERMINATION));
            isolate=sandbox.createIsolate();
            CountDownLatch received=new CountDownLatch(1);AtomicReference<String> payload=new AtomicReference<>();
            port=isolate.createMessageChannel("syntaxDeviceTest",executor,new MessagePortClient(){
                @Override public void onMessage(Message message){if(message.getType()==Message.TYPE_STRING){payload.set(message.getString());received.countDown();}}
            });
            assertEquals("READY",isolate.evaluateJavaScriptAsync("(async()=>{const p=await android.getNamedPort('syntaxDeviceTest');p.onmessage=e=>p.postMessage('echo:'+e.data);return 'READY'})()").get(5,TimeUnit.SECONDS));
            port.postMessage(Message.createStringMessage("hello"));
            assertTrue(received.await(5,TimeUnit.SECONDS));assertEquals("echo:hello",payload.get());
        }finally{if(port!=null)port.close();if(isolate!=null)isolate.close();sandbox.close();executor.shutdownNow();}
    }

    @Test public void sandboxEngineRoutesPluginRequestThroughHostBrokerChannel() throws Exception {
        Assume.assumeTrue(JavaScriptSandbox.isSupported());
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        JavaScriptSandbox probe=JavaScriptSandbox.createConnectedInstanceAsync(context).get(15,TimeUnit.SECONDS);
        boolean features=probe.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_MESSAGE_PORTS)
            &&probe.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN)
            &&probe.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_ISOLATE_MAX_HEAP_SIZE)
            &&probe.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_EVALUATE_WITHOUT_TRANSACTION_LIMIT)
            &&probe.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_ISOLATE_TERMINATION);
        probe.close();Assume.assumeTrue(features);
        File dir=new File(context.getFilesDir(),"syntax-runtime-device-test");assertTrue(dir.mkdirs()||dir.isDirectory());
        File entry=new File(dir,"entry.js");
        String source="globalThis.__syntaxOnLifecycleEvent = function(e) { if(e.event === 'lifecycle.start') { __syntaxHost.request('health.summary.read', {}).then(r => { globalThis.__syntaxTestStatus = r.result.overallStatus; }); } };";
        Files.write(entry.toPath(),source.getBytes(StandardCharsets.UTF_8));
        PluginRuntimeEngine engine=new AndroidXJavaScriptRuntimeFactory(context).create("test.plugin",dir,entry);
        CountDownLatch request=new CountDownLatch(1);
        try{
            engine.prepare(message->{
                try{
                    assertEquals("health.summary.read",message.getString("method"));
                    request.countDown();
                    return new JSONObject().put("protocol","syntax.plugin/1").put("type","response")
                        .put("id",message.getString("id")).put("ok",true)
                        .put("result",new JSONObject().put("schemaVersion",1).put("checkedAt","2026-12-25T12:00:00Z")
                            .put("overallStatus","ok").put("subsystems",new org.json.JSONArray()
                                .put(new JSONObject().put("id","browser").put("status","ok"))));
                }catch(Exception error){throw new IllegalStateException(error);}
            });
            engine.start(new JSONObject().put("protocol","syntax.plugin/1").put("type","event").put("event","lifecycle.start")
                .put("params",new JSONObject().put("hostApiVersion","1.0.0").put("pluginVersion","1.0.0")
                    .put("grantedCapabilities",new org.json.JSONArray().put(new JSONObject().put("id","health.summary.read").put("version",1)))
                    .put("sessionContext","test-session-context-1234")));
            assertTrue("Plugin host request should reach native broker channel",request.await(5,TimeUnit.SECONDS));
        }finally{engine.terminate();}
        assertTrue(engine.isTerminated());
        Files.deleteIfExists(entry.toPath());Files.deleteIfExists(dir.toPath());
    }
}
