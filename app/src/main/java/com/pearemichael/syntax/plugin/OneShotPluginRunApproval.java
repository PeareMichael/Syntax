package com.pearemichael.syntax.plugin;

import java.util.function.LongSupplier;

/**
 * Host-only, short-lived approval created after the user confirms a direct Run action.
 * A consume attempt clears the pending approval whether it succeeds or fails.
 */
public final class OneShotPluginRunApproval
        implements PluginRuntimeCompositionRoot.ExplicitRunAuthorizer {
    private static final long APPROVAL_WINDOW_NANOS = 30_000_000_000L;
    private final LongSupplier clock;
    private Approval pending;

    private static final class Approval {
        final String pluginId;
        final String version;
        final long expiresAtNanos;
        Approval(String pluginId, String version, long expiresAtNanos) {
            this.pluginId = pluginId;
            this.version = version;
            this.expiresAtNanos = expiresAtNanos;
        }
    }

    public OneShotPluginRunApproval() {
        this(System::nanoTime);
    }

    OneShotPluginRunApproval(LongSupplier clock) {
        if (clock == null) throw new IllegalArgumentException("clock required");
        this.clock = clock;
    }

    /** Call only from the positive callback of the PMS explicit Run confirmation dialog. */
    public synchronized void issueFromConfirmedRunAction(String pluginId, String version) {
        if (pluginId == null || !pluginId.matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*")
                || version == null || !version.matches("[A-Za-z0-9][A-Za-z0-9.+_-]{0,63}")) {
            throw new IllegalArgumentException("Invalid plugin approval binding");
        }
        long now = clock.getAsLong();
        pending = new Approval(pluginId, version, now + APPROVAL_WINDOW_NANOS);
    }

    @Override public synchronized boolean consumeApproval(String pluginId, String version) {
        Approval candidate = pending;
        pending = null;
        if (candidate == null || pluginId == null || version == null) return false;
        long now = clock.getAsLong();
        return now < candidate.expiresAtNanos
                && candidate.pluginId.equals(pluginId)
                && candidate.version.equals(version);
    }

    public synchronized void clear(String pluginId, String version) {
        if (pending != null && pending.pluginId.equals(pluginId) && pending.version.equals(version)) {
            pending = null;
        }
    }

    /** Withdraw any pending approval when the user disables, revokes or removes this plugin. */
    public synchronized void clearPlugin(String pluginId) {
        if (pending != null && pending.pluginId.equals(pluginId)) pending = null;
    }
}
