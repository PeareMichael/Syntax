package com.pearemichael.syntax.plugin.runtime;

import android.content.Context;
import com.pearemichael.syntax.plugin.LocalPluginPermissionStore;
import com.pearemichael.syntax.plugin.LocalPluginRepository;
import com.pearemichael.syntax.plugin.PluginLifecycle;
import com.pearemichael.syntax.plugin.PluginPermissionManager;
import com.pearemichael.syntax.plugin.PluginRepository;
import java.io.File;

/** Browser-host composition root. Default admission denies all execution until trust verification is supplied. */
public final class PluginRuntimeHost implements AutoCloseable {
    private final PluginRepository repository;
    private final PluginPermissionManager permissions;
    private final PluginRuntimeLifecycleController lifecycle;
    public PluginRuntimeHost(Context context,PluginHostBroker.PanelPresenter panels,PluginHostBroker.HealthSummaryProvider health){
        this(context,panels,health,(id,dir)->{throw new SecurityException("No trusted package-admission verifier configured");});
    }
    public PluginRuntimeHost(Context context,PluginHostBroker.PanelPresenter panels,
            PluginHostBroker.HealthSummaryProvider health,PluginRuntimeManager.AdmissionVerifier admission){
        if(context==null||panels==null||health==null||admission==null)throw new IllegalArgumentException("Host dependencies required");
        Context app=context.getApplicationContext();
        repository=new LocalPluginRepository(app);
        LocalPluginPermissionStore store=new LocalPluginPermissionStore(app.getFilesDir());
        permissions=new PluginPermissionManager(repository,store);
        PluginLifecycle metadata=new PluginLifecycle(repository,store);
        PluginHostBroker broker=new PluginHostBroker(repository,permissions,panels,health,new FilePluginPrivateStorage(app.getFilesDir()));
        File packageRoot=new File(app.getFilesDir(),"syntax-plugin-packages");
        PluginRuntimeManager runtimes=new PluginRuntimeManager(repository,broker,admission,new AndroidXJavaScriptRuntimeFactory(app),packageRoot,1000);
        lifecycle=new PluginRuntimeLifecycleController(repository,metadata,permissions,runtimes);
    }
    public PluginRuntimeLifecycleController lifecycle(){return lifecycle;}
    public PluginRepository repository(){return repository;}
    public PluginPermissionManager permissions(){return permissions;}
    @Override public void close(){lifecycle.hostShutdown();}
}
