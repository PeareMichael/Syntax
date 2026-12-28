package com.pearemichael.syntax.plugin;

import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PluginPermissionGateTest {
    @Test public void publicExclusiveTransactionSharesTheUpdateAndPermissionLock()
            throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread transaction = new Thread(() -> {
            started.countDown();
            try {
                PluginPermissionGate.runExclusive(finished::countDown);
            } catch (IOException error) {
                failure.set(error);
            }
        }, "pms-exclusive-transaction-regression");

        synchronized (PluginPermissionGate.LOCK) {
            transaction.start();
            assertTrue("Transaction worker should start", started.await(2, TimeUnit.SECONDS));
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (transaction.getState() != Thread.State.BLOCKED
                    && System.nanoTime() < deadline) Thread.yield();
            assertEquals("Publisher revocation must wait behind an active update/permission transaction",
                    Thread.State.BLOCKED, transaction.getState());
            assertEquals("The exclusive operation must not run while the shared lock is held",
                    1L, finished.getCount());
        }

        assertTrue("Exclusive operation should run after the shared lock is released",
                finished.await(2, TimeUnit.SECONDS));
        assertNull(failure.get());
        transaction.join(2000);
        assertTrue("Transaction worker should terminate", !transaction.isAlive());
    }
}
