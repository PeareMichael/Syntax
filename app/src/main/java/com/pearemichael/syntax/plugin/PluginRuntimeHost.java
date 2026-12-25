package com.pearemichael.syntax.plugin;

import android.content.Context;

/** Composition root for the real Android browser host. */
public final class PluginRuntimeHost implements AutoCloseable {
    private final PluginRepository repository;
    private final PluginPermissionManager permissions;
    private final PluginRuntimeManager runtimes;
    private final PluginHostLifecycleManager lifecycle;

    /** Safe default: no package can activate until a trusted admission verifier is supplied. */
    public PluginRuntimeHost(Context context,PluginHostServices services){
        this(context,services,new RejectUnverifiedPluginArtifactVerifier());
    }
    public PluginRuntimeHost(Context context,PluginHostServices services,PluginArtifactVerifier verifier){
        if(context==null||services==null||verifier==null)throw new IllegalArgumentException("Host dependencies required");
        Context app=context.getApplicationContext();
        repository=new LocalPluginRepository(app);
        PluginPermissionStore store=new LocalPluginPermissionStore(app.getFilesDir());
        permissions=new PluginPermissionManager(repository,store);
        PluginLifecycle metadata=new PluginLifecycle(repository,store);
        PluginHostBroker broker=new PluginHostBroker(repository,permissions,services);
        runtimes=new PluginRuntimeManager(repository,permissions,broker,new AndroidXPluginRuntimeEngine(app));
        lifecycle=new PluginHostLifecycleManager(repository,metadata,permissions,verifier,runtimes);
    }
    public PluginHostLifecycleManager lifecycle(){return lifecycle;}
    public PluginRepository repository(){return repository;}
    public PluginPermissionManager permissions(){return permissions;}
    @Override public void close(){lifecycle.shutdown();}
}
