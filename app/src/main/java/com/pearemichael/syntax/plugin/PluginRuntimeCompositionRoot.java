package com.pearemichael.syntax.plugin;

import android.content.Context;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Host-only PMS composition boundary. The app supplies host-owned UI and health adapters plus
 * a one-shot explicit-run authorizer. Metadata enablement alone can never start plugin code.
 */
public final class PluginRuntimeCompositionRoot implements AutoCloseable {
    private final Context app;
    private final PluginCapabilityEnforcer enforcer;
    private final PluginHostOperationBroker broker;
    private final ExplicitRunAuthorizer runAuthorizer;
    private volatile boolean closed;

    /** Must consume a one-shot approval created only by a direct, explicit user Run action. */
    public interface ExplicitRunAuthorizer {
        boolean consumeApproval(String pluginId, String version);
    }
    private final Map<String,PluginCapabilityEnforcer.Session> sessions=new ConcurrentHashMap<>();
    private final Map<String,AndroidXPluginRuntime> runtimes=new ConcurrentHashMap<>();
    private final Set<String> starting=new java.util.concurrent.CopyOnWriteArraySet<>();

    public PluginRuntimeCompositionRoot(Context context,PluginCapabilityEnforcer enforcer,
            PluginHostOperationRegistry.PanelPresenter panels,
            PluginHostOperationRegistry.HealthSummaryProvider health,
            ExplicitRunAuthorizer runAuthorizer) {
        if(context==null||enforcer==null||panels==null||health==null||runAuthorizer==null)
            throw new IllegalArgumentException("Host context, enforcer, UI, health and explicit-run authorization are required");
        this.app=context.getApplicationContext();this.enforcer=enforcer;this.runAuthorizer=runAuthorizer;
        PluginHostOperationRegistry registry=new PluginHostOperationRegistry(app,panels,health);
        this.broker=new PluginHostOperationBroker(enforcer,registry.createHandlers());
    }

    /** Admission always starts from the host's current installed package and trust verifier. */
    public synchronized AndroidXPluginRuntime start(String pluginId,VerifiedPluginEntrypoint entrypoint)
            throws Exception {
        if(closed)throw new IllegalStateException("PMS runtime host is closed");
        if(pluginId==null||entrypoint==null||!pluginId.equals(entrypoint.pluginId))
            throw new IllegalArgumentException("Plugin identity mismatch");
        AndroidXPluginRuntime previous=runtimes.get(pluginId);
        if(previous!=null&&previous.isClosed()&&previous.isResourcesTerminated()
                &&runtimes.remove(pluginId,previous)) {
            PluginCapabilityEnforcer.Session staleSession=sessions.remove(pluginId);
            if(staleSession!=null)broker.closeSession(staleSession);
        }
        if(runtimes.containsKey(pluginId)||!starting.add(pluginId))
            throw new IllegalStateException("Plugin runtime is already running or starting");
        PluginCapabilityEnforcer.Session session=null;
        long startGeneration=-1L;
        try {
            // Capture a lifecycle generation before reading mutable package/permission state.
            startGeneration=AndroidXPluginRuntime.beginStart(pluginId);
            if(closed)throw new IllegalStateException("PMS runtime host is closed");
            PluginRecord current=enforcerRecord(pluginId);
            if(current==null||!current.version.equals(entrypoint.version))
                throw new SecurityException("Verified entrypoint is not the current installed plugin version");
            if(!runAuthorizer.consumeApproval(pluginId,current.version))
                throw new SecurityException("A fresh explicit user Run approval is required");
            if(!AndroidXPluginRuntime.isStartCurrent(pluginId,startGeneration))
                throw new java.util.concurrent.CancellationException("Plugin start was cancelled before session admission");
            session=enforcer.openSession(pluginId);
            if(session==null)throw new SecurityException("Plugin is not currently trusted and enabled");
            AndroidXPluginRuntime runtime=AndroidXPluginRuntime.start(
                    app,enforcer,session,broker,entrypoint,startGeneration);
            if(!AndroidXPluginRuntime.isStartCurrent(pluginId,startGeneration)) {
                runtime.stop("permission_revoked");
                throw new java.util.concurrent.CancellationException("Plugin start was cancelled before publication");
            }
            if(closed) {
                runtime.stop("host_shutdown");
                throw new IllegalStateException("PMS runtime host closed during startup");
            }
            sessions.put(pluginId,session);
            runtimes.put(pluginId,runtime);
            if(runtime.isClosed()) {
                sessions.remove(pluginId,session);
                runtimes.remove(pluginId,runtime);
                throw new java.util.concurrent.CancellationException("Plugin startup was cancelled by a lifecycle action");
            }
            return runtime;
        } catch(Exception failure) {
            if(session!=null){session.close();broker.closeSession(session);}
            throw failure;
        } finally {
            starting.remove(pluginId);
        }
    }

    private PluginRecord enforcerRecord(String pluginId) throws Exception {
        // The approval is version-bound by the authorizer; package admission independently
        // re-verifies the installed package, publisher trust, enabled state and current grants.
        return new LocalPluginRepository(app).get(pluginId);
    }

    /** Permission revocation is immediate: close the host session before terminating the isolate. */
    public synchronized void revoke(String pluginId,String capability) {
        PluginCapabilityEnforcer.Session session=sessions.get(pluginId);
        if(session==null)return;
        try {
            PluginCapabilityEnforcer.Decision stillAllowed=enforcer.authorize(session,capability,1);
            // The permission manager persists the denial before calling this method. A fresh
            // authorization therefore denies; close the complete session rather than retain
            // any stale capability snapshot.
            if(!stillAllowed.allowed)stop(pluginId,"permission_revoked");
        } catch(Exception failure) { stop(pluginId,"permission_revoked"); }
    }

    public void stop(String pluginId,String reason) {
        PluginCapabilityEnforcer.Session session=sessions.remove(pluginId);
        AndroidXPluginRuntime runtime=runtimes.remove(pluginId);
        // Also records a cancellation if sandbox creation is still in progress and no runtime
        // object has been published yet.
        AndroidXPluginRuntime.stopPlugin(pluginId,reason);
        if(session!=null){broker.closeSession(session);session.close();}
        if(runtime!=null&&!runtime.isClosed())runtime.stop(reason);
    }

    @Override public void close() {
        if(closed)return;
        closed=true;
        for(String id:new java.util.ArrayList<>(starting))stop(id,"host_shutdown");
        for(String id:new java.util.ArrayList<>(sessions.keySet()))stop(id,"host_shutdown");
    }
}
