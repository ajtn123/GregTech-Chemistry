// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.ALUMINIUM;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static org.junit.jupiter.api.Assertions.*;

class BauxiteReactionsTest {
    private static final Species CRUSHED = Species.stream("gtceu:bauxite", CRUSHED_ORE);
    private static final Species WASHED = Species.stream("gtceu:bauxite", PURIFIED_ORE);

    private static void check(Route route, Map<Species, Integer> feeds, Map<Species, Integer> products,
                              Recovery.Roll... rolls) {
        var plan = CATALOG.find(route.equipment(), route.path());
        assertNotNull(plan, route.path());
        assertEquals(route, plan.route());
        var recovery = assertInstanceOf(Recovery.class, plan.batch());
        assertEquals(List.copyOf(feeds.entrySet()), List.copyOf(recovery.inputs().entrySet()));
        assertEquals(List.copyOf(products.entrySet()), List.copyOf(recovery.outputs().entrySet()));
        assertEquals(List.of(rolls), recovery.rolls());
        assertTrue(recovery.losses().isEmpty());
    }

    @Test
    void bothOreGradesUseTheNativeCrackerAndOnlyTheLargeReactor() {
        var slurry = Species.stream("gtceu:bauxite_slurry", LIQUID);
        var cracked = Species.stream("gtceu:cracked_bauxite_slurry", LIQUID);
        check(run(MIXER, "bauxite_slurry_from_crushed_bauxite", 500, 480),
                amounts(CRUSHED.amount(32), SODA_ASH.amount(12), CALCIUM_CHLORIDE.amount(6), WATER.amount(1000)),
                Map.of(slurry, 4000));
        check(run(MIXER, "bauxite_slurry_from_washed_bauxite", 500, 480),
                amounts(WASHED.amount(32), SODA_ASH.amount(12), CALCIUM_CHLORIDE.amount(6), WATER.amount(1000)),
                Map.of(slurry, 4000));
        check(run(CRACKER, "cracked_bauxite_slurry", 500, 480).circuit(1),
                amounts(slurry.amount(16000), STEAM.amount(1000)), Map.of(cracked, 16000));
        check(run(LARGE_REACTOR, "bauxite_sludge_from_slurry", 500, 480),
                amounts(cracked.amount(4000), SULFURIC_ACID.amount(1000)),
                amounts(ALUMINIUM.amount(24), Species.stream("gtceu:bauxite_slag", DUST).amount(8),
                        Species.stream("gtceu:bauxite_sludge", LIQUID).amount(2500), SULFUR_TRIOXIDE.amount(1000)));
        assertNull(CATALOG.find(REACTOR, "bauxite_sludge_from_slurry"));
    }

    @Test
    void saltCalciteRutileAndWaterReturnEvenIfEveryTraceRollMisses() {
        var clean = Species.stream("gtceu:decalcified_bauxite_sludge", LIQUID);
        var gallium = dust("gallium", 1, "Ga");
        check(run(ELECTROMAGNETIC_SEPARATOR, "bauxite_slag_separation", 50, 120),
                Map.of(Species.stream("gtceu:bauxite_slag", DUST), 1), Map.of(SALT, 1),
                roll(dust("neodymium", 1, "Nd"), 1, 2000), roll(dust("chromium", 1, "Cr"), 1, 1000));
        check(run(DISTILLERY, "bauxite_sludge_decalcification", 100, 120).circuit(1),
                Map.of(Species.stream("gtceu:bauxite_sludge", LIQUID), 500),
                amounts(CALCITE.amount(2), clean.amount(500)));
        check(run(CENTRIFUGE, "bauxite_sludge_centrifuge", 100, 120), Map.of(clean, 250),
                amounts(RUTILE.amount(2), WATER.amount(250)),
                roll(gallium, 1, 5000), roll(gallium, 1, 3000), roll(gallium, 1, 1000),
                roll(dust("silicon_dioxide", 3, "SiO2"), 1, 9000), roll(dust("iron", 1, "Fe"), 1, 8000));
    }

    @Test
    void ilmeniteSlagHasThreeIndependentRollsAndNoGuaranteedIron() {
        check(run(ELECTROMAGNETIC_SEPARATOR, "ilmenite_separation", 50, 120),
                Map.of(Species.stream("gtceu:ilmenite_slag", DUST), 1), Map.of(),
                roll(dust("iron", 1, "Fe"), 1, 8000), roll(dust("tantalum", 1, "Ta"), 1, 200),
                roll(dust("niobium", 1, "Nb"), 1, 50));
    }

    @Test
    void fullCrackerChargeClosesEightSolvayCyclesAndFourAcidRegenerations() {
        for (var ore : List.of(CRUSHED, WASHED)) {
            var solvay = new ProductionLine();
            for (int cycle = 0; cycle < 8; cycle++) solvay.solvay();
            var blast = new ProductionLine().run(8, BLAST_FURNACE, "soda_ash_from_calcite");
            assertEquals(blast.net, solvay.net);
            var grade = ore == CRUSHED ? "crushed" : "washed";
            for (var line : List.of(solvay, blast)) {
                line.run(4, MIXER, "bauxite_slurry_from_" + grade + "_bauxite")
                        .run(1, CRACKER, "cracked_bauxite_slurry")
                        .run(4, LARGE_REACTOR, "bauxite_sludge_from_slurry")
                        .run(32, ELECTROMAGNETIC_SEPARATOR, "bauxite_slag_separation")
                        .run(20, DISTILLERY, "bauxite_sludge_decalcification")
                        .run(40, CENTRIFUGE, "bauxite_sludge_centrifuge");
                assertEquals(Map.of(ore, -128, STEAM, -1000, SULFURIC_ACID, -4000, ALUMINIUM, 96, RUTILE, 80,
                        WATER, 6000, SULFUR_TRIOXIDE, 4000), line.net);
                line.run(4, REACTOR, "sulfuric_acid_from_trioxide");
                assertEquals(Map.of(ore, -128, STEAM, -1000, ALUMINIUM, 96, RUTILE, 80, WATER, 2000), line.net);
                assertEquals(40, line.startup.get(CALCITE));
                assertEquals(32, line.startup.get(SALT));
                assertEquals(4000, line.startup.get(SULFURIC_ACID));
                assertTrue(line.losses.isEmpty());
            }
            // Reuse the two buckets returned by Solvay when charging the four mixers in sequence.
            assertEquals(4000, solvay.startup.get(WATER));
            assertEquals(4000, blast.startup.get(WATER));
            assertEquals(22500, solvay.ticks);
            assertEquals(4175680, solvay.eu);
            assertEquals(13700, blast.ticks);
            assertEquals(3191680, blast.eu);
        }
    }
}
