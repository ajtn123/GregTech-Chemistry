// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.PackFixture.id;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_BATHS;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static org.junit.jupiter.api.Assertions.*;

class IndustrialBathsTest {
    private static Route bath(String path, int ticks, int eu) {
        return CHEMICAL_BATHS.run(CHEMICAL_BATH, path, ticks, eu);
    }

    private static Batch check(Route route, boolean packOnly,
                               Map<Species, Integer> inputs, Map<Species, Integer> outputs) {
        var plan = CATALOG.find(CHEMICAL_BATH, route.path());
        assertEquals(route, plan.route());
        assertEquals(packOnly ? null : plan, Reactions.standalone().find(CHEMICAL_BATH, route.path()));
        var batch = plan.batch();
        assertEquals(List.copyOf(inputs.entrySet()), List.copyOf(batch.inputs().entrySet()));
        assertEquals(List.copyOf(outputs.entrySet()), List.copyOf(batch.outputs().entrySet()));
        assertTrue(batch.rolls().isEmpty() && batch.inputChances().isEmpty());
        return batch;
    }

    private static Species item(PackReagent key) {
        return Species.item(id(key));
    }

    @Test
    void peroxideBalancesTheHydroxideAndSugarGemsSupplyOneMixerCharge() {
        var batch = check(bath("caesium_hydroxide_dust", 180, 120), false,
                amounts(dust("caesium", 1, "Cs").amount(2), HYDROGEN_PEROXIDE.amount(1000)),
                Map.of(IndustrialSalts.salt("caesium_hydroxide", 3, "CsOH"), 6));
        assertInstanceOf(Equation.class, batch);
        var glucose = IndustrialSalts.salt("glucose", 24, "C6H12O6");
        check(bath("glucose", 300, 480), false, amounts(feed("sugar", GEM).amount(2), WATER.amount(1000)),
                Map.of(glucose, 24));
        assertEquals(24, CATALOG.find(MIXER, "glucose_iron_solution").batch().inputs().get(glucose));
    }

    @Test
    void regionalRocksUseTheirOwnCondensedAtmosphereAndExactVanillaInputs() {
        var end = CATALOG.find(VACUUM_FREEZER, "liquid_ender_air").batch().outputs().keySet().iterator().next();
        var nether = CATALOG.find(VACUUM_FREEZER, "liquid_nether_air").batch().outputs().keySet().iterator().next();
        check(bath("end_stone", 800, 480), false,
                amounts(Species.item("minecraft:andesite").amount(1), end.amount(1000)), Map.of(feed("endstone", ROCK), 1));
        check(bath("netherrack", 800, 120), false, amounts(Species.item("minecraft:granite").amount(1),
                nether.amount(1000)), Map.of(feed("netherrack", ROCK), 1));
        check(bath("sculk_vein", 200, 120), false,
                amounts(Species.item("minecraft:vine").amount(1), feed("echo_shard", LIQUID).amount(10)),
                Map.of(Species.item("minecraft:sculk_vein"), 1));
        check(bath("black_candle", 200, 120), false, amounts(Species.item("minecraft:string").amount(1),
                OIL.amount(100)), Map.of(Species.item("minecraft:black_candle"), 1));
    }

    @Test
    void leachingKeepsItsMeasuredFeedsAndSuppliesTheCracker() {
        var turpentine = Species.stream("gregtech_chemistry:leached_turpentine", LIQUID);
        check(bath("leached_turpentine", 80, 480), false,
                amounts(Species.item("minecraft:dark_oak_log").amount(16), NAPHTHA.amount(1000)),
                Map.of(turpentine, 1000));
        assertEquals(1000, CATALOG.find(CRACKER, "steam_cracked_turpentine").batch().inputs().get(turpentine));
        check(bath("ash_leaching_solution", 400, 120), false,
                amounts(feed("ash", DUST).amount(12), SULFURIC_ACID.amount(1000)),
                Map.of(Species.stream("gregtech_chemistry:ash_leaching_solution", LIQUID), 1000));
    }

    @Test
    void resinLoadingReturnsAllSixAcidBucketsAndPulpStillNeedsACleanroom() {
        var resin = Species.stream("gregtech_chemistry:sdbhic_resin", DUST);
        var loaded = Species.stream("gregtech_chemistry:platinum_sdb_resin", DUST);
        assertEquals(39, CATALOG.find(POLYMERIZER, "sdbhic_resin_dust").batch().outputs().get(resin));
        check(bath("platinum_sdb_resin_dust", 1024, 488), false,
                amounts(resin.amount(1), IndustrialSalts.reagent("chloroplatinic_acid", "H2PtCl6").amount(1000),
                        HYDROGEN.amount(2000)), amounts(loaded.amount(1), HYDROCHLORIC_ACID.amount(6000)));
        check(bath("fullerene_polymer_matrix_pulp_dust", 40, 8000000).inCleanroom(), false,
                amounts(IndustrialSalts.salt("palladium_fullerene_matrix", 91, "PdC73H15NFe").amount(1),
                        Species.stream("gregtech_chemistry:pcbs", LIQUID).amount(1000)),
                Map.of(Species.stream("gregtech_chemistry:fullerene_polymer_matrix_pulp", DUST), 2));
    }

