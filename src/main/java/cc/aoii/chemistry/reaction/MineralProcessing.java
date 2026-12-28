// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.RareEarthReactions.solution;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CENTRIFUGATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.DEHYDRATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.DIGESTION_TREATMENT;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MINERAL_SEPARATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.ResinColumn.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** The measured solids in a mixed oxide charge need no invented bulk mineral formula. */
final class MineralProcessing {
    static final Species RED_MUD = solution("red_mud");
    static final Species HELIUM_HYDRIDE = solution("helium_iii_hydride");
    static final Species ULTRAACIDIC = solution("ultraacidic_residue_solution");
    static final Species TRINIUM_SOLUTION = solution("heavily_fluorinated_trinium_solution");
    private static final Species CHLORIDES = solution("rare_earth_chlorides");
    private static final Species OXIDE = residue("rare_earth_oxide");

    private MineralProcessing() {}

    static Species residue(String path) {
        return Species.stream("gregtech_chemistry:" + path, DUST);
    }

    static void register(ReactionCatalog.Builder catalog) {
        redMud(catalog);
        oxides(catalog);
        hydrides(catalog);
        catalog.recover("residue/trinium", Recovery.of("Recover trinium fluoride and recycle the fluorinated solvent.",
                        amounts(TRINIUM_SOLUTION.amount(8000)),
                        amounts(IndustrialSalts.salt("trinium_tetrafluoride", 5, "KeF4").amount(60), FLUORINE.amount(16000),
                                reagent("perfluorobenzene", "C6F6").amount(2000))),
                CENTRIFUGATION.run(CENTRIFUGE, "heavily_fluorinated_trinium_solution", 350, 30720));
        var ozone = reagent("ozone", "O3");
        catalog.add("mineral/ozone", RULE, balance(List.of(OXYGEN), List.of(ozone)),
                MINERAL_SEPARATION.run(ARC_GENERATOR, "nitrogen_pentoxide", 120, 480).circuit(6).times(2));
    }

    private static void redMud(ReactionCatalog.Builder catalog) {
        var neutral = solution("neutralised_red_mud");
        var ferric = solution("ferric_ree_chloride");
        catalog.recover("mineral/neutralise", Recovery.of("Acid leaches the mixed tailings.",
                        amounts(RED_MUD.amount(1000), HYDROCHLORIC_ACID.amount(4000)), amounts(neutral.amount(2000))),
                MINERAL_SEPARATION.run(MIXER, "neutralised_red_mud_output", 100, 120));
        catalog.recover("mineral/red_slurry", Recovery.of("Collect both metal fractions and the released gas.",
                        amounts(neutral.amount(2000)),
                        amounts(solution("red_slurry").amount(500), ferric.amount(500), HYDROGEN.amount(4000))),
                MINERAL_SEPARATION.run(CENTRIFUGE, "red_slurry_output", 100, 120));
        catalog.recover("mineral/ferric", Recovery.of("Resolve the chloride liquor into rare earths and iron.",
                        amounts(ferric.amount(2000)),
                        amounts(CHLORIDES.amount(1000), IRON_CHLORIDE.amount(1000), WATER.amount(3000))),
                MINERAL_SEPARATION.run(CENTRIFUGE, "ferric_ree_chloride", 320, 480));
    }

