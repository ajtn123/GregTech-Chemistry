// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CENTRIFUGE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ELECTROLYZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static cc.aoii.chemistry.reaction.Species.stream;
import static org.junit.jupiter.api.Assertions.*;

class MaterialDecompositionTest {
    private static final Species POWDER = stream("test:powder", DUST);
    private static final Species SOLUTION = stream("test:solution", LIQUID);
    private static final Species SODIUM = stream("gtceu:sodium", DUST);
    private static final Species CHLORINE = stream("gtceu:chlorine", GAS);

    @Test
    void saltAndBronzeKeepTheGtRecipePathsAndCharges() {
        var catalog = new ReactionCatalog.Builder();
        var salt = stream("gtceu:salt", DUST);
        var bronze = stream("gtceu:bronze", DUST);
        var tin = stream("gtceu:tin", DUST);
        var copper = stream("gtceu:copper", DUST);
        MaterialDecomposition.add(catalog, salt, "salt", Map.of(SODIUM, 1, CHLORINE, 1), true, 14, 29);
        MaterialDecomposition.add(catalog, bronze, "bronze", amounts(tin.amount(1), copper.amount(3)), false, 34, 76);
        var book = catalog.build();
        var split = book.find(ELECTROLYZER, "decomposition_electrolyzing_salt");
        assertEquals("material/electrolyzer/decomposition_electrolyzing_salt", split.reaction());
        assertEquals(run(ELECTROLYZER, "decomposition_electrolyzing_salt", 56, 30), split.route());
        assertEquals(Map.of(salt, 2), split.batch().inputs());
        assertEquals(Map.of(SODIUM, 1, CHLORINE, 1000), split.batch().outputs());
        var alloy = book.find(CENTRIFUGE, "decomposition_centrifuging__bronze");
        assertEquals("material/centrifuge/decomposition_centrifuging__bronze", alloy.reaction());
        assertEquals(run(CENTRIFUGE, "decomposition_centrifuging__bronze", 456, 30), alloy.route());
        assertEquals(Map.of(bronze, 4), alloy.batch().inputs());
        assertEquals(Map.of(tin, 1, copper, 3), alloy.batch().outputs());
        for (var plan : book.plans()) {
            assertEquals(ReactionCatalog.Method.RECOVERY, plan.method());
            var batch = assertInstanceOf(Recovery.class, plan.batch());
            assertFalse(batch.assayNote().isBlank());
            assertTrue(batch.rolls().isEmpty());
            assertTrue(batch.losses().isEmpty());
        }
    }

    @Test
    void canonicalRecipeSuffixKeepsDigitsSeparateWithoutChangingMaterialBinding() {
        var catalog = new ReactionCatalog.Builder();
        var alloy = stream("gtoceum_core:aluminum_alloy_5a06", DUST);
        var parts = amounts(stream("gtceu:aluminium", DUST).amount(20), stream("gtceu:magnesium", DUST).amount(3),
                stream("gtceu:manganese", DUST).amount(1), stream("gtceu:silicon", DUST).amount(1));
        MaterialDecomposition.add(catalog, alloy, "aluminum_alloy_5_a_06", parts, false, 0, 27);
        var job = catalog.build().plans().getFirst();
        assertEquals(run(CENTRIFUGE, "decomposition_centrifuging__aluminum_alloy_5_a_06", 1013, 30), job.route());
        assertEquals("material/centrifuge/decomposition_centrifuging__aluminum_alloy_5_a_06", job.reaction());
        assertEquals(Map.of(alloy, 25), job.batch().inputs());
        assertEquals(parts, job.batch().outputs());
        assertThrows(IllegalArgumentException.class,
                () -> MaterialDecomposition.add(catalog, alloy, "", parts, false, 0, 27));
    }

    @Test
    void reduceDustByWholeBucketsAndKeepSlotOrderWithinEachPhase() {
        var iron = stream("gtceu:iron", DUST);
        var parts = amounts(CHLORINE.amount(6), SODIUM.amount(8), SOLUTION.amount(10), iron.amount(12));
        var job = job(POWDER, parts, true, 3, 0);
        assertEquals(Map.of(POWDER, 18), job.batch().inputs());
        assertEquals(Map.of(SODIUM, 4, iron, 6, CHLORINE, 3000, SOLUTION, 5000), job.batch().outputs());
        assertEquals(List.of(SODIUM, iron, CHLORINE, SOLUTION), List.copyOf(job.batch().outputs().keySet()));
        assertEquals(run(ELECTROLYZER, "decomposition_electrolyzing_powder", 108, 60), job.route());
    }

