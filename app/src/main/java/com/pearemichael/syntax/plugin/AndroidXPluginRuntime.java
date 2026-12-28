package com.pearemichael.syntax.plugin;

import android.content.Context;

import androidx.javascriptengine.IsolateStartupParameters;
import androidx.javascriptengine.JavaScriptIsolate;
import androidx.javascriptengine.JavaScriptSandbox;
import androidx.javascriptengine.Message;
import androidx.javascriptengine.MessagePort;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * AndroidX JavaScriptEngine 1.1.1 adapter. A runtime is created only for a host-authenticated
 * session and only when memory limits, message ports and active-evaluation termination exist.
 * The entry source remains untrusted and executes only inside the isolated process.
 */
public final class AndroidXPluginRuntime implements AutoCloseable {
    public static final long MAX_HEAP_BYTES = PluginRuntimeResourcePolicy.MAX_HEAP_BYTES;
    public static final int MAX_ENTRY_BYTES = PluginRuntimeResourcePolicy.MAX_ENTRY_BYTES;
    private static final String PORT_NAME = "syntaxPluginHostV1";
    private static volatile AndroidXPluginRuntime activeRuntime;
    private static final PluginRuntimeStartGate START_GATE = new PluginRuntimeStartGate();

    static long beginStart(String pluginId) { return START_GATE.beginStart(pluginId); }
    static boolean isStartCurrent(String pluginId, long generation) {
        return START_GATE.isCurrent(pluginId, generation);
    }
    public static void beginLifecycleTransition(String pluginId) {
        START_GATE.beginLifecycleTransition(pluginId);
    }
    public static void endLifecycleTransition(String pluginId) {
        START_GATE.endLifecycleTransition(pluginId);
    }
    private static final ScheduledExecutorService TERMINATOR=java.util.concurrent.Executors.newSingleThreadScheduledExecutor(task->{
        Thread thread=new Thread(task,"syntax-plugin-terminator");thread.setDaemon(true);return thread;
    });
    private static final String BOOTSTRAP =
            "(async function(){const p=await android.getNamedPort('" + PORT_NAME + "');"
            + "const pending=new Map();let seq=0;"
            + "const events=new Map();const queued=[];p.onmessage=e=>{let m;try{m=JSON.parse(e.data)}catch(_){return}"
            + "if(m&&m.type==='event'&&typeof m.event==='string'){const f=events.get(m.event);if(f)try{f(m.params||{})}catch(_){ }else if(queued.length<" + PluginRuntimeResourcePolicy.MAX_CALLBACK_QUEUE + ")queued.push(m);else p.postMessage(JSON.stringify({type:'runtime_error',code:'RESOURCE_LIMIT'}));return}"
            + "if(m&&m.type==='response'&&typeof m.id==='string'&&pending.has(m.id)){const r=pending.get(m.id);"
            + "pending.delete(m.id);m.ok?r.resolve(m.result):r.reject(Object.assign(new Error('HOST_OPERATION_FAILED'),{code:m.error&&m.error.code}));}};"
            + "Object.defineProperty(globalThis,'syntaxHost',{value:Object.freeze({"
            + "request:(method,params)=>new Promise((resolve,reject)=>{const id='js-'+(++seq);pending.set(id,{resolve,reject});"
            + "p.postMessage(JSON.stringify({protocol:'syntax.plugin/1',type:'request',id,method,params:params||{}}));}),"
            + "on:(event,handler)=>{if(typeof event!=='string'||typeof handler!=='function')throw new TypeError('invalid event handler');events.set(event,handler);for(let i=queued.length-1;i>=0;i--){const m=queued[i];if(m.event===event){queued.splice(i,1);try{handler(m.params||{})}catch(_){ }}}}),"
            + "writable:false,configurable:false});})();";

    private final JavaScriptSandbox sandbox;
    private final JavaScriptIsolate isolate;
    private final MessagePort port;
    private final PluginCapabilityEnforcer.Session session;
    private final PluginHostOperationBroker broker;
    private final ExecutorService callbacks;
    private volatile boolean closed;
    private volatile boolean lifecycleStarted;
    // Published runtime ownership begins during bootstrap so lifecycle stop can cancel startup,
    // but UI/status callers must not report it active until the entrypoint has completed.
    private volatile boolean startupComplete;
    private volatile boolean resourcesTerminated;

