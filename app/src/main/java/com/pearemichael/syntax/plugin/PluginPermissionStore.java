package com.pearemichael.syntax.plugin;

import java.io.IOException;
import java.util.List;

/** Persistence boundary for explicit user decisions about declared plugin capabilities. */
public interface PluginPermissionStore {
    final class Decision {
        public final String pluginId;
        public final String capability;
        public final boolean granted;
        public final long decidedAt;

        public Decision(String pluginId, String capability, boolean granted, long decidedAt) {
            this.pluginId = pluginId;
            this.capability = capability;
            this.granted = granted;
            this.decidedAt = decidedAt;
        }
    }

    Decision get(String pluginId, String capability) throws IOException;
    void put(Decision decision) throws IOException;
    boolean remove(String pluginId, String capability) throws IOException;
    List<Decision> list(String pluginId) throws IOException;
    boolean removeAll(String pluginId) throws IOException;
}
