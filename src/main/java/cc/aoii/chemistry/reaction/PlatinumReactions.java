// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.PLATINUM_GROUP;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.ROASTING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** One common sludge line. Preserve the complementary native branches without restoring duplicate ore recipes. */
final class PlatinumReactions {
    static final Species RAW_PLATINUM = dust("platinum_raw", 3, "PtCl2");
    static final Species PLATINUM = dust("platinum", 1, "Pt");
    static final Species RHODIUM_SULFATE = liquid("rhodium_sulfate", "Rh2S3O12");
    static final Species RHODIUM = dust("rhodium", 1, "Rh");

    private static final Species RAW_PALLADIUM = dust("palladium_raw", 5, "PdNH3");
    private static final Species PALLADIUM = dust("palladium", 1, "Pd");
    private static final Species SLUDGE = Species.stream("gtceu:platinum_group_sludge", DUST);
    private static final Species SLAG = mixture("platinum_slag", DUST);
    private static final Species RESIDUE = Species.stream("gtceu:platinum_sludge_residue", DUST);
    private static final Species INERT = Species.stream("gtceu:inert_metal_mixture", DUST);
    private static final Species RAREST = Species.stream("gtceu:rarest_metal_mixture", DUST);
    private static final Species RU_OXIDE = dust("ruthenium_tetroxide", 5, "RuO4");
    private static final Species RH_GAS = RHODIUM_SULFATE.grade("gregtech_chemistry:rhodium_sulfate_gas", GAS, 1000);
    private static final Species RUTHENIATE = compound("sodium_rutheniate", 7, "Na2RuO4");
    private static final Species NITRATE = compound("sodium_nitrate", 5, "NaNO3");

