package com.pearemichael.syntax.plugin;

import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public final class OneShotPluginRunApprovalTest {
    @Test public void approvalIsBoundToPluginAndVersionAndConsumedOnce() {
        AtomicLong now = new AtomicLong(100L);
        OneShotPluginRunApproval approval = new OneShotPluginRunApproval(now::get);
        approval.issueFromConfirmedRunAction("example.plugin", "1.2.3");
        assertTrue(approval.consumeApproval("example.plugin", "1.2.3"));
        assertFalse(approval.consumeApproval("example.plugin", "1.2.3"));
    }

    @Test public void mismatchedPluginOrVersionConsumesApprovalAndFailsClosed() {
        AtomicLong now = new AtomicLong(100L);
        OneShotPluginRunApproval approval = new OneShotPluginRunApproval(now::get);
        approval.issueFromConfirmedRunAction("example.plugin", "1.2.3");
        assertFalse(approval.consumeApproval("other.plugin", "1.2.3"));
        assertFalse(approval.consumeApproval("example.plugin", "1.2.3"));

        approval.issueFromConfirmedRunAction("example.plugin", "1.2.3");
        assertFalse(approval.consumeApproval("example.plugin", "1.2.4"));
        assertFalse(approval.consumeApproval("example.plugin", "1.2.3"));
    }

    @Test public void expiredApprovalCannotStartPlugin() {
        AtomicLong now = new AtomicLong(100L);
        OneShotPluginRunApproval approval = new OneShotPluginRunApproval(now::get);
        approval.issueFromConfirmedRunAction("example.plugin", "1.2.3");
        now.addAndGet(30_000_000_000L);
        assertFalse(approval.consumeApproval("example.plugin", "1.2.3"));
    }

    @Test public void lifecycleStopWithdrawsPendingApprovalForPlugin() {
        AtomicLong now = new AtomicLong(100L);
        OneShotPluginRunApproval approval = new OneShotPluginRunApproval(now::get);
        approval.issueFromConfirmedRunAction("example.plugin", "1.2.3");
        approval.clearPlugin("example.plugin");
        assertFalse(approval.consumeApproval("example.plugin", "1.2.3"));
    }

    @Test public void clearWithdrawsUnconsumedApproval() {
        AtomicLong now = new AtomicLong(100L);
        OneShotPluginRunApproval approval = new OneShotPluginRunApproval(now::get);
        approval.issueFromConfirmedRunAction("example.plugin", "1.2.3");
        approval.clear("example.plugin", "1.2.3");
        assertFalse(approval.consumeApproval("example.plugin", "1.2.3"));
    }
}
