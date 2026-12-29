// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static org.junit.jupiter.api.Assertions.*;

class ProductionLineTest {
    @Test
    void solvayNeedsStartupGasAndWaterButOnlyMineralsToRepeat() {
        var split = new ProductionLine().solvay();
        var blast = new ProductionLine().run(1, BLAST_FURNACE, "soda_ash_from_calcite");
        assertEquals(blast.net, split.net);
        assertEquals(Map.of(CALCITE, 5, SALT, 4), blast.startup);
        assertEquals(Map.of(CALCITE, 5, SALT, 4, AMMONIA, 2000, WATER, 2000, CARBON_DIOXIDE, 1000), split.startup);
        assertEquals(1220, split.ticks);
        assertEquals(137400, split.eu);
        assertEquals(120, blast.ticks);
        assertEquals(14400, blast.eu);
        split.solvay();
        assertEquals(Map.of(CALCITE, 10, SALT, 8, AMMONIA, 2000, WATER, 2000, CARBON_DIOXIDE, 1000), split.startup);
        assertTrue(split.losses.isEmpty());
    }

    @Test
    void comparePerBucketOfFreshBrineAtTheActualLvSetpoint() {
        var evaporator = CATALOG.find(EVAPORATOR, "salt_crystals");
        var route = evaporator.route();
        var cost = route.window().cost(EVAPORATOR.controls().tiers().getFirst(), new Point(390, 100), route.cost());
        var wet = new ProductionLine().charge(evaporator.batch(), cost).run(1, FILTER_PRESS, "salt_crystals");
        var dry = new ProductionLine().run(1, DEHYDRATOR, "salt_dust");
        var spin = new ProductionLine().run(1, CENTRIFUGE, "salt_water_separation");
        assertEquals(Map.of(SALT_WATER, 2000), wet.startup);
        assertEquals(Map.of(SALT_WATER, -1000, SALT, 2, DISTILLED_WATER, 1000), wet.net);
        assertTrue(wet.losses.isEmpty());
        assertEquals(223, wet.ticks);
        assertEquals(4483, wet.eu);
        assertEquals(Map.of(SALT_WATER, -1000, SALT, 2), dry.net);
        assertEquals(Map.of(DISTILLED_WATER, 1000), dry.losses);
        assertEquals(160, dry.ticks);
        assertEquals(4800, dry.eu);
        assertEquals(Map.of(SALT_WATER, -1000, SALT, 2, WATER, 1000), spin.net);
        assertEquals(51, spin.ticks);
        assertEquals(1530, spin.eu);
        wet.charge(evaporator.batch(), cost).run(1, FILTER_PRESS, "salt_crystals");
        assertEquals(Map.of(SALT_WATER, 3000), wet.startup);
        assertEquals(4, wet.net.get(SALT));
    }

    @Test
    void stillAndTowerCompareAtTheSameFreshWaterVolume() {
        var still = new ProductionLine().run(576, DISTILLERY, "distill_water_small");
        var tower = new ProductionLine().run(5, DISTILLATION, "distill_water_large");
        assertEquals(Map.of(WATER, 2880), tower.startup);
        assertEquals(tower.startup, still.startup);
        assertEquals(2880, still.net.get(DISTILLED_WATER));
        assertTrue(still.losses.isEmpty());
        assertEquals(9216, still.ticks);
        assertEquals(92160, still.eu);
        assertEquals(2600, tower.net.get(DISTILLED_WATER));
        assertEquals(Map.of(DISTILLED_WATER, 280), tower.losses);
        assertEquals(800, tower.ticks);
        assertEquals(96000, tower.eu);
    }

    @Test
    void pressRecoversTheSameStoneResidueAndAcidWithLessWork() {
        var press = new ProductionLine().run(1, FILTER_PRESS, "stone_residue");
        var centrifuge = new ProductionLine().run(1, CENTRIFUGE, "stone_dust_residue_output");
        assertEquals(centrifuge.net, press.net);
        assertEquals(centrifuge.losses, press.losses);
        assertEquals(32, press.ticks);
        assertEquals(512, press.eu);
        assertEquals(40, centrifuge.ticks);
        assertEquals(1200, centrifuge.eu);
    }
}
