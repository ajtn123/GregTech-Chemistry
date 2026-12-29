// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.ALUMINIUM;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Four slurry charges fill one cracker. The slag and sludge return the salt and calcite for the next run. */
final class BauxiteReactions {
    private BauxiteReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        var slurry = Species.stream("gtceu:bauxite_slurry", LIQUID);
        var cracked = Species.stream("gtceu:cracked_bauxite_slurry", LIQUID);
        var slag = Species.stream("gtceu:bauxite_slag", DUST);
        var sludge = Species.stream("gtceu:bauxite_sludge", LIQUID);
        var decalcified = Species.stream("gtceu:decalcified_bauxite_sludge", LIQUID);

        for (var form : List.of(CRUSHED_ORE, PURIFIED_ORE)) {
            var ore = Species.stream("gtceu:bauxite", form);
            var grade = form == CRUSHED_ORE ? "crushed" : "washed";
            catalog.recover("bauxite/" + grade, Recovery.of("Either grade takes the products of two Solvay cycles.",
                            amounts(ore.amount(32), SODA_ASH.amount(12), CALCIUM_CHLORIDE.amount(6),
                                    WATER.amount(1000)),
                            amounts(slurry.amount(4000))),
                    run(MIXER, "bauxite_slurry_from_" + grade + "_bauxite", 500, 480));
        }
        catalog.recover("bauxite/cracking", Recovery.of("The steam treatment preserves the slurry volume.",
                        amounts(slurry.amount(16000), STEAM.amount(1000)), amounts(cracked.amount(16000))),
                run(CRACKER, "cracked_bauxite_slurry", 500, 480).circuit(1));
        catalog.recover("bauxite/digestion", Recovery.of("The off-gas returns sulfur trioxide for acid regeneration.",
                        amounts(cracked.amount(4000), SULFURIC_ACID.amount(1000)),
                        amounts(ALUMINIUM.amount(24), slag.amount(8), sludge.amount(2500),
                                SULFUR_TRIOXIDE.amount(1000))),
                run(LARGE_REACTOR, "bauxite_sludge_from_slurry", 500, 480));
        catalog.recover("bauxite/slag", Recovery.of("Salt returns with independent neodymium and chromium yields.",
                        amounts(slag.amount(1)), amounts(SALT.amount(1)),
                        roll(ResinColumn.NEODYMIUM.metal(), 1, 2000), roll(dust("chromium", 1, "Cr"), 1, 1000)),
                run(ELECTROMAGNETIC_SEPARATOR, "bauxite_slag_separation", 50, 120));
        catalog.recover("bauxite/decalcification", Recovery.of("Five still charges return ten calcite per digestion.",
                        amounts(sludge.amount(500)), amounts(CALCITE.amount(2), decalcified.amount(500))),
                run(DISTILLERY, "bauxite_sludge_decalcification", 100, 120).circuit(1));

        var gallium = dust("gallium", 1, "Ga");
        var iron = dust("iron", 1, "Fe");
        catalog.recover("bauxite/centrifuge", Recovery.of("Recover rutile and water. Roll for gallium three times.",
                        amounts(decalcified.amount(250)), amounts(RUTILE.amount(2), WATER.amount(250)),
                        roll(gallium, 1, 5000), roll(gallium, 1, 3000), roll(gallium, 1, 1000),
                        roll(dust("silicon_dioxide", 3, "SiO2"), 1, 9000), roll(iron, 1, 8000)),
                run(CENTRIFUGE, "bauxite_sludge_centrifuge", 100, 120));
        var ilmeniteSlag = Species.stream("gtceu:ilmenite_slag", DUST);
        catalog.recover("titanium/ilmenite_slag", Recovery.of("All three metal yields depend on the slag grade.",
                        amounts(ilmeniteSlag.amount(1)), Map.of(), roll(iron, 1, 8000),
                        roll(dust("tantalum", 1, "Ta"), 1, 200), roll(dust("niobium", 1, "Nb"), 1, 50)),
                run(ELECTROMAGNETIC_SEPARATOR, "ilmenite_separation", 50, 120));
    }
}
