package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.util.concurrent.FutureTask;
import static org.junit.Assert.*;

public final class PluginRuntimeStartupCancellationTest {
    @Test public void timeoutCancelsAllOutstandingStartupStages() {
        FutureTask<String> sandbox = new FutureTask<>(() -> "sandbox");
        FutureTask<String> bootstrap = new FutureTask<>(() -> "bootstrap");
        FutureTask<String> entrypoint = new FutureTask<>(() -> "entrypoint");

        PluginRuntimeStartupCancellation.cancelPending(sandbox, bootstrap, entrypoint);

        assertTrue(entrypoint.isCancelled());
        assertTrue(bootstrap.isCancelled());
        assertTrue(sandbox.isCancelled());
    }

    @Test public void completedStartupStagesAreNotCancelled() {
        FutureTask<String> completed = new FutureTask<>(() -> "done");
        completed.run();
        FutureTask<String> pending = new FutureTask<>(() -> "pending");

        PluginRuntimeStartupCancellation.cancelPending(completed, null, pending);

        assertTrue(completed.isDone());
        assertFalse(completed.isCancelled());
        assertTrue(pending.isCancelled());
    }

    @Test public void cleanupAcceptsMissingStages() {
        PluginRuntimeStartupCancellation.cancelPending(null, null, null);
    }
}
