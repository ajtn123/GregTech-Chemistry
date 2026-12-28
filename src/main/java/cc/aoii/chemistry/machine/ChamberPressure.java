// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

/**
 * Each chamber has a regulator for one pressurized batch. Extra simultaneous batches borrow
 * a working volume of high-pressure nitrogen from a closed reservoir. Below atmospheric pressure
 * every parallel needs a share of the pump. Neither service uses the material inventory.
 */
public final class ChamberPressure {
    public static final int ATMOSPHERE = 100;
    public static final int MIN_KPA = 20;
    public static final int KPA_PER_TIER = 20;

    /** Pack controllers expose the best live pump attached to the vessel. */
    public interface VacuumSource {
        int vacuumTier();
    }

    private ChamberPressure() {}

    public static int vacuumCapacity(int tier) {
        if (tier < 0) throw new IllegalArgumentException("Negative vacuum tier");
        return Math.multiplyExact(tier, KPA_PER_TIER);
    }

    public static boolean belowAtmosphere(int kpa) {
        return kpa > 0 && kpa < ATMOSPHERE;
    }

    private static void check(int kpa) {
        if (kpa != 0 && (kpa < MIN_KPA || kpa > ChamberProgram.MAX_KPA)) {
            throw new IllegalArgumentException("Invalid plant pressure " + kpa);
        }
    }

    /** A tier supplies a 20 kPa drop to one batch, or 10 kPa to each of two batches. */
    public static int vacuumRequired(int kpa, int parallels) {
        check(kpa);
        if (parallels < 1) throw new IllegalArgumentException("Expected a positive batch count");
        return belowAtmosphere(kpa) ? Math.multiplyExact(ATMOSPHERE - kpa, parallels) : 0;
    }

    public static int vacuumLimit(int kpa, int available) {
        if (available < 0) throw new IllegalArgumentException("Negative pump capacity");
        int charge = vacuumRequired(kpa, 1);
        return charge == 0 ? Integer.MAX_VALUE : available / charge;
    }

    /** A missing setpoint denotes an ordinary fixed recipe. All pressures are absolute kPa. */
    public static int perExtraBatch(int kpa) {
        check(kpa);
        return Math.max(0, kpa - ATMOSPHERE) * 2;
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
