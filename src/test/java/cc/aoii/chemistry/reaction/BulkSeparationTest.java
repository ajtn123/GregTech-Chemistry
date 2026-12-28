// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class BulkSeparationTest {
    @Test
    void acidMixerAndCentrifugeShareOneDefinitionWithSeparateCosts() {
        var mixer = CATALOG.find(MIXER, "nitration_mixture");
        var split = CATALOG.find(CENTRIFUGE, "nitration_mixture_separation");
        assertEquals(mixer.reaction(), split.reaction());
        assertEquals(mixer.equation().reverse(), split.equation());
        assertEquals(ReactionCatalog.Direction.REVERSE, split.route().direction());
        assertEquals(new OperatingWindow.Cost(192, 30), split.route().cost());
        assertEquals(List.of(NITRIC_ACID, SULFURIC_ACID), List.copyOf(split.batch().outputs().keySet()));
    }

    @Test
    void independentStoneRollsKeepNinthsAndFillAllSixSlots() {
        for (String name : List.of("stone_dust", "metal_mixture")) {
            var batch = CATALOG.find(CENTRIFUGE, name + "_separation").batch();
            assertTrue(batch.outputs().isEmpty());
            var rolls = batch.rolls();
            assertEquals(6, rolls.size());
            assertEquals(2222, rolls.get(2).chance());
            assertEquals(1111, rolls.get(3).chance());
            assertEquals(9999, rolls.get(2).maxChance());
            assertEquals(9999, rolls.get(3).maxChance());
        }
        assertEquals(200, CATALOG.find(CENTRIFUGE, "soul_sand_separation").route().cost().ticks());
    }

    @Test
    void oreAndDustUseSeparateLookupsAndHaveEqualOilYield() {
        var ore = CATALOG.find(CENTRIFUGE, "oilsands_ore_separation");
        var dust = CATALOG.find(CENTRIFUGE, "oilsands_dust_separation");
        assertEquals(List.of(ore), CATALOG.candidates("gtceu:oilsands", ORE));
        assertEquals(List.of(dust), CATALOG.candidates("gtceu:oilsands", DUST));
        assertEquals(Map.of(OrganicSpecies.HEAVY_OIL, 2000), ore.batch().outputs());
        assertEquals(ore.batch().outputs(), dust.batch().outputs());
        assertEquals(ore.batch().rolls(), dust.batch().rolls());
    }

    @Test
    void isotopeExceptionsDoNotGrantEquationAlgebraOrUnbalancedGasRecovery() {
        int count = 0;
        for (var plan : CATALOG.plans()) {
            if (!(plan.batch() instanceof IsotopeSelection)) continue;
            count++;
            assertEquals(CENTRIFUGE, plan.route().equipment());
            assertEquals(ReactionCatalog.Direction.FORWARD, plan.route().direction());
            assertThrows(IllegalStateException.class, plan::equation);
        }
        assertEquals(5, count);
        var input = CATALOG.find(CENTRIFUGE, "hydrogen_separation").batch();
        assertEquals(Map.of(HYDROGEN, 160), input.inputs());
        assertEquals(Map.of(Fractionation.isotope("deuterium", "H-2"), 40), input.outputs());
        assertThrows(IllegalArgumentException.class, () -> Recovery.of("gas", input.inputs(), input.outputs()));
    }

    @Test
    void extractorUsesNamedSeedsAndAccountsForHalfAUnitOfGlass() {
        var oil = Species.stream("gtceu:seed_oil", LIQUID);
        var yields = Map.of("beetroot", 10, "wheat", 10, "melon", 3, "pumpkin", 6, "torchflower", 8);
        for (var seed : yields.entrySet()) {
            var item = "minecraft:" + seed.getKey() + "_seeds";
            var found = CATALOG.candidates(item, ITEM).stream().filter(p -> p.route().equipment() == EXTRACTOR).toList();
            assertEquals(1, found.size());
            assertEquals(Map.of(oil, seed.getValue()), found.getFirst().batch().outputs());
        }
        var quartz = CATALOG.find(EXTRACTOR, "quartzite_extraction").equation();
        assertEquals(Map.of(Species.of("gtceu:glass", LIQUID, 144, "SiO2"), 72), quartz.outputs());
        assertEquals(quartz.outputs(), quartz.losses());
        assertThrows(IllegalArgumentException.class, quartz::reverse);
        assertEquals(225, CATALOG.find(EXTRACTOR, "wood_dust_extraction").batch().rolls().getFirst().chance());
    }

    @Test
    void extractorRejectsExtraSlotsEvenWhenTheyAreReusableOrRandom() {
        var plan = CATALOG.find(EXTRACTOR, "wood_dust_extraction");
        var route = run(EXTRACTOR, "too_many", 10, 4);
        var builder = new ReactionCatalog.Builder();
        var wood = (Recovery) plan.batch();
        assertThrows(IllegalArgumentException.class, () -> builder.recover("item", wood, route.circuit(1)));
        assertThrows(IllegalArgumentException.class, () -> builder.recover("fluid", wood, route.using(WATER.amount(10))));
        var roll = wood.rolls().getFirst();
        var doubled = Recovery.of("Two solid rolls", wood.inputs(), wood.outputs(), roll, roll);
        assertThrows(IllegalArgumentException.class, () -> builder.recover("extra", doubled, route));
    }

    @Test
    void onlyGasFeedsCentrifugesAndTheJupiterBatchMatchesAllSixParts() {
        var air = CATALOG.find(CENTRIFUGE, "jupiter_air");
        var gas = Species.stream("gregtech_chemistry:jupiter_air", GAS);
        assertEquals(Map.of(gas, 10000), air.batch().inputs());
        assertEquals(Map.of(OrganicSpecies.METHANE, 3400, AMMONIA, 1600, HYDROGEN, 5000, HELIUM, 100,
                WATER, 100, CARBON_DIOXIDE, 100), air.batch().outputs());
        assertFalse(CATALOG.candidates(gas.id(), LIQUID).contains(air));
        assertEquals(1, CATALOG.find(CENTRIFUGE, "glacial_air").batch().outputs().get(WATER.grade("gtceu:ice", DUST, 1)));
    }

    @Test
    void reusableEsterLeavesAllSixProductSlotsAndOnlyThePackHasBedrockRecovery() {
        var nitrate = CATALOG.find(CENTRIFUGE, "actinium_radium_nitrate_solution");
        assertEquals(1, nitrate.catalysts().size());
        assertEquals(4, nitrate.batch().rolls().size());
        assertEquals(13000, nitrate.batch().outputs().get(WATER));
        assertEquals(2, nitrate.batch().outputs().keySet().stream().filter(s -> s.form().solid()).count());
        for (var path : List.of("clean_bedrock_solution", "small_apatite_dust", "recycle_basic_mfpc_dust")) {
            assertNull(Reactions.standalone().find(CENTRIFUGE, path));
            assertNotNull(PackFixture.CATALOG.find(CENTRIFUGE, path));
        }
    }
}
