// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Scale;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.id;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CENTRIFUGATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.FERMENTATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class FractionationTest {
    @Test
    void twoSterileChargesSupplyBothDownstreamRecipesAndLoseOnlyTheUnrecoveredPlasma() {
        var pack = PackFixture.CATALOG;
        var first = pack.find(CENTRIFUGE, "blood");
        var second = pack.find(CENTRIFUGE, "blood_plasma");
        assertNull(Reactions.standalone().find(CENTRIFUGE, "blood"));
        assertNull(Reactions.standalone().find(CENTRIFUGE, "blood_plasma"));
        assertEquals(CENTRIFUGATION.run(CENTRIFUGE, "blood", 200, 480).inRoom(STERILE), first.route());
        assertEquals(CENTRIFUGATION.run(CENTRIFUGE, "blood_plasma", 50, 480).inRoom(STERILE), second.route());

        var blood = Species.stream(id(BLOOD), LIQUID);
        var cells = Species.stream(id(BLOOD_CELLS), LIQUID);
        var plasma = Species.stream(id(BLOOD_PLASMA), LIQUID);
        assertEquals(Map.of(blood, 1000), first.batch().inputs());
        assertEquals(List.of(Map.entry(cells, 500), Map.entry(plasma, 500)),
                List.copyOf(first.batch().outputs().entrySet()));
        assertTrue(first.batch().losses().isEmpty() && first.batch().rolls().isEmpty());
        var mixer = pack.find(MIXER, "bacterial_growth_medium");
        assertEquals(2 * first.batch().outputs().get(cells), mixer.batch().inputs().get(cells));
        assertEquals(Map.of(plasma, 2 * first.batch().outputs().get(plasma)), second.batch().inputs());
        var cuts = assertInstanceOf(Recovery.class, second.batch());
        assertEquals(List.of(Map.entry(Species.stream("gregtech_chemistry:catalase", LIQUID), 200),
                        Map.entry(Species.stream(id(BASIC_FIBROBLAST_GROWTH_FACTOR), LIQUID), 200),
                        Map.entry(Species.stream(id(EPIDERMAL_GROWTH_FACTOR), LIQUID), 200)),
                List.copyOf(cuts.outputs().entrySet()));
        assertTrue(cuts.rolls().isEmpty());
        assertEquals(Map.of(plasma, 400), cuts.losses());
        assertEquals(cuts.inputs().get(plasma), cuts.losses().get(plasma) +
                cuts.outputs().values().stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void packFermentationUsesRawBiomassAndConnectsBothHeaterRoutes() {
        var pack = PackFixture.CATALOG;
        var seed = pack.find(FERMENTER, "cloud_seed_concentrated");
        var hootch = pack.find(FERMENTER, "hootch");
        assertNull(Reactions.standalone().find(FERMENTER, "cloud_seed_concentrated"));
        assertNull(Reactions.standalone().find(FERMENTER, "hootch"));
        assertEquals(FERMENTATION.run(FERMENTER, "cloud_seed_concentrated", 400, 480), seed.route());
        assertEquals(FERMENTATION.run(FERMENTER, "hootch", 400, 120), hootch.route());

        var cloud = Species.stream("gregtech_chemistry:cloud_seed", LIQUID);
        assertEquals(Map.of(cloud, 1000), pack.find(FLUID_HEATER, "cloud_seed").batch().outputs());
        assertEquals(Map.of(Species.item(id(ESSENCE)), 1, cloud, 1000), seed.batch().inputs());
        assertEquals(Map.of(Species.stream("gregtech_chemistry:cloud_seed_concentrated", LIQUID), 1000),
                seed.batch().outputs());
        assertEquals(Map.of(Species.item(id(RED_ALGAE)), 4, feed("biomass", LIQUID), 1000), hootch.batch().inputs());
        var fuel = Species.stream("gregtech_chemistry:hootch", LIQUID);
        assertEquals(Map.of(fuel, 1000), hootch.batch().outputs());
        assertEquals(1000, pack.find(FLUID_HEATER, "fire_water").batch().inputs().get(fuel));
        assertTrue(seed.batch().inputChances().isEmpty() && hootch.batch().inputChances().isEmpty());
    }

    @Test
    void eachAirMatchesItsFreezerAndNeedsTheWholeTower() {
        record Air(String name, int volume, int cuts, String dust, int chance) {}
        assertEquals(3, CATALOG.plans().stream().filter(p -> p.route().conditions().towerOnly()).count());
        for (var air : List.of(new Air("air", 50000, 5, "ice", 9000),
                new Air("nether_air", 100000, 6, "ash", 2250),
                new Air("ender_air", 200000, 7, "ender_pearl", 1000))) {
            var tank = CATALOG.find(VACUUM_FREEZER, "liquid_" + air.name()).batch().outputs().keySet().iterator().next();
            var tower = CATALOG.find(DISTILLATION, "distill_liquid_" + air.name());
            assertEquals(Map.of(tank, air.volume()), tower.batch().inputs());
            assertEquals(air.cuts(), tower.batch().outputs().size());
            assertTrue(tower.batch().outputs().keySet().stream().allMatch(s -> s.form() == GAS));
            assertEquals(air.volume(), tower.batch().outputs().values().stream().mapToInt(Integer::intValue).sum());
            assertTrue(tower.distilleryCuts().isEmpty());
            var trace = assertInstanceOf(Recovery.class, tower.batch()).rolls().getFirst();
            assertEquals(air.dust(), trace.product().path());
            assertEquals(air.chance(), trace.chance());
        }
        assertThrows(IllegalArgumentException.class, () -> run(DISTILLERY, "air", 10, 8).towerOnly());
    }

    @Test
    void biomassKeepsItsSelectorAndRealItemsThroughEveryCut() {
        var fermenter = CATALOG.find(FERMENTER, "fermented_biomass");
        assertEquals(1, fermenter.route().circuit());
        var feed = fermenter.batch().outputs().keySet().iterator().next();
        var tower = CATALOG.find(DISTILLATION, "distill_fermented_biomass");
        assertEquals(Map.of(feed, 1000), tower.batch().inputs());
        assertEquals(List.of(ACETIC_ACID, WATER, ETHANOL, METHANOL, AMMONIA, CARBON_DIOXIDE, METHANE),
                tower.distilleryCuts().stream().map(ReactionCatalog.DistilleryCut::fluid).toList());
        for (var cut : tower.distilleryCuts()) {
            assertEquals(1, cut.batch().outputs().get(Species.item("gtceu:fertilizer")));
        }
        assertEquals(Map.of(Species.item("gtceu:dough"), 1, feed, 1000),
                CATALOG.find(FERMENTER, "nutrient_distillation").batch().inputs());
        assertEquals(Map.of(Species.item("minecraft:potato"), 1),
                CATALOG.find(FERMENTER, "poisonous_potato").batch().inputs());
        assertTrue(Species.item("gtceu:dough").unassayed());
        assertThrows(IllegalArgumentException.class, () -> Species.of("test:metal", ITEM, 2, "Al"));
    }

    @Test
    void extraNaphthaCutMustUseTheFreeSelectorAfterTheElevenTowerCuts() {
        var tower = CATALOG.find(DISTILLATION, "distill_severely_steam_cracked_naphtha");
        var still = CATALOG.find(DISTILLERY, "cyclopentadiene");
        assertEquals(tower.batch().inputs(), still.batch().inputs());
        assertEquals(11, tower.distilleryCuts().size());
        assertEquals(12, still.route().circuit());
        var builder = new Builder();
        builder.recover(tower.reaction(), (Recovery) tower.batch(), tower.route());
        builder.recover(still.reaction(), (Recovery) still.batch(), still.route().circuit(11));
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void bulkDieselUsesCompleteRepeatsWithItsOwnCostAndSelector() {
        for (var path : List.of("diesel", "cetane_diesel_from_diesel", "cetane_diesel_from_biodiesel")) {
            var mixer = CATALOG.find(MIXER, path);
            var bulk = CATALOG.find(LARGE_REACTOR, path.replace("biodiesel", "bio_diesel") + "_shortcut");
            int copies = path.equals("diesel") ? 4 : 10;
            assertEquals(mixer.reaction(), bulk.reaction());
            assertEquals(copies, bulk.route().scale().copies());
            assertEquals(assertInstanceOf(Formulation.class, mixer.batch()).times(copies), bulk.batch());
            assertEquals(24, bulk.route().circuit());
            assertNotEquals(mixer.route().cost(), bulk.route().cost());
        }
    }

    @Test
    void onlyEquationChargesCanBeDividedAndChanceYieldsCannotBeMultiplied() {
        var recipe = CATALOG.find(MIXER, "diesel");
        var blend = (Formulation) recipe.batch();
        assertThrows(IllegalArgumentException.class, () -> blend.times(0));
        assertThrows(ArithmeticException.class, () -> blend.times(Integer.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> new Scale(2, 2));
        assertThrows(IllegalArgumentException.class, () -> recipe.route().times(2).portion(2));
        assertThrows(IllegalArgumentException.class, () -> new Builder().formulate("half", blend, recipe.route().portion(2)));
        var tower = CATALOG.find(DISTILLATION, "distill_coal_tar");
        assertThrows(IllegalArgumentException.class, () -> new Builder().recover("twice", (Recovery) tower.batch(),
                tower.route().times(2)));
    }

    @Test
    void preparedCoolantAndKelpKeepTheirPackProcessingSteps() {
        var prepared = CATALOG.find(MIXER, "coolant_liquid").batch();
        var coolant = Species.stream("gregtech_chemistry:coolant_liquid", LIQUID);
        assertEquals(Map.of(coolant, 1000), prepared.outputs());
        assertEquals(Map.of(feed("lazurite", DUST), 2, DISTILLED_WATER, 1000), prepared.inputs());
        assertEquals(Map.of(PCB, 750, coolant, 250), CATALOG.find(MIXER, "pcb_coolant").batch().inputs());
        var kelp = CATALOG.find(MIXER, "kelp_slurry").batch();
        assertEquals(Map.of(Species.item("minecraft:dried_kelp"), 8, WATER, 1000), kelp.inputs());
        assertEquals(kelp.outputs(), CATALOG.find(DISTILLERY, "enriched_potassium_iodide_slurry").batch().inputs());
    }

    @Test
    void fuelGradesKeepTheirDistinctOxygenFeedsAndProducts() {
        var standard = CATALOG.find(MIXER, "rocket_fuel_from_oxygen").batch();
        assertEquals(Map.of(DIMETHYLHYDRAZINE, 1000, OXYGEN, 1000), standard.inputs());
        assertEquals(Map.of(Species.stream("gtceu:rocket_fuel", LIQUID), 3000), standard.outputs());
        var refined = CATALOG.find(MIXER, "rocket_fuel_rp_1").batch();
        assertEquals(Map.of(RP_1, 1000, OXYGEN.grade(OXYGEN.id(), LIQUID, 1000), 1000), refined.inputs());
        var advanced = CATALOG.find(MIXER, "rocket_fuel_h8n4c2o4").batch();
        assertEquals(Map.of(DIMETHYLHYDRAZINE, 1000, DINITROGEN_TETROXIDE, 1000), advanced.inputs());
        assertNull(CATALOG.find(MIXER, "rocket_fuel_from_dinitrogen_tetroxide"));
    }
}
