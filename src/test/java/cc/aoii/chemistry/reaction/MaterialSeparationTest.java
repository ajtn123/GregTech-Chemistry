// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.stream;
import static org.junit.jupiter.api.Assertions.*;

class MaterialSeparationTest {
    private static final String ORE = "gtceu:lapis";
    private static final Species CRUSHED = stream(ORE, CRUSHED_ORE);
    private static final Species WASHED = stream(ORE, PURIFIED_ORE);
    private static final Species REFINED = stream(ORE, REFINED_ORE);
    private static final Species STONE = stream("gtceu:stone", DUST);
    private static final Species POWDER = stream(ORE, DUST);
    private static final Species SODALITE = stream("gtceu:sodalite", DUST);

    @Test
    void washingRemovesStoneAndTheRawMultiplier() {
        var builder = new ReactionCatalog.Builder();
        MaterialSeparation.thermal(builder, CRUSHED, REFINED, SODALITE, 4);
        MaterialSeparation.thermal(builder, WASHED, REFINED, SODALITE, 4);
        var catalog = builder.build();
        var raw = catalog.find(THERMAL_CENTRIFUGE, "centrifuge_lapis_crushed_ore_to_refined_ore");
        var clean = catalog.find(THERMAL_CENTRIFUGE, "centrifuge_lapis_purified_ore_to_refined_ore");
        assertEquals(run(THERMAL_CENTRIFUGE, raw.route().path(), 400, 30), raw.route());
        assertEquals(raw.route().cost(), clean.route().cost());
        assertEquals(Map.of(CRUSHED, 1), raw.batch().inputs());
        assertEquals(List.of(REFINED, STONE), List.copyOf(raw.batch().outputs().keySet()));
        assertEquals(List.of(new Recovery.Roll(SODALITE, 4, 3333, 9999)), raw.batch().rolls());
        assertEquals(1, raw.batch().trailingSolids());
        assertEquals(Map.of(WASHED, 1), clean.batch().inputs());
        assertEquals(Map.of(REFINED, 1), clean.batch().outputs());
        assertEquals(List.of(new Recovery.Roll(SODALITE, 1, 3333, 9999)), clean.batch().rolls());
        assertEquals(0, clean.batch().trailingSolids());
    }

    @Test
    void oreBathSpendsTheDeclaredVolumeAndRollsIndependentReturns() {
        var builder = new ReactionCatalog.Builder();
        var reagent = stream("addon:wash", LIQUID);
        MaterialSeparation.bathe(builder, WASHED, reagent.amount(500), SODALITE, 2);
        var plan = builder.build().plans().getFirst();
        assertEquals("material/chemical_bath/bathe_lapis_crushed_ore_to_purified_ore", plan.reaction());
        assertEquals(Map.of(CRUSHED, 1, reagent, 500), plan.batch().inputs());
        assertEquals(Map.of(reagent, 500), plan.batch().losses());
        assertEquals(Map.of(WASHED, 1), plan.batch().outputs());
        assertEquals(List.of(Recovery.roll(SODALITE, 2, 7000), Recovery.roll(STONE, 1, 4000)), plan.batch().rolls());
    }

    @Test
    void dustTreatmentsPreserveRepeatedProductsAndTheFluidInclusion() {
        var builder = new ReactionCatalog.Builder();
        var fluid = stream("addon:inclusion", LIQUID);
        MaterialSeparation.spin(builder, stream(ORE, IMPURE_DUST), fluid);
        MaterialSeparation.spin(builder, stream(ORE, PURE_DUST), POWDER);
        MaterialSeparation.magnetic(builder, ORE, SODALITE, SODALITE);
        var catalog = builder.build();
        var dirty = catalog.find(CENTRIFUGE, "centrifuge_lapis_dirty_dust_to_dust");
        assertEquals(Map.of(POWDER, 1, fluid, 16), dirty.batch().outputs());
        assertTrue(dirty.batch().rolls().isEmpty());
        assertEquals(run(CENTRIFUGE, dirty.route().path(), 200, 4), dirty.route());
        var pure = catalog.find(CENTRIFUGE, "centrifuge_lapis_pure_dust_to_dust");
        assertEquals(run(CENTRIFUGE, pure.route().path(), 100, 5), pure.route());
        assertEquals(Map.of(POWDER, 1), pure.batch().outputs());
        assertEquals(List.of(new Recovery.Roll(POWDER, 1, 1111, 9999)), pure.batch().rolls());
        assertEquals(List.of(Recovery.roll(SODALITE, 1, 1000), Recovery.roll(SODALITE, 1, 500)),
                catalog.routes(ELECTROMAGNETIC_SEPARATOR).getFirst().batch().rolls());
    }

    @Test
    void magneticSeparationReturnsTwoNuggetsForANonBlastMetal() {
        var builder = new ReactionCatalog.Builder();
        var gold = stream("gtceu:gold", NUGGET);
        MaterialSeparation.magnetic(builder, ORE, SODALITE, gold);
        var plan = builder.build().plans().getFirst();
        assertEquals(run(ELECTROMAGNETIC_SEPARATOR, "separate_lapis_pure_dust_to_dust", 200, 24), plan.route());
        assertEquals(List.of(Recovery.roll(SODALITE, 1, 1000), Recovery.roll(gold, 2, 2000)), plan.batch().rolls());
    }

    @Test
    void theSifterOnlyRollsAvailableGrades() {
        for (boolean rich : List.of(true, false)) {
            var builder = new ReactionCatalog.Builder();
            MaterialSeparation.sift(builder, ORE, rich, !rich, rich);
            var plan = builder.build().plans().getFirst();
            assertEquals(run(SIFTER, "sift_lapis_purified_ore_to_gems", 400, 16), plan.route());
            assertEquals(Map.of(WASHED, 1), plan.batch().inputs());
            assertTrue(plan.batch().outputs().isEmpty());
            assertEquals(List.of(EXQUISITE_GEM, FLAWLESS_GEM, GEM, PURE_DUST, rich ? CHIPPED_GEM : FLAWED_GEM),
                    plan.batch().rolls().stream().map(r -> r.product().form()).toList());
            assertEquals(rich ? List.of(500, 1500, 5000, 2500, 3000) : List.of(300, 1000, 3500, 5000, 2500),
                    plan.batch().rolls().stream().map(Recovery.Roll::chance).toList());
        }
    }

    @Test
    void invalidGradeChangesAndInvalidTailPositionsFailBeforeRegistration() {
        var builder = new ReactionCatalog.Builder();
        assertThrows(IllegalArgumentException.class, () ->
                MaterialSeparation.thermal(builder, CRUSHED, stream("gtceu:gold", REFINED_ORE), POWDER, 1));
        assertThrows(IllegalArgumentException.class, () -> MaterialSeparation.spin(builder, WASHED, POWDER));
        assertThrows(IllegalArgumentException.class, () -> MaterialSeparation.bathe(builder, WASHED, STONE.amount(1), POWDER, 1));
        assertThrows(IllegalArgumentException.class, () -> new Recovery(Map.of(CRUSHED, 1),
                Map.of(stream("gtceu:water", LIQUID), 100), List.of(Recovery.roll(POWDER, 1, 20)), "Invalid", Map.of(), 1));
        assertThrows(IllegalArgumentException.class, () -> new Recovery(Map.of(CRUSHED, 1),
                Map.of(POWDER, 1), List.of(Recovery.roll(POWDER, 1, 20)), "Invalid", Map.of(), 2));
    }
}
