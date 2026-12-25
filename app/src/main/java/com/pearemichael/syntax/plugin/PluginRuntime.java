package com.pearemichael.syntax.plugin;

/** One dedicated runtime process for one plugin activation. */
public interface PluginRuntime extends AutoCloseable {
    void sendHostEvent(String eventJson);
    @Override void close();
}
