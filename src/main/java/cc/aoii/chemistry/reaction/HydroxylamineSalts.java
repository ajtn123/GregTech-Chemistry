// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.POTASSIUM_SULFATE;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.SULFURIC_ACID;
import static cc.aoii.chemistry.reaction.InorganicSpecies.WATER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static java.util.List.of;

/** Two disulfonate batches supply one sulfate charge for the large reactor. */
final class HydroxylamineSalts {
    private HydroxylamineSalts() {}

    static void register(ReactionCatalog.Builder catalog) {
        var disulfonate = salt("potassium_hydroxylaminedisulfonate", 13, "K2NHS2O7");
        var sulfate = salt("hydroxylammonium_sulfate", 17, "N2H8SO6");
        catalog.add("hydroxylamine/disulfonate", RULE, balance(of(salt("potassium_bisulfite", 6, "KHSO3"),
                        reagent("nitrous_acid", "HNO2")), of(disulfonate, WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "potassium_hydroxylaminedisulfonate_dust", 200, 1920));
        catalog.add("hydroxylamine/sulfate", RULE,
                balance(of(disulfonate, WATER), of(sulfate, POTASSIUM_SULFATE, SULFURIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "hydroxylammonium_sulfate_dust", 200, 1920));
    }
}
