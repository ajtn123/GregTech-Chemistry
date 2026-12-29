// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Plan;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class BathReactionsTest {
    private static Plan bath(String path, int ticks, int power) {
        var plan = CATALOG.find(CHEMICAL_BATH, path);
        assertNotNull(plan, path);
        assertEquals(run(CHEMICAL_BATH, path, ticks, power), plan.route());
        assertTrue(plan.batch().rolls().isEmpty());
        return plan;
    }

    private static void checkSoak(Plan plan, Species feed, Species water, Species product) {
        var batch = plan.batch();
        assertEquals(Map.of(feed, 1, water, 100), batch.inputs());
        assertEquals(Map.of(product, 1), batch.outputs());
        assertEquals(Map.of(water, 100), batch.losses());
    }

    private static int energy(Plan plan) {
        var cost = plan.route().cost();
        return cost.euPerTick() * cost.ticks();
    }

    @Test
    void distilledQuenchingSpendsFiveEighthsOfTheTimeAndEnergyForTheSameIngot() {
        for (var metal : List.of("kanthal", "silicon", "black_steel", "red_steel", "blue_steel")) {
            var id = "gtceu:" + metal;
            var hot = metal.equals("silicon") ? SILICON.grade(id, HOT_INGOT, 1) : Species.stream(id, HOT_INGOT);
            var cold = metal.equals("silicon") ? SILICON.grade(id, INGOT, 1) : Species.stream(id, INGOT);
            boolean black = metal.equals("black_steel");
            var tap = bath(metal + "_cool_down", black ? 200 : 400, 120);
            var pure = bath(metal + "_cool_down_distilled_water", black ? 125 : 250, 120);
            checkSoak(tap, hot, WATER, cold);
            checkSoak(pure, hot, DISTILLED_WATER, cold);
            assertEquals(black ? 24000 : 48000, energy(tap));
            assertEquals(black ? 15000 : 30000, energy(pure));
            assertEquals(5 * tap.route().cost().ticks(), 8 * pure.route().cost().ticks());
        }
        var silicon = CATALOG.find(REACTION_FURNACE, "blast_silicon_dioxide").batch().outputs();
        var quench = CATALOG.find(CHEMICAL_BATH, "silicon_cool_down").equation();
        assertEquals(1, silicon.get(SILICON.grade(SILICON.id(), HOT_INGOT, 1)));
        assertThrows(IllegalArgumentException.class, quench::reverse);
    }

    @Test
    void paperAcceptsEitherWaterGradeButOnlyOrdinaryWaterDarkensConcrete() {
        var sheet = Species.item("minecraft:paper");
        for (var water : List.of(WATER, DISTILLED_WATER)) {
            String suffix = water == WATER ? "" : "_distilled";
            checkSoak(bath("paper_from_wood_dust" + suffix, 200, 4),
                    Species.stream("gtceu:wood", DUST), water, sheet);
            checkSoak(bath("paper_from_paper_dust" + suffix, 100, 4),
                    Species.stream("gtceu:paper", DUST), water, sheet);
            checkSoak(bath("paper_from_sugar_cane" + suffix, 100, 7),
                    Species.item("minecraft:sugar_cane"), water, sheet);
        }
        var concrete = Species.item("gtceu:light_concrete");
        checkSoak(bath("light_to_dark_concrete", 100, 7), concrete, WATER, Species.item("gtceu:dark_concrete"));
        assertEquals(1, CATALOG.candidates(concrete.id(), ITEM).size());
        assertNull(CATALOG.find(CHEMICAL_BATH, "treated_planks"));
    }

    @Test
    void tungstenMineralsReleaseDifferentChloridesAndShareBothDownstreamRoutes() {
        var scheelite = dust("scheelite", 6, "CaWO4");
        var tungstate = dust("tungstate", 7, "Li2WO4");
        var acid = dust("tungstic_acid", 7, "H2WO4");
        var tungsten = dust("tungsten", 1, "W");
        var split = CATALOG.find(ELECTROLYZER, "tungstic_acid_electrolysis");
        var dry = CATALOG.find(DEHYDRATOR, "tungsten_trioxide_dust");
        var reduce = CATALOG.find(REACTOR, "tungsten_dust");
        assertTrue(CATALOG.find(CENTRIFUGE, "endstone_separation").batch().rolls()
                .contains(Recovery.roll(tungstate, 1, 445)));
        for (var ore : List.of(scheelite, tungstate)) {
            var salt = ore == scheelite ? CALCIUM_CHLORIDE : dust("lithium_chloride", 2, "LiCl");
            int count = ore == scheelite ? 3 : 4;
            var leach = bath("tungstic_acid_from_" + ore.path(), 210, 960);
            var reaction = leach.equation();
            assertEquals(Map.of(ore, ore.units(), HYDROCHLORIC_ACID, 2000), reaction.inputs());
            assertEquals(Map.of(acid, 7, salt, count), reaction.outputs());
            assertEquals(List.of(acid, salt), List.copyOf(reaction.outputs().keySet()));
            var direct = Equation.combine(reaction, split.equation());
            assertEquals(reaction.inputs(), direct.inputs());
            assertEquals(Map.of(salt, count, tungsten, 1, HYDROGEN, 2000, OXYGEN, 4000), direct.outputs());
            var reduced = Equation.combine(reaction, dry.equation(), reduce.equation());
            assertEquals(Map.of(ore, ore.units(), HYDROCHLORIC_ACID, 2000, HYDROGEN, 6000), reduced.inputs());
            assertEquals(Map.of(salt, count, tungsten, 1, WATER, 4000), reduced.outputs());
            assertEquals(split.route().cost().ticks(), dry.route().cost().ticks() + reduce.route().cost().ticks());
            assertEquals(403200, energy(leach) + energy(split));
            assertEquals(226800, energy(leach) + energy(dry) + energy(reduce));
        }
    }
}
