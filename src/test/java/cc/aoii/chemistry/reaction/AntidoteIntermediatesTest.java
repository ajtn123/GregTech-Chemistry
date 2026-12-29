// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PlatinumReactions.PLATINUM;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static org.junit.jupiter.api.Assertions.*;

class AntidoteIntermediatesTest {
    @Test
    void ordinaryReactorsRetainBothToolsAndTheHalfVoltageCharges() {
        var routes = List.of(BASE.run(REACTOR, "paracetamol", 100, 30),
                BASE.run(REACTOR, "ammonium_formate", 100, 120),
                BASE.run(FLUID_HEATER, "formamide", 16, 30).portion(10),
                BASE.run(REACTOR, "potassium_cyanide", 100, 60),
                BASE.run(REACTOR, "hydrogen_cyanide", 100, 480).using(PLATINUM.amount(1)),
                BASE.run(REACTOR, "potassium_carbonate", 100, 60),
                BASE.run(REACTOR, "dichloroethane", 100, 120).circuit(2).using(IRON_CHLORIDE.amount(100)),
                BASE.run(REACTOR, "diethylenetriamine", 100, 120),
                BASE.run(REACTOR, "glycolonitrile", 100, 120),
                BASE.run(REACTOR, "diethylenetriamine_pentaacetonitrile", 100, 480));
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            for (var route : routes) {
                var plan = catalog.find(route.equipment(), route.path());
                assertEquals(route, plan.route());
                assertEquals(CATALOG.find(route.equipment(), route.path()), plan);
                assertNull(catalog.find(LARGE_REACTOR, route.path()));
            }
        }
    }

    @Test
    void aCannerBatchUsesSixteenDosesAndRecoversSixteenBucketsOfAcid() {
        var charge = CATALOG.find(REACTOR, "paracetamol").equation().times(16);
        var dose = dust("paracetamol", 1, "C8H9NO2");
        assertEquals(Map.of(ACETIC_ANHYDRIDE, 16000, liquid("aminophenol", "C6H7NO"), 16000), charge.inputs());
        assertEquals(Map.of(dose, 16, ACETIC_ACID, 16000), charge.outputs());
        assertTrue(charge.losses().isEmpty());
    }

    @Test
    void tenHeaterChargesAccountForAllThreeWaterUnitsInThePotassiumLine() {
        var formate = CATALOG.find(REACTOR, "ammonium_formate").equation();
        var heater = CATALOG.find(FLUID_HEATER, "formamide").equation();
        var cyanide = CATALOG.find(REACTOR, "potassium_cyanide").equation();
        var feed = gas("ammonium_formate", "CH5NO2");
        var amide = liquid("formamide", "CH3NO");
        assertEquals(Map.of(AMMONIA, 1000, liquid("formic_acid", "CH2O2"), 1000), formate.inputs());
        assertEquals(Map.of(feed, 1000), formate.outputs());
        assertEquals(Map.of(feed, 100), heater.inputs());
        assertEquals(Map.of(amide, 100), heater.outputs());
        assertEquals(Map.of(WATER, 100), heater.losses());
        assertEquals(Map.of(POTASSIUM_HYDROXIDE, 3, amide, 1000), cyanide.inputs());
        var salt = dust("potassium_cyanide", 3, "KCN");
        assertEquals(Map.of(salt, 3, WATER, 1000), cyanide.outputs());
        assertEquals(Map.of(WATER, 1000), cyanide.losses());
        assertEquals(3000, 10 * heater.losses().get(WATER) + cyanide.losses().get(WATER) + cyanide.outputs().get(WATER));
        assertThrows(IllegalArgumentException.class, heater::reverse);
        assertThrows(IllegalArgumentException.class, cyanide::reverse);
        var aromatic = CATALOG.find(LARGE_REACTOR, "benzophenanthrenylacetonitrile_dust").batch();
        assertEquals(cyanide.outputs().get(salt), aromatic.inputs().get(salt));
    }

    @Test
    void onePotassiumCarbonateBatchFeedsTheBisulfiteStep() {
        var step = CATALOG.find(REACTOR, "potassium_carbonate").equation();
        var carbonate = dust("potassium_carbonate", 6, "K2CO3");
        assertEquals(Map.of(POTASSIUM_HYDROXIDE, 6, CARBON_DIOXIDE, 1000), step.inputs());
        assertEquals(Map.of(carbonate, 6, WATER, 1000), step.outputs());
        assertEquals(6, CATALOG.find(REACTOR, "potassium_bisulfite_dust").batch().inputs().get(carbonate));
    }

    @Test
    void thePentaacetonitrileLineConsumesFiveCyanideAndTwoDichloroethaneBatches() {
        var net = Equation.combine(CATALOG.find(REACTOR, "hydrogen_cyanide").equation().times(5),
                CATALOG.find(REACTOR, "glycolonitrile").equation().times(5),
                CATALOG.find(REACTOR, "dichloroethane").equation().times(2),
                CATALOG.find(REACTOR, "diethylenetriamine").equation(),
                CATALOG.find(REACTOR, "diethylenetriamine_pentaacetonitrile").equation());
        assertEquals(Map.of(METHANE, 5000, AMMONIA, 8000, OXYGEN, 15000, FORMALDEHYDE, 5000,
                ETHYLENE, 2000, CHLORINE, 4000), net.inputs());
        var product = liquid("diethylenetriamine_pentaacetonitrile", "C14H18N8");
        assertEquals(Map.of(product, 1000, WATER, 20000, HYDROCHLORIC_ACID, 4000), net.outputs());
    }
}
