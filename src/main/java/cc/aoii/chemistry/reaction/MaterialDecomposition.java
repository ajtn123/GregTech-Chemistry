// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.LinkedHashMap;
import java.util.Map;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CENTRIFUGE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ELECTROLYZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.DUST;

/** Generate one decomposition from GT material parts, in their declared slot order. */
public final class MaterialDecomposition {
    private MaterialDecomposition() {}

    /**
     * Each part is a dust or a bucket. A fluid feed always supplies one bucket.
     * GT formats digits in the recipe suffix separately from the material registry path.
     */
    public static void add(ReactionCatalog.Builder catalog, Species feed, String recipeSuffix,
                           Map<Species, Integer> components, boolean electrolyze, long protons, long mass) {
        checkGrade(feed);
        if (recipeSuffix == null || recipeSuffix.isBlank()) throw new IllegalArgumentException("Missing recipe suffix");
        if (components.isEmpty()) throw new IllegalArgumentException("Missing components for " + feed.id());
        var products = new LinkedHashMap<Species, Integer>();
        var fluids = new LinkedHashMap<Species, Integer>();
        long parts = 0;
        int common = 0;
        for (var entry : components.entrySet()) {
            var grade = entry.getKey();
            checkGrade(grade);
            int amount = entry.getValue();
            if (amount <= 0) throw new IllegalArgumentException("Invalid component amount for " + grade.id());
            parts += amount;
            common = gcd(common, amount);
            (grade.form() == DUST ? products : fluids).put(grade, amount);
        }

        // Any common divisor of the components also divides their sum. Reduce before converting to mB.
        int divisor = feed.form() == DUST ? common : 1;
        parts /= divisor;
        products.replaceAll((grade, amount) -> amount / divisor);
        fluids.forEach((grade, amount) -> products.put(grade, Math.multiplyExact(amount / divisor, 1000)));
        int charge = feed.form() == DUST ? Math.toIntExact(parts) : 1000;
        var batch = Recovery.of("GT material components specify recovery yields without a chemical formula.",
                Map.of(feed, charge), products);
        int ticks = duration(parts, electrolyze ? protons : mass, electrolyze);
        var route = electrolyze
                ? run(ELECTROLYZER, "decomposition_electrolyzing_" + recipeSuffix, ticks, components.size() <= 2 ? 30 : 60)
                : run(CENTRIFUGE, "decomposition_centrifuging__" + recipeSuffix, ticks, 30);
        catalog.recover("material/" + (electrolyze ? "electrolyzer/" : "centrifuge/") + route.path(), batch, route);
    }

    private static void checkGrade(Species grade) {
        if (!grade.unassayed() || grade.form().solid() && grade.form() != DUST) {
            throw new IllegalArgumentException("Expected an unassayed dust or fluid for " + grade.id());
        }
    }

    private static int gcd(int a, int b) {
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }

    private static int duration(long parts, long weight, boolean electrolyze) {
        if (weight <= 0) throw new IllegalArgumentException("Expected positive protons or mass");
        // Bound the product before multiplication, including material properties near the long limit.
        if (weight > Integer.MAX_VALUE / parts) return Integer.MAX_VALUE;
        long work = weight * parts;
        return (int) Math.min(Integer.MAX_VALUE, electrolyze ? 2 * work : (3 * work + 1) / 2);
    }
}
