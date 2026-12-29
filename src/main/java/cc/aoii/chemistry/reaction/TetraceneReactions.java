// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.IODINE;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.HANDWRITTEN;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Species.Form.CATALYST;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Two acetylating charges supply the tetracene run. The nitrile branch shares the succinimide return. */
final class TetraceneReactions {
    private static final Species BROMIDE = compoundDust("bromo_succinimide", 12, "C4H4BrNO2");
    private static final Species IMIDE = compoundDust("succinimide", 12, "C4H5NO2");
    private static final Species SILANE = organic("trimethylchlorosilane", "C3H9SiCl");
    private static final Species ACETYLATING = organic("acetylating_reagent", "C9H12Mg2Br2Si");
    private static final Species IODIDE = organic("dihydroiodotetracene", "C18H13I");

    private TetraceneReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        catalog.add("tetracene/acetylating_reagent", RULE,
                balance(of(MAGNESIUM_CHLORIDE, liquid("bromine", "Br"), SILANE, organic("acetylene", "C2H2")),
                        of(HYDROCHLORIC_ACID, CHLORINE, ACETYLATING)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "acetylating_reagent", 350, 480));
        catalog.add("tetracene/nitrile", RULE, balance(of(compoundDust("methylbenzophenanthrene", 33, "C19H14"),
                        BROMIDE, dust("potassium_cyanide", 3, "KCN")),
                        of(compoundDust("benzophenanthrenylacetonitrile", 34, "C20H13N"), IMIDE,
                                salt("potassium_bromide", 2, "KBr"))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "benzophenanthrenylacetonitrile_dust", 100, 1920));
        iodination(catalog);
        oxidation(catalog);
    }

    private static void iodination(ReactionCatalog.Builder catalog) {
        // The original charge returns two bromides in the magnesium salt and one in the acid.
        var support = Species.of("gregtech_chemistry:rhodium_rhenium_naquadah", CATALYST, 1, "RhReNq").amount(1);
        var step = new Equation(
                amounts(support, BROMIDE.amount(12), organic("iodine_monochloride", "ICl").amount(1000),
                        ACETYLATING.amount(1000), organic("dimethylnaphthalene", "C12H12").amount(1000),
                        CHLORINE.amount(2000)),
                amounts(salt("magnesium_chloride_bromide", 3, "MgClBr").amount(6), IMIDE.amount(12),
                        IODIDE.amount(1000), SILANE.amount(1000), organic("hydrobromic_acid", "HBr").amount(1000)),
                amounts(support), "");
        catalog.add("tetracene/iodination", HANDWRITTEN, step,
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dihydroiodotetracene", 350, 122880));
    }

    private static void oxidation(ReactionCatalog.Builder catalog) {
        var quinone = organic("dichlorodicyanobenzoquinone", "C8Cl2N2O2");
        var reduced = organic("dichlorodicyanohydroquinone", "C8H2Cl2N2O2");
        catalog.add("tetracene/oxidation", HANDWRITTEN, new Equation(
                        amounts(organic("isopropyl_alcohol", "C3H8O").amount(1000),
                                quinone.amount(2000), IODIDE.amount(2000)),
                        amounts(compoundDust("tetracene", 30, "C18H12").amount(60), IODINE.amount(2),
                                reduced.amount(2000), ACETONE.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "tetracene_dust", 260, 491520).inCleanroom()
                        .using(Species.item("gtceu:blacklight").amount(1)));
        catalog.add("tetracene/quinone", RULE, balance(of(HYDROGEN_PEROXIDE, reduced), of(WATER, quinone)),
                CHEMICAL_REACTIONS.run(REACTOR, "dichlorodicyanobenzoquinone_1", 250, 480));
    }
}
