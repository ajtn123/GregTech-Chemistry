// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

/** Integer limits used by both GT8 and host-pack controllers. */
public final class ProcessLimits {
    public static final int EXCHANGE_TICKS = 200;
    public static final int MAX_EXCHANGE_BATCHES = Integer.MAX_VALUE / 25_600;

    private ProcessLimits() {}

    public static boolean highPressure(long previousTicks) {
        return previousTicks > 800 - EXCHANGE_TICKS;
    }

    public static long discharge(long voltage, long rate, int membraneLimit, int uses) {
        if (voltage <= 0 || rate <= 0 || uses <= 0 || membraneLimit <= 0) return 0;
        return Math.min(voltage / rate, Math.min(membraneLimit, uses));
    }
}
