package com.pearemichael.syntax.plugin;

import java.util.concurrent.atomic.AtomicBoolean;

/** Cancellation gate shared by a queued host panel UI action and its originating broker request. */
final class PluginHostPanelRequestGate {
    private final AtomicBoolean active = new AtomicBoolean(true);
    private final PluginHostOperationBroker.Cancellation cancellation;

    PluginHostPanelRequestGate(PluginHostOperationBroker.Cancellation cancellation) {
        this.cancellation = cancellation;
    }

    boolean isActive() {
        return active.get() && (cancellation == null || !cancellation.isCancelled());
    }

    void invalidate() {
        active.set(false);
    }
}