    @Test
    void coatedWorkpiecesKeepTheirGradeAndSpendTheCleaningSolution() {
        var cleaner = CATALOG.find(MIXER, "piranha_solution").batch().outputs().keySet().iterator().next();
        var dish = check(bath("petri_dish", 25, 30).inCleanroom(), true,
                amounts(item(CONTAMINATED_PETRI_DISH).amount(1), cleaner.amount(100)),
                Map.of(Species.item("gtceu:petri_dish"), 1));
        assertEquals(Map.of(cleaner, 100), dish.losses());
        var resin = Species.stream("gregtech_chemistry:polyurethaneresin", LIQUID);
        check(bath("kevlar_plate", 400, 480).inCleanroom(), true, amounts(item(WOVEN_KEVLAR).amount(1), resin.amount(1000)),
                Map.of(Species.stream("gregtech_chemistry:kevlar", PLATE), 1));
        check(bath("photon_carrying_wafer", 800, 1920).inCleanroom(), true,
                amounts(item(RAW_PHOTON_CARRYING_WAFER).amount(1), feed("blaze", LIQUID).amount(288)),
                Map.of(item(PHOTON_CARRYING_WAFER), 1));
        check(bath("high_strength_concrete", 200, 480), true,
                amounts(feed("steel", FRAME).amount(1), feed("concrete", LIQUID).amount(1152)),
                Map.of(item(HIGH_STRENGTH_CONCRETE), 1));
        check(bath("resonating_gem", 400, 31457280).inCleanroom(), true,
                amounts(Species.stream(id(RESONARIUM), EXQUISITE_GEM).amount(1),
                        Species.stream(id(LIQUID_STARLIGHT), LIQUID).amount(1000)), Map.of(item(RESONATING_GEM), 1));
    }

    @Test
    void opticsUseTheSameSolutionButDifferentWorkpiecesAndPower() {
        var tube = CATALOG.find(VACUUM_FREEZER, "fullerene_polymer_matrix_fine_tubing").batch();
        var solution = IndustrialSalts.reagent("iridium_trichloride_solution", "IrCl3");
        assertEquals(Map.of(solution, 1000), CATALOG.find(MIXER, solution.path()).batch().outputs());
        check(bath("x_ray_waveguide", 240, 8000000).inCleanroom(), true,
                amounts(tube.outputs().keySet().iterator().next().amount(1), solution.amount(100)),
                Map.of(item(X_RAY_WAVEGUIDE), 1));
        check(bath("x_ray_mirror_plate", 240, 2000000).inCleanroom(), true,
                amounts(feed("graphene", PLATE).amount(1), solution.amount(100)), Map.of(item(X_RAY_MIRROR_PLATE), 1));
        check(bath("xenotime_copper_i_kpba_nanotubes_dust", 2400, 152000).inCleanroom(), true,
                amounts(Species.stream("gregtech_chemistry:prussian_blue_copper_i_nanotubes", DUST).amount(2),
                        Species.stream(id(COSMIC_DUST_DISPERSANT), LIQUID).amount(3000),
                        Species.of("gtceu:neutronium", LIQUID, 144, "Nt").amount(288)),
                Map.of(Species.stream(id(COSMIC_COPPER_I_KPBA_NANOTUBES), DUST), 2));
    }

    @Test
    void legacyColorPathsSelectTheExactPigmentAndMasterbatch() {
        record Dye(String path, String pigment, PackReagent output) {}
        for (var dye : List.of(new Dye("yellow", "yellow", YELLOW_DYE_MASTERBATCH),
                new Dye("blue", "cyan", CYAN_DYE_MASTERBATCH), new Dye("red", "magenta", MAGENTA_DYE_MASTERBATCH),
                new Dye("black", "black", BLACK_DYE_MASTERBATCH), new Dye("white", "white", WHITE_DYE_MASTERBATCH))) {
            check(bath(dye.path() + "_dye_masterbatch", 150, 2040), true,
                    amounts(feed(dye.pigment() + "_dye", DYE).amount(3), feed("polyethylene", LIQUID).amount(2000)),
                    Map.of(item(dye.output()), 1));
        }
    }
}
