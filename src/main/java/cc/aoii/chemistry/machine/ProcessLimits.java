// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import java.math.BigInteger;

/** Integer limits used by both GT8 and host-pack controllers. */
public final class ProcessLimits {
    public static final int EXCHANGE_TICKS = 200;
    public static final int MAX_EXCHANGE_BATCHES = Integer.MAX_VALUE / 25_600;

    private ProcessLimits() {}

    public static boolean balanced(long a, long b, int first, int second) {
        if (Math.min(a, b) <= 0 || Math.min(first, second) <= 0) return false;
        if (a <= Long.MAX_VALUE / second && b <= Long.MAX_VALUE / first) return a * second == b * first;
        return BigInteger.valueOf(a).multiply(BigInteger.valueOf(second))
                .equals(BigInteger.valueOf(b).multiply(BigInteger.valueOf(first)));
    }

    public static boolean highPressure(long previousTicks) {
        return previousTicks > 800 - EXCHANGE_TICKS;
    }

    public static long discharge(long voltage, long rate, int membraneLimit, int uses) {
        if (voltage <= 0 || rate <= 0 || uses <= 0 || membraneLimit <= 0) return 0;
        return Math.min(voltage / rate, Math.min(membraneLimit, uses));
    }
}
