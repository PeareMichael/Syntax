package com.pearemichael.syntax.plugin;

import java.util.concurrent.Future;

/** Cancels outstanding startup work in reverse dependency order before closing sandbox resources. */
final class PluginRuntimeStartupCancellation {
    private PluginRuntimeStartupCancellation() {}

    static void cancelPending(Future<?> sandboxCreation, Future<?> bootstrapEvaluation,
            Future<?> entrypointEvaluation) {
        cancelIfPending(entrypointEvaluation);
        cancelIfPending(bootstrapEvaluation);
        cancelIfPending(sandboxCreation);
    }

    private static void cancelIfPending(Future<?> future) {
        if (future != null && !future.isDone()) future.cancel(true);
    }
}
