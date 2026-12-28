// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import org.junit.jupiter.api.Test;

import java.util.List;

import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.OperatingWindow.Limit.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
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
        assertEquals(INCOMPATIBLE, forward.window().limit(new Rating(1200, 300), hot));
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
    void everyCompactProgramHasAnUnambiguousInletAndFitsItsMachine() {
        for (var plan : CATALOG.plans()) {
            var route = plan.route();
            var machine = route.equipment();
            if (!machine.compact()) continue;
            assertEquals(ReactionCatalog.Group.BASE, route.group());
            var inputs = plan.equation().inputs();
            var outputs = plan.equation().outputs();
            assertTrue(inputs.keySet().stream().filter(s -> s.form().solid()).count()
                    <= (machine == RETORT ? 1 : 0));
            assertTrue(inputs.keySet().stream().filter(s -> !s.form().solid()).count() <= 1);
            assertTrue(outputs.keySet().stream().filter(s -> s.form().solid()).count()
                    <= (machine == COMPACT_GAS_COMPRESSOR ? 0 : 1));
            assertTrue(outputs.keySet().stream().filter(s -> !s.form().solid()).count()
                    <= (machine.controlled() ? 2 : 1));
            var form = switch (machine) {
                case FILTER_PRESS -> Species.Form.LIQUID;
                case COMPACT_GAS_COMPRESSOR -> Species.Form.GAS;
                default -> machine.controls().inlet();
            };
            var inlet = inputs.keySet().stream().filter(s -> s.form() == form).findFirst().orElseThrow();
            assertEquals(List.of(plan), CATALOG.candidates(inlet.id(), form).stream()
                    .filter(p -> p.route().equipment() == machine).toList());
            int tier = route.cost().euPerTick() <= 32 ? 0 : route.cost().euPerTick() <= 128 ? 1 : 2;
            int capacity = 8000 + 4000 * tier;
            for (var side : List.of(inputs, outputs)) {
                side.forEach((s, amount) -> assertTrue(amount <= (s.form().solid() ? 64 : capacity)));
            }
            if (!machine.controlled()) {
                assertTrue(route.cost().euPerTick() <= (machine == FILTER_PRESS ? 128 : 512));
                continue;
            }
            var limits = machine.controls().tiers().get(tier);
            var w = route.window();
            var point = new Point(w.minKelvin(), Math.max(w.minKpa(), limits.minKpa()));
            assertEquals(NONE, route.limit(32L << (2 * tier), limits, point), route.path());
            assertTrue(w.cost(limits, point, route.cost()).euPerTick() <= route.cost().euPerTick());
        }
    }

    @Test
    void recommendedPointsRespectTiersAndAreAsFastAsEveryReachableCorner() {
        for (var machine : List.of(RETORT, EVAPORATOR)) {
            for (var plan : CATALOG.routes(machine)) {
                var route = plan.route();
                var window = route.window();
                long voltage = 32;
                int viable = 0;
                for (var rating : machine.controls().tiers()) {
                    var point = window.fastest(rating);
                    var limit = route.limit(voltage, rating, point);
                    voltage *= 4;
                    if (limit != NONE) {
                        assertTrue(limit == VOLTAGE || limit == INCOMPATIBLE);
                        continue;
                    }
                    viable++;
                    var recommended = window.cost(rating, point, route.cost());
                    for (int k : List.of(window.minKelvin(), Math.min(rating.maxKelvin(), window.maxKelvin()))) {
                        for (int p : List.of(Math.max(rating.minKpa(), window.minKpa()),
                                Math.min(rating.maxKpa(), window.maxKpa()))) {
                            var corner = window.cost(rating, new Point(k, p), route.cost());
                            assertTrue(recommended.ticks() <= corner.ticks(), route.path());
                        }
                    }
                }
                assertTrue(viable > 0, route.path());
            }
        }
    }

    @Test
    void reducedPressureSpeedsEvaporationButDoesNotUnlockHotterRoutes() {
        var controls = EVAPORATOR.controls();
        var lv = controls.tiers().getFirst();
        var salt = CATALOG.find(EVAPORATOR, "salt_crystals").route();
        assertEquals(NONE, salt.limit(32, lv, new Point(controls.defaultKelvin(), 100)));
        assertEquals(INCOMPATIBLE, salt.limit(32, lv, new Point(390, 59)));
        var fastest = salt.window().cost(lv, new Point(450, 60), salt.cost());
        var slow = salt.window().cost(lv, new Point(450, 140), salt.cost());
        assertEquals(salt.cost(), fastest);
        assertTrue(slow.ticks() > fastest.ticks() && slow.euPerTick() < fastest.euPerTick());
        var boron = CATALOG.find(EVAPORATOR, "boron_trioxide").route();
        var mv = controls.tiers().get(1);
        var minimum = new Point(570, 100);
        assertEquals(VOLTAGE, boron.limit(128, mv, minimum));
        assertEquals(HIGH_PRESSURE, boron.limit(512, controls.tiers().getLast(), new Point(570, 101)));
        assertEquals(NONE, boron.limit(512, controls.tiers().getLast(), minimum));
        assertThrows(IllegalArgumentException.class, () -> new Rating(620, 0, 160));
        assertThrows(IllegalArgumentException.class, () -> new Rating(620, 110, 160));
        assertThrows(IllegalArgumentException.class, () -> ReactionCatalog.Route.run(DEHYDRATOR, "dry", 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> ReactionCatalog.Group.BRINE.run(FILTER_PRESS, "press", 1, 1));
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
