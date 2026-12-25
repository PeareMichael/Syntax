package com.pearemichael.syntax.plugin.runtime;

import android.content.Context;
import android.os.Build;
import android.os.Looper;
import androidx.javascriptengine.IsolateStartupParameters;
import androidx.javascriptengine.JavaScriptIsolate;
import androidx.javascriptengine.JavaScriptSandbox;
import androidx.javascriptengine.Message;
import androidx.javascriptengine.MessagePort;
import androidx.javascriptengine.MessagePortClient;
import org.json.JSONObject;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Dedicated AndroidX JavaScriptSandbox process per plugin. No WebView bridge or shared runtime fallback. */
public final class AndroidXJavaScriptRuntimeFactory implements PluginRuntimeManager.RuntimeFactory {
    private static final long MAX_HEAP_BYTES=32L*1024L*1024L;
    private static final int MAX_ENTRY_BYTES=5*1024*1024;
    private final Context context;
    public AndroidXJavaScriptRuntimeFactory(Context context){
        if(context==null)throw new IllegalArgumentException("context required");
        this.context=context.getApplicationContext();
    }
    @Override public PluginRuntimeEngine create(String pluginId,File packageDirectory,File entryPoint)throws Exception{
        if(Looper.myLooper()==Looper.getMainLooper())throw new IllegalStateException("Plugin runtime creation must not run on UI thread");
        if(Build.VERSION.SDK_INT<Build.VERSION_CODES.Q||!JavaScriptSandbox.isSupported())
            throw new UnsupportedOperationException("Dedicated JavaScriptSandbox is unavailable on this device");
        if(entryPoint==null||!entryPoint.isFile()||entryPoint.length()<1||entryPoint.length()>MAX_ENTRY_BYTES||Files.isSymbolicLink(entryPoint.toPath()))
            throw new SecurityException("Plugin entry point is not a bounded regular file");
        JavaScriptSandbox sandbox=JavaScriptSandbox.createDedicatedSandboxAsync(context).get(15,TimeUnit.SECONDS);
        try{
            require(sandbox,JavaScriptSandbox.JS_FEATURE_MESSAGE_PORTS);
            require(sandbox,JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN);
            require(sandbox,JavaScriptSandbox.JS_FEATURE_ISOLATE_MAX_HEAP_SIZE);
            require(sandbox,JavaScriptSandbox.JS_FEATURE_EVALUATE_WITHOUT_TRANSACTION_LIMIT);
            require(sandbox,JavaScriptSandbox.JS_FEATURE_ISOLATE_TERMINATION);
            IsolateStartupParameters limits=new IsolateStartupParameters();
            limits.setMaxHeapSizeBytes(MAX_HEAP_BYTES);
            limits.setMaxEvaluationReturnSizeBytes(32*1024);
            JavaScriptIsolate isolate=sandbox.createIsolate(limits);
            return new Engine(sandbox,isolate,entryPoint);
        }catch(Exception failure){sandbox.close();throw failure;}
    }
    private static void require(JavaScriptSandbox sandbox,String feature){
        if(!sandbox.isFeatureSupported(feature))throw new UnsupportedOperationException("Required sandbox feature unavailable: "+feature);
    }

