// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.Map;

/**
 * A fixed charge and measured product yield. GT counts resin in mB and additives in individual
 * items, including fractions of a formula unit. These batches cannot be scaled or run in reverse
 * by equation algebra. A recipe made entirely from assayed substances must use an Equation.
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
}
