// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * One-way separation of a mixture with no fixed assay. The machine receives an ordered set of
 * guaranteed products, then independent solid rolls. Two rolls for the same material stay distinct.
 */
public record Recovery(Map<Species, Integer> inputs, Map<Species, Integer> outputs,
                       List<Roll> rolls, String assayNote, Map<Species, Integer> losses) implements Batch {
    /** The stored numerator and denominator match GT's recipe content, including exact fractions. */
    public record Roll(Species product, int count, int chance, int maxChance) {
        public Roll(Species product, int count, int chance) {
            this(product, count, chance, 10_000);
        }

        public Roll {
            if (!product.form().solid() || count < 1 || chance < 1 || chance >= maxChance || maxChance > 10_000) {
                throw new IllegalArgumentException("Expected a positive solid yield with a probability between zero and one");
            }
            int scale = 10_000 / maxChance;
            chance *= scale;
            maxChance *= scale;
        }
    }

    public Recovery {
        Objects.requireNonNull(assayNote);
        inputs = Equation.streams(inputs);
        outputs = outputs.isEmpty() ? Map.of() : Equation.streams(outputs);
        rolls = List.copyOf(rolls);
        losses = losses.isEmpty() ? Map.of() : Equation.streams(losses);
        if (outputs.isEmpty() && rolls.isEmpty()) throw new IllegalArgumentException("Missing separation products");
        if (assayNote.isBlank() || inputs.keySet().stream().noneMatch(Species::unassayed)
                && outputs.keySet().stream().noneMatch(Species::unassayed)
                && rolls.stream().noneMatch(roll -> roll.product().unassayed())) {
            throw new IllegalArgumentException("Specify the unassayed stream or use a balanced equation");
        }
    }

    public static Recovery of(String note, Map<Species, Integer> feeds, Map<Species, Integer> products, Roll... rolls) {
        return new Recovery(feeds, products, List.of(rolls), note, Map.of());
    }

    public static Roll fraction(Species product, int count, int numerator, int denominator) {
        return new Roll(product, count, numerator, denominator);
    }

    public static Roll roll(Species product, int count, int chance) {
        return new Roll(product, count, chance);
    }
}
