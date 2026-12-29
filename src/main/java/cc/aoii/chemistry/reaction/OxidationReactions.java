// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.METHANE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Species.Form.CATALYST;
import static java.util.List.of;

/** Oxygen transfer and direct halogenation, including the selector for iridium chloride. */
final class OxidationReactions {
    private OxidationReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        catalog.add("oxidation/perchlorate", RULE, balance(of(salt("sodium_chlorate", 5, "NaClO3"), HYDROGEN_PEROXIDE),
                        of(salt("sodium_perchlorate", 6, "NaClO4"), WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_perchlorate_dust", 480, 120));
        catalog.add("oxidation/pentoxide", RULE,
                balance(of(reagent("ozone", "O3"), NITROGEN_DIOXIDE), of(reagent("nitrogen_pentoxide", "N2O5"))),
                CHEMICAL_REACTIONS.run(REACTOR, "nitrogen_pentoxide", 240, 480));
        catalog.add("oxidation/krypton", RULE,
                balance(of(FLUORINE, gas("krypton", "Kr")), of(reagent("krypton_difluoride", "KrF2"))),
                CHEMICAL_REACTIONS.run(REACTOR, "krypton_difluoride", 190, 480)
                        .using(Species.item("gtceu:blacklight").amount(1)));
        catalog.add("oxidation/iridium", RULE,
                balance(of(dust("iridium", 1, "Ir"), CHLORINE), of(dust("iridium_chloride", 4, "IrCl3"))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "iridium_chloride_dust", 800, 30720).circuit(24));
        var magnesium = MAGNESIUM.grade(MAGNESIUM.id(), CATALYST, 1);
        var tin = dust("tin", 1, "Sn");
        catalog.add("oxidation/tin", RULE, balance(of(tin, METHANE, OXYGEN, CHLORINE),
                        of(reagent("trimethyltin_chloride", "C3H9SnCl"), DILUTED_HCL))
                        .consumeAid(magnesium.amount(1)).inputOrder(magnesium, tin, METHANE, OXYGEN, CHLORINE),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "trimethyltin_chloride", 320, 30720).inCleanroom());
    }
}
