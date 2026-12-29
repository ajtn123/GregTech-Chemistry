// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.AUTOCLAVE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.VACUUM_FREEZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.stream;
import static org.junit.jupiter.api.Assertions.*;

class MaterialPhasesTest {
    @Test
    void crystallizationPreservesTheBindingAndTheOrderOfBothWaterChoices() {
        var catalog = new ReactionCatalog.Builder();
        MaterialPhases.crystallize(catalog, "ae2:certus_quartz");
        var plans = catalog.build().plans();
        var dust = stream("ae2:certus_quartz", DUST);
        var gem = stream("ae2:certus_quartz", GEM);
        var water = stream("gtceu:water", LIQUID);
        var distilled = stream("gtceu:distilled_water", LIQUID);
        assertEquals(2, plans.size());

        var normal = plans.getFirst();
        assertEquals("material/autoclave/autoclave_dust_certus_quartz_water", normal.reaction());
        assertEquals(run(AUTOCLAVE, "autoclave_dust_certus_quartz_water", 1200, 24), normal.route());
        assertEquals(List.of(dust, water), List.copyOf(normal.batch().inputs().keySet()));
        assertEquals(Map.of(dust, 1, water, 250), normal.batch().inputs());
        assertEquals(Map.of(water, 250), normal.batch().losses());
        assertTrue(normal.batch().outputs().isEmpty());
        assertEquals(List.of(new Recovery.Roll(gem, 1, 7500, 10000)), normal.batch().rolls());

        var guaranteed = plans.getLast();
        assertEquals("material/autoclave/autoclave_dust_certus_quartz_distilled", guaranteed.reaction());
        assertEquals(run(AUTOCLAVE, "autoclave_dust_certus_quartz_distilled", 600, 24), guaranteed.route());
        assertEquals(List.of(dust, distilled), List.copyOf(guaranteed.batch().inputs().keySet()));
        assertEquals(Map.of(dust, 1, distilled, 50), guaranteed.batch().inputs());
        assertEquals(Map.of(distilled, 50), guaranteed.batch().losses());
        assertEquals(Map.of(gem, 1), guaranteed.batch().outputs());
        assertTrue(guaranteed.batch().rolls().isEmpty());
    }

    @Test
    void dryCoolingPreservesResolvedDurationAndPowerOverrides() {
        var catalog = new ReactionCatalog.Builder();
        MaterialPhases.cool(catalog, "gtceu:titanium", 4999, 317, 1920);
        var plan = catalog.build().find(VACUUM_FREEZER, "cool_hot_titanium_ingot");
        assertEquals("material/vacuum_freezer/cool_hot_titanium_ingot", plan.reaction());
        assertEquals(run(VACUUM_FREEZER, "cool_hot_titanium_ingot", 317, 1920), plan.route());
        assertEquals(Map.of(stream("gtceu:titanium", HOT_INGOT), 1), plan.batch().inputs());
        assertEquals(Map.of(stream("gtceu:titanium", INGOT), 1), plan.batch().outputs());
        assertTrue(plan.batch().rolls().isEmpty());
        assertTrue(plan.batch().losses().isEmpty());
    }

    @Test
    void liquidHeliumStartsAtFiveThousandKelvinWithHalfRecoveredAsGas() {
        var hot = stream("addon:alloy", HOT_INGOT);
        var ingot = stream("addon:alloy", INGOT);
        var liquid = stream("gtceu:helium", LIQUID);
        var gas = stream("gtceu:helium", GAS);
        for (int kelvin : new int[] {5000, 9000}) {
            var catalog = new ReactionCatalog.Builder();
            MaterialPhases.cool(catalog, hot.id(), kelvin, 400, 7680);
            var plan = catalog.build().find(VACUUM_FREEZER, "cool_hot_alloy_ingot");
            assertEquals("material/vacuum_freezer/cool_hot_alloy_ingot", plan.reaction());
            assertEquals(run(VACUUM_FREEZER, "cool_hot_alloy_ingot", 400, 7680), plan.route());
            var batch = plan.batch();
            assertEquals(List.of(hot, liquid), List.copyOf(batch.inputs().keySet()));
            assertEquals(List.of(ingot, gas), List.copyOf(batch.outputs().keySet()));
            assertEquals(Map.of(hot, 1, liquid, 500), batch.inputs());
            assertEquals(Map.of(ingot, 1, gas, 250), batch.outputs());
            assertEquals(Map.of(gas, 250), batch.losses());
            assertTrue(batch.rolls().isEmpty());
        }
    }

    @Test
    void badMaterialIdsTemperaturesAndUnresolvedCostsCannotRegister() {
        var catalog = new ReactionCatalog.Builder();
        for (var invalid : List.of("titanium", "gtceu:", "gtceu:Bad Id")) {
            assertThrows(IllegalArgumentException.class, () -> MaterialPhases.crystallize(catalog, invalid));
            assertThrows(IllegalArgumentException.class, () -> MaterialPhases.cool(catalog, invalid, 5000, 60, 120));
        }
        for (int invalid : new int[] {-1, 0}) {
            assertThrows(IllegalArgumentException.class, () -> MaterialPhases.cool(catalog, "gtceu:iron", invalid, 60, 120));
            assertThrows(IllegalArgumentException.class, () -> MaterialPhases.cool(catalog, "gtceu:iron", 4999, invalid, 120));
            assertThrows(IllegalArgumentException.class, () -> MaterialPhases.cool(catalog, "gtceu:iron", 5000, 60, invalid));
        }
        assertTrue(catalog.build().plans().isEmpty());
    }
}
