// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;

/** One pass through a machine, in slot order. Only equations support division and reversal. */
public sealed interface Batch permits Equation, Formulation, Recovery, IsotopeSelection {
    Map<Species, Integer> inputs();
    Map<Species, Integer> outputs();
    String assayNote();

    /** Required at startup, with a per-ten-thousand chance to consume the supplied solid. */
    default Map<Species, Integer> inputChances() {
        return Map.of();
    }

    default Map<Species, Integer> losses() {
        return Map.of();
    }

    default List<Recovery.Roll> rolls() {
        return List.of();
    }

    /** Guaranteed item slots that follow the rolls, such as the stone from untreated ore. */
    default int trailingSolids() {
        return 0;
    }
}
