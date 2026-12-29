// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Precursors for the membrane line. Materials with empirical process yields have no inferred reverse route. */
final class MembraneFeedstocks {
    static final Species DIOXANE = organic("dioxane_14", "C4H8O2");
    static final Species HYDROQUINONE = organic("hydroquinone", "C6H6O2");
    static final Species SULFONATED = organic("sulfonated_hydroquinone", "C6H4O2S");
    static final Species PEROXYACETIC = organic("peroxyacetic_acid", "C2H4O3");
    static final Species MONOMER = stream("acrylamide_monomer", LIQUID);
    static final Species METHYL_ACRYLATE = stream("methyl_acrylate", LIQUID);
    static final Species DIFLUOROETHYLENE = stream("z_difluoroethylene", GAS);

    private MembraneFeedstocks() {}

    static void register(Builder catalog) {
        solvents(catalog);
        salts(catalog);
        monomers(catalog);
    }

    private static void solvents(Builder catalog) {
        catalog.formulate("membrane/dimethylformamide", new Formulation(
                        "The solvent grade yields three buckets and a separate water cut.",
                        amounts(METHANOL.amount(2000), AMMONIA.amount(1000), CARBON_MONOXIDE.amount(1000)),
                        amounts(stream("dimethylformamide", LIQUID).amount(3000), WATER.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dimethylformamide", 240, 480));
        var magnesium = MAGNESIUM.grade(MAGNESIUM.id(), CATALYST, 1);
        catalog.add("membrane/dioxane", RULE,
                balance(of(ETHYLENE_GLYCOL), of(DIOXANE, WATER)).discard(WATER, 1000).consumeAid(magnesium.amount(1)),
                CHEMICAL_REACTIONS.run(REACTOR, DIOXANE.path(), 200, 480));
    }

    private static void salts(Builder catalog) {
        var electrolyte = stream("tetraethylammonium_hexafluorophosphate", DUST);
        catalog.formulate("membrane/hexafluorophosphate", new Formulation(
                        "Ten dusts and a two-bucket hydrogen cut are measured for this electrolyte grade.",
                        amounts(PHOSPHORUS.amount(1), METHANOL.amount(4000), AMMONIA.amount(1000), FLUORINE.amount(6000)),
                        amounts(electrolyte.amount(10), HYDROGEN.amount(2000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, electrolyte.path(), 400, 1920));
        var citrate = salt("sodium_citrate", 3, "Na3C6H5O7");
        catalog.add("membrane/sodium_citrate", RULE,
                balance(of(SODIUM, reagent("citric_acid", "C6H8O7")), of(citrate, HYDROGEN)).discard(HYDROGEN, 2000),
                CHEMICAL_REACTIONS.run(REACTOR, citrate.path(), 160, 480));
        var phosphate = compoundDust("hexadecyl_phosphate", 2, "C16H33O4P");
        catalog.add("membrane/hexadecyl_phosphate", RULE,
                balance(of(compoundDust("hexadecyl_bromide", 1, "C16H33Br"), PHOSPHORIC_ACID),
                        of(phosphate, reagent("hydrobromic_acid", "HBr"), HYDROGEN))
                        .discard(HYDROGEN, 2000).consumeAid(WATER.amount(1000)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, phosphate.path(), 240, 1920));
    }

    private static void monomers(Builder catalog) {
        var acrylamide = compoundDust("acrylamide", 2, "C3H5NO");
        catalog.add("membrane/acrylamide", RULE, balance(of(organic("acrylonitrile", "C3H3N"), WATER), of(acrylamide)),
                CHEMICAL_REACTIONS.run(REACTOR, acrylamide.path(), 200, 480));
        catalog.formulate("membrane/acrylamide_monomer", blend("Heat one of the two dusts per bucket of monomer.",
                        MONOMER.amount(1000), acrylamide.amount(1)),
                HEATING.run(FLUID_HEATER, MONOMER.path(), 100, 120));

        var diacetate = stream("hydroquinone_diacetate", DUST);
        catalog.formulate("membrane/diacetate", new Formulation(
                        "Two dusts form one charge for sulfonation. Only one bucket of water is recovered.",
                        amounts(HYDROQUINONE.amount(1000), ACETIC_ACID.amount(2000)),
                        amounts(diacetate.amount(2), WATER.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, diacetate.path(), 240, 1920));
        catalog.formulate("membrane/sulfonation", new Formulation(
                        "One charge of the diacetate returns both buckets of acetic acid.",
                        amounts(diacetate.amount(2), SULFURIC_ACID.amount(1000)),
                        amounts(SULFONATED.amount(1000), ACETIC_ACID.amount(2000))),
                CHEMICAL_REACTIONS.run(REACTOR, SULFONATED.path(), 200, 1920));
        catalog.formulate("membrane/difluoroethylene", new Formulation(
                        "Circuit five fixes the gas yield and the separate two-bucket acid cut.",
                        amounts(ETHYLENE.amount(1000), FLUORINE.amount(2000)),
                        amounts(DIFLUOROETHYLENE.amount(1000), HYDROFLUORIC_ACID.amount(2000))),
                CHEMICAL_REACTIONS.run(REACTOR, DIFLUOROETHYLENE.path(), 200, 480).circuit(5));
        catalog.formulate("membrane/methyl_acrylate", new Formulation(
                        "The methyl ester grade returns one bucket of diluted acid.",
                        amounts(organic("acrylic_acid", "C3H4O2").amount(1000), METHANOL.amount(1000),
                                SULFURIC_ACID.amount(1000)),
                        amounts(METHYL_ACRYLATE.amount(1000), DILUTED_SULFURIC.amount(1000))),
                CHEMICAL_REACTIONS.run(REACTOR, "ethyl_acrylate2", 600, 120));
        catalog.add("membrane/peroxyacetic_acid", RULE,
                balance(of(ACETIC_ANHYDRIDE, HYDROGEN_PEROXIDE), of(PEROXYACETIC, ACETIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, PEROXYACETIC.path(), 600, 120));
    }

    static void pack(Builder catalog, PackReagent.Keys keys) {
        var cryolite = Species.of(keys.id(PackReagent.CRYOLITE), DUST, 10, "Na3AlF6");
        catalog.add("membrane/cryolite", RULE, balance(of(SODIUM, ALUMINIUM, FLUORINE), of(cryolite)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "cryolite", 240, 480));

        // Core supplies both silver solution routes and the amber gold bath. Each bucket contains one
        // silver equivalent. One gold ingot supplies four buckets of acid, enough for four mixer charges.
        var silver = Species.solution("gregtech_chemistry:silver_nitrate_solution", 1000,
                salt("silver_nitrate", 5, "AgNO3"), WATER);
        var gold = Species.of("gregtech_chemistry:chloroauric_acid", LIQUID, 4000, "HAuCl4");
        var premix = Species.solution("gregtech_chemistry:tetrachloroauric_acid_silver_nitrate_premix_solution",
                8000, silver, silver, silver, silver, gold);
        catalog.add("membrane/metal_premix", RULE, balance(of(silver, gold), of(premix)).portion(4),
                MIXING.run(MIXER, premix.path(), 200, 30));
    }

    static Species stream(String path, Species.Form form) {
        return Species.stream("gregtech_chemistry:" + path, form);
    }
}
