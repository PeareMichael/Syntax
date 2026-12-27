package com.pearemichael.syntax.plugin;

import android.content.Context;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Host-only PMS composition boundary. The app supplies its real UI presenter and explicitly
 * consent-gated health projection; plugins never construct or replace either dependency.
 */
public final class PluginRuntimeCompositionRoot implements AutoCloseable {
    private final Context app;
    private final PluginCapabilityEnforcer enforcer;
    private final PluginHostOperationBroker broker;
    private final Map<String,PluginCapabilityEnforcer.Session> sessions=new ConcurrentHashMap<>();
    private final Map<String,AndroidXPluginRuntime> runtimes=new ConcurrentHashMap<>();

    public PluginRuntimeCompositionRoot(Context context,PluginCapabilityEnforcer enforcer,
            PluginHostHandlerRegistry.PanelPresenter panels,
            PluginHostHandlerRegistry.HealthSummaryProvider health) {
        if(context==null||enforcer==null)throw new IllegalArgumentException("Host context and enforcer required");
        this.app=context.getApplicationContext();this.enforcer=enforcer;
        PluginHostHandlerRegistry registry=new PluginHostHandlerRegistry(app,panels,health);
        this.broker=new PluginHostOperationBroker(enforcer,registry.createHandlers());
    }

    /** Admission always starts from the host's current installed package and trust verifier. */
    public synchronized AndroidXPluginRuntime start(String pluginId,VerifiedPluginEntrypoint entrypoint)
            throws Exception {
        if(pluginId==null||entrypoint==null||!pluginId.equals(entrypoint.pluginId))
            throw new IllegalArgumentException("Plugin identity mismatch");
        if(runtimes.containsKey(pluginId))throw new IllegalStateException("Plugin already running");
        PluginCapabilityEnforcer.Session session=enforcer.openSession(pluginId);
        if(session==null)throw new SecurityException("Plugin is not currently trusted and enabled");
        try {
            AndroidXPluginRuntime runtime=AndroidXPluginRuntime.start(app,enforcer,session,broker,entrypoint);
            sessions.put(pluginId,session);runtimes.put(pluginId,runtime);return runtime;
        } catch(Exception failure) {
            session.close();broker.closeSession(session);throw failure;
        }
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

    public synchronized void stop(String pluginId,String reason) {
        PluginCapabilityEnforcer.Session session=sessions.remove(pluginId);
        AndroidXPluginRuntime runtime=runtimes.remove(pluginId);
        if(session!=null){broker.closeSession(session);session.close();}
        if(runtime!=null)runtime.stop(reason);
    }

    @Override public synchronized void close() {
        for(String id:new java.util.ArrayList<>(sessions.keySet()))stop(id,"host_shutdown");
    }
}
