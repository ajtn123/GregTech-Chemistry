// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.OperatingWindow.Cost;
import cc.aoii.chemistry.reaction.OperatingWindow.Limit;
import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import cc.aoii.chemistry.reaction.ReactionCatalog.Direction;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import cc.aoii.chemistry.reaction.Reactions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ChamberProgramTest {
    @Test void ordinaryReactorLookupNeverAssignsControlsToAFixedRecipe() {
        int ordinary = 0;
        int large = 0;
        for (var plan : Reactions.CATALOG.plans()) {
            var route = plan.route();
            if (route.equipment() != Equipment.REACTOR && route.equipment() != Equipment.LARGE_REACTOR) continue;
            var program = ChamberProgram.find(plan.reaction(), route.direction().name().toLowerCase(Locale.ROOT));
            if (route.conditions().chamber() == null) {
                assertNull(program, route.path());
                continue;
            }
            assertNotNull(program, route.path());
            if (route.equipment() == Equipment.REACTOR) ordinary++;
            large++; // Includes GT8's automatic copies.
            var rating = ChamberProgram.rating(ChamberProgram.MAX_KELVIN);
            var slow = program.select(rating, program.window().favorHeat() ? program.window().minKelvin()
                            : program.window().maxKelvin(),
                    program.window().favorPressure() ? program.window().minKpa() : program.window().maxKpa());
            var cost = route.cost();
            assertEquals(new Cost((cost.ticks() * 3 + 1) / 2, (cost.euPerTick() + 1) / 2),
                    program.preview(rating, slow.kelvin(), slow.kpa(), cost.euPerTick(), cost).cost());
        }
        assertEquals(37, ordinary);
        assertEquals(47, large);
    }

    @Test void automaticSetupQuotesTheNominalBatchForEveryAdjustableDirection() {
        var rating = ChamberProgram.rating(ChamberProgram.MAX_KELVIN);
        for (var plan : Reactions.CATALOG.plans()) {
            var route = plan.route();
            var window = route.conditions().chamber();
            if (window == null) continue;
            var program = ChamberProgram.find(plan.reaction(), route.direction().name().toLowerCase(Locale.ROOT));
            assertNotNull(program, route.path());
            assertEquals(route.direction(), program.direction(), route.path());
            assertEquals(window, program.window(), route.path());
            var quote = program.preview(rating, 0, 0, route.cost().euPerTick(), route.cost());
            assertEquals(window.fastest(rating), quote.point(), route.path());
            assertEquals(Limit.NONE, quote.limit(), route.path());
            assertEquals(route.cost(), quote.cost(), route.path());
            var weak = program.preview(rating, window.minKelvin(), window.minKpa(),
                    route.cost().euPerTick() - 1, route.cost());
            assertEquals(Limit.VOLTAGE, weak.limit(), route.path());
            assertNull(weak.cost(), route.path());
        }
    }

    @Test void aNewTargetCanBeInvalidWithoutChangingThePreviousOrder() {
        var cold = ChamberProgram.find("nitrogen/dimerization", "forward");
        var hot = ChamberProgram.find("nitrogen/dimerization", "reverse");
        assertEquals(Direction.FORWARD, cold.direction());
        assertEquals(Direction.REVERSE, hot.direction());
        var rating = ChamberProgram.rating(1350);
        var nominal = new Cost(640, 30);
        var admitted = cold.preview(rating, 340, 250, 32, nominal);
        var invalid = cold.preview(rating, 510, 0, 32, nominal);
        assertEquals(Limit.HOT, invalid.limit());
        assertNull(invalid.cost());
        assertEquals(new Point(510, 600), invalid.point());
        assertEquals(new Cost(960, 15), admitted.cost());
        assertEquals(new Point(340, 250), admitted.point());
        assertEquals(new Point(293, 500), cold.preview(rating, 0, 500, 32, nominal).point());
        assertEquals(new Point(510, 100), hot.preview(rating, 0, 0, 32, new Cost(120, 30)).point());
    }

    @Test void coilLimitedSetupCannotAdvertiseAnUnreachableRate() {
        var kiln = ChamberProgram.find("carbonate/magnesite", "forward");
        var nominal = new Cost(200, 120);
        var available = kiln.preview(ChamberProgram.rating(1400), 0, 0, 120, nominal);
        assertEquals(new Point(1400, 100), available.point());
        assertTrue(available.cost().ticks() > nominal.ticks());
        var blocked = kiln.preview(ChamberProgram.rating(1100), 0, 0, 120, nominal);
        assertEquals(Limit.INCOMPATIBLE, blocked.limit());
        assertNull(blocked.cost());
    }

    @Test void onlyAdmittedDirectionsInheritTheirRetortWindows() {
        var forward = ChamberProgram.find("carbonate/calcite", "forward");
        var reverse = ChamberProgram.find("carbonate/calcite", "reverse");
        var vessel = ChamberProgram.rating(1800);
        assertEquals(Reactions.CATALOG.find(Equipment.RETORT, "quicklime_from_calcite").route().window(),
                forward.window());
        assertEquals(new Point(1600, 100), forward.select(vessel, 0, 0));
        assertEquals(new Point(650, 600), reverse.select(vessel, 0, 0));
        assertEquals(Limit.COLD, forward.window().limit(vessel, reverse.select(vessel, 0, 0)));
        assertEquals(Limit.HOT, reverse.window().limit(vessel, forward.select(vessel, 0, 0)));
        assertNull(ChamberProgram.find("solvay/soda_ash", "forward"));
        assertNull(ChamberProgram.find("solvay/bicarbonate", "reverse"));
        assertNull(ChamberProgram.find("", ""));
    }

    @Test void solvayChambersRunAtIndependentFixedOrAutomaticPoints() {
        var a = ChamberProgram.find("solvay/bicarbonate", "forward");
        var b = ChamberProgram.find("solvay/ammonia_recovery", "forward");
        var rating = ChamberProgram.rating(1350);
        var cost = new Cost(400, 120);
        assertEquals(cost, a.window().cost(rating, a.select(rating, 0, 0), cost));
        assertEquals(Limit.NONE, a.window().limit(rating, a.select(rating, 320, 400)));
        assertEquals(Limit.NONE, b.window().limit(rating, b.select(rating, 420, 100)));
        assertEquals(Limit.LOW_PRESSURE, a.window().limit(rating, a.select(rating, 320, 100)));
        assertEquals(Limit.HIGH_PRESSURE, b.window().limit(rating, b.select(rating, 420, 400)));
        assertEquals(new Cost(600, 60), a.window().cost(rating, a.select(rating, 293, 200), cost));
    }

    @Test void hydrogenTreatmentsUseTheSharedScrubberRangeButDirectSulfurRecoveryDoesNot() {
        var rating = ChamberProgram.rating(1350);
        var c = ChamberProgram.find("sulfur/hydrogen/naphtha", "forward");
        assertEquals(Limit.NONE, c.window().limit(rating, c.select(rating, 620, 600)));
        assertEquals(Limit.LOW_PRESSURE, c.window().limit(rating, c.select(rating, 620, 200)));
        assertEquals(c, ChamberProgram.find("sulfur/hydrogen/gas", "forward"));
        assertNull(ChamberProgram.find("sulfur/direct/naphtha", "forward"));
    }

    @Test void commercialResinBatchesUseTheirOwnChamberLimitsAndKeepSpecialistRoutesOut() {
        var vessel = ChamberProgram.rating(1350);
        var pe = ChamberProgram.find("addition/polyethylene/heated_oxygen", "forward");
        var pvc = ChamberProgram.find("addition/polyvinyl_chloride/heated_oxygen", "forward");
        var bulk = ChamberProgram.find("addition/polyethylene/bulk_oxygen", "forward");
        assertEquals(Limit.NONE, pe.window().limit(vessel, pe.select(vessel, 600, 300)));
        assertEquals(Limit.COLD, pe.window().limit(vessel, pe.select(vessel, 599, 300)));
        assertEquals(Limit.COLD, pvc.window().limit(vessel, pvc.select(vessel, 600, 300)));
        assertEquals(Limit.NONE, pvc.window().limit(vessel, pvc.select(vessel, 700, 300)));
        assertEquals(Limit.LOW_PRESSURE, bulk.window().limit(vessel, bulk.select(vessel, 700, 299)));
        assertEquals(new Point(850, 600), bulk.select(vessel, 0, 0));
        assertNull(ChamberProgram.find("addition/polyethylene/oxygen", "forward"));
        assertNull(ChamberProgram.find("addition/polystyrene/air", "forward"));
        assertNull(ChamberProgram.find("addition/polyethylene/heated_air", "reverse"));
    }

    @Test void coolPressurizedDimerizationAndHotDissociationRemainIndependent() {
        var cold = ChamberProgram.find("nitrogen/dimerization", "forward");
        var hot = ChamberProgram.find("nitrogen/dimerization", "reverse");
        var vessel = ChamberProgram.rating(1350);
        var condensed = cold.select(vessel, 0, 0);
        var split = hot.select(vessel, 0, 0);
        assertEquals(new Point(293, 600), condensed);
        assertEquals(new Point(510, 100), split);
        var rated = new Cost(640, 30);
        assertEquals(rated, cold.window().cost(vessel, condensed, rated));
        assertEquals(new Cost(960, 15), cold.window().cost(vessel, new Point(340, 250), rated));
        assertEquals(Limit.HOT, cold.window().limit(vessel, split));
        assertEquals(Limit.COLD, hot.window().limit(vessel, condensed));
        assertEquals(Limit.NONE, cold.window().limit(vessel, condensed));
        assertEquals(Limit.NONE, hot.window().limit(vessel, split));
    }

    @Test void onlyLowPressureGasProducingDirectionsCanUseThePlantPump() {
        var routes = new HashSet<String>();
        var plant = ChamberProgram.plantRating(1600);
        var ordinary = ChamberProgram.rating(1600);
        for (var plan : Reactions.CATALOG.plans()) {
            var route = plan.route();
            if (route.conditions().chamber() == null) continue;
            var program = ChamberProgram.find(plan.reaction(), route.direction().name().toLowerCase(Locale.ROOT));
            var nominal = route.cost();
            var automatic = program.preview(plant, 0, 0, nominal.euPerTick(), nominal);
            assertEquals(nominal, automatic.cost(), route.path());
            assertTrue(automatic.point().kpa() >= 100);
            assertNull(program.preview(ordinary, 0, 80, nominal.euPerTick(), nominal).cost());
            var quote = program.preview(plant, 0, 80, nominal.euPerTick(), nominal);
            if (!program.vacuumAssist()) {
                assertEquals(Limit.LOW_PRESSURE, quote.limit(), route.path());
                continue;
            }
            routes.add(route.path());
            assertEquals(80, quote.point().kpa());
            assertEquals(new Cost(Math.ceilDiv(nominal.ticks() * 95, 100), nominal.euPerTick()), quote.cost());
            assertEquals(Limit.VOLTAGE, program.preview(plant, 0, 20, nominal.euPerTick() - 1, nominal).limit());
        }
        assertEquals(Set.of("quicklime_from_calcite", "magnesia_from_magnesite", "calcium_chloride_from_quicklime",
                "steam_reforming", "nitrogen_dioxide_from_tetroxide"), routes);
    }

    @Test void vacuumKeepsHeatAndVoltageChecksAndRoundsUpAtIntermediatePressures() {
        var kiln = ChamberProgram.find("carbonate/calcite", "forward");
        var plant = ChamberProgram.plantRating(1600);
        var nominal = new Cost(200, 30);
        assertEquals(Limit.COLD, kiln.preview(plant, 1000, 80, 30, nominal).limit());
        assertEquals(Limit.INCOMPATIBLE, kiln.preview(plant, 0, 19, 30, nominal).limit());
        assertEquals(new Cost(200, 30), kiln.preview(plant, 0, 99, 30, nominal).cost());
        assertEquals(new Cost(161, 30), kiln.preview(plant, 0, 21, 30, nominal).cost());
        assertEquals(new Cost(160, 30), kiln.preview(plant, 0, 20, 30, nominal).cost());
        var cool = kiln.preview(plant, 1050, 100, 30, nominal).cost();
        assertEquals(new Cost(Math.ceilDiv(4 * cool.ticks(), 5), cool.euPerTick()),
                kiln.preview(plant, 1050, 20, 30, nominal).cost());
        assertEquals(0, ChamberProgram.plantPressureTarget(0));
        assertEquals(20, ChamberProgram.plantPressureTarget(1));
        assertEquals(80, ChamberProgram.plantPressureTarget(80));
        assertEquals(600, ChamberProgram.plantPressureTarget(Integer.MAX_VALUE));
    }

    @Test void automaticHeatTracksInstalledCoilsButManualSettingsCannotExceedThem() {
        var a = ChamberProgram.find("carbonate/magnesite", "forward");
        var cool = ChamberProgram.rating(1100);
        assertEquals(Limit.INCOMPATIBLE, a.window().limit(cool, a.select(cool, 0, 0)));
        var warm = ChamberProgram.rating(1400);
        assertEquals(new Point(1400, 110), a.select(warm, 0, 110));
        assertEquals(Limit.INCOMPATIBLE, a.window().limit(warm, a.select(warm, 1600, 0)));
        assertEquals(0, ChamberProgram.temperatureTarget(-1));
        assertEquals(293, ChamberProgram.temperatureTarget(1));
        assertEquals(1600, ChamberProgram.temperatureTarget(Integer.MAX_VALUE));
        assertEquals(0, ChamberProgram.pressureTarget(0));
        assertEquals(100, ChamberProgram.pressureTarget(5));
        assertEquals(600, ChamberProgram.pressureTarget(Integer.MAX_VALUE));
    }
}
