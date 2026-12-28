package com.pearemichael.syntax.plugin;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

/**
 * Fail-closed, per-operation capability decision point for a future isolated plugin host.
 *
 * This class does not create a runtime, load plugin code, or prove package integrity. The
 * runtime composition root must verify the installed package and publisher trust before opening
 * a session, and must call authorize() for every host operation. No authorization is cached.
 */
public final class PluginCapabilityEnforcer {
    public enum Denial {
        NONE,
        SESSION_CLOSED,
        PLUGIN_UNAVAILABLE,
        PLUGIN_NOT_ENABLED,
        PLUGIN_VERSION_CHANGED,
        CAPABILITY_NOT_DECLARED,
        CAPABILITY_UNSUPPORTED,
        PERMISSION_NOT_GRANTED
    }

    public static final class Session {
        public final String pluginId;
        private final String pluginVersion;
        private volatile boolean closed;
        private final List<Runnable> closeListeners = new ArrayList<>();

        private Session(String pluginId, String pluginVersion) {
            this.pluginId = pluginId;
            this.pluginVersion = pluginVersion;
        }

        public boolean isClosed() { return closed; }
        public String getPluginVersion() { return pluginVersion; }
        public boolean isBoundTo(String expectedPluginId,String expectedVersion) {
            return !closed && pluginId.equals(expectedPluginId) && pluginVersion.equals(expectedVersion);
        }
        public void close() {
            List<Runnable> listeners;
            synchronized (this) {
                if (closed) return;
                closed = true;
                listeners = new ArrayList<>(closeListeners);
                closeListeners.clear();
            }
            Error fatalFailure = null;
            for (Runnable listener : listeners) {
                try {
                    notifyCloseListener(listener);
                } catch (Error failure) {
                    // A fatal callback must not prevent later listeners from releasing
                    // their resources. Preserve the first Error and rethrow after cleanup.
                    if (fatalFailure == null) fatalFailure = failure;
                    else if (fatalFailure != failure) fatalFailure.addSuppressed(failure);
                }
            }
            if (fatalFailure != null) throw fatalFailure;
        }

        /** Registers host cleanup so direct session closure cannot leak broker admission state. */
        void addCloseListener(Runnable listener) {
            if (listener == null) throw new IllegalArgumentException("Close listener is required");
            boolean invokeNow;
            synchronized (this) {
                invokeNow = closed;
                if (!invokeNow) closeListeners.add(listener);
            }
            if (invokeNow) notifyCloseListener(listener);
        }

        /** A failed cleanup callback must not prevent remaining session cleanup callbacks. */
        private static void notifyCloseListener(Runnable listener) {
            try {
                listener.run();
            } catch (RuntimeException ignored) {
                // Session closure is terminal; callback failures cannot be retried safely.
            }
        }
    }

    public static final class Decision {
        public final boolean allowed;
        public final Denial denial;
        private Decision(boolean allowed, Denial denial) {
            this.allowed = allowed;
            this.denial = denial;
        }
    }

    public interface InstalledPackageVerifier {
        /** Must verify exact installed bytes and the publisher's current trust status. */
        boolean verifyInstalledPackageAndCurrentPublisherTrust(PluginRecord record) throws IOException;
    }

    private final PluginRepository plugins;
    private final PluginPermissionStore permissions;
    private final Map<String, Integer> supportedCapabilities;
    private final InstalledPackageVerifier installedPackageVerifier;

