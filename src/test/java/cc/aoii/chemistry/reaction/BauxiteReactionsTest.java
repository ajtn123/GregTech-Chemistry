// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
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

    // These streams have no fixed assay. Count only guaranteed GT quantities across whole machine runs.
    private static void account(Map<Species, Integer> net, int runs, Batch batch) {
        batch.inputs().forEach((s, n) -> net.merge(s, -runs * n, Integer::sum));
        batch.outputs().forEach((s, n) -> net.merge(s, runs * n, Integer::sum));
        net.values().removeIf(n -> n == 0);
    }

    @Test
    void fullCrackerChargeClosesEightSolvayCyclesAndFourAcidRegenerations() {
        var solvay = Equation.combine(CATALOG.find(RETORT, "quicklime_from_calcite").equation(),
                CATALOG.find(REACTOR, "sodium_bicarbonate_from_salt").equation().times(2),
                CATALOG.find(RETORT, "soda_ash_from_bicarbonate").equation(),
                CATALOG.find(REACTOR, "calcium_chloride_from_quicklime").equation());
        assertEquals(CATALOG.find(BLAST_FURNACE, "soda_ash_from_calcite").equation(), solvay);
        for (var ore : List.of(CRUSHED, WASHED)) {
            var net = new HashMap<Species, Integer>();
            account(net, 8, solvay);
            var grade = ore == CRUSHED ? "crushed" : "washed";
            account(net, 4, CATALOG.find(MIXER, "bauxite_slurry_from_" + grade + "_bauxite").batch());
            account(net, 1, CATALOG.find(CRACKER, "cracked_bauxite_slurry").batch());
            account(net, 4, CATALOG.find(LARGE_REACTOR, "bauxite_sludge_from_slurry").batch());
            account(net, 32, CATALOG.find(ELECTROMAGNETIC_SEPARATOR, "bauxite_slag_separation").batch());
            account(net, 20, CATALOG.find(DISTILLERY, "bauxite_sludge_decalcification").batch());
            account(net, 40, CATALOG.find(CENTRIFUGE, "bauxite_sludge_centrifuge").batch());
            assertEquals(Map.of(ore, -128, STEAM, -1000, SULFURIC_ACID, -4000, ALUMINIUM, 96, RUTILE, 80,
                    WATER, 6000, SULFUR_TRIOXIDE, 4000), net);
            account(net, 4, CATALOG.find(REACTOR, "sulfuric_acid_from_trioxide").batch());
            assertEquals(Map.of(ore, -128, STEAM, -1000, ALUMINIUM, 96, RUTILE, 80, WATER, 2000), net);
        }
    }
}
