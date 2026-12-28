// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.FUEL_REFINING;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class FuelBlendsTest {
    @Test void everyIntegratedChargeHasOneGradeAndRequiresAHotRefinery() {
        var plans = CATALOG.group(FUEL_REFINING);
        assertEquals(12, plans.size());
        assertEquals(8, Reactions.standalone().group(FUEL_REFINING).size());
        for (var plan : plans) {
            assertEquals(FUEL_REFINERY, plan.route().equipment());
            assertTrue(plan.route().coil().kelvin() >= 3600);
            assertInstanceOf(Formulation.class, plan.batch());
            assertEquals(1, plan.batch().outputs().size());
            assertEquals(LIQUID, plan.batch().outputs().keySet().iterator().next().form());
        }
        assertThrows(IllegalArgumentException.class, () -> FUEL_REFINING.run(FUEL_REFINERY, "cold", 10, 10));
        var stellar = CATALOG.find(FUEL_REFINERY, "stellar_energy_rocket_fuel");
        assertEquals(9, stellar.batch().inputs().size());
        assertEquals(14400, stellar.route().coil().kelvin());
        assertEquals(40000, stellar.batch().outputs().values().iterator().next());
        assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Plan(
                stellar.reaction(), stellar.method(), stellar.batch(), stellar.route().circuit(1)));
    }

    @Test void distinctCircuitTwoFeedsAndSmallMixersShareFinishedGrades() {
        var h8 = CATALOG.find(FUEL_REFINERY, "rocket_fuel_h8n4c2o4");
        var rp = CATALOG.find(FUEL_REFINERY, "rocket_fuel_rp_1");
        assertEquals(2, h8.route().circuit());
        assertEquals(2, rp.route().circuit());
        assertEquals(10000, h8.batch().inputs().get(CHLORINE));
        assertEquals(80000, rp.batch().inputs().get(feed("coal_gas", GAS)));
        assertNotEquals(h8.requirements(), rp.requirements());
        for (String id : List.of("rocket_fuel_rp_1", "rocket_fuel_h8n4c2o4", "rocket_fuel_cn3h7o3",
                "dense_hydrazine_fuel_mixture", "cryo_fuel")) {
            var mixer = CATALOG.find(MIXER, id).batch();
            var bulk = CATALOG.find(FUEL_REFINERY, id).batch();
            assertEquals(mixer.outputs().keySet(), bulk.outputs().keySet(), id);
            assertNotEquals(mixer.inputs(), bulk.inputs(), id);
        }
        var bio = CATALOG.find(FUEL_REFINERY, "cetane_boosted_diesel_b");
        var oil = CATALOG.find(FUEL_REFINERY, "cetane_boosted_diesel");
        assertEquals(16000, bio.batch().inputs().get(BIO_DIESEL));
        assertEquals(14000, bio.batch().outputs().get(feed("cetane_boosted_diesel", LIQUID)));
        assertEquals(18000, oil.batch().outputs().get(feed("cetane_boosted_diesel", LIQUID)));
        assertEquals(400, oil.batch().inputs().get(CETANE));
    }

    @Test void packGradesKeepIceCostAndTheEndgameCatalystIsSpent() {
        var ice = Species.item("minecraft:blue_ice");
        var cryo = Species.stream("gregtech_chemistry:cryo_fuel", LIQUID);
        assertNull(Reactions.standalone().find(MIXER, "cryo_fuel"));
        assertNull(Reactions.standalone().find(FUEL_REFINERY, "cryo_fuel"));
        var mixer = CATALOG.find(MIXER, "cryo_fuel");
        var bulk = CATALOG.find(FUEL_REFINERY, "cryo_fuel");
        assertEquals(16, mixer.batch().inputs().get(ice));
        assertEquals(8, bulk.batch().inputs().get(ice));
        assertEquals(Map.of(cryo, 1000), mixer.batch().outputs());
        assertEquals(Map.of(cryo, 8000), bulk.batch().outputs());
        assertEquals(11800, bulk.route().coil().kelvin());
        var hyper = CATALOG.find(FUEL_REFINERY, "concentration_mixing_hyper_fuel_2");
        assertEquals(536870912, hyper.route().cost().euPerTick());
        assertEquals(18800, hyper.route().coil().kelvin());
        assertTrue(hyper.catalysts().isEmpty());
        assertEquals(1000, hyper.batch().inputs().get(Species.stream(
                PackFixture.id(PackReagent.DIMENSIONALLY_TRANSCENDENT_PROSAIC_CATALYST), LIQUID)));
    }

    @Test void heatingKeepsRheniumAndTheBedrockGasLinksToTheBath() {
        var aza = CATALOG.find(FLUID_HEATER, "azafullerene");
        assertInstanceOf(Equation.class, aza.batch());
        assertEquals(ReactionCatalog.Room.CLEAN, aza.route().conditions().room());
        assertEquals(List.of(Species.of("gtceu:rhenium", TINY_DUST, 9, "Re").amount(36)), aza.catalysts());
        assertEquals(Map.of(Species.of("gregtech_chemistry:azafullerene", GAS, 1000, "C60H12N12"), 100),
                aza.batch().outputs());
        assertEquals(ReactionCatalog.Room.STERILE,
                CATALOG.find(FLUID_HEATER, "biohmediumsterilized").route().conditions().room());
        var gas = CATALOG.find(FLUID_HEATER, "bedrock_gas").batch().outputs().keySet().iterator().next();
        assertEquals(100, CATALOG.find(CHEMICAL_BATH, "metal_residue_dust").batch().inputs().get(gas));
        assertEquals(4, CATALOG.find(FLUID_HEATER, "cloud_seed").batch().inputs().get(Species.item("example:gold_algae")));
        var fire = CATALOG.find(FLUID_HEATER, "fire_water");
        assertEquals(1, fire.batch().inputs().get(feed("blaze", TINY_DUST)));
        assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Plan(
                fire.reaction(), fire.method(), fire.batch(), fire.route().circuit(1)));
    }
}
