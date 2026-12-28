package com.pearemichael.syntax.plugin;

/** Unforgeable-by-callers token carrying entry source read from a currently verified installed package. */
public final class VerifiedPluginEntrypoint {
    public final String pluginId;
    public final String version;
    private final String source;
    VerifiedPluginEntrypoint(String pluginId,String version,String source){
        if(pluginId==null||version==null||source==null)throw new IllegalArgumentException("Verified entrypoint fields required");
        this.pluginId=pluginId;this.version=version;this.source=source;
    }
    String sourceForRuntime(){return source;}
}
