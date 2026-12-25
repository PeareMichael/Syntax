package com.pearemichael.syntax.plugin;

import android.content.Context;
import android.os.Build;
import android.os.Looper;
import android.util.Base64;
import androidx.javascriptengine.IsolateStartupParameters;
import androidx.javascriptengine.JavaScriptIsolate;
import androidx.javascriptengine.JavaScriptSandbox;
import androidx.javascriptengine.Message;
import androidx.javascriptengine.MessagePort;
import androidx.javascriptengine.MessagePortClient;
import com.google.common.util.concurrent.ListenableFuture;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;

/** One dedicated AndroidX JavaScriptSandbox process per plugin; no WebView/native object bridge. */
public final class AndroidXPluginRuntimeEngine implements PluginRuntimeEngine {
    private static final long START_TIMEOUT_SECONDS=15L;
    private static final long MAX_HEAP_BYTES=32L*1024L*1024L;
    private final Context appContext;
    public AndroidXPluginRuntimeEngine(Context context) {
        if(context==null) throw new IllegalArgumentException("context is required");
        appContext=context.getApplicationContext();
    }
    @Override public PluginRuntime start(VerifiedPluginArtifact artifact,MessageHandler handler)throws Exception {
        if(artifact==null||handler==null) throw new IllegalArgumentException("artifact and handler required");
        if(Looper.myLooper()==Looper.getMainLooper()) throw new IllegalStateException("Runtime startup must not block main thread");
        if(Build.VERSION.SDK_INT<Build.VERSION_CODES.Q||!JavaScriptSandbox.isSupported())
            throw new UnsupportedOperationException("Dedicated JavaScriptSandbox unavailable");
        ListenableFuture<JavaScriptSandbox> future=JavaScriptSandbox.createDedicatedSandboxAsync(appContext);
        JavaScriptSandbox sandbox=future.get(START_TIMEOUT_SECONDS,TimeUnit.SECONDS);
        JavaScriptIsolate isolate=null; ExecutorService messageExecutor=null;
        try {
            if(!sandbox.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_MESSAGE_PORTS)
                    ||!sandbox.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_ISOLATE_TERMINATION)
                    ||!sandbox.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN)
                    ||!sandbox.isFeatureSupported(JavaScriptSandbox.JS_FEATURE_ISOLATE_MAX_HEAP_SIZE))
                throw new UnsupportedOperationException("Required sandbox features unavailable");
            IsolateStartupParameters limits=new IsolateStartupParameters();
            limits.setMaxHeapSizeBytes(MAX_HEAP_BYTES);
            isolate=sandbox.createIsolate(limits);
            final JavaScriptIsolate activeIsolate=isolate;
            final AtomicBoolean closed=new AtomicBoolean(false);
            messageExecutor=new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(16),
                r->{Thread t=new Thread(r,"syntax-plugin-message-broker");t.setDaemon(true);return t;},
                new ThreadPoolExecutor.CallerRunsPolicy());
            final ExecutorService executor=messageExecutor;
            final MessagePort[] portRef=new MessagePort[1];
            final String portName="syntax_"+UUID.randomUUID().toString().replace("-","");
            MessagePort port=isolate.createMessageChannel(portName,executor,new MessagePortClient(){
                @Override public void onMessage(Message message){
                    if(closed.get()||message.getType()!=Message.TYPE_STRING)return;
                    try{
                        String raw=message.getString();
                        if(raw==null||raw.getBytes(StandardCharsets.UTF_8).length>PluginHostBroker.MAX_MESSAGE_BYTES)return;
                        String response=handler.onPluginMessage(raw);
                        if(response==null||response.getBytes(StandardCharsets.UTF_8).length>PluginHostBroker.MAX_MESSAGE_BYTES)return;
                        MessagePort target=portRef[0];
                        if(!closed.get()&&target!=null)target.postMessage(Message.createStringMessage(response));
                    }catch(RuntimeException ignored){}
                }
            });
            portRef[0]=port;
            String nonce=UUID.randomUUID().toString().replace("-","");
            String source=Base64.encodeToString(artifact.entrypoint.getBytes(StandardCharsets.UTF_8),Base64.NO_WRAP);
            String script="(async()=>{const p=await android.getNamedPort('"+portName+"');"
                +"let started=false;let eventHandler=null;"
                +"globalThis.syntaxHost=Object.freeze({request:(m)=>{if(started&&typeof m==='string')p.postMessage(m);},"
                +"onEvent:(fn)=>{if(typeof fn==='function')eventHandler=fn;}});"
                +"p.onmessage=(e)=>{if(typeof e.data!=='string')return;let v;try{v=JSON.parse(e.data)}catch(_){return;}"
                +"if(!started){if(v&&v.type==='event'&&v.event==='lifecycle.start'){started=true;"
                +"try{(new Function(atob('"+source+"')))()}catch(_){}}return;}"
                +"if(eventHandler){try{eventHandler(v)}catch(_){}}};return '__SYNTAX_READY_"+nonce+"__';})()";
            if(script.getBytes(StandardCharsets.UTF_8).length>VerifiedPluginArtifact.MAX_ENTRYPOINT_BYTES*2)
                throw new IllegalArgumentException("Plugin bootstrap exceeds size limit");
            String ready=isolate.evaluateJavaScriptAsync(script).get(START_TIMEOUT_SECONDS,TimeUnit.SECONDS);
            if(!("__SYNTAX_READY_"+nonce+"__").equals(ready))throw new IllegalStateException("Plugin channel did not initialise");
            final MessagePort activePort=port;
            return new PluginRuntime(){
                @Override public void sendHostEvent(String json){
                    if(!closed.get()&&json!=null&&json.getBytes(StandardCharsets.UTF_8).length<=PluginHostBroker.MAX_MESSAGE_BYTES)
                        activePort.postMessage(Message.createStringMessage(json));
                }
                @Override public void close(){
                    if(!closed.compareAndSet(false,true))return;
                    try{activePort.close();}catch(RuntimeException ignored){}
                    try{activeIsolate.close();}catch(RuntimeException ignored){}
                    try{sandbox.close();}catch(RuntimeException ignored){}
                    executor.shutdownNow();
                }
            };
        }catch(Exception failure){
            if(isolate!=null)try{isolate.close();}catch(RuntimeException ignored){}
            try{sandbox.close();}catch(RuntimeException ignored){}
            if(messageExecutor!=null)messageExecutor.shutdownNow();
            throw failure;
        }
    }
}
