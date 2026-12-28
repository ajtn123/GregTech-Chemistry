// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine.water;

import java.util.function.IntUnaryOperator;

/** Batch calculations independent of a particular controller, inventory, or random source. */
public final class Purification {
    public static final int CYCLE_TICKS = 2_400;
    public static final int LINK_RANGE = 32;
    public static final int BATCH_MB = 1_000;
    public static final int CLOG_LIMIT = 100;
    public static final long OZONE_LIMIT = 1_024_000L;
    public static final long CHLORIDE_DOSE = 100_000L;
    public static final int HELIUM_LIQUID_LIMIT = 100;
    public static final int HELIUM_PLASMA_LIMIT = 10;
    public static final long PLASMA_PER_CATALYST = 144;
    public static final int MATTER_PER_PAIR = 1_000;

    private Purification() {}

    public enum Stage {
        CLARIFICATION, OZONATION, FLOCCULATION, NEUTRALIZATION, THERMAL_CYCLING, LASER, DEGASSING, BARYONIC;

        public long powerFactor() {
            return 1L << ordinal();
        }
    }

    public static long throughput(long eu, long factor, int parallel) {
        long capacity = (long) parallel * BATCH_MB;
        if (eu <= 0 || capacity <= 0) return 0;
        // Cap before doubling. Even a very large power buffer must not overflow the controller budget.
        return Math.min(eu, capacity * factor / 2) * 2 / factor;
    }

    public static long power(long input, long factor) {
        return input * factor / 2;
    }

    public static long output(long input) {
        return input * 9 / 10;
    }

    @FunctionalInterface
    public interface Booster {
        boolean add(int grade, long amount);
    }

    public static int clarification(long dose, Booster booster) {
        if (booster.add(4, dose / 16)) return 100;
        if (booster.add(3, dose / 4)) return 95;
        if (booster.add(2, dose / 2)) return 90;
        return booster.add(1, dose) ? 85 : 70;
    }

    public static int sediment(long input, IntUnaryOperator random) {
        int trials = (int) Math.min(10_000, input / BATCH_MB);
        int deposits = 0;
        for (int i = 0; i < trials; i++) if (random.applyAsInt(800) < 3) deposits++;
        return deposits;
    }

    public record Backwash(long air, long water, int scrap) {
        public static Backwash forClog(int load, IntUnaryOperator random) {
            return new Backwash(load * 10_000L, (200L + random.applyAsInt(100)) * BATCH_MB, load / 20);
        }
    }

    public static int ozoneChance(long ozone) {
        return (int) (80 * Math.log(1 + ozone / 10_000.0) / Math.log(103.0));
    }

    public static int ozonation(long dose, long ozone, Booster booster) {
        int base = ozoneChance(ozone);
        if (booster.add(3, dose / 4)) return base + 20;
        return booster.add(2, dose) ? base + 15 : base;
    }

    public static double flocculation(long chloride) {
        long full = Math.min(10, chloride / CHLORIDE_DOSE);
        double fraction = (double) (chloride % CHLORIDE_DOSE) / CHLORIDE_DOSE;
        return 10 * full * Math.pow(2, -10 * fraction);
    }

    public static float initialPH(double random) {
        return 4.5f + 5 * (float) random;
    }

    public static boolean neutral(float ph) {
        return ph >= 6.95 && ph <= 7.05;
    }

    public static float addReagents(float ph, int hydroxide, int hydrochloricAcid) {
        if (hydroxide > 0) ph = Math.min(14, ph + hydroxide * 0.01f);
        if (hydrochloricAcid > 0) ph = Math.max(0.01f, ph - hydrochloricAcid * 0.001f);
        return ph;
    }

    public record ThermalCycle(int kelvin, int chance, boolean heated) {
        public static final int AMBIENT = 298;

        public ThermalCycle cool(int liquid, double random) {
            return new ThermalCycle(Math.max(4, kelvin - (int) (liquid * (4 + 2 * random))), chance, heated);
        }

        public ThermalCycle heat(int plasma, double random) {
            return new ThermalCycle(kelvin + (int) (plasma * (80 + 40 * random)), chance, heated);
        }

        public boolean overheated() {
            return kelvin > 12_500;
        }

        public ThermalCycle finishTick() {
            if (overheated()) return new ThermalCycle(AMBIENT, 0, false);
            if (heated && kelvin < 10) return new ThermalCycle(kelvin, chance + 33, false);
            return new ThermalCycle(kelvin, chance, heated || kelvin > 10_000);
        }
    }

    public record Laser(int window, int exposure, int chance) {
        private static final int EXPOSURE_TICKS = 80;

        public static int interval(IntUnaryOperator random) {
            return 120 + random.applyAsInt(120);
        }

        public Laser tick(boolean advance, boolean correctLens) {
            int wait = advance ? EXPOSURE_TICKS : window;
            int time = exposure;
            int score = chance;
            if (time > 0 && correctLens && ++time > EXPOSURE_TICKS) {
                time = -1;
                score += 10;
            }
            if (wait > 0 && correctLens) return new Laser(0, 1, score);
            return new Laser(Math.max(0, wait - 1), time, score);
        }
    }

    public enum GasCheck { WAITING, CLEAN, CONTAMINATED }

    /** An empty request demands an empty reagent chamber. The feed water is excluded by the controller. */
    public static GasCheck degas(long requested, long supplied, int reagentTypes) {
        if (reagentTypes == 0) return requested == 0 ? GasCheck.CLEAN : GasCheck.WAITING;
        return reagentTypes == 1 && requested > 0 && supplied >= requested
                ? GasCheck.CLEAN : GasCheck.CONTAMINATED;
    }

    public static boolean paired(int a, int b, int previous, int next) {
        return previous >= 0 && next >= 0 && ((a == previous && b == next) || (b == previous && a == next));
    }

    /** Encode an unordered pair of the six quark flavors as one of the fifteen nonzero redstone levels. */
    public static int pairSignal(int a, int b) {
        int low = Math.min(a, b);
        int high = Math.max(a, b);
        if (low < 0 || high >= 6 || low == high) return 0;
        return low * (11 - low) / 2 + high - low;
    }
}
