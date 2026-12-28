package com.pearemichael.syntax.plugin;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Host-owned bounded callback executor. Queue saturation invokes fail-closed handling. */
final class PluginRuntimeCallbackExecutor {
    private PluginRuntimeCallbackExecutor() {}

    static ThreadPoolExecutor create(Runnable onOverflow) {
        if (onOverflow == null) throw new IllegalArgumentException("overflow handler required");
        return new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(PluginRuntimeResourcePolicy.MAX_CALLBACK_QUEUE),
                task -> {
                    Thread thread = new Thread(task, "syntax-plugin-runtime-callback");
                    thread.setDaemon(true);
                    return thread;
                },
                (task, executor) -> onOverflow.run());
    }
}