    private AndroidXPluginRuntime(JavaScriptSandbox sandbox,JavaScriptIsolate isolate,
            MessagePort port,PluginCapabilityEnforcer.Session session,PluginHostOperationBroker broker,
            ExecutorService callbacks){
        this.sandbox=sandbox;this.isolate=isolate;this.port=port;this.session=session;this.broker=broker;
        this.callbacks=callbacks;
    }

    /** Blocking startup intended for a host-owned worker thread, never the UI thread. */
    public static synchronized AndroidXPluginRuntime start(Context context,
            PluginCapabilityEnforcer enforcer, PluginCapabilityEnforcer.Session authenticatedSession,
            PluginHostOperationBroker broker,VerifiedPluginEntrypoint verifiedEntrypoint) throws Exception {
        if (authenticatedSession == null) {
            throw new IllegalArgumentException("Authenticated plugin session is required");
        }
        long generation = beginStart(authenticatedSession.pluginId);
        return start(context, enforcer, authenticatedSession, broker, verifiedEntrypoint, generation);
    }

    /** Startup carrying the admission token issued by the host composition root. */
    static synchronized AndroidXPluginRuntime start(Context context,
            PluginCapabilityEnforcer enforcer, PluginCapabilityEnforcer.Session authenticatedSession,
            PluginHostOperationBroker broker,VerifiedPluginEntrypoint verifiedEntrypoint,
            long startGeneration) throws Exception {
        if(activeRuntime!=null)
            throw new IllegalStateException("Only one active plugin runtime is permitted");
        if(authenticatedSession!=null
                && !isStartCurrent(authenticatedSession.pluginId, startGeneration))
            throw new java.util.concurrent.CancellationException("Plugin start was cancelled by a lifecycle transition");
        if(context==null||enforcer==null||authenticatedSession==null||authenticatedSession.isClosed()
                ||broker==null||verifiedEntrypoint==null
                ||!authenticatedSession.isBoundTo(verifiedEntrypoint.pluginId,verifiedEntrypoint.version)
                ||!broker.isBoundTo(enforcer))
            throw new IllegalArgumentException("Missing or mismatched verified runtime inputs");
        String verifiedEntrySource=verifiedEntrypoint.sourceForRuntime();
        byte[] source=verifiedEntrySource.getBytes(StandardCharsets.UTF_8);
        if(!PluginRuntimeResourcePolicy.isValidEntryLength(source.length))throw new IllegalArgumentException("Plugin entrypoint size limit");
        if(!JavaScriptSandbox.isSupported())throw new IllegalStateException("Isolated JavaScript runtime unsupported");
        JavaScriptSandbox sandbox=null;JavaScriptIsolate isolate=null;MessagePort port=null;
        java.util.concurrent.Future<JavaScriptSandbox> sandboxFuture=null;
        java.util.concurrent.Future<String> bootstrapFuture=null;
        java.util.concurrent.Future<String> entrypointFuture=null;
        AtomicReference<AndroidXPluginRuntime> runtimeRef=new AtomicReference<>();
        AtomicBoolean callbackOverflow=new AtomicBoolean(false);
        ExecutorService callbacks=PluginRuntimeCallbackExecutor.create(()->{
            callbackOverflow.set(true);
            AndroidXPluginRuntime active=runtimeRef.get();
            if(active!=null)active.failClosed();
        });
        try{
            sandboxFuture=JavaScriptSandbox.createConnectedInstanceAsync(context.getApplicationContext());
            sandbox=sandboxFuture.get(PluginRuntimeResourcePolicy.SANDBOX_CONNECT_TIMEOUT_MS,TimeUnit.MILLISECONDS);
            java.util.Set<String> features=new java.util.HashSet<>();
            for(String feature:new String[]{JavaScriptSandbox.JS_FEATURE_ISOLATE_MAX_HEAP_SIZE,
                    JavaScriptSandbox.JS_FEATURE_ISOLATE_TERMINATION,
                    JavaScriptSandbox.JS_FEATURE_MESSAGE_PORTS,
                    JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN}) {
                if(sandbox.isFeatureSupported(feature))features.add(feature);
            }
            if(!PluginRuntimeFeatureGate.supportsAll(features))
                throw new IllegalStateException("Required isolated runtime features are unavailable");
            IsolateStartupParameters settings=new IsolateStartupParameters();
            settings.setMaxHeapSizeBytes(MAX_HEAP_BYTES);
            isolate=sandbox.createIsolate(settings);
            final AndroidXPluginRuntime[] holder=new AndroidXPluginRuntime[1];
            final JavaScriptIsolate activeIsolate=isolate;
            port=isolate.createMessageChannel(PORT_NAME,callbacks,message->{
                        AndroidXPluginRuntime runtime=holder[0];
                        if(runtime!=null)runtime.onMessage(message);
                    });
            AndroidXPluginRuntime runtime=new AndroidXPluginRuntime(sandbox,isolate,port,
                    authenticatedSession,broker,callbacks);
            holder[0]=runtime;
            runtimeRef.set(runtime);
            activeRuntime=runtime;
            if(callbackOverflow.get())throw new IllegalStateException("Runtime callback queue overflowed");
            isolate.addOnTerminatedCallback(runtime.callbacks,termination->runtime.failClosed());
            // Promise-return support is mandatory: this waits until getNamedPort and its
            // onmessage handler are installed before any plugin entrypoint is evaluated.
            bootstrapFuture=isolate.evaluateJavaScriptAsync(BOOTSTRAP);
            bootstrapFuture.get(PluginRuntimeResourcePolicy.BOOTSTRAP_TIMEOUT_MS,TimeUnit.MILLISECONDS);
            if(runtime.closed||authenticatedSession.isClosed()||!isStartCurrent(authenticatedSession.pluginId, startGeneration))
                throw new IllegalStateException("Plugin session closed during startup");
            // Recheck package bytes and current publisher trust immediately before execution.
            enforcer.grantedCapabilities(authenticatedSession);
            runtime.sendEvent("lifecycle.start",runtime.startParams(enforcer));
            runtime.lifecycleStarted=true;
            if(runtime.closed||authenticatedSession.isClosed()||!isStartCurrent(authenticatedSession.pluginId, startGeneration))
                throw new IllegalStateException("Plugin start cancelled before entrypoint evaluation");
            entrypointFuture=isolate.evaluateJavaScriptAsync(verifiedEntrySource);
            entrypointFuture.get(PluginRuntimeResourcePolicy.ENTRYPOINT_TIMEOUT_MS,TimeUnit.MILLISECONDS);
            if(runtime.closed||authenticatedSession.isClosed()||!isStartCurrent(authenticatedSession.pluginId, startGeneration))
                throw new IllegalStateException("Plugin session closed during startup");
            runtime.startupComplete=true;
            return runtime;
        }catch(Exception failure){
            PluginRuntimeStartupCancellation.cancelPending(sandboxFuture,bootstrapFuture,entrypointFuture);
            AndroidXPluginRuntime active=runtimeRef.get();
            if(active!=null){active.closed=true;broker.closeSession(authenticatedSession);}
            synchronized(AndroidXPluginRuntime.class){if(activeRuntime==active)activeRuntime=null;}
            if(port!=null)try{port.close();}catch(RuntimeException ignored){}
            if(isolate!=null)try{isolate.close();}catch(RuntimeException ignored){}
            if(sandbox!=null)try{sandbox.close();}catch(RuntimeException ignored){}
            callbacks.shutdownNow();
            if(active!=null)active.resourcesTerminated=true;
            throw failure;
        }
    }