    public PluginCapabilityEnforcer(PluginRepository plugins, PluginPermissionStore permissions,
            Map<String, Integer> supportedCapabilities, InstalledPackageVerifier installedPackageVerifier) {
        if (plugins == null || permissions == null || supportedCapabilities == null
                || installedPackageVerifier == null) {
            throw new IllegalArgumentException("Plugin, permission, capability and package-verifier services are required");
        }
        Map<String, Integer> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : supportedCapabilities.entrySet()) {
            if (entry.getKey() == null || !entry.getKey().matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*")
                    || entry.getValue() == null || entry.getValue() <= 0) {
                throw new IllegalArgumentException("Invalid host capability catalogue");
            }
            copy.put(entry.getKey(), entry.getValue());
        }
        this.plugins = plugins;
        this.permissions = permissions;
        this.supportedCapabilities = Collections.unmodifiableMap(copy);
        this.installedPackageVerifier = installedPackageVerifier;
    }

    /** Builds the exact lifecycle.start capability snapshot from current host grants. */
    public Map<String,Integer> grantedCapabilities(Session session) throws IOException {
        if(session==null||session.isClosed())throw new IOException("Plugin session closed");
        PluginRecord record=plugins.get(session.pluginId);
        if(record==null||record.state!=PluginRecord.State.ENABLED
                ||!record.version.equals(session.pluginVersion))
            throw new IOException("Plugin session is no longer current");
        if(!installedPackageVerifier.verifyInstalledPackageAndCurrentPublisherTrust(record))
            throw new IOException("Installed package or publisher trust is no longer valid");
        Map<String,Integer> granted=new LinkedHashMap<>();
        for(String capability:record.declaredCapabilities){
            Integer version=supportedCapabilities.get(capability);
            if(version==null)throw new IOException("Plugin declares an unsupported host capability");
            PluginPermissionStore.Decision permission=permissions.get(session.pluginId,capability);
            if(permission!=null&&permission.granted)granted.put(capability,version);
        }
        return Collections.unmodifiableMap(granted);
    }

    /** Opens a metadata-bound session only for a plugin the user has enabled. */
    public Session openSession(String pluginId) throws IOException {
        PluginRecord record = plugins.get(pluginId);
        if (record == null || record.state != PluginRecord.State.ENABLED) return null;
        if (!installedPackageVerifier.verifyInstalledPackageAndCurrentPublisherTrust(record)) return null;
        return new Session(record.id, record.version);
    }

    /** Host-owned, current grant snapshot used only to construct lifecycle.start. */
    public Map<String,Integer> getGrantedCapabilities(Session session) throws IOException {
        if(session==null || session.isClosed())throw new IOException("Plugin session is closed");
        PluginRecord record=plugins.get(session.pluginId);
        if(record==null || record.state!=PluginRecord.State.ENABLED || !record.version.equals(session.pluginVersion))
            throw new IOException("Plugin session is no longer current");
        if(!installedPackageVerifier.verifyInstalledPackageAndCurrentPublisherTrust(record))
            throw new IOException("Installed package or publisher trust is no longer valid");
        Map<String,Integer> result=new LinkedHashMap<>();
        for(String id:record.declaredCapabilities) {
            Integer version=supportedCapabilities.get(id);
            if(version==null)throw new IOException("Plugin declares an unsupported host capability");
            PluginPermissionStore.Decision grant=permissions.get(session.pluginId,id);
            if(grant!=null && grant.granted)result.put(id,version);
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Re-reads plugin state and permission storage for every requested operation. Store errors
     * propagate to the caller; they must never be interpreted as an allow decision.
     */
    public Decision authorize(Session session, String capabilityId, int requestedVersion)
            throws IOException {
        if (session == null || session.isClosed()) return deny(Denial.SESSION_CLOSED);
        if (capabilityId == null || capabilityId.trim().isEmpty() || requestedVersion <= 0) {
            return deny(Denial.CAPABILITY_UNSUPPORTED);
        }

        PluginRecord record = plugins.get(session.pluginId);
        if (record == null) return deny(Denial.PLUGIN_UNAVAILABLE);
        if (!record.version.equals(session.pluginVersion)) return deny(Denial.PLUGIN_VERSION_CHANGED);
        if (record.state != PluginRecord.State.ENABLED) return deny(Denial.PLUGIN_NOT_ENABLED);
        // Publisher revocation, package replacement or trust-store failure invalidates an
        // already-open session before its next privileged operation.
        if (!installedPackageVerifier.verifyInstalledPackageAndCurrentPublisherTrust(record)) {
            return deny(Denial.PLUGIN_UNAVAILABLE);
        }
        if (!record.declaredCapabilities.contains(capabilityId)) {
            return deny(Denial.CAPABILITY_NOT_DECLARED);
        }
        Integer supportedVersion = supportedCapabilities.get(capabilityId);
        if (supportedVersion == null || supportedVersion != requestedVersion) {
            return deny(Denial.CAPABILITY_UNSUPPORTED);
        }
        PluginPermissionStore.Decision permission = permissions.get(session.pluginId, capabilityId);
        if (permission == null || !permission.granted) return deny(Denial.PERMISSION_NOT_GRANTED);
        return allow();
    }

    private static Decision allow() { return new Decision(true, Denial.NONE); }
    private static Decision deny(Denial reason) { return new Decision(false, reason); }
}
