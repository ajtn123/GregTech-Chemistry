// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CRACKING;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class RefineryFinishingTest {
    @Test void crackerRequiresPlasmaAndRespectsBothFeedPorts() {
        assertEquals(6, CATALOG.group(CRACKING).size());
        var silver = Species.stream("gtceu:silver", PLASMA);
        var molten = Species.stream("gtceu:silver", LIQUID);
        assertFalse(silver.form().solid());
        var uses = CATALOG.candidates(silver.id(), PLASMA);
        assertEquals(5, uses.size());
        assertTrue(uses.contains(CATALOG.find(CHEMICAL_VAPOR_DEPOSITION,
                "extreme_temperature_interface_stabilized_mfpc_dust")));
        assertTrue(uses.contains(CATALOG.find(REACTION_FURNACE, "ultra_low_viscosity_ionic_carrier")));
        for (var stage : Map.of("lightradox", 20, "superlightradox", 50, "crackedradox", 100).entrySet()) {
            var plan = CATALOG.find(CRACKER, stage.getKey());
            assertTrue(uses.contains(plan));
            assertEquals(1, plan.route().circuit());
            assertEquals(491520, plan.route().cost().euPerTick());
            assertEquals(10, plan.batch().inputs().get(silver));
            assertFalse(plan.requirements().contains(molten));
            assertEquals(100, plan.batch().inputs().get(plan.batch().inputs().keySet().iterator().next()));
            assertEquals(Map.of(Species.stream("gregtech_chemistry:" + stage.getKey(), LIQUID), stage.getValue()),
                    plan.batch().outputs());
            var tooMany = plan.route().using(STEAM.amount(1000));
            assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Plan(
                    plan.reaction(), plan.method(), plan.batch(), tooMany));
        }
    }

    @Test void rawOilKeepsAllElevenOrderedCutsAndTheAsh() {
        var tower = CATALOG.find(DISTILLATION, "rawradox");
        var cuts = tower.distilleryCuts();
        assertEquals(List.of("heavy_oil", "oil", "creosote", "water", "bacteria", "fermented_biomass",
                        "superheavyradox", "heavyradox", "dilutedxenoxene", "lightradox", "superlightradox"),
                cuts.stream().map(c -> c.fluid().path()).toList());
        assertEquals(List.of(600, 300, 1000, 1400, 50, 50, 100, 100, 100, 100, 100),
                cuts.stream().map(c -> c.batch().outputs().get(c.fluid())).toList());
        for (int i = 0; i < cuts.size(); i++) {
            var cut = cuts.get(i);
            assertEquals(i + 1, cut.circuit());
            assertEquals(5, cut.batch().outputs().get(Species.stream("gtceu:ash", DUST)));
            assertEquals(10, cut.batch().losses().size());
        }
    }

    @Test void fuelCutsRetainDistinctWasteAndStayOutOfStandalone() {
        var ordinary = CATALOG.find(DISTILLATION, "naquadah_fuel");
        var enriched = CATALOG.find(DISTILLATION, "enriched_naquadah_fuel");
        for (var route : List.of(ordinary, enriched)) {
            assertNull(Reactions.standalone().find(DISTILLATION, route.route().path()));
            assertEquals(800, route.batch().outputs().get(Species.stream("example:" + route.route().path(), LIQUID)));
            assertEquals(200, route.batch().outputs().get(FLUORINE));
            var feeds = route.batch().inputs();
            assertEquals(feeds, CATALOG.find(CRACKER, feeds.keySet().iterator().next().path()).batch().outputs());
        }
        assertEquals("enriched_naquadah_waste", ordinary.distilleryCuts().get(2).fluid().path());
        assertEquals("naquadria_waste", enriched.distilleryCuts().get(1).fluid().path());
        assertNull(Reactions.standalone().find(MIXER, "enriched_xenoxene"));
        assertEquals(1, CATALOG.find(MIXER, "enriched_xenoxene").batch().inputs()
                .get(Species.stream("example:taranium", DUST)));
        assertEquals(1, CATALOG.find(MIXER, "xenoxene_mixture").batch().inputs()
                .get(Species.stream("gregtech_chemistry:radox", TINY_DUST)));
    }
}