    private static void require(JavaScriptSandbox sandbox,String feature){
        if(!sandbox.isFeatureSupported(feature))throw new IllegalStateException("Required runtime feature unavailable: "+feature);
    }

    private void onMessage(Message message){
        if(closed||session.isClosed())return;
        if(!lifecycleStarted){failClosed();return;}
        if(message.getType()!=Message.TYPE_STRING){failClosed();return;}
        try{
            String payload=message.getString();
            PluginProtocolJson.Request request=PluginProtocolJson.parseRequest(payload);
            ScheduledFuture<?> deadline=TERMINATOR.schedule(()->stop("runtime_failure"),10,TimeUnit.SECONDS);
            try {
                PluginHostOperationBroker.Response response=broker.dispatch(session,request.id,request.method,request.params);
                String encoded=PluginProtocolJson.encodeResponse(response);
                if(!closed)port.postMessage(Message.createStringMessage(encoded));
            } finally { deadline.cancel(false); }
        }catch(RuntimeException invalid){
            failClosed();
        }
    }

    private Map<String,Object> startParams(PluginCapabilityEnforcer enforcer) throws java.io.IOException {
        java.util.List<Map<String,Object>> grants=new java.util.ArrayList<>();
        for(Map.Entry<String,Integer> entry:enforcer.grantedCapabilities(session).entrySet()) {
            Map<String,Object> item=new java.util.LinkedHashMap<>();item.put("id",entry.getKey());item.put("version",entry.getValue());grants.add(item);
        }
        Map<String,Object> params=new java.util.LinkedHashMap<>();
        params.put("hostApiVersion","1.0.0");params.put("pluginVersion",session.getPluginVersion());
        params.put("grantedCapabilities",grants);params.put("sessionContext",java.util.UUID.randomUUID().toString());
        return params;
    }
    private void sendEvent(String event,Map<String,Object> params) {
        port.postMessage(Message.createStringMessage(PluginProtocolJson.encodeEvent(event,params)));
    }

