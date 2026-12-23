package com.defaulteugene.hexshield.utils;

import java.util.function.IntPredicate;

/** One media unit per flying tick: 1200 units (0.12 dust) per game minute. */
public final class FlightMediaAccount {
    private int pending;

    public int pending() { return pending; }

    public void restore(int pending) { this.pending = Math.max(0, Math.min(1200, pending)); }

    public boolean tick(boolean flying, IntPredicate canPay, IntPredicate pay) {
        if (!flying && pending == 0) return canPay.test(1);
        if (flying) pending++;
        if (flying && pending < 1200 && canPay.test(pending)) return true;
        int due = pending;
        pending = 0;
        return pay.test(due);
    }
}
