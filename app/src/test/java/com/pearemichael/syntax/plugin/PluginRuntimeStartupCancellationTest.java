package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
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

    @Test public void cleanupCancelsInReverseDependencyOrder() {
        List<String> cancellationOrder = new ArrayList<>();
        RecordingFuture sandbox = new RecordingFuture("sandbox", cancellationOrder);
        RecordingFuture bootstrap = new RecordingFuture("bootstrap", cancellationOrder);
        RecordingFuture entrypoint = new RecordingFuture("entrypoint", cancellationOrder);

        PluginRuntimeStartupCancellation.cancelPending(sandbox, bootstrap, entrypoint);

        assertEquals(Arrays.asList("entrypoint", "bootstrap", "sandbox"), cancellationOrder);
        assertTrue(entrypoint.isCancelled());
        assertTrue(bootstrap.isCancelled());
        assertTrue(sandbox.isCancelled());
    }

    @Test public void cancellingRunningStartupStageInterruptsItsWorker() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(1);
        FutureTask<String> sandbox = new FutureTask<>(() -> {
            started.countDown();
            try {
                new CountDownLatch(1).await();
            } catch (InterruptedException expected) {
                interrupted.countDown();
                throw expected;
            }
            return "unexpected completion";
        });
        Thread worker = new Thread(sandbox, "startup-cancellation-test");
        worker.start();
        try {
            assertTrue("startup task did not begin", started.await(5, TimeUnit.SECONDS));
            PluginRuntimeStartupCancellation.cancelPending(sandbox, null, null);
            assertTrue("cancel(true) did not interrupt the running stage",
                    interrupted.await(5, TimeUnit.SECONDS));
            assertTrue(sandbox.isCancelled());
        } finally {
            worker.interrupt();
            worker.join(5000);
        }
        assertFalse("startup worker did not terminate", worker.isAlive());
    }

    @Test public void cleanupAcceptsMissingStages() {
        PluginRuntimeStartupCancellation.cancelPending(null, null, null);
    }

    private static final class RecordingFuture extends CompletableFuture<String> {
        private final String name;
        private final List<String> order;

        RecordingFuture(String name, List<String> order) {
            this.name = name;
            this.order = order;
        }

        @Override public boolean cancel(boolean mayInterruptIfRunning) {
            order.add(name);
            return super.cancel(mayInterruptIfRunning);
        }
    }
}
