package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginInstallAdapter;
import com.pearemichael.syntax.plugin.PluginPackageDescriptor;
import com.pearemichael.syntax.plugin.PluginRecord;
import com.pearemichael.syntax.plugin.PluginRepository;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * Synchronous package installer adapter. Archive acquisition and explicit user consent are
 * injected host-owned interfaces; neither is callable by plugin code. No metadata is marked
 * installed until ZIP admission and durable verified-record persistence both succeed.
 */
public final class VerifiedPluginInstallAdapter implements PluginInstallAdapter {
    public interface ArchiveProvider { File obtain(PluginPackageDescriptor descriptor) throws Exception; }
    private final PluginRepository plugins;
    private final ArchiveProvider archives;
    private final PluginZipAdmissionVerifier admission;
    private final VerifiedPluginPackageStore verified;
    private final File packageRoot;

    public VerifiedPluginInstallAdapter(PluginRepository plugins,ArchiveProvider archives,
            PluginZipAdmissionVerifier admission,VerifiedPluginPackageStore verified,File privatePackageRoot){
        if(plugins==null||archives==null||admission==null||verified==null||privatePackageRoot==null)
            throw new IllegalArgumentException("Installer dependencies required");
        this.plugins=plugins;this.archives=archives;this.admission=admission;this.verified=verified;
        this.packageRoot=privatePackageRoot;
    }

    @Override public Result install(PluginPackageDescriptor descriptor){
        if(descriptor==null)throw new IllegalArgumentException("Package descriptor required");
        File admitted=null;
        try{
            PluginRecord record=plugins.get(descriptor.pluginId);
            if(record==null||!(record.state==PluginRecord.State.AVAILABLE
                    ||record.state==PluginRecord.State.INSTALL_PENDING
                    ||record.state==PluginRecord.State.INSTALL_FAILED))
                return new Result(Status.FAILED,"","invalid-lifecycle-state");
            File archive=archives.obtain(descriptor);
            VerifiedPluginPackageStore.Record proof=admission.admitVerifiedRecord(archive,descriptor,record,packageRoot);
            admitted=new File(packageRoot,record.id);
            verified.put(proof);
            return new Result(Status.SUCCEEDED,UUID.randomUUID().toString(),"");
        }catch(SecurityException denied){
            removePartial(admitted,descriptor.pluginId);
            return new Result(Status.FAILED,"","package-not-trusted");
        }catch(Exception failure){
            removePartial(admitted,descriptor.pluginId);
            return new Result(Status.FAILED,"","package-admission-failed");
        }
    }
    @Override public boolean cancel(String requestId){return false;}
    private void removePartial(File directory,String pluginId){
        try{verified.remove(pluginId);}catch(IOException ignored){}
        if(directory!=null&&directory.exists())deleteTree(directory);
    }
    private static void deleteTree(File file){
        if(file==null||!file.exists())return;
        File[] children=file.listFiles();if(children!=null)for(File child:children)deleteTree(child);
        file.delete();
    }
}
