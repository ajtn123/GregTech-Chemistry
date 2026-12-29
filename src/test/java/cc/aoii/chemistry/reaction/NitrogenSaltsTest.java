// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.POTASSIUM_SULFATE;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.DUST;
import static cc.aoii.chemistry.reaction.Species.Form.GAS;
import static org.junit.jupiter.api.Assertions.*;

class NitrogenSaltsTest {
    private static final Species CYANIDE = reagent("sodium_cyanide", "NaCN");

    @Test
    void theSevenOrdinaryReactorChargesKeepTheirAccessAndCosts() {
        var routes = List.of(CHEMICAL_REACTIONS.run(REACTOR, "potassium_hydroxylaminedisulfonate_dust", 200, 1920),
                CHEMICAL_REACTIONS.run(REACTOR, "hydroxylammonium_sulfate_dust", 200, 1920),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_cyanide", 12, 1920),
                CHEMICAL_REACTIONS.run(REACTOR, "sodium_thiocyanate", 100, 120),
                CHEMICAL_REACTIONS.run(REACTOR, "gold_depleted_molybdenite_dust", 100, 7680),
                CHEMICAL_REACTIONS.run(REACTOR, "gold_cyanide", 140, 1920),
                CHEMICAL_REACTIONS.run(REACTOR, "molybdenum_concentrate_dust", 10, 1920));
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            for (var route : routes) {
                var plan = catalog.find(REACTOR, route.path());
                assertEquals(route, plan.route());
                assertEquals(CATALOG.find(REACTOR, route.path()), plan);
                assertNull(catalog.find(LARGE_REACTOR, route.path()));
            }
        }
    }

    @Test
    void disulfonateHydrolysisReusesTheWaterFromBothPrecursorBatches() {
        var precursor = CATALOG.find(REACTOR, "potassium_hydroxylaminedisulfonate_dust").equation();
        var hydrolysis = CATALOG.find(REACTOR, "hydroxylammonium_sulfate_dust").equation();
        assertEquals(13, precursor.outputs().get(salt("potassium_hydroxylaminedisulfonate", 13, "K2NHS2O7")));
        var sulfate = salt("hydroxylammonium_sulfate", 17, "N2H8SO6");
        assertEquals(List.of(sulfate, POTASSIUM_SULFATE, SULFURIC_ACID), List.copyOf(hydrolysis.outputs().keySet()));
        var net = Equation.combine(precursor.times(2), hydrolysis);
        assertEquals(Map.of(salt("potassium_bisulfite", 6, "KHSO3"), 24, reagent("nitrous_acid", "HNO2"), 2000,
                WATER, 2000), net.inputs());
        assertEquals(Map.of(sulfate, 17, POTASSIUM_SULFATE, 14, SULFURIC_ACID, 1000), net.outputs());
    }

    @Test
    void freshCyanideSuppliesTwoThiocyanateBatches() {
        var cyanide = CATALOG.find(REACTOR, "sodium_cyanide").equation();
        assertEquals(Map.of(CYANIDE, 2000, WATER, 1000), cyanide.outputs());
        var net = Equation.combine(cyanide, CATALOG.find(REACTOR, "sodium_thiocyanate").equation().times(2));
        assertEquals(Map.of(SODIUM, 2, gas("hydrogen_cyanide", "HCN"), 2000, OXYGEN, 1000, SULFUR, 2), net.inputs());
        assertEquals(Map.of(reagent("sodium_thiocyanate", "NaSCN"), 2000, WATER, 1000), net.outputs());
    }

    @Test
    void goldReturnsOneCyanideChargeAndTheResidueFeedsTheMolybdenumRoast() {
        var leach = CATALOG.find(REACTOR, "gold_depleted_molybdenite_dust").batch();
        var depleted = salt("gold_depleted_molybdenite", 3, "MoS2");
        var solution = reagent("gold_cyanide", "AuCN");
        assertInstanceOf(Recovery.class, leach);
        assertEquals(Map.of(Species.stream("gtceu:molybdenite", DUST), 3, CYANIDE, 1000), leach.inputs());
        assertEquals(Map.of(depleted, 3, solution, 1000), leach.outputs());
        var gold = CATALOG.find(REACTOR, "gold_cyanide").equation();
        assertEquals(Map.of(SODIUM, 1, solution, 1000), gold.inputs());
        assertEquals(Map.of(dust("gold", 1, "Au"), 1, CYANIDE, 1000), gold.outputs());
        var concentrate = CATALOG.find(REACTOR, "molybdenum_concentrate_dust").batch();
        assertEquals(Map.of(depleted, 3, IRON_CHLORIDE, 250), concentrate.inputs());
        var mineral = Species.stream("gregtech_chemistry:molybdenum_concentrate", DUST);
        assertEquals(Map.of(mineral, 4), concentrate.outputs());
        var roast = CATALOG.find(REACTION_FURNACE, "molybdenum_flue").batch();
        assertEquals(4, roast.inputs().get(mineral));
        var flue = Species.stream("gregtech_chemistry:molybdenum_flue", GAS);
        var scrub = CATALOG.find(DISSOLUTION, "rhenium_sulfuric_solution").batch();
        assertEquals(scrub.inputs().get(flue).intValue(), 10 * roast.outputs().get(flue));
    }
}
