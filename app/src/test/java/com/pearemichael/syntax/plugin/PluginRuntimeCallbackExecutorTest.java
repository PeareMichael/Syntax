package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public final class PluginRuntimeCallbackExecutorTest {
    @Test public void callbackQueueIsBoundedAndOverflowInvokesFailClosedHook() throws Exception {
        CountDownLatch workerEntered = new CountDownLatch(1);
        CountDownLatch releaseWorker = new CountDownLatch(1);
        AtomicInteger overflowCalls = new AtomicInteger();
        ThreadPoolExecutor executor = PluginRuntimeCallbackExecutor.create(overflowCalls::incrementAndGet);
        try {
            executor.execute(() -> {
                workerEntered.countDown();
                try {
                    if (!releaseWorker.await(5, TimeUnit.SECONDS)) {
                        throw new AssertionError("test worker release timeout");
                    }
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            });
            assertTrue(workerEntered.await(5, TimeUnit.SECONDS));
            for (int i = 0; i < PluginRuntimeResourcePolicy.MAX_CALLBACK_QUEUE; i++) {
                executor.execute(() -> { });
            }
            assertEquals(PluginRuntimeResourcePolicy.MAX_CALLBACK_QUEUE, executor.getQueue().size());
            executor.execute(() -> fail("rejected callback must not run"));
            assertEquals(1, overflowCalls.get());
            assertEquals(PluginRuntimeResourcePolicy.MAX_CALLBACK_QUEUE, executor.getQueue().size());
        } finally {
            releaseWorker.countDown();
            executor.shutdownNow();
        }
    }

    @Test public void overflowHookIsRequired() {
        try {
            PluginRuntimeCallbackExecutor.create(null);
            fail("missing overflow hook accepted");
        } catch (IllegalArgumentException expected) { }
    }
}
