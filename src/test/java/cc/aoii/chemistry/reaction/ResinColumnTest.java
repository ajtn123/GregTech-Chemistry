// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.CHLORINE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ELECTROLYZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.RARE_EARTH;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.ResinColumn.Grade.*;
import static org.junit.jupiter.api.Assertions.*;

class ResinColumnTest {
    @Test
    void everyColumnKeepsItsEngravingIdCarrierMetalAndRegenerationYield() {
        var targets = ("lanthanum cerium praseodymium neodymium promethium samarium europium gadolinium terbium " +
                "dysprosium holmium erbium thulium ytterbium lutetium scandium yttrium").split(" ");
        assertEquals(targets.length, CATALOG.resins().size());
        var fluids = new HashSet<String>();
        for (int i = 0; i < targets.length; i++) {
            var target = targets[i];
            var column = CATALOG.resins().get(i);
            assertEquals("make_extraction_nano_resin_" + i, column.engravingPath());
            assertEquals("gtceu:" + target, column.metal().id());
            assertEquals("gregtech_chemistry:" + target + "_extraction_nano_resin", column.fresh().id());
            assertEquals("gregtech_chemistry:" + target + "_extracted_nano_resin", column.loaded().id());
            assertTrue(fluids.add(column.fresh().id()) && fluids.add(column.loaded().id()));
            assertEquals(List.of(column.metal().id(), "gregtech_chemistry:p507"),
                    column.engravingFeeds().keySet().stream().map(Species::id).toList());
            assertEquals(List.of(4000, 4000), List.copyOf(column.engravingFeeds().values()));
            assertEquals(new OperatingWindow.Cost(1200, 491520), ResinColumn.ENGRAVING);
            assertEquals("break_down_extracted_nano_resin_" + i, column.regenerationPath());
            var strip = CATALOG.find(ELECTROLYZER, column.regenerationPath());
            assertEquals(RARE_EARTH, strip.route().group());
            assertEquals(new OperatingWindow.Cost(100, 122880), strip.route().cost());
            assertEquals(Map.of(column.loaded(), 1000), strip.batch().inputs());
            assertEquals(Map.of(column.metal(), 1, column.fresh(), 1000, CHLORINE, 3000), strip.batch().outputs());
            assertEquals(List.of(strip), CATALOG.candidates(column.loaded().id(), Species.Form.LIQUID));
            assertTrue(strip.batch().rolls().isEmpty());
            assertThrows(IllegalStateException.class, strip::equation);
            for (var grade : ResinColumn.Grade.values()) {
                var code = switch (grade) {
                    case CONCENTRATED -> "a";
                    case ENRICHED -> "b";
                    case DILUTED -> "c";
                };
                var path = "extraction_nano_resin_" + code + "_" + i;
                assertEquals(path, column.capturePath(grade));
                var load = CATALOG.find(LARGE_REACTOR, path);
                assertEquals(RARE_EARTH, load.route().group());
                assertEquals(Map.of(column.fresh(), 1000, grade.solution(), 1000), load.batch().inputs());
                assertEquals(1000, load.batch().outputs().get(column.loaded()));
                assertEquals(491520, load.route().cost().euPerTick());
                assertTrue(load.batch().rolls().isEmpty());
            }
        }
    }

    @Test
    void allThreeStagesMayChooseTargetsIndependentlyAndStopAfterDilution() {
        var columns = CATALOG.resins();
        int choices = 0;
        for (var first : columns) {
            var a = CATALOG.find(LARGE_REACTOR, first.capturePath(CONCENTRATED));
            assertEquals(20, a.route().cost().ticks());
            assertEquals(Map.of(first.loaded(), 1000, ENRICHED.solution(), 1000), a.batch().outputs());
            for (var second : columns) {
                var b = CATALOG.find(LARGE_REACTOR, second.capturePath(ENRICHED));
                assertEquals(80, b.route().cost().ticks());
                assertEquals(a.batch().outputs().get(ENRICHED.solution()), b.batch().inputs().get(ENRICHED.solution()));
                assertEquals(Map.of(second.loaded(), 1000, DILUTED.solution(), 1000), b.batch().outputs());
                for (var last : columns) {
                    var c = CATALOG.find(LARGE_REACTOR, last.capturePath(DILUTED));
                    assertEquals(320, c.route().cost().ticks());
                    assertEquals(b.batch().outputs().get(DILUTED.solution()), c.batch().inputs().get(DILUTED.solution()));
                    assertEquals(Map.of(last.loaded(), 1000), c.batch().outputs());
                    choices++;
                }
            }
        }
        assertEquals(4913, choices);
    }
}
