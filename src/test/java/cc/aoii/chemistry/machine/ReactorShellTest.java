// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.OperatingWindow.Limit;
import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import cc.aoii.chemistry.reaction.Reactions;
import org.junit.jupiter.api.Test;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static org.junit.jupiter.api.Assertions.*;

class ReactorShellTest {
    private static final ReactorShell STEEL = new ReactorShell(10, true, 1800);
    private static final ReactorShell PTFE = new ReactorShell(0, false, 1800);

    @Test void lastWallAndCenterPipeAreBothRequired() {
        for (var shell : new ReactorShell[]{STEEL, new ReactorShell(1, false, 1800),
                new ReactorShell(0, true, 1800)}) {
            assertFalse(shell.lined());
            assertTrue(shell.accepts(true));
            assertFalse(shell.accepts(false));
            assertEquals(1400, shell.rating().maxKelvin());
            assertEquals(300, shell.rating().maxKpa());
            assertFalse(shell.holds(true, 0, 0));
            assertFalse(shell.holds(true, 350, 300));
            assertTrue(shell.holds(false, 1400, 300));
            assertFalse(shell.holds(false, 1401, 300));
            assertFalse(shell.holds(false, 1400, 301));
        }
        assertTrue(PTFE.lined());
        assertTrue(PTFE.accepts(false));
        assertTrue(PTFE.holds(true, 1600, 600));
        assertTrue(PTFE.holds(false, 1050, 100));
        assertFalse(new ReactorShell(0, false, 1200).holds(true, 1400, 300));
    }

    @Test void steelAdmitsOnlyExplicitOrdinaryRoutesWhoseAutomaticSettingsFit() {
        int ordinary = 0;
        int controlled = 0;
        for (var plan : Reactions.CATALOG.plans()) {
            var route = plan.route();
            if (!route.conditions().steel()) continue;
            ordinary++;
            assertEquals(REACTOR, route.equipment());
            assertTrue(route.cost().euPerTick() <= 128);
            assertTrue(route.conditions().contactKelvin() <= STEEL.rating().maxKelvin());
            var range = route.conditions().chamber();
            if (range == null) continue;
            controlled++;
            var point = range.fastest(STEEL.rating());
            assertEquals(Limit.NONE, range.limit(STEEL.rating(), point), route.path());
            assertTrue(PTFE.holds(false, point.kelvin(), point.kpa()));
        }
        assertEquals(59, ordinary);
        assertEquals(16, controlled);
        assertThrows(IllegalArgumentException.class, () -> Route.run(LARGE_REACTOR, "bulk", 20, 7).inSteel());
        assertThrows(IllegalArgumentException.class, () -> Route.run(REACTOR, "hot", 20, 129).inSteel());
        assertThrows(IllegalArgumentException.class, () -> Route.run(MIXER, "mix", 20, 30).inSteel());
        assertFalse(Reactions.CATALOG.find(LARGE_REACTOR, "ptfe_from_tetrachloride_air").route().conditions().steel());
        assertFalse(Reactions.CATALOG.find(REACTOR, "hydrochloric_acid").route().conditions().steel());
    }

    @Test void autoChoosesAReachablePointWithoutMovingTheRecipeWindow() {
        var forward = ChamberProgram.find("carbonate/calcite", "forward");
        var reverse = ChamberProgram.find("carbonate/calcite", "reverse");
        assertEquals(new Point(1400, 100), forward.select(STEEL.rating(), 0, 0));
        assertEquals(new Point(1600, 100), forward.select(PTFE.rating(), 0, 0));
        assertEquals(new Point(650, 300), reverse.select(STEEL.rating(), 0, 0));
        assertEquals(new Point(650, 600), reverse.select(PTFE.rating(), 0, 0));
        var target = new Point(650, 600);
        assertEquals(Limit.INCOMPATIBLE, reverse.window().limit(STEEL.rating(), target));
        assertEquals(Limit.NONE, reverse.window().limit(PTFE.rating(), target));
    }

    @Test void powerCannotFundAFractionOfAChargeOrAFifthParallel() {
        assertEquals(0, ReactorShell.steelCapacity(8, 30));
        assertEquals(1, ReactorShell.steelCapacity(32, 30));
        assertEquals(3, ReactorShell.steelCapacity(119, 30));
        assertEquals(4, ReactorShell.steelCapacity(128, 30));
        assertEquals(1, ReactorShell.steelCapacity(128, 120));
        assertEquals(4, ReactorShell.steelCapacity(Long.MAX_VALUE, 7));
        assertEquals(0, ReactorShell.steelCapacity(512, 0));
    }
}
