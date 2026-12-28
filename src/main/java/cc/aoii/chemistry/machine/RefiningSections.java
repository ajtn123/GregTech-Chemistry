// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

/** Four banks share one coil rating. A partial bank never counts as a finished processing section. */
public record RefiningSections(int cells) {
    public static final int BANK = 42;
    public static final int BANKS = 4;
    public static final int SLOTS = BANK * BANKS;
    public static final RefiningSections EMPTY = new RefiningSections(0);

    public RefiningSections {
        if (cells < 0 || cells > SLOTS) throw new IllegalArgumentException("Invalid refining cell count " + cells);
    }

    public int banks() {
        return cells / BANK;
    }

    public long capacity(long coilLimit) {
        if (coilLimit <= 0) throw new IllegalArgumentException("Invalid coil limit");
        return banks() == 0 ? 0 : Math.max(1, coilLimit >> (BANKS - banks()));
    }
}
