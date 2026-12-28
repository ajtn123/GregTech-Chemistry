// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.OperatingWindow.Rating;

/** One rating per formed vessel. Only the casing and the central pipe can change the lining. */
public record ReactorShell(int steelWalls, boolean steelPipe, int coilKelvin) {
    public static final int MAX_STEEL_PARALLELS = 4;
    public static final int MAX_STEEL_KELVIN = 1400;
    public static final int MAX_STEEL_KPA = 300;
    public static final Rating STEEL_LIMIT = new Rating(MAX_STEEL_KELVIN, MAX_STEEL_KPA);

    public ReactorShell {
        if (steelWalls < 0 || steelWalls > 24 || coilKelvin < 293) {
            throw new IllegalArgumentException("Invalid large reactor hardware");
        }
    }

    public boolean lined() {
        return steelWalls == 0 && !steelPipe;
    }

    public int maxKelvin() {
        return Math.min(coilKelvin, lined() ? ChamberProgram.MAX_KELVIN : MAX_STEEL_KELVIN);
    }

    public int maxKpa() {
        return lined() ? ChamberProgram.MAX_KPA : MAX_STEEL_KPA;
    }

    public Rating rating() {
        return new Rating(maxKelvin(), maxKpa());
    }

    /** Partial relining is safe. One exposed steel face still limits the whole vessel. */
    public boolean accepts(boolean steelCompatible) {
        return lined() || steelCompatible;
    }

    /** Paid batches keep the performance and operating point they started with. */
    public boolean holds(boolean usedLining, int kelvin, int kpa) {
        if (usedLining && !lined()) return false;
        if (kelvin == 0 && kpa == 0) return true;
        return kelvin >= 293 && kelvin <= maxKelvin() && kpa >= 100 && kpa <= maxKpa();
    }

    /** Physical capacity before checking available feed and empty outputs. */
    public static int steelCapacity(long voltage, long batchPower) {
        if (batchPower <= 0 || voltage < batchPower) return 0;
        return (int) Math.min(MAX_STEEL_PARALLELS, voltage / batchPower);
    }
}
