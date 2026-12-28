// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.Map;

/**
 * A fixed charge and measured product yield. GT counts resin in mB and additives in individual
 * items, including fractions of a formula unit. Larger charges can repeat the whole blend.
 * Only an Equation can be divided or reversed.
 */
public record Formulation(String assayNote, Map<Species, Integer> inputs,
                          Map<Species, Integer> outputs) implements Batch {
    public Formulation {
        inputs = Equation.streams(inputs);
        outputs = Equation.streams(outputs);
        if (assayNote.isBlank() || inputs.keySet().stream().noneMatch(Species::unassayed) &&
                outputs.keySet().stream().noneMatch(Species::unassayed)) {
            throw new IllegalArgumentException("Describe the material with an empirical yield or use an equation");
        }
    }

    public Formulation times(int charges) {
        if (charges < 1) throw new IllegalArgumentException("Non-positive charge count");
        if (charges == 1) return this;
        return new Formulation(assayNote, Equation.scale(inputs, charges), Equation.scale(outputs, charges));
    }
}