    /** Read-only runtime support probe; it never creates a sandbox or evaluates plugin code. */
    public static boolean isRuntimeSupported() {
        return JavaScriptSandbox.isSupported();
    }

    /** True only while the isolated runtime has completed startup and remains open. */
    public static boolean isRuntimeActive() {
        AndroidXPluginRuntime current=activeRuntime;
        return current!=null && current.startupComplete && !current.closed;
    }

    /** True only when the completed runtime belongs to the requested plugin identity. */
    public static boolean isRuntimeActive(String pluginId) {
        if (pluginId == null || pluginId.isEmpty()) return false;
        AndroidXPluginRuntime current=activeRuntime;
        return current!=null && current.session!=null
                && pluginId.equals(current.session.pluginId)
                && current.startupComplete && !current.closed;
    }

    /** Stop is fail-closed: notify, revoke the session immediately, then terminate the process. */
    /** Invalidate any startup token before stopping a published runtime. */
    public static void stopPlugin(String pluginId,String reason) {
        if(pluginId==null)return;
        START_GATE.cancel(pluginId);
        AndroidXPluginRuntime current=activeRuntime;
        if(current!=null && current.session!=null && current.session.pluginId.equals(pluginId))
            current.stop(reason);
    }

    public synchronized void stop(){ stop("host_shutdown"); }
    public synchronized void stop(String reason){
        if(closed)return;
        if(!java.util.Arrays.asList("user_disabled","user_stopped","permission_revoked","publisher_trust_revoked","host_shutdown",
                "update","uninstall","runtime_failure","resource_limit").contains(reason))
            throw new IllegalArgumentException("Invalid lifecycle stop reason");
        closed=true;
        try {
            Map<String,Object> params=Collections.<String,Object>singletonMap("reason",reason);
            port.postMessage(Message.createStringMessage(PluginProtocolJson.encodeEvent("lifecycle.stop",params)));
        } catch(RuntimeException ignored) {}
        broker.closeSession(session);
        TERMINATOR.schedule(this::terminateResources,250,TimeUnit.MILLISECONDS);
    }
    private synchronized void terminateResources(){
        try{port.close();}catch(RuntimeException ignored){}
        try{isolate.close();}catch(RuntimeException ignored){}
        try{sandbox.close();}catch(RuntimeException ignored){}
        callbacks.shutdownNow();
        synchronized(AndroidXPluginRuntime.class){if(activeRuntime==this)activeRuntime=null;}
        resourcesTerminated=true;
    }
    boolean isResourcesTerminated(){return resourcesTerminated;}
    private void failClosed(){stop("runtime_failure");}
    @Override public void close(){stop();}
    public boolean isClosed(){return closed;}
}
