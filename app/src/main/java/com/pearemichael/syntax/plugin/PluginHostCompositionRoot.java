package com.pearemichael.syntax.plugin;

import android.content.Context;
import java.io.IOException;
import java.util.Map;

/** Single production composition point for the protocol-v1 PMS host operations and lifecycle. */
public final class PluginHostCompositionRoot {
    private final PluginCapabilityEnforcer enforcer;
    private final PluginLifecycle lifecycle;
    private final PluginPermissionStore permissions;
    private final PluginHostOperationBroker broker;

    public PluginHostCompositionRoot(Context context,PluginRepository repository,
            PluginPermissionStore permissions,PluginCapabilityEnforcer enforcer,
            PluginHostOperationRegistry.PanelPresenter panels,
            PluginHostOperationRegistry.HealthSummaryProvider health) {
        if(context==null||repository==null||permissions==null||enforcer==null)
            throw new IllegalArgumentException("PMS host dependencies required");
        this.enforcer=enforcer;this.permissions=permissions;
        this.lifecycle=new PluginLifecycle(repository,permissions);
        PluginHostOperationRegistry registry=new PluginHostOperationRegistry(context,panels,health);
        Map<String,PluginHostOperationBroker.OperationHandler> handlers=registry.createHandlers();
        this.broker=new PluginHostOperationBroker(enforcer,handlers);
    }
    public PluginHostOperationBroker broker(){return broker;}
    public PluginCapabilityEnforcer enforcer(){return enforcer;}

    /** Disable and revoke the runtime before changing the authoritative metadata state. */
    public synchronized boolean disable(String pluginId)throws IOException {
        AndroidXPluginRuntime.stopPlugin(pluginId,"user_disabled");
        return lifecycle.disable(pluginId);
    }
    /** Revocation is persisted first (deny-by-default), then the active runtime is terminated. */
    public synchronized boolean revoke(String pluginId,String capability)throws IOException {
        boolean removed=permissions.remove(pluginId,capability);
        AndroidXPluginRuntime.stopPlugin(pluginId,"permission_revoked");
        return removed;
    }
    public synchronized boolean remove(String pluginId)throws IOException {
        AndroidXPluginRuntime.stopPlugin(pluginId,"uninstall");
        return lifecycle.removeRecord(pluginId);
    }
}
