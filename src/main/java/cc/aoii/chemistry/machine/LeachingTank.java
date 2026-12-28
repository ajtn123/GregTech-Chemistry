// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

/** A snapshot of the fitted hardware. No feed or product quantity participates in the checks. */
public record LeachingTank(boolean lid, int lining, int coils, boolean manifold, boolean advancedPorts,
                           boolean extension) {
    public static final int LINING = 4;
    public static final int COILS = 8;
    public static final LeachingTank BARE = new LeachingTank(false, 0, 0, false, false, false);

    public enum Missing { NONE, LID, LINING, COILS, MANIFOLD, EXTENSION }

    public LeachingTank {
        if (lining < 0 || lining > LINING || coils < 0 || coils > COILS) {
            throw new IllegalArgumentException("Unexpected leaching tank dimensions");
        }
    }

    /** A paid order keeps the equipment it used to set its parallel and temperature limits. */
    public Missing missing(boolean digestion, boolean usedManifold, boolean usedExtension) {
        if ((advancedPorts || usedManifold) && !manifold) return Missing.MANIFOLD;
        if (usedExtension && !extension) return Missing.EXTENSION;
        if (digestion) {
            if (!lid) return Missing.LID;
            if (lining != LINING) return Missing.LINING;
            if (coils != COILS) return Missing.COILS;
        }
        return Missing.NONE;
    }

    /** The manifold restores the old distribution core's coil scaling only on a complete heated floor. */
    public boolean distributedHeat() {
        return manifold && coils == COILS;
    }

    public long parallels(long hatch, long coilLimit) {
        long limit = Math.max(1, hatch);
        if (distributedHeat()) limit = Math.max(limit, coilLimit);
        if (!extension) return limit;
        return limit > Long.MAX_VALUE / 2 ? Long.MAX_VALUE : limit * 2;
    }

    public int threads(int installed) {
        return manifold ? Math.max(1, installed) : 1;
    }
}