    @Test
    void fluidChargeKeepsAllPartsAndCentrifugeRoundsHalfTicksUp() {
        var parts = Map.of(SODIUM, 2, CHLORINE, 4);
        var split = job(SOLUTION, parts, true, 7, 0);
        assertEquals(Map.of(SOLUTION, 1000), split.batch().inputs());
        assertEquals(Map.of(SODIUM, 2, CHLORINE, 4000), split.batch().outputs());
        assertEquals(run(ELECTROLYZER, "decomposition_electrolyzing_solution", 84, 30), split.route());
        var dust = job(POWDER, parts, false, 0, 5);
        assertEquals(Map.of(POWDER, 3), dust.batch().inputs());
        assertEquals(run(CENTRIFUGE, "decomposition_centrifuging__powder", 23, 30), dust.route());
    }

    @Test
    void reduceBeforeConvertingAndSaturateOnlyTime() {
        var parts = Map.of(SODIUM, Integer.MAX_VALUE, CHLORINE, Integer.MAX_VALUE);
        var split = job(POWDER, parts, true, Long.MAX_VALUE, 0);
        assertEquals(Map.of(POWDER, 2), split.batch().inputs());
        assertEquals(Map.of(SODIUM, 1, CHLORINE, 1000), split.batch().outputs());
        assertEquals(Integer.MAX_VALUE, split.route().cost().ticks());
        assertEquals(Integer.MAX_VALUE, job(SOLUTION, Map.of(SODIUM, 2), false, 0, Long.MAX_VALUE).route().cost().ticks());
        assertThrows(ArithmeticException.class, () -> job(SOLUTION, parts, true, 1, 0));
        assertThrows(ArithmeticException.class,
                () -> job(POWDER, Map.of(SODIUM, Integer.MAX_VALUE, CHLORINE, 1), true, 1, 0));
    }

    @Test
    void onlyUnassayedDustAndFluidWithPositivePartsAndActiveWeight() {
        var parts = Map.of(SODIUM, 1);
        for (var invalid : List.of(Species.of("gtceu:sodium", DUST, 1, "Na"), stream("gtceu:iron", INGOT))) {
            assertThrows(IllegalArgumentException.class, () -> job(invalid, parts, true, 1, 1));
            assertThrows(IllegalArgumentException.class, () -> job(POWDER, Map.of(invalid, 1), false, 1, 1));
        }
        assertThrows(IllegalArgumentException.class, () -> job(SOLUTION, Map.of(), false, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> job(SOLUTION, Map.of(SODIUM, 0), false, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> job(SOLUTION, Map.of(SODIUM, -1), true, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> job(POWDER, parts, true, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> job(POWDER, parts, false, 1, -1));
    }

    @Test
    void eachMachineHasSixItemAndSixFluidOutputs() {
        var parts = new LinkedHashMap<Species, Integer>();
        for (int slot = 0; slot < 6; slot++) {
            parts.put(stream("test:dust_" + slot, DUST), 1);
            parts.put(stream("test:gas_" + slot, GAS), 1);
        }
        for (boolean electrolysis : List.of(true, false)) {
            assertEquals(12, job(POWDER, parts, electrolysis, 1, 1).batch().outputs().size());
            for (var extra : List.of(SODIUM, CHLORINE)) {
                parts.put(extra, 1);
                assertThrows(IllegalArgumentException.class, () -> job(POWDER, parts, electrolysis, 1, 1));
                parts.remove(extra);
            }
        }
    }

    private static ReactionCatalog.Plan job(Species feed, Map<Species, Integer> parts, boolean electrolyze,
                                            long protons, long mass) {
        var catalog = new ReactionCatalog.Builder();
        MaterialDecomposition.add(catalog, feed, feed.path(), parts, electrolyze, protons, mass);
        return catalog.build().plans().getFirst();
    }
}
