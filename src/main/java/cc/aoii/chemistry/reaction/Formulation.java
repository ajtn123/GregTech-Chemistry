// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A fixed charge and measured product yield. GT counts resin in mB and additives in individual
 * items, including fractions of a formula unit. Larger charges can repeat the whole blend.
 * Only an Equation can be divided or reversed.
 */
public record Formulation(String assayNote, Map<Species, Integer> inputs,
                          Map<Species, Integer> outputs, Map<Species, Integer> inputChances) implements Batch {
    public Formulation(String assayNote, Map<Species, Integer> inputs, Map<Species, Integer> outputs) {
        this(assayNote, inputs, outputs, Map.of());
    }

    public Formulation {
        inputs = Equation.streams(inputs);
        outputs = Equation.streams(outputs);
        inputChances = Map.copyOf(inputChances);
        for (var entry : inputChances.entrySet()) {
            if (!inputs.containsKey(entry.getKey()) || !entry.getKey().form().solid() ||
                    entry.getValue() <= 0 || entry.getValue() >= 10_000) {
                throw new IllegalArgumentException("Expected a required solid with a partial consumption chance");
            }
        }
        if (assayNote.isBlank() || inputs.keySet().stream().noneMatch(Species::unassayed) &&
                outputs.keySet().stream().noneMatch(Species::unassayed)) {
            throw new IllegalArgumentException("Describe the material with an empirical yield or use an equation");
        }
    }

    /** A solid support of unspecified composition is spent in full, even in the reverse direction. */
    static Formulation supported(Equation reaction, Species.Portion support) {
        var solid = support.species();
        if (!solid.form().solid() || !solid.unassayed() || !reaction.losses().isEmpty()
                || !reaction.assayNote().isEmpty() || reaction.inputs().containsKey(solid)
                || reaction.outputs().containsKey(solid)) {
            throw new IllegalArgumentException("Expected a closed reaction and a separate consumable support");
        }
        var feeds = new LinkedHashMap<Species, Integer>();
        feeds.put(solid, support.amount());
        feeds.putAll(reaction.inputs());
        return new Formulation("The balanced charge spends the entire " + solid.path().replace('_', ' ') + " support.",
                feeds, reaction.outputs());
    }

    public Formulation times(int charges) {
        if (charges < 1) throw new IllegalArgumentException("Non-positive charge count");
        if (charges == 1) return this;
        if (!inputChances.isEmpty()) throw new IllegalArgumentException("Roll each charge separately");
        return new Formulation(assayNote, Equation.scale(inputs, charges), Equation.scale(outputs, charges));
    }
}
