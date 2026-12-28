// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.POLYMERIZATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.RARE_EARTH;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ResinColumn.CERIUM;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Fixed-assay reagents and the cerium oxalate loop, separate from the mixed ore recoveries. */
final class RareEarthReagents {
    static final Species OXALIC_ACID = Species.of("gregtech_chemistry:oxalic_acid", LIQUID, 1000, "C2H2O4");
    static final Species ETHYL_HEXANOL = Species.of("gregtech_chemistry:ethyl_hexanol", LIQUID, 1000, "C8H18O");
    static final Species VANADIA = Species.of("gregtech_chemistry:vanadium_pentoxide", DUST, 7, "V2O5");
    static final Species CERIUM_CHLORIDE = Species.of("gregtech_chemistry:cerium_chloride", DUST, 4, "CeCl3");
    static final Species CERIUM_OXALATE = Species.of("gregtech_chemistry:cerium_oxalate", DUST, 20, "Ce2C6O12");

    private RareEarthReagents() {}

    static void register(ReactionCatalog.Builder catalog) {
        var vanadium = dust("vanadium", 1, "V");
        catalog.add("rare_earth/vanadia", RULE, balance(of(vanadium, OXYGEN), of(VANADIA)),
                RARE_EARTH.heated(REACTION_FURNACE, "vanadium_pentoxide_powder24", 200, 120, 2500));

        var catalyst = VANADIA.amount(1);
        var ethanol = liquid("ethanol", "C2H6O");
        var methanol = liquid("methanol", "CH4O");
        var sugar = dust("sugar", 3, "CH2O");
        catalog.catalyzed("oxalic_acid/ethanol", RULE,
                balance(of(OXYGEN, ethanol), of(OXALIC_ACID, WATER)).times(9), catalyst,
                RARE_EARTH.run(LARGE_REACTOR, "oxalic_acid21", 400, 240));
        // The carbon feeds can substitute for each other algebraically. Fix their intended 1:1 ratio.
        catalog.catalyzed("oxalic_acid/methanol", HANDWRITTEN,
                new Equation(amounts(OXYGEN.amount(27000), methanol.amount(9000), CARBON_MONOXIDE.amount(9000)),
                        amounts(OXALIC_ACID.amount(9000), WATER.amount(9000))), catalyst,
                RARE_EARTH.run(LARGE_REACTOR, "oxalic_acid22", 400, 240));
        catalog.catalyzed("oxalic_acid/sugar", RULE,
                balance(of(sugar, NITRIC_ACID), of(OXALIC_ACID, NITRIC_OXIDE, WATER)).times(3), catalyst,
                RARE_EARTH.run(LARGE_REACTOR, "oxalic_acid23", 300, 120));

        catalog.add("rare_earth/precipitate_cerium", RULE,
                balance(of(CERIUM_CHLORIDE, OXALIC_ACID), of(CERIUM_OXALATE, HYDROCHLORIC_ACID)),
                RARE_EARTH.run(LARGE_REACTOR, "cerium_oxalate_powder20", 300, 480));
        catalog.add("rare_earth/calcine_cerium", RULE,
                balance(of(CERIUM_OXALATE, CARBON), of(CERIUM.oxide(), CARBON_MONOXIDE)),
                RARE_EARTH.heated(REACTION_FURNACE, "cerium_oxalate_powder25", 200, 480, 800));

        // Use the pack's P507 formula. Account for spent liquor and off-gas as unrecovered equivalents.
        var phosphoric = liquid("phosphoric_acid", "H3PO4");
        catalog.add("rare_earth/p507", HANDWRITTEN,
                new Equation(amounts(SODIUM.amount(2), ETHYL_HEXANOL.amount(2000),
                                phosphoric.amount(2000), ethanol.amount(2000)),
                        amounts(ResinColumn.EXTRACTANT.amount(1000)),
                        amounts(SODIUM_HYDROXIDE.amount(6), phosphoric.amount(1000), ethanol.amount(1000),
                                WATER.amount(2000), HYDROGEN.amount(3000)), ""),
                POLYMERIZATION.run(POLYMERIZER, "make_p507_2", 1200, 1920));
    }
}
