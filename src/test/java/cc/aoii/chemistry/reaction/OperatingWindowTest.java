// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import org.junit.jupiter.api.Test;

import static cc.aoii.chemistry.reaction.InorganicReactions.CATALOG;
import static cc.aoii.chemistry.reaction.OperatingWindow.Limit.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.RETORT;
import static org.junit.jupiter.api.Assertions.*;

class OperatingWindowTest {
    private static final Rating RATING = new Rating(1600, 600);

    @Test
    void controlLimitsAreInclusiveAndIncompatibleSettingsDoNotReverseABatch() {
        var forward = CATALOG.find(RETORT, "magnesia_from_magnesite").route();
        var reverse = CATALOG.find(RETORT, "magnesite_from_magnesia").route();
        var hot = new Point(1255, 100);
        var cold = new Point(500, 300);
        assertEquals(NONE, forward.window().limit(RATING, hot));
        assertEquals(NONE, reverse.window().limit(RATING, cold));
        assertEquals(COLD, forward.window().limit(RATING, cold));
        assertEquals(HOT, reverse.window().limit(RATING, hot));
        assertEquals(HIGH_PRESSURE, forward.window().limit(RATING, new Point(1255, 201)));
        assertEquals(LOW_PRESSURE, reverse.window().limit(RATING, new Point(500, 199)));
        assertEquals(VESSEL, forward.window().limit(new Rating(1200, 300), hot));
        assertThrows(IllegalArgumentException.class, () -> forward.window().cost(RATING, cold, forward.cost()));
    }

    @Test
    void hotterSettingsTradePowerForSpeedAndPressureFavorsOppositeDirections() {
        var hot = CATALOG.find(RETORT, "quicklime_from_calcite").route();
        var cold = CATALOG.find(RETORT, "calcite_from_quicklime").route();
        var best = hot.window().cost(RATING, new Point(1600, 100), hot.cost());
        var slow = hot.window().cost(RATING, new Point(1050, 200), hot.cost());
        assertEquals(hot.cost(), best);
        assertTrue(best.ticks() < slow.ticks());
        assertTrue(best.euPerTick() > slow.euPerTick());
        assertTrue(hot.window().cost(RATING, new Point(1600, 200), hot.cost()).ticks() > best.ticks());
        assertEquals(cold.cost(), cold.window().cost(RATING, new Point(650, 600), cold.cost()));
        assertTrue(cold.window().cost(RATING, new Point(650, 200), cold.cost()).ticks() > cold.cost().ticks());
    }

    @Test
    void slowerSettingsCannotBypassTheNominalEquipmentTier() {
        var soda = CATALOG.find(RETORT, "soda_ash_from_bicarbonate").route();
        var slow = new Point(400, 200);
        assertEquals(60, soda.window().cost(RATING, slow, soda.cost()).euPerTick());
        assertEquals(VOLTAGE, soda.limit(64, RATING, slow));
        assertEquals(NONE, soda.limit(128, RATING, slow));
    }

    @Test
    void installedControlsAloneDeterminePerBatchPerformance() {
        var plan = CATALOG.find(RETORT, "quicklime_from_calcite");
        var route = plan.route();
        var point = new Point(1300, 100);
        var cost = route.window().cost(RATING, point, route.cost());
        for (int count : new int[] { 1, 16, 256 }) {
            var batch = plan.equation().times(count);
            assertEquals(count * 1000, batch.outputs().get(InorganicSpecies.CARBON_DIOXIDE));
            assertEquals(cost, route.window().cost(RATING, point, route.cost()));
        }
        assertThrows(IllegalArgumentException.class, () -> new OperatingWindow(800, 800, 100, 120, true));
    }
}
