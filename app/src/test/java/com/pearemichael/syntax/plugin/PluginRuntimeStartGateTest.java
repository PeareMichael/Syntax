package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

public final class PluginRuntimeStartGateTest {
    private static final String ID = "example.plugin";

    @Test public void lifecycleTransitionInvalidatesAnAlreadyIssuedStartToken() {
        PluginRuntimeStartGate gate = new PluginRuntimeStartGate();
        long token = gate.beginStart(ID);

        gate.beginLifecycleTransition(ID);

        assertFalse(gate.isCurrent(ID, token));
        try {
            gate.beginStart(ID);
            fail("A start must not enter during a lifecycle transition");
        } catch (CancellationException expected) {
            // Expected admission fence.
        }

        gate.endLifecycleTransition(ID);
        long next = gate.beginStart(ID);
        assertTrue(gate.isCurrent(ID, next));
        assertFalse(gate.isCurrent(ID, token));
    }

    @Test public void transitionAfterStartAdmissionCancelsWorkerEvenWhenItResumesLater()
            throws Exception {
        PluginRuntimeStartGate gate = new PluginRuntimeStartGate();
        CountDownLatch admitted = new CountDownLatch(1);
        CountDownLatch resume = new CountDownLatch(1);
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<Boolean> result = worker.submit(() -> {
                long token = gate.beginStart(ID);
                admitted.countDown();
                if (!resume.await(5, TimeUnit.SECONDS)) {
                    throw new AssertionError("test did not release startup worker");
                }
                return gate.isCurrent(ID, token);
            });

            assertTrue("worker did not acquire its start token", admitted.await(5, TimeUnit.SECONDS));
            gate.beginLifecycleTransition(ID);
            gate.endLifecycleTransition(ID);
            resume.countDown();

            assertFalse("pre-transition startup token must stay invalid", result.get(5, TimeUnit.SECONDS));
        } finally {
            resume.countDown();
            worker.shutdownNow();
            assertTrue(worker.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test public void nestedTransitionsKeepStartAdmissionBlockedUntilAllComplete() {
        PluginRuntimeStartGate gate = new PluginRuntimeStartGate();
        gate.beginLifecycleTransition(ID);
        gate.beginLifecycleTransition(ID);
        gate.endLifecycleTransition(ID);

        try {
            gate.beginStart(ID);
            fail("one outstanding transition must continue to block starts");
        } catch (CancellationException expected) {
            // Expected.
        }

        gate.endLifecycleTransition(ID);
        assertTrue(gate.isCurrent(ID, gate.beginStart(ID)));
    }

    @Test public void ordinaryCancellationDoesNotBlockTheNextExplicitRun() {
        PluginRuntimeStartGate gate = new PluginRuntimeStartGate();
        long first = gate.beginStart(ID);
        gate.cancel(ID);

        assertFalse(gate.isCurrent(ID, first));
        long second = gate.beginStart(ID);
        assertTrue(gate.isCurrent(ID, second));
    }
}
