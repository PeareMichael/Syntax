package com.pearemichael.syntax.plugin;

import java.io.IOException;
import java.util.List;

/** Local persistence boundary for plugin metadata; it never loads or executes plugin code. */
public interface PluginRepository {
    void put(PluginRecord record) throws IOException;
    PluginRecord get(String id) throws IOException;
    List<PluginRecord> list() throws IOException;
    boolean remove(String id) throws IOException;
}
