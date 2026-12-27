package com.pearemichael.syntax.plugin;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fences plugin startup against concurrent lifecycle transitions.
 * A transition invalidates every token issued before it and blocks new tokens
 * until the durable permission/metadata change has completed.
 */
public final class PluginRuntimeStartGate {
    private static final class State {
        long generation;
        int transitions;
    }

    private final ConcurrentHashMap<String, State> states = new ConcurrentHashMap<>();

    private State stateFor(String pluginId) {
        if (pluginId == null || pluginId.trim().isEmpty()) {
            throw new IllegalArgumentException("Plugin ID is required");
        }
        State state = states.get(pluginId);
        if (state != null) return state;
        State candidate = new State();
        State existing = states.putIfAbsent(pluginId, candidate);
        return existing == null ? candidate : existing;
    }

    /** Issues a fresh token, or rejects admission while a lifecycle transition is active. */
    public long beginStart(String pluginId) {
        State state = stateFor(pluginId);
        synchronized (state) {
            if (state.transitions != 0) {
                throw new CancellationException("Plugin lifecycle transition is in progress");
            }
            return ++state.generation;
        }
    }

    /** Invalidates current startup work without blocking a later, explicitly approved run. */
    public void cancel(String pluginId) {
        State state = stateFor(pluginId);
        synchronized (state) {
            state.generation++;
        }
    }

    /** Invalidates current work and prevents admission until endLifecycleTransition. */
    public void beginLifecycleTransition(String pluginId) {
        State state = stateFor(pluginId);
        synchronized (state) {
            state.generation++;
            state.transitions++;
        }
    }

    /** Releases one transition level; nested lifecycle transitions remain fenced. */
    public void endLifecycleTransition(String pluginId) {
        State state = stateFor(pluginId);
        synchronized (state) {
            if (state.transitions == 0) {
                throw new IllegalStateException("No plugin lifecycle transition is active");
            }
            state.transitions--;
        }
    }

    public boolean isCurrent(String pluginId, long generation) {
        State state = stateFor(pluginId);
        synchronized (state) {
            return state.transitions == 0 && state.generation == generation;
        }
    }
}
