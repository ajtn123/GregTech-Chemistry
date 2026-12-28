// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

/**
 * Each chamber has a regulator for one pressurized batch. Extra simultaneous batches borrow
 * a working volume of high-pressure nitrogen from a closed reservoir. The gas is never a feed.
 */
public final class ChamberPressure {
    private ChamberPressure() {}

    /** A missing setpoint denotes an ordinary fixed recipe. All pressures are absolute kPa. */
    public static int perExtraBatch(int kpa) {
        if (kpa == 0) return 0;
        if (kpa < 100 || kpa > ChamberProgram.MAX_KPA) throw new IllegalArgumentException("Invalid plant pressure " + kpa);
        return (kpa - 100) * 2;
    }

    public static int required(int kpa, int parallels) {
        if (parallels < 1) throw new IllegalArgumentException("Expected a positive batch count");
        return Math.multiplyExact(perExtraBatch(kpa), parallels - 1);
    }

    public static int limit(int kpa, int available) {
        if (available < 0) throw new IllegalArgumentException("Negative reservoir capacity");
        int charge = perExtraBatch(kpa);
        return charge == 0 ? Integer.MAX_VALUE : 1 + available / charge;
    }
}
