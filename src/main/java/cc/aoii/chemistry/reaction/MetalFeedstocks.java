// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.organic;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.HANDWRITTEN;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Bismuth compounds and the borocarbide, organic donor and cuprate furnace feeds. */
final class MetalFeedstocks {
    private MetalFeedstocks() {}

    static void register(ReactionCatalog.Builder catalog) {
        var bismuth = dust("bismuth", 1, "Bi");
        // These grades keep the registered material formulas and legacy recipe names.
        catalog.add("metal/bismuth_tellurite", RULE,
                balance(of(bismuth, dust("tellurium", 1, "Te")), of(salt("bismuth_tellurite", 5, "Bi2Te3"))),
                CHEMICAL_REACTIONS.run(REACTOR, "bismuth_tellurite_dust", 760, 120));
        catalog.add("metal/dibismuth", RULE, balance(of(bismuth, dust("boron", 1, "B"), HYDROGEN),
                        of(salt("dibismuthhydroborat", 4, "Bi2BH"))),
                CHEMICAL_REACTIONS.run(REACTOR, "dibismuthhydroborat_dust", 590, 90));

        var carbide = salt("francium_carbide", 4, "Fr2C2");
        catalog.add("carbide/francium", RULE, balance(of(dust("francium", 1, "Fr"), organic("acetylene", "C2H2")),
                        of(carbide, HYDROGEN)),
                CHEMICAL_REACTIONS.run(REACTOR, "francium_carbide_dust", 260, 480));
        catalog.add("carbide/boron_francium", RULE,
                balance(of(carbide, salt("boron_carbide", 7, "B4C3")), of(salt("boron_francium_carbide", 15, "Fr4B4C7"))),
                CHEMICAL_REACTIONS.run(REACTOR, "boron_francium_carbide_dust", 900, 7680));

        catalog.add("metal/lithium_thiinediselenide", RULE, balance(of(dust("selenium", 1, "Se"),
                        organic("bromodihydrothiine", "C4H4S2Br2"), organic("butyl_lithium", "C4H9Li")),
                        of(salt("lithium_thiinediselenide", 14, "C4H4S2Li2Se2"), organic("bromobutane", "C4H9Br"))),
                CHEMICAL_REACTIONS.run(REACTOR, "lithium_thiinediselenide_dust", 290, 30720));
        mixedOxides(catalog);
    }

    private static void mixedOxides(ReactionCatalog.Builder catalog) {
        // The arc furnace takes one 12-dust unit. The source fixes the four fluid returns.
        catalog.add("metal/ybco", HANDWRITTEN, new Equation(
                        amounts(salt("copper_nitrate", 9, "CuN2O6").amount(27),
                                salt("barium_nitrate", 9, "BaN2O6").amount(18),
                                salt("yttrium_nitrate", 13, "YN3O9").amount(13),
                                organic("citric_acid", "C6H8O7").amount(1000), AMMONIA.amount(2000)),
                        amounts(salt("well_mixed_ybc_oxides", 12, "YBa2Cu3O6").amount(12), NITROGEN_DIOXIDE.amount(15000),
                                CARBON_MONOXIDE.amount(6000), WATER.amount(4000), HYDROGEN.amount(6000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "well_mixed_ybcoxides", 260, 1920));
    }
}
