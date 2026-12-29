// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import java.math.BigInteger;

/** Whole batches on both electrodes. A null result means the machine cannot run this combination. */
public record ReactionBalance(long firstMultiplier, long secondMultiplier) {
    public record Charge(ReactionBalance balance, int millibuckets) {}

    /** A GT stack must be able to hold the entire charge before its contents are copied. */
    public static boolean fitsStack(int amount, long batches) {
        return amount > 0 && batches > 0 && batches <= Integer.MAX_VALUE / amount;
    }

    public static ReactionBalance cross(long left, long right) {
        if (left == 0 || right == 0 || (left ^ right) >= 0 ||
                left == Long.MIN_VALUE || right == Long.MIN_VALUE) return null;
        long a = Math.abs(left);
        long b = Math.abs(right);
        long divisor = gcd(a, b);
        return new ReactionBalance(b / divisor, a / divisor);
    }

    private static long gcd(long a, long b) {
        while (b != 0) {
            long next = a % b;
            a = b;
            b = next;
        }
        return a;
    }

    /**
     * Apply efficiency before reducing the ratio, then increase both coefficients together until the
     * converted energy fills at least one mB. Only the final transfer is rounded down.
     */
    public static Charge fuel(long left, long right, boolean fuelOnLeft, long energy, long density, int percent) {
        ReactionBalance pair = cross(left, right);
        if (pair == null || energy < 1 || density < 1 || percent < 1) return null;
        BigInteger fuel = BigInteger.valueOf(fuelOnLeft ? pair.firstMultiplier : pair.secondMultiplier)
                .multiply(BigInteger.valueOf(100));
        BigInteger electrolyte = BigInteger.valueOf(fuelOnLeft ? pair.secondMultiplier : pair.firstMultiplier)
                .multiply(BigInteger.valueOf(percent));
        BigInteger gcd = fuel.gcd(electrolyte);
        fuel = fuel.divide(gcd);
        electrolyte = electrolyte.divide(gcd);

        BigInteger supplied = fuel.multiply(BigInteger.valueOf(energy)).multiply(BigInteger.valueOf(percent));
        BigInteger perUnit = BigInteger.valueOf(density).multiply(BigInteger.valueOf(100));
        BigInteger scale = perUnit.subtract(BigInteger.ONE).divide(supplied).add(BigInteger.ONE);
        BigInteger stored = supplied.multiply(scale).divide(perUnit);
        fuel = fuel.multiply(scale);
        electrolyte = electrolyte.multiply(scale);
        if (fuel.bitLength() > 31 || electrolyte.bitLength() > 31 || stored.bitLength() > 31) return null;

        var balance = fuelOnLeft ? new ReactionBalance(fuel.longValue(), electrolyte.longValue())
                : new ReactionBalance(electrolyte.longValue(), fuel.longValue());
        return new Charge(balance, stored.intValueExact());
    }
}
