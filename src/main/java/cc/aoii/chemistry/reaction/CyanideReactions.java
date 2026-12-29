// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Species.Form.DUST;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** The ore line recycles cyanide. The thiocyanate branch consumes it. */
final class CyanideReactions {
    private CyanideReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        var cyanide = reagent("sodium_cyanide", "NaCN");
        catalog.add("cyanide/sodium", RULE, balance(of(SODIUM, gas("hydrogen_cyanide", "HCN"), OXYGEN),
                        of(cyanide, WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_cyanide", 12, 1920));
        catalog.add("cyanide/thiocyanate", RULE, balance(of(SULFUR, cyanide), of(reagent("sodium_thiocyanate", "NaSCN"))),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_thiocyanate", 100, 120));

        var gold = reagent("gold_cyanide", "AuCN");
        var depleted = salt("gold_depleted_molybdenite", 3, "MoS2");
        var concentrate = Species.stream("gregtech_chemistry:molybdenum_concentrate", DUST);
        catalog.recover("cyanide/leach", Recovery.of("The ore carries an unspecified gold fraction. No sodium is returned.",
                        amounts(Species.stream("gtceu:molybdenite", DUST).amount(3), cyanide.amount(1000)),
                        amounts(depleted.amount(3), gold.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "gold_depleted_molybdenite_dust", 100, 7680));
        catalog.add("cyanide/gold", RULE, balance(of(SODIUM, gold), of(dust("gold", 1, "Au"), cyanide)),
                CHEMICAL_REACTIONS.run(REACTOR, "gold_cyanide", 140, 1920));
        catalog.recover("cyanide/concentrate", Recovery.of("The concentrate carries gangue into the reaction furnace.",
                        amounts(depleted.amount(3), IRON_CHLORIDE.amount(250)), amounts(concentrate.amount(4))),
                CHEMICAL_REACTIONS.run(REACTOR, "molybdenum_concentrate_dust", 10, 1920));
    }
}