    private static void oxides(ReactionCatalog.Builder catalog) {
        var light = fraction(catalog, "la_nd", LANTHANUM, CERIUM, PRASEODYMIUM, NEODYMIUM);
        var middle = fraction(catalog, "sm_gd", SCANDIUM, SAMARIUM, EUROPIUM, GADOLINIUM);
        var heavy = fraction(catalog, "tb_ho", YTTRIUM, TERBIUM, DYSPROSIUM, HOLMIUM);
        var last = fraction(catalog, "er_lu", ERBIUM, THULIUM, YTTERBIUM, LUTETIUM);
        catalog.recover("mineral/magnetic_chlorides", Recovery.of("The magnet separates four oxide fractions.",
                        amounts(CHLORIDES.amount(2000)), amounts(light.amount(250), middle.amount(250),
                                heavy.amount(250), last.amount(250), HYDROCHLORIC_ACID.amount(1000))),
                CENTRIFUGATION.run(CENTRIFUGE, "rare_earth_chlorides", 200, 480)
                        .using(Species.item("gtceu:hv_item_magnet").amount(1)));
        catalog.recover("mineral/mixed_oxide", Recovery.of("Digest the chlorides together to keep a mixed oxide.",
                        amounts(IndustrialSalts.salt("sodium_oxide", 3, "Na2O").amount(3), CHLORIDES.amount(1000)),
                        amounts(OXIDE.amount(1), SALT_WATER.amount(1000))),
                DIGESTION_TREATMENT.heated(DIGESTION, "rare_earth_oxide_dust", 800, 1920, 2580));
        catalog.recover("mineral/naquadah", Recovery.of("Remove fluoride from the mixed naquadah concentrate.",
                        amounts(residue("naquadah_contain_rare_earth_fluoride").amount(1), HYDROGEN.amount(2000)),
                        amounts(residue("naquadah_contain_rare_earth").amount(1), HYDROFLUORIC_ACID.amount(2000))),
                DIGESTION_TREATMENT.heated(DIGESTION, "naquadah_contain_rare_earth_dust", 800, 491520, 6800));
    }

    private static Species fraction(ReactionCatalog.Builder catalog, String range, ResinColumn... metals) {
        var feed = solution(range + "_oxides_solution");
        var products = new Recovery.Roll[metals.length];
        for (int i = 0; i < metals.length; i++) {
            var oxide = metals[i].oxide();
            products[i] = roll(oxide, oxide.units(), 4300);
        }
        catalog.recover("mineral/oxides/" + range, Recovery.of("Independent oxide yields vary with the ore grade.",
                        amounts(feed.amount(4000)), Map.of(), products),
                DEHYDRATION.run(DEHYDRATOR, feed.path(), 220, 480));
        return feed;
    }

    static void mixedMetal(ReactionCatalog.Builder catalog, PackReagent.Keys keys) {
        catalog.recover("mineral/mixed_metal", Recovery.of("Keep the mixed rare earth grade supplied by the pack.",
                        amounts(OXIDE.amount(1), HYDROGEN.amount(1000)),
                        amounts(keys.dust(PackReagent.RARE_EARTH_METAL).amount(1), WATER.amount(500))),
                DIGESTION_TREATMENT.heated(DIGESTION, "rare_earth_metal_dust", 400, 7680, 1760));
    }

    private static void hydrides(ReactionCatalog.Builder catalog) {
        var tritium = Fractionation.isotope("tritium", "H-3");
        var hydride = Species.solution("gregtech_chemistry:tritium_hydride", 1000, HYDROGEN, tritium);
        var support = Species.stream("gregtech_chemistry:platinum_sdb_resin", CATALYST);
        catalog.supported("mineral/hydride", balance(List.of(HYDROGEN, tritium), List.of(hydride)), support.amount(1),
                MINERAL_SEPARATION.run(REACTOR, "tritium_hydride_output", 160, 1920),
                MINERAL_SEPARATION.heated(REACTION_FURNACE, "tritium_hydride_output_inverted", 160, 1920, 2100)
                        .reversed());
        catalog.recover("mineral/hydride_fraction",
                Recovery.of("The tower separates the trace helium-bearing fraction and returns the rest of the charge.",
                        amounts(hydride.amount(10000)), amounts(HELIUM_HYDRIDE.amount(100), hydride.amount(9900))),
                MINERAL_SEPARATION.run(DISTILLATION, "helium_iii_hydride_output", 800, 200));
        var liquidOxygen = OXYGEN.grade(OXYGEN.id(), LIQUID, 1000);
        catalog.recover("mineral/xenic_acid", Recovery.of("The residue solution retains helium and fine dust.",
                        amounts(gas("xenon", "Xe").amount(1000), liquidOxygen.amount(4000), ULTRAACIDIC.amount(2000)),
                        amounts(reagent("xenic_acid", "H2XeO4").amount(1000), solution("dusty_liquid_helium_iii").amount(2000))),
                MINERAL_SEPARATION.run(LARGE_REACTOR, "xenic_acid_output", 120, 1920));
    }
}
