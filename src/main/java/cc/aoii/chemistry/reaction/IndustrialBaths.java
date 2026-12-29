// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import java.util.Map;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CHEMICAL_BATH;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_BATHS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.SolutionBlends.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Industrial baths consume the entire liquid charge, including the treatments of single workpieces. */
final class IndustrialBaths {
    private IndustrialBaths() {}

    static void register(Builder catalog) {
        catalog.add("bath/caesium_hydroxide", RULE, balance(of(dust("caesium", 1, "Cs"), HYDROGEN_PEROXIDE),
                        of(salt("caesium_hydroxide", 3, "CsOH"))),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, "caesium_hydroxide_dust", 180, 120));
        catalog.formulate("bath/glucose", blend("The bath measures sugar in pairs of gems, separately from dust.",
                        GLUCOSE.amount(24), feed("sugar", GEM).amount(2), WATER.amount(1000)),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, "glucose", 300, 480));
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "end_stone", 800, 480),
                "Liquid End air converts one andesite block.", Species.item("minecraft:andesite"),
                feed("endstone", ROCK), feed("liquid_ender_air", LIQUID).amount(1000));
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "netherrack", 800, 120),
                "Liquid Nether air converts one granite block.", Species.item("minecraft:granite"),
                feed("netherrack", ROCK), feed("liquid_nether_air", LIQUID).amount(1000));
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "sculk_vein", 200, 120),
                "Infuse a single vine with molten Echo Shard.", Species.item("minecraft:vine"),
                Species.item("minecraft:sculk_vein"), feed("echo_shard", LIQUID).amount(10));
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "black_candle", 200, 120),
                "One length of string takes 100 mB of oil.", Species.item("minecraft:string"),
                Species.item("minecraft:black_candle"), OIL.amount(100));

        catalog.recover("bath/leached_turpentine", Recovery.of("The wood extract leaves with the naphtha.",
                        amounts(Species.item("minecraft:dark_oak_log").amount(16), NAPHTHA.amount(1000)),
                        Map.of(chemical("leached_turpentine", LIQUID), 1000)),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, "leached_turpentine", 80, 480));
        catalog.recover("bath/ash_leaching_solution", Recovery.of("The acid carries the soluble fraction of ash.",
                        amounts(feed("ash", DUST).amount(12), SULFURIC_ACID.amount(1000)),
                        Map.of(chemical("ash_leaching_solution", LIQUID), 1000)),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, "ash_leaching_solution", 400, 120));
        catalog.formulate("bath/fullerenes", blend("One palladium matrix yields two dusts of polymer pulp.",
                        chemical("fullerene_polymer_matrix_pulp", DUST).amount(2),
                        salt("palladium_fullerene_matrix", 91, "PdC73H15NFe").amount(1),
                        chemical("pcbs", LIQUID).amount(1000)),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, "fullerene_polymer_matrix_pulp_dust", 40, 8000000).inCleanroom());
        catalog.formulate("bath/platinum_sdb_resin", new Formulation(
                        "Load one resin dust with platinum and return six buckets of hydrochloric acid.",
                        amounts(chemical("sdbhic_resin", DUST).amount(1),
                                reagent("chloroplatinic_acid", "H2PtCl6").amount(1000), HYDROGEN.amount(2000)),
                        amounts(chemical("platinum_sdb_resin", DUST).amount(1), HYDROCHLORIC_ACID.amount(6000))),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, "platinum_sdb_resin_dust", 1024, 488));
    }

    static void pack(Builder catalog, Keys keys) {
        catalog.recover("bath/petri_dish", new Recovery(
                        amounts(keys.item(CONTAMINATED_PETRI_DISH).amount(1), PIRANHA.amount(100)),
                        Map.of(Species.item("gtceu:petri_dish"), 1), of(),
                        "Washing one dish spends the full acid charge.", Map.of(PIRANHA, 100)),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, "petri_dish", 25, 30).inCleanroom());
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "kevlar_plate", 400, 480).inCleanroom(),
                "Bind one woven sheet with polyurethane resin.", keys.item(WOVEN_KEVLAR),
                chemical("kevlar", PLATE), chemical("polyurethaneresin", LIQUID).amount(1000));
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "photon_carrying_wafer", 800, 1920).inCleanroom(),
                "Treat a single raw photonic wafer with molten Blaze.", keys.item(RAW_PHOTON_CARRYING_WAFER),
                keys.item(PHOTON_CARRYING_WAFER), feed("blaze", LIQUID).amount(288));
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "high_strength_concrete", 200, 480),
                "Embed one steel frame in concrete.", feed("steel", FRAME), keys.item(HIGH_STRENGTH_CONCRETE),
                feed("concrete", LIQUID).amount(1152));
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "resonating_gem", 400, 31457280).inCleanroom(),
                "Only an exquisite Resonarium gem can absorb the starlight.",
                Species.stream(keys.id(RESONARIUM), EXQUISITE_GEM), keys.item(RESONATING_GEM),
                keys.liquid(LIQUID_STARLIGHT).amount(1000));
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "x_ray_waveguide", 240, 8000000).inCleanroom(),
                "Coat one length of fine tubing.", PhaseChanges.FINE_TUBING, keys.item(X_RAY_WAVEGUIDE),
                IRIDIUM_TRICHLORIDE.amount(100));
        treat(catalog, CHEMICAL_BATHS.run(CHEMICAL_BATH, "x_ray_mirror_plate", 240, 2000000).inCleanroom(),
                "Coat one graphene plate.", feed("graphene", PLATE), keys.item(X_RAY_MIRROR_PLATE),
                IRIDIUM_TRICHLORIDE.amount(100));
        catalog.formulate("bath/cosmic_nanotubes", blend("Disperse the cosmic dust into two nanotube dusts.",
                        keys.dust(COSMIC_COPPER_I_KPBA_NANOTUBES).amount(2),
                        chemical("prussian_blue_copper_i_nanotubes", DUST).amount(2),
                        keys.liquid(COSMIC_DUST_DISPERSANT).amount(3000),
                        Species.of("gtceu:neutronium", LIQUID, 144, "Nt").amount(288)),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, "xenotime_copper_i_kpba_nanotubes_dust", 2400, 152000).inCleanroom());

        // The established recipe paths refer to blue and red, while the pigments are cyan and magenta.
        dye(catalog, "yellow", "yellow", keys.item(YELLOW_DYE_MASTERBATCH));
        dye(catalog, "blue", "cyan", keys.item(CYAN_DYE_MASTERBATCH));
        dye(catalog, "red", "magenta", keys.item(MAGENTA_DYE_MASTERBATCH));
        dye(catalog, "black", "black", keys.item(BLACK_DYE_MASTERBATCH));
        dye(catalog, "white", "white", keys.item(WHITE_DYE_MASTERBATCH));
    }

    private static Species chemical(String path, Species.Form form) {
        return Species.stream("gregtech_chemistry:" + path, form);
    }

    private static void treat(Builder catalog, Route route, String note, Species feed, Species product,
                              Species.Portion bath) {
        catalog.formulate("bath/" + route.path(), blend(note, product.amount(1), feed.amount(1), bath), route);
    }

    private static void dye(Builder catalog, String path, String pigment, Species product) {
        catalog.formulate("bath/" + pigment + "_dye_masterbatch", blend("Three dyes per two buckets of polyethylene.",
                        product.amount(1), feed(pigment + "_dye", DYE).amount(3),
                        feed("polyethylene", LIQUID).amount(2000)),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, path + "_dye_masterbatch", 150, 2040));
    }
}
