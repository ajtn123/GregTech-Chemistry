// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.OperatingWindow.Cost;
import cc.aoii.chemistry.reaction.OperatingWindow.Limit;
import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import cc.aoii.chemistry.reaction.Reactions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChamberProgramTest {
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
