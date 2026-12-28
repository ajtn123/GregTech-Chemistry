// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.RareEarthReactions.RARE_DUST;
import static cc.aoii.chemistry.reaction.RareEarthReactions.solution;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.DISSOLUTION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.DISSOLUTION_TREATMENT;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** The recipe fixes the two metered feeds. Surplus stock never changes what leaves the tank. */
final class Leaching {
    private Leaching() {}

    static void register(ReactionCatalog.Builder catalog) {
        var flue = Species.stream("gregtech_chemistry:molybdenum_flue", GAS);
        catalog.recover("leaching/hydroxides", Recovery.of("Leach mixed rare earths into a hydroxide suspension.",
                        amounts(RARE_DUST.amount(10), SODIUM_HYDROXIDE.amount(30),
                                PHOSPHORIC_ACID.amount(1000), WATER.amount(9000)),
                        amounts(solution("rare_earth_hydroxides").amount(10000))),
                DISSOLUTION_TREATMENT.run(DISSOLUTION, "rare_earth_hydroxides", 800, 480));
        catalog.recover("leaching/rhenium", Recovery.of("Absorb the rhenium fraction of the flue gas in water.",
                        amounts(flue.amount(30000), WATER.amount(2500)),
                        amounts(solution("rhenium_sulfuric_solution").amount(30000))),
                DISSOLUTION_TREATMENT.run(DISSOLUTION, "rhenium_sulfuric_solution", 3000, 1920));
        catalog.recover("leaching/mixed_nitrates", Recovery.of("Dissolve the mixed hydroxides for centrifugal recovery.",
                        amounts(solution("actinium_radium_hydroxide_solution").amount(10000), NITRIC_ACID.amount(120000)),
                        amounts(solution("actinium_radium_nitrate_solution").amount(130000))),
                DISSOLUTION_TREATMENT.run(DISSOLUTION, "actinium_radium_hydroxide_solution", 2900, 3840));
    }

    static void pack(ReactionCatalog.Builder catalog, PackReagent.Keys keys) {
        var smoke = Species.stream(keys.id(BEDROCK_SMOKE), GAS);
        var soot = Species.stream(keys.id(BEDROCK_SOOT_SOLUTION), LIQUID);
        catalog.recover("leaching/bedrock", Recovery.of("Capture the bedrock smoke as a naquadah-bearing suspension.",
                        amounts(dust("naquadah", 1, "Nq").amount(10), smoke.amount(10000), DISTILLED_WATER.amount(10000)),
                        amounts(soot.amount(10000))),
                DISSOLUTION_TREATMENT.run(DISSOLUTION, "bedrock_soot_solution", 4000, 7680));
        var carrier = solution("ultra_low_viscosity_ionic_carrier");
        var dispersant = Species.stream(keys.id(COSMIC_DUST_DISPERSANT), LIQUID);
        catalog.recover("leaching/cosmic_dust", Recovery.of("Disperse cosmic dust in ionic carrier with molten neutronium.",
                        amounts(keys.dust(COSMIC_DUST).amount(4), carrier.amount(5000),
                                Species.of("gtceu:neutronium", LIQUID, 144, "Nt").amount(576)),
                        amounts(dispersant.amount(6000))),
                DISSOLUTION_TREATMENT.run(DISSOLUTION, "cosmic_dust_dispersant", 45000, 12280));
    }
}
