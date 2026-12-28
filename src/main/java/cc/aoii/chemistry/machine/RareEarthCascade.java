// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

/** Each complete rotor bank can process a different feed. The glass limits a single cascade job. */
public record RareEarthCascade(int gearboxes, boolean module, int windows, int glassTier, boolean laser) {
    public static final int BANK_SIZE = 8;
    public static final int MAX_BANKS = 3;
    public static final int WINDOWS = 8;
    public static final RareEarthCascade BARE = new RareEarthCascade(0, false, 0, 0, false);
    public enum Missing { NONE, CASCADE, WINDOWS, GRADE, ROTORS }

    public RareEarthCascade {
        if (gearboxes < 0 || gearboxes > BANK_SIZE * MAX_BANKS || windows < 0 || windows > WINDOWS ||
                glassTier < 0 || (windows > 0) != (glassTier > 0)) {
            throw new IllegalArgumentException("Invalid rare earth centrifuge equipment");
        }
    }

    public int banks() { return gearboxes / BANK_SIZE; }
    public int jobs() { return 1 + banks(); }
    public int activeTier() { return module && windows == WINDOWS ? glassTier : 0; }

    /** A missing parallel hatch means a single ordinary charge or the full rated cascade capacity. */
    public long parallels(long hatch) {
        if (activeTier() == 0) return Math.max(1, hatch);
        long limit = 1L << (2 * Math.min(31, glassTier));
        return hatch > 0 ? Math.min(limit, hatch) : limit;
    }

    public Missing missing(int paidBanks, int paidTier) {
        if ((laser || paidTier > 0) && !module) return Missing.CASCADE;
        if (module && windows < WINDOWS) return Missing.WINDOWS;
        if (activeTier() < paidTier) return Missing.GRADE;
        if (banks() < paidBanks) return Missing.ROTORS;
        return Missing.NONE;
    }
}
