package com.pearemichael.syntax.plugin;

public interface PluginRuntimeEngine {
    PluginRuntime start(VerifiedPluginArtifact artifact, MessageHandler handler) throws Exception;
    interface MessageHandler { String onPluginMessage(String rawMessage); }
}
