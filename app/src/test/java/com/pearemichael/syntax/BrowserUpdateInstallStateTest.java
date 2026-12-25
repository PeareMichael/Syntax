package com.pearemichael.syntax;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class BrowserUpdateInstallStateTest {
    private static final long HANDOFF = 1_000_000L;

    @Test public void waitsWhileInstallerIsOpen() {
        assertEquals(BrowserUpdateInstallState.Outcome.WAITING,
            BrowserUpdateInstallState.evaluate(2, 1, false, 0, HANDOFF, HANDOFF + 1000));
    }

    @Test public void installedVersionWinsEvenWhenInstallerReturnsCancelled() {
        assertEquals(BrowserUpdateInstallState.Outcome.INSTALLED,
            BrowserUpdateInstallState.evaluate(2, 2, true, 0, HANDOFF, HANDOFF + 1000));
    }

    @Test public void installerCancellationWaitsForPackageReplacementToSettle() {
        assertEquals(BrowserUpdateInstallState.Outcome.WAITING,
            BrowserUpdateInstallState.evaluate(2, 1, true, 0, HANDOFF,
                HANDOFF + BrowserUpdateInstallState.CANCEL_SETTLE_MS - 1));
        assertEquals(BrowserUpdateInstallState.Outcome.CANCELLED,
            BrowserUpdateInstallState.evaluate(2, 1, true, 0, HANDOFF,
                HANDOFF + BrowserUpdateInstallState.CANCEL_SETTLE_MS));
    }

    @Test public void successfulActivityReturnDoesNotPretendInstallCompleted() {
        assertEquals(BrowserUpdateInstallState.Outcome.WAITING,
            BrowserUpdateInstallState.evaluate(2, 1, true, -1, HANDOFF, HANDOFF + 1000));
    }

    @Test public void abandonedInstallerStateExpiresOnlyAfterGracePeriod() {
        assertEquals(BrowserUpdateInstallState.Outcome.WAITING,
            BrowserUpdateInstallState.evaluate(2, 1, false, 0, HANDOFF,
                HANDOFF + BrowserUpdateInstallState.RESULT_TIMEOUT_MS - 1));
        assertEquals(BrowserUpdateInstallState.Outcome.NOT_INSTALLED,
            BrowserUpdateInstallState.evaluate(2, 1, false, 0, HANDOFF,
                HANDOFF + BrowserUpdateInstallState.RESULT_TIMEOUT_MS));
    }
}
