// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine;

/** The operating window and warm-up of a steam cracker. All product amounts are in millibuckets. */
public record CrackingCurve(int minimum, int maximum, int kelvinPerQuadrupling, int warmupBatches, int peakPercent) {
    private static final int BASE_PERCENT = 40;

    public CrackingCurve {
        if (minimum < 0 || maximum <= minimum || kelvinPerQuadrupling <= 0 || warmupBatches <= 0 ||
                peakPercent < BASE_PERCENT) throw new IllegalArgumentException("Invalid cracking curve");
    }

    public int parallelLimit(int temperature) {
        int extra = Math.clamp(temperature, minimum, maximum) - minimum;
        return (int) Math.pow(4, (double) extra / kelvinPerQuadrupling);
    }

    public record Fractions(int severe, int light) {}

    public Fractions split(long baseOutput, int temperature, int completed) {
        if (temperature < minimum || baseOutput <= 0) return null;
        long ramp = (long) Math.clamp(completed, 0, warmupBatches) * (peakPercent - BASE_PERCENT);
        long efficiency = BASE_PERCENT + ramp / warmupBatches;
        if (baseOutput > Integer.MAX_VALUE * (long) BASE_PERCENT / efficiency) return null;
        int total = (int) (baseOutput * efficiency / BASE_PERCENT);
        int severe = (int) ((long) total * (Math.min(temperature, maximum) - minimum) / (maximum - minimum));
        return new Fractions(severe, total - severe);
    }
}