    private PlatinumReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        sludge(catalog);
        primary(catalog);
        slags(catalog);
        ruthenium(catalog);
        rhodium(catalog);
        osmiumAndIridium(catalog);
    }

    private static void sludge(ReactionCatalog.Builder catalog) {
        var copper = liquid("sulfuric_copper_solution", "CuH2SO5");
        var nickel = liquid("sulfuric_nickel_solution", "NiH2SO5");
        leach(catalog, BASE, "chalcopyrite", copper, 100, 2, 50);
        leach(catalog, BASE, "pentlandite", nickel, 100, 2, 50);
        for (var ore : of("chalcocite", "bornite", "tetrahedrite")) {
            leach(catalog, PLATINUM_GROUP, ore, copper, 1000, 4, 110);
        }
        leach(catalog, PLATINUM_GROUP, "cooperite", nickel, 1000, 8, 150);

        var acid = Species.solution("gtceu:aqua_regia", 3000, NITRIC_ACID, HYDROCHLORIC_ACID, HYDROCHLORIC_ACID);
        catalog.add("platinum/aqua_regia", RULE, balance(of(NITRIC_ACID, HYDROCHLORIC_ACID), of(acid)),
                PLATINUM_GROUP.run(MIXER, "aqua_regia", 130, 30));
        catalog.recover("platinum/sludge", Recovery.of("Each noble-metal fraction has an independent abundance.",
                        amounts(SLUDGE.amount(6), acid.amount(1200)), Map.of(), roll(SLAG, 6, 7500),
                        roll(RAW_PALLADIUM, 3, 8000), roll(RAW_PLATINUM, 2, 8000), roll(RESIDUE, 2, 8500),
                        roll(Species.stream(INERT.id(), TINY_DUST), 4, 9000),
                        roll(Species.stream(RAREST.id(), TINY_DUST), 1, 9000)),
                PLATINUM_GROUP.run(CENTRIFUGE, "pgs_separation", 150, 480));
    }

    private static void leach(ReactionCatalog.Builder catalog, ReactionCatalog.Group group, String ore,
                              Species liquor, int acid, int yield, int ticks) {
        var purified = Species.stream("gtceu:" + ore, PURIFIED_ORE);
        catalog.recover("platinum/leach/" + ore,
                Recovery.of("The trace metal content depends on the purified ore.",
                        amounts(purified.amount(1), NITRIC_ACID.amount(acid)),
                        amounts(SLUDGE.amount(yield), liquor.amount(1000))),
                group.run(REACTOR, "pgs_from_" + ore, ticks, 30));
    }

    private static void primary(ReactionCatalog.Builder catalog) {
        var peroxide = liquid("hydrogen_peroxide", "H2O2");
        var pt = compound("platinum_metal", 1, "Pt");
        var pd = compound("palladium_metal", 1, "Pd");
        catalog.add("platinum/chlorinate", RULE,
                balance(of(pt, HYDROCHLORIC_ACID, peroxide), of(RAW_PLATINUM, WATER)),
                PLATINUM_GROUP.run(REACTOR, "platinum_raw", 80, 120));
        catalog.add("platinum/calcium", RULE, balance(of(RAW_PLATINUM, CALCIUM), of(PLATINUM, CALCIUM_CHLORIDE)),
                PLATINUM_GROUP.run(REACTOR, "raw_platinum_separation", 130, 30));
        catalog.add("palladium/ammoniate", RULE, balance(of(pd, AMMONIUM_CHLORIDE, WATER), of(RAW_PALLADIUM, DILUTED_HCL)),
                PLATINUM_GROUP.run(REACTOR, "palladium_raw", 120, 120));
        // GT8 also copies this route to the large reactor. The formic acid alternative needs its own key.
        catalog.add("palladium/chloride", RULE,
                balance(of(RAW_PALLADIUM, HYDROCHLORIC_ACID), of(PALLADIUM, AMMONIUM_CHLORIDE)),
                BASE.run(REACTOR, "palladium_from_hydrochloric_acid", 200, 120));
        catalog.add("palladium/formate", HANDWRITTEN,
                new Equation(amounts(RAW_PALLADIUM.amount(5), liquid("formic_acid", "CH2O2").amount(1000)),
                        amounts(PALLADIUM.amount(1), AMMONIA.amount(1000), CARBON_MONOXIDE.amount(1000), WATER.amount(1000))),
                PLATINUM_GROUP.run(LARGE_REACTOR, "raw_palladium_separation", 140, 30));
    }

    private static void slags(ReactionCatalog.Builder catalog) {
        var pyrosulfate = compound("potassium_pyrosulfate", 11, "K2S2O7");
        var sulfate = dust("potassium_sulfate", 7, "K2SO4");
        var residue = mixture("leach_residue", DUST);
        catalog.recover("platinum/leach_residue", Recovery.of("Recover some of the rhodium from variable platinum slag.",
                        amounts(SLAG.amount(6), pyrosulfate.amount(11), OXYGEN.amount(1000)),
                        amounts(residue.amount(5), sulfate.amount(7), RH_GAS.amount(500))),
                PLATINUM_GROUP.heated(REACTION_FURNACE, "leach_residue", 120, 120, 775));
        catalog.recover("platinum/leach_salts", Recovery.of("The slag residue also holds iridium, osmium and ruthenium.",
                        amounts(residue.amount(40), SODA_ASH.amount(18), OXYGEN.amount(3000)),
                        amounts(RAREST.amount(20), RUTHENIATE.amount(21), CARBON_MONOXIDE.amount(3000))),
                PLATINUM_GROUP.heated(REACTION_FURNACE, "rarest_metal_mixture", 220, 120, 775));
        catalog.recover("platinum/inert_roast", Recovery.of("A nitrate roast separates the mixed inert fraction.",
                        amounts(INERT.amount(6), NITRATE.amount(10), SULFURIC_ACID.amount(1000)),
                        amounts(RUTHENIATE.amount(6), RH_GAS.amount(600))),
                PLATINUM_GROUP.heated(REACTION_FURNACE, "leach_residue_one", 70, 120, 775));
        catalog.recover("platinum/inert_leach", Recovery.of("The EV leach accepts the same variable-grade feed.",
                        amounts(INERT.amount(6), SULFURIC_ACID.amount(1500)), amounts(RU_OXIDE.amount(5),
                                RHODIUM_SULFATE.amount(500), HYDROGEN.amount(3000))),
                BASE.run(REACTOR, "inert_metal_mixture_separation", 450, 1920));
    }

    private static void ruthenium(ReactionCatalog.Builder catalog) {
        // The reactor liquid still carries one salt fraction. Only the final condensate is the pure oxide.
        var brine = Species.solution("gtceu:ruthenium_tetroxide", 3000, RU_OXIDE, SALT);
        var hot = Species.solution("gregtech_chemistry:ruthenium_tetroxide_hot", 3000, brine, STEAM, STEAM, STEAM)
                .grade("gregtech_chemistry:ruthenium_tetroxide_hot", GAS, 3000);
        var pure = RU_OXIDE.grade("gregtech_chemistry:ruthenium_tetroxide_lq", LIQUID, 1000);
        catalog.add("ruthenium/chlorination", RULE, balance(of(RUTHENIATE, CHLORINE), of(brine, SALT)),
                PLATINUM_GROUP.run(REACTOR, "ruthenium_tetroxide", 110, 30));
        catalog.add("ruthenium/steam", PARAMETERIZED, balance(of(brine, STEAM), of(hot)).portion(3),
                PLATINUM_GROUP.run(CRACKER, "hot_ruthenium_tetroxide", 50, 480).circuit(1));
        catalog.add("ruthenium/condense", PARAMETERIZED, balance(of(hot), of(SALT, WATER, pure))
                        .discard(WATER, 2000).discard(pure, 100),
                PLATINUM_GROUP.run(DISTILLATION, "hot_ruthenium_tetroxide_distill", 80, 480));
        catalog.add("ruthenium/solidify", RULE, balance(of(pure), of(RU_OXIDE)),
                PLATINUM_GROUP.run(SOLIDIFIER, "ruthenium_tetroxide_dust", 120, 30));
        catalog.add("ruthenium/reduce", RULE,
                balance(of(RU_OXIDE, HYDROCHLORIC_ACID), of(dust("ruthenium", 1, "Ru"), WATER, CHLORINE)),
                PLATINUM_GROUP.run(REACTOR, "ruthenium_tetroxide_separation", 100, 30));
    }

    private static void rhodium(ReactionCatalog.Builder catalog) {
        var rough = mixture("roughly_rhodium_metal", DUST);
        var salt = mixture("rhodium_salt", DUST);
        var solution = mixture("rhodium_salt_solution", LIQUID);
        var nitrate = mixture("rhodium_nitrate", DUST);
        var cake = mixture("rhodium_filter_cake", DUST);
        var wetCake = mixture("rhodium_filter_cake_solution", LIQUID);
        var recovered = compound("reprecipitated_rhodium", 6, "RhNH4");

        catalog.add("rhodium/dissolve", HANDWRITTEN,
                new Equation(amounts(WATER.amount(1000), RH_GAS.amount(1000)),
                        amounts(RHODIUM_SULFATE.amount(1000)), amounts(WATER.amount(1000)), ""),
                PLATINUM_GROUP.run(REACTOR, "rhodium_sulfate_to_solution", 120, 30));
        catalog.recover("rhodium/crude", Recovery.of("Zinc separates the crude metallic fraction of the sulfate.",
                        amounts(dust("zinc", 1, "Zn").amount(1), RHODIUM_SULFATE.amount(1000)),
                        amounts(compound("zinc_sulfate", 6, "ZnSO4").amount(6), rough.amount(1))),
                PLATINUM_GROUP.run(DEHYDRATOR, "crude_rhodium_metallic_powder", 140, 30));
        catalog.recover("rhodium/salt", Recovery.of("Chlorination gives a mixed salt of unspecified grade.",
                        amounts(rough.amount(1), SALT.amount(2), CHLORINE.amount(1000)), amounts(salt.amount(3))),
                PLATINUM_GROUP.heated(REACTION_FURNACE, "rhodium_salt_ebf", 90, 120, 600));
        catalog.recover("rhodium/salt_solution", Recovery.of("Redissolve the crude salt.",
                        amounts(salt.amount(4), WATER.amount(1000)), amounts(solution.amount(1000))),
                PLATINUM_GROUP.run(MIXER, "rhodium_salt_solution", 160, 30));
        catalog.add("nitrate/sodium", RULE, balance(of(SODIUM, NITRIC_ACID), of(HYDROGEN, NITRATE)),
                PLATINUM_GROUP.run(REACTOR, "sodium_nitrate", 160, 30));
        catalog.recover("rhodium/nitrate", Recovery.of("The nitrate carries insoluble solids into the filter cake.",
                        amounts(NITRATE.amount(5), OXYGEN.amount(2000), NITROGEN_DIOXIDE.amount(2000), solution.amount(1000)),
                        amounts(nitrate.amount(13), SALT.amount(4))),
                PLATINUM_GROUP.run(REACTOR, "rhodium_nitrate", 160, 30));
        catalog.recover("rhodium/sift", Recovery.of("Sift six independent fractions of the nitrate cake.",
                        amounts(nitrate.amount(13)), Map.of(), roll(cake, 1, 8000), roll(cake, 1, 8000),
                        roll(cake, 1, 6000), roll(cake, 1, 6000), roll(cake, 1, 4000), roll(cake, 1, 4000)),
                PLATINUM_GROUP.run(SIFTER, "rhodium_filter_cake", 150, 30));
        catalog.recover("rhodium/wash", Recovery.of("Suspend the mixed filter cake in water.",
                        amounts(cake.amount(6), WATER.amount(1000)), amounts(wetCake.amount(1000))),
                PLATINUM_GROUP.run(MIXER, "rhodium_filter_cake_solution", 140, 30));
        catalog.recover("rhodium/precipitate", Recovery.of("Recover half the wash water with the reprecipitated solid.",
                        amounts(wetCake.amount(1000)), amounts(recovered.amount(6), WATER.amount(500))),
                PLATINUM_GROUP.run(DISTILLERY, "reprecipitated_rhodium", 150, 30).circuit(1));
        catalog.add("rhodium/finish", RULE,
                balance(of(recovered, HYDROCHLORIC_ACID), of(RHODIUM, AMMONIUM_CHLORIDE, HYDROGEN)),
                PLATINUM_GROUP.run(REACTOR, "rhodium_dust", 170, 30));
    }

    private static void osmiumAndIridium(ReactionCatalog.Builder catalog) {
        var residue = Species.stream("gtceu:iridium_metal_residue", DUST);
        var solution = Species.stream("gtceu:acidic_osmium_solution", LIQUID);
        var crude = mixture("osmium_oxide_metal", DUST);
        var oxide = dust("osmium_tetroxide", 5, "OsO4");
        var dioxide = compound("iridium_dioxide", 3, "IrO2");
        var chlorate = compound("sodium_chlorate", 5, "NaClO3");
        var acidic = mixture("acidic_iridium", GAS);
        var chloride = dust("iridium_chloride", 4, "IrCl3");

        var feed = amounts(RAREST.amount(7), HYDROCHLORIC_ACID.amount(4000));
        catalog.recover("platinum/rarest_leach", Recovery.of("The IV leach recovers additional liquor and hydrogen.",
                        feed, amounts(residue.amount(5), solution.amount(2000), HYDROGEN.amount(3000))),
                BASE.run(LARGE_REACTOR, "rarest_metal_mixture_separation", 400, 7680));
        catalog.recover("platinum/rarest_roast", Recovery.of("Roasting leaves a smaller volume of acidic osmium liquor.",
                        feed, amounts(residue.amount(5), solution.amount(1600))),
                PLATINUM_GROUP.heated(REACTION_FURNACE, "rarest_metal_residue", 90, 120, 775));
        catalog.recover("osmium/distill", Recovery.of("Recover crude oxide, water and acid from the mixed liquor.",
                        amounts(solution.amount(2000)),
                        amounts(crude.amount(5), WATER.amount(1000), HYDROCHLORIC_ACID.amount(1000))),
                PLATINUM_GROUP.run(DISTILLATION, "acidic_osmium_solution_separation", 180, 30));
        catalog.recover("osmium/wash", Recovery.of("The oxide needs a sulfuric wash to remove impurities.",
                        amounts(crude.amount(7), SULFURIC_ACID.amount(1000)),
                        amounts(oxide.amount(4), DILUTED_SULFURIC.amount(1500))),
                PLATINUM_GROUP.run(CHEMICAL_BATH, "osmium_tetroxide", 140, 30));
        catalog.add("osmium/reduce", RULE, balance(of(oxide, HYDROGEN), of(dust("osmium", 1, "Os"), WATER)),
                PLATINUM_GROUP.run(REACTOR, "osmium_tetroxide_separation", 110, 120));

        catalog.recover("iridium/centrifuge", Recovery.of("Separate chloride directly from mixed iridium residue.",
                        amounts(residue.amount(5)), amounts(chloride.amount(4), RESIDUE.amount(1))),
                BASE.run(CENTRIFUGE, "iridium_metal_residue_separation", 200, 120));
        catalog.recover("iridium/roast", Recovery.of("The residue can also recover platinum-bearing solids.",
                        amounts(residue.amount(6), chlorate.amount(5), HYDROGEN.amount(1000)),
                        amounts(dioxide.amount(3), SALT.amount(2), DILUTED_HCL.amount(1000)), roll(RESIDUE, 1, 8000)),
                ROASTING.heated(REACTION_FURNACE, "iridium_dioxide_dust", 200, 120, 790));
        catalog.recover("iridium/dissolve", Recovery.of("Dissolve the oxide into a crude acidic gas.",
                        amounts(dioxide.amount(3), HYDROCHLORIC_ACID.amount(1000)), amounts(acidic.amount(1000))),
                PLATINUM_GROUP.run(REACTOR, "iridium_dioxide_dissolving", 190, 30));
        catalog.recover("iridium/chloride", Recovery.of("Capture the acidic stream with ammonium chloride.",
                        amounts(AMMONIUM_CHLORIDE.amount(18), acidic.amount(1000)),
                        amounts(chloride.amount(4), AMMONIA.amount(3000))),
                PLATINUM_GROUP.run(REACTOR, "iridium_chloride", 140, 30));
        catalog.add("iridium/reduce", RULE,
                balance(of(chloride, HYDROGEN), of(dust("iridium", 1, "Ir"), HYDROCHLORIC_ACID)),
                PLATINUM_GROUP.run(REACTOR, "iridium_chloride_separation", 100, 120));
    }

    private static Species mixture(String path, Species.Form form) {
        return Species.stream("gregtech_chemistry:" + path, form);
    }

    private static Species compound(String path, int units, String formula) {
        return Species.of("gregtech_chemistry:" + path, DUST, units, formula);
    }
}