    private static final class Engine implements PluginRuntimeEngine{
        private final JavaScriptSandbox sandbox;
        private final JavaScriptIsolate isolate;
        private final File entryPoint;
        private volatile boolean terminated,prepared,started;
        private volatile MessagePort port;
        private volatile HostChannel host;
        private volatile Runnable terminationListener;
        private final ExecutorService messages=new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(16),r->{Thread t=new Thread(r,"syntax-plugin-broker");t.setDaemon(true);return t;},
            (task,executor)->{if(!terminated)terminate();});
        Engine(JavaScriptSandbox sandbox,JavaScriptIsolate isolate,File entryPoint){
            this.sandbox=sandbox;this.isolate=isolate;this.entryPoint=entryPoint;
            isolate.addOnTerminatedCallback(messages,info->{
                terminated=true;MessagePort current=port;port=null;
                if(current!=null)try{current.close();}catch(RuntimeException ignored){}
                Runnable callback=terminationListener;if(callback!=null)callback.run();
            });
        }
        @Override public void setTerminationListener(Runnable listener){
            terminationListener=listener;if(terminated&&listener!=null)listener.run();
        }
        @Override public synchronized void prepare(HostChannel host)throws Exception{
            if(terminated||prepared||host==null)throw new IllegalStateException("Runtime cannot be prepared");
            this.host=host;
            port=isolate.createMessageChannel("syntaxHost",messages,new MessagePortClient(){
                @Override public void onMessage(Message message){
                    MessagePort current=port;if(terminated||!started||current==null)return;
                    if(message.getType()!=Message.TYPE_STRING){terminate();return;}
                    String raw=message.getString();
                    if(raw.getBytes(StandardCharsets.UTF_8).length>32*1024){terminate();return;}
                    try{
                        JSONObject request=StrictJsonParser.parseObject(raw,32*1024);
                        JSONObject response=Engine.this.host.request(request);
                        if(response==null)throw new IllegalStateException("Broker returned no response");
                        current.postMessage(Message.createStringMessage(response.toString()));
                    }catch(Exception failure){terminate();}
                }
            });
            String bootstrap="(async function(){const p=await android.getNamedPort('syntaxHost');const pending=new Map();let n=0;"
                +"p.onmessage=(e)=>{let r;try{r=JSON.parse(e.data)}catch(_){return}const w=pending.get(r.id);if(!w)return;pending.delete(r.id);"
                +"if(r.ok)w.resolve(r);else{const x=new Error(r.error&&r.error.message||'Host request failed');x.code=r.error&&r.error.code||'INTERNAL_ERROR';w.reject(x)}};"
                +"Object.defineProperty(globalThis,'__syntaxHost',{value:Object.freeze({request:(method,params={})=>new Promise((resolve,reject)=>{"
                +"if(++n>999999)throw new Error('Request limit reached');const id='r-'+String(n).padStart(6,'0');pending.set(id,{resolve,reject});"
                +"p.postMessage(JSON.stringify({protocol:'syntax.plugin/1',type:'request',id,method,params}))})}),writable:false,configurable:false});"
                +"globalThis.__syntaxLifecycleStart=null;globalThis.__syntaxOnLifecycleEvent=null;return 'READY'})()";
            await(isolate.evaluateJavaScriptAsync(bootstrap),5000);
            prepared=true;
        }
        @Override public synchronized void start(JSONObject lifecycleStart)throws Exception{
            if(terminated||!prepared||started||lifecycleStart==null)throw new IllegalStateException("Runtime is not prepared");
            String source=readUtf8(entryPoint);
            String assignment="globalThis.__syntaxLifecycleStart=JSON.parse("+JSONObject.quote(lifecycleStart.toString())+");";
            started=true;
            try{
                await(isolate.evaluateJavaScriptAsync(assignment+source+"\n; if(typeof globalThis.__syntaxOnLifecycleEvent==='function') globalThis.__syntaxOnLifecycleEvent(globalThis.__syntaxLifecycleStart); 'STARTED';"),10000);
            }catch(Exception failure){started=false;throw failure;}
        }
        @Override public synchronized void stop(JSONObject event)throws Exception{
            if(terminated||!started)return;
            String script="if(typeof globalThis.__syntaxOnLifecycleEvent==='function')globalThis.__syntaxOnLifecycleEvent(JSON.parse("+JSONObject.quote(event.toString())+"));'STOPPING';";
            try{await(isolate.evaluateJavaScriptAsync(script),500);}catch(Exception ignored){}
        }
        @Override public synchronized void terminate(){
            if(terminated)return;terminated=true;
            MessagePort current=port;port=null;if(current!=null)try{current.close();}catch(RuntimeException ignored){}
            try{isolate.close();}catch(RuntimeException ignored){}
            try{sandbox.close();}catch(RuntimeException ignored){}
            messages.shutdownNow();
        }
        @Override public boolean isTerminated(){return terminated;}
        private static String readUtf8(File file)throws Exception{
            byte[] bytes=Files.readAllBytes(file.toPath());
            if(bytes.length<1||bytes.length>MAX_ENTRY_BYTES)throw new SecurityException("Entry point size outside limit");
            try{return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();}
            catch(CharacterCodingException invalid){throw new SecurityException("Entry point is not strict UTF-8",invalid);}
        }
        private static void await(java.util.concurrent.Future<String> future,long timeoutMs)throws Exception{
            future.get(timeoutMs,TimeUnit.MILLISECONDS);
        }
    }
}
