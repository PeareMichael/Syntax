package com.pearemichael.syntax.plugin.runtime;

import com.pearemichael.syntax.plugin.PluginRecord;
import com.pearemichael.syntax.plugin.PluginRepository;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

/**
 * Foreground, process-local plugin lifecycle coordinator.
 *
 * EntrySourceProvider is a trusted host boundary: it must return bytes from an admitted package
 * whose archive inventory, hashes, manifest, publisher/trust state and compatibility were already
 * validated. This manager does not perform ZIP admission or publisher verification.
 */
public final class PluginLifecycleManager implements AutoCloseable {
    public interface Runtime extends AutoCloseable {
        String evaluate(String source, long timeoutMs) throws Exception;
        @Override void close();
    }

    public interface RuntimeFactory {
        Runtime open() throws Exception;
    }

    public interface EntrySourceProvider {
        String loadVerifiedEntrySource(PluginRecord record) throws Exception;
    }

    public static final class StartResult {
        public final String sessionId;
        public final String entryResult;
        StartResult(String sessionId, String entryResult) {
            this.sessionId = sessionId;
            this.entryResult = entryResult;
        }
    }

    private static final class ActivePlugin {
        final String sessionId;
        final Runtime runtime;
        ActivePlugin(String sessionId, Runtime runtime) {
            this.sessionId = sessionId;
            this.runtime = runtime;
        }
    }

    private final PluginRepository repository;
    private final CapabilityBroker broker;
    private final CapabilityBroker.HostServices hostServices;
    private final RuntimeFactory runtimeFactory;
    private final EntrySourceProvider sourceProvider;
    private final Map<String, ActivePlugin> active = new HashMap<>();
    private boolean closed;

    public PluginLifecycleManager(PluginRepository repository, CapabilityBroker broker,
            CapabilityBroker.HostServices hostServices, RuntimeFactory runtimeFactory,
            EntrySourceProvider sourceProvider) {
        if (repository == null || broker == null || hostServices == null
                || runtimeFactory == null || sourceProvider == null) {
            throw new IllegalArgumentException("Lifecycle dependencies are required");
        }
        this.repository = repository;
        this.broker = broker;
        this.hostServices = hostServices;
        this.runtimeFactory = runtimeFactory;
        this.sourceProvider = sourceProvider;
    }

    /** Starts only a previously installed, disabled plugin; never auto-grants capabilities. */
    public synchronized StartResult start(String pluginId) throws Exception {
        ensureOpen();
        if (active.containsKey(pluginId)) {
            throw new IllegalStateException("Plugin is already running");
        }
        PluginRecord record = repository.get(pluginId);
        if (record == null) throw new IllegalArgumentException("Plugin is not installed");
        if (record.state != PluginRecord.State.INSTALLED_DISABLED) {
            throw new IllegalStateException("Plugin is not in the installed-disabled state");
        }
        String source = sourceProvider.loadVerifiedEntrySource(record);
        if (source == null || source.isEmpty()
                || source.getBytes(java.nio.charset.StandardCharsets.UTF_8).length
                    > IsolatedJavaScriptPluginRuntime.MAX_SOURCE_BYTES) {
            throw new IllegalArgumentException("Verified plugin entry is missing or too large");
        }

        String sessionId = broker.openSession(pluginId,
            new HashSet<>(record.declaredCapabilities));
        Runtime runtime = null;
        try {
            runtime = runtimeFactory.open();
            String entryResult = runtime.evaluate(source,
                IsolatedJavaScriptPluginRuntime.DEFAULT_TIMEOUT_MS);
            PluginRecord enabled = record.withState(PluginRecord.State.ENABLED);
            repository.put(enabled);
            active.put(pluginId, new ActivePlugin(sessionId, runtime));
            return new StartResult(sessionId, entryResult == null ? "" : entryResult);
        } catch (Exception failure) {
            broker.closeSession(pluginId, sessionId);
            if (runtime != null) runtime.close();
            throw failure;
        }
    }

    /** Stops execution before recording the disabled state. */
    public synchronized void stop(String pluginId) throws IOException {
        ensureOpen();
        ActivePlugin running = active.remove(pluginId);
        if (running != null) {
            broker.closeSession(pluginId, running.sessionId);
            running.runtime.close();
        }
        PluginRecord record = repository.get(pluginId);
        if (record != null && record.state == PluginRecord.State.ENABLED) {
            repository.put(record.withState(PluginRecord.State.INSTALLED_DISABLED));
        }
    }

    /** Revocation is immediate and fail-closed: the active plugin session is terminated. */
    public synchronized void revokeCapability(String pluginId, String capabilityId)
            throws IOException {
        ensureOpen();
        broker.revoke(pluginId, capabilityId);
        stop(pluginId);
    }

    /** Routes only the current plugin session through the capability broker. */
    public synchronized String dispatchHostRequest(String pluginId, String sessionId,
            String requestJson) {
        ensureOpen();
        ActivePlugin running = active.get(pluginId);
        if (running == null || !running.sessionId.equals(sessionId)) {
            return closedSessionResponse();
        }
        return broker.dispatch(pluginId, sessionId, true, requestJson, hostServices);
    }

    /**
     * Process restart recovery: enabled metadata is never treated as a live session.
     * The caller must invoke this before exposing plugin controls or starting plugins.
     */
    public synchronized void recoverAfterProcessRestart() throws IOException {
        ensureOpen();
        for (PluginRecord record : repository.list()) {
            if (record.state == PluginRecord.State.ENABLED) {
                repository.put(record.withState(PluginRecord.State.INSTALLED_DISABLED));
            }
        }
        active.clear();
    }

    public synchronized boolean isRunning(String pluginId) {
        return active.containsKey(pluginId);
    }

    private static String closedSessionResponse() {
        return "{\"protocol\":\"syntax.plugin/1\",\"type\":\"response\","
            + "\"id\":\"invalid\",\"ok\":false,\"error\":{"
            + "\"code\":\"SESSION_CLOSED\",\"message\":\"Plugin session is not active\"}}";
    }

    private void ensureOpen() {
        if (closed) throw new IllegalStateException("Lifecycle manager is closed");
    }

    @Override public synchronized void close() {
        if (closed) return;
        closed = true;
        for (Map.Entry<String, ActivePlugin> entry : active.entrySet()) {
            broker.closeSession(entry.getKey(), entry.getValue().sessionId);
            entry.getValue().runtime.close();
        }
        active.clear();
    }
}
