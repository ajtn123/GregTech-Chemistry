// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.PLATINUM_GROUP;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class PlatinumReactionsTest {
    @Test
    void purifiedFeedsKeepTheFourIndustrialAndTwoNativeYields() {
        for (var name : List.of("chalcopyrite", "pentlandite", "chalcocite", "bornite", "tetrahedrite", "cooperite")) {
            boolean base = name.equals("chalcopyrite") || name.equals("pentlandite");
            boolean nickel = name.equals("pentlandite") || name.equals("cooperite");
            boolean rich = name.equals("cooperite");
            var ore = Species.stream("gtceu:" + name, PURIFIED_ORE);
            var route = CATALOG.find(REACTOR, "pgs_from_" + name);
            assertEquals(base ? BASE : PLATINUM_GROUP, route.route().group());
            assertEquals(new OperatingWindow.Cost(base ? 50 : rich ? 150 : 110, 30), route.route().cost());
            assertEquals(Map.of(ore, 1, NITRIC_ACID, base ? 100 : 1000), route.batch().inputs());
            assertEquals(base ? 2 : rich ? 8 : 4, route.batch().outputs().get(Species.stream("gtceu:platinum_group_sludge", DUST)));
            assertEquals(nickel ? "sulfuric_nickel_solution" : "sulfuric_copper_solution",
                    List.copyOf(route.batch().outputs().keySet()).getLast().path());
            assertEquals(List.of(route), CATALOG.candidates(ore.id(), PURIFIED_ORE));
        }
    }

    @Test
    void sludgeAndRhodiumKeepAllSixIndependentOutputs() {
        var sludge = CATALOG.find(CENTRIFUGE, "pgs_separation").batch();
        assertTrue(sludge.outputs().isEmpty());
        var rolls = sludge.rolls();
        assertEquals(List.of("platinum_slag", "palladium_raw", "platinum_raw", "platinum_sludge_residue",
                "inert_metal_mixture", "rarest_metal_mixture"), rolls.stream().map(r -> r.product().path()).toList());
        assertEquals(List.of(DUST, DUST, DUST, DUST, TINY_DUST, TINY_DUST),
                rolls.stream().map(r -> r.product().form()).toList());
        assertEquals(List.of(6, 3, 2, 2, 4, 1), rolls.stream().map(Recovery.Roll::count).toList());
        assertEquals(List.of(7500, 8000, 8000, 8500, 9000, 9000), rolls.stream().map(Recovery.Roll::chance).toList());
        var cake = CATALOG.find(SIFTER, "rhodium_filter_cake").batch().rolls();
        assertEquals(List.of(8000, 8000, 6000, 6000, 4000, 4000), cake.stream().map(Recovery.Roll::chance).toList());
        assertTrue(cake.stream().allMatch(r -> r.count() == 1 && r.product().path().equals("rhodium_filter_cake")));
    }

    @Test
    void palladiumPathsHaveSeparateKeysAndTheAcidCycleOnlyChangesTheMetalGrade() {
        var first = CATALOG.find(REACTOR, "palladium_raw").equation();
        assertEquals(2, first.inputs().get(AMMONIUM_CHLORIDE));
        var acid = CATALOG.find(REACTOR, "palladium_from_hydrochloric_acid");
        assertEquals(120, acid.route().cost().euPerTick());
        assertNull(CATALOG.find(REACTOR, "raw_palladium_separation"));
        var formate = CATALOG.find(LARGE_REACTOR, "raw_palladium_separation");
        assertEquals(30, formate.route().cost().euPerTick());
        assertEquals(1000, formate.batch().inputs().get(liquid("formic_acid", "CH2O2")));
        assertEquals(1000, formate.batch().outputs().get(AMMONIA));
        var net = Equation.combine(first, acid.equation(), CATALOG.find(DISTILLATION, "distill_dilute_hcl").equation());
        assertEquals(Map.of(Species.of("gregtech_chemistry:palladium_metal", DUST, 1, "Pd"), 1), net.inputs());
        assertEquals(Map.of(dust("palladium", 1, "Pd"), 1), net.outputs());
    }

    @Test
    void steamAndSaltAreAccountedForThroughEveryRutheniumGrade() {
        var leach = CATALOG.find(REACTOR, "ruthenium_tetroxide").equation();
        var cracker = CATALOG.find(CRACKER, "hot_ruthenium_tetroxide");
        var tower = CATALOG.find(DISTILLATION, "hot_ruthenium_tetroxide_distill");
        var freeze = CATALOG.find(SOLIDIFIER, "ruthenium_tetroxide_dust").equation();
        var pure = freeze.inputs().keySet().iterator().next();
        assertEquals(1, cracker.route().circuit());
        var hot = Equation.combine(leach, cracker.equation().times(3));
        assertEquals(3000, hot.inputs().get(STEAM));
        assertEquals(2, hot.outputs().get(SALT));
        assertTrue(hot.outputs().entrySet().containsAll(tower.batch().inputs().entrySet()));
        assertEquals(Map.of(SALT, 2, WATER, 1000, pure, 900), tower.batch().outputs());
        assertEquals(Map.of(WATER, 2000, pure, 100), tower.batch().losses());
        assertEquals(Map.of(pure, 1000), freeze.inputs());
        var cuts = tower.distilleryCuts();
        assertEquals(Map.of(WATER, 2000, pure, 1000), cuts.getFirst().batch().losses());
        assertEquals(Map.of(WATER, 3000, pure, 100), cuts.getLast().batch().losses());
        var metal = Equation.combine(freeze, CATALOG.find(REACTOR, "ruthenium_tetroxide_separation").equation());
        assertEquals(Map.of(pure, 1000, HYDROCHLORIC_ACID, 8000), metal.inputs());
        assertEquals(Map.of(dust("ruthenium", 1, "Ru"), 1, WATER, 4000, CHLORINE, 8000), metal.outputs());
    }

    @Test
    void oneRhodiumCakeBatchFinishesOneMetalAndOsmiumKeepsItsWashGate() {
        var cake = CATALOG.find(DISTILLERY, "reprecipitated_rhodium").batch();
        var rhodium = CATALOG.find(REACTOR, "rhodium_dust").equation();
        assertEquals(2, rhodium.outputs().get(AMMONIUM_CHLORIDE));
        var solid = cake.outputs().keySet().stream().filter(s -> s.form().solid()).findFirst().orElseThrow();
        assertEquals(6, cake.outputs().get(solid));
        assertEquals(cake.outputs().get(solid), rhodium.inputs().get(solid));

        var tower = CATALOG.find(DISTILLATION, "acidic_osmium_solution_separation");
        var cuts = tower.distilleryCuts();
        assertEquals(List.of(WATER, HYDROCHLORIC_ACID), cuts.stream().map(ReactionCatalog.DistilleryCut::fluid).toList());
        var crude = Species.stream("gregtech_chemistry:osmium_oxide_metal", DUST);
        for (var cut : cuts) {
            assertEquals(5, cut.batch().outputs().get(crude));
            assertEquals(tower.batch().assayNote(), cut.batch().assayNote());
        }
        var wash = CATALOG.find(CHEMICAL_BATH, "osmium_tetroxide").batch();
        assertEquals(7, wash.inputs().get(crude));
        var finish = CATALOG.find(REACTOR, "osmium_tetroxide_separation").equation();
        assertEquals(8000, finish.inputs().get(HYDROGEN));
        assertEquals(Map.of(dust("osmium", 1, "Os"), 1, WATER, 4000), finish.outputs());
        assertFalse(finish.inputs().containsKey(crude));
    }

    @Test
    void rejectTowerBatchesWhoseStillCopiesWouldLoseRequirementsOrGuaranteeAChanceOutput() {
        var mix = Species.stream("test:mix", LIQUID);
        var builder = new ReactionCatalog.Builder();
        var route = BASE.run(DISTILLATION, "bad", 10, 30);
        for (var bad : List.of(
                Recovery.of("mixed", Map.of(mix, 1000, WATER, 1000), Map.of(STEAM, 1000)),
                Recovery.of("mixed", Map.of(mix, 1000), Map.of(STEAM, 1000, CARBON, 1, SALT, 1)),
                Recovery.of("mixed", Map.of(mix, 1000), Map.of(STEAM, 1000, SALT, 1), Recovery.roll(CARBON, 1, 5000)),
                Recovery.of("mixed", Map.of(WATER, 1000), Map.of(mix, 1000, STEAM, 500)),
                Recovery.of("mixed", Map.of(mix, 1000), Map.of(SALT, 1)))) {
            assertThrows(IllegalArgumentException.class, () -> builder.recover("bad", bad, route));
        }
    }
}
