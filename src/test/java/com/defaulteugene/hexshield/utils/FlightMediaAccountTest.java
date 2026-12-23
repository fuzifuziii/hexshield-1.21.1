package com.defaulteugene.hexshield.utils;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class FlightMediaAccountTest {
    @Test void chargesEvery1200FlyingTicks() {
        var account = new FlightMediaAccount();
        var paid = new AtomicInteger();
        for (int i = 0; i < 1199; i++)
            assertTrue(account.tick(true, due -> true, due -> { paid.addAndGet(due); return true; }));
        assertEquals(0, paid.get());
        assertEquals(1199, account.pending());
        assertTrue(account.tick(true, due -> true, due -> { paid.addAndGet(due); return true; }));
        assertEquals(1200, paid.get());
        assertEquals(0, account.pending());
        for (int i = 0; i < 1200; i++)
            account.tick(true, due -> true, due -> { paid.addAndGet(due); return true; });
        assertEquals(2400, paid.get());
    }

    @Test void landingSettlesOnlyAccumulatedFlight() {
        var account = new FlightMediaAccount();
        var paid = new AtomicInteger();
        for (int i = 0; i < 100; i++) account.tick(true, due -> true, due -> fail("Too early"));
        assertTrue(account.tick(false, due -> true, due -> { paid.addAndGet(due); return true; }));
        assertEquals(100, paid.get());
        for (int i = 0; i < 2000; i++) account.tick(false, due -> true, due -> fail("Grounded"));
        assertEquals(100, paid.get());
    }

    @Test void insufficientMediaStopsFlightAndSettlesDebt() {
        var account = new FlightMediaAccount();
        account.restore(500);
        assertFalse(account.tick(true, due -> false, due -> { assertEquals(501, due); return false; }));
        assertEquals(0, account.pending());
        assertFalse(account.tick(false, due -> false, due -> fail("No debt")));
    }

    @Test void restoredDebtIsChargedOnLanding() {
        var account = new FlightMediaAccount();
        account.restore(777);
        assertTrue(account.tick(false, due -> true, due -> { assertEquals(777, due); return true; }));
        assertEquals(0, account.pending());
    }

    @Test void invalidSavedDebtIsClamped() {
        var account = new FlightMediaAccount();
        account.restore(-100);
        assertEquals(0, account.pending());
        account.restore(Integer.MAX_VALUE);
        assertEquals(1200, account.pending());
    }
}
