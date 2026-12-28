// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.Fractionation.isotope;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;

/**
 * The five GT game yields substitute isotope IDs. Keep this a closed list so a material cannot
 * gain an unbalanced conversion by using the ordinary recovery builder with two pure grades.
 */
enum IsotopeSelection implements Batch {
    LIGHT_HYDROGEN(HYDROGEN.amount(160), isotope("deuterium", "H-2").amount(40)),
    HEAVY_HYDROGEN(isotope("deuterium", "H-2").amount(160), isotope("tritium", "H-3").amount(40)),
    LIGHT_HELIUM(HELIUM.amount(80), isotope("helium_3", "He-3").amount(5)),
    URANIUM(powder("uranium_238", "U-238", DUST),
            roll(powder("plutonium_239", "Pu-239", TINY_DUST), 1, 280),
            roll(powder("uranium_235", "U-235", TINY_DUST), 1, 2300)),
    PLUTONIUM(powder("plutonium_239", "Pu-239", DUST),
            roll(powder("uranium_238", "U-238", TINY_DUST), 1, 3400),
            roll(powder("plutonium_241", "Pu-241", DUST), 1, 2500));

    private final Map<Species, Integer> inputs;
    private final Map<Species, Integer> outputs;
    private final List<Recovery.Roll> rolls;

    IsotopeSelection(Species.Portion feed, Species.Portion fraction) {
        inputs = Map.of(feed.species(), feed.amount());
        outputs = Map.of(fraction.species(), fraction.amount());
        rolls = List.of();
    }

    IsotopeSelection(Species dust, Recovery.Roll... fractions) {
        inputs = Map.of(dust, 1);
        outputs = Map.of();
        rolls = List.of(fractions);
    }

    private static Species powder(String path, String symbol, Species.Form form) {
        return new Species("gtceu:" + path, form, form == DUST ? 1 : 9, Map.of(symbol, 1), 0);
    }

    @Override public Map<Species, Integer> inputs() { return inputs; }
    @Override public Map<Species, Integer> outputs() { return outputs; }
    @Override public List<Recovery.Roll> rolls() { return rolls; }
    @Override public String assayNote() { return "GT centrifuge isotope yield for " + name() + "."; }
}
