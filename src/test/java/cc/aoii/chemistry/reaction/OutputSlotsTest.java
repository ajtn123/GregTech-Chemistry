// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static org.junit.jupiter.api.Assertions.*;

class OutputSlotsTest {
    private static final Equation CHARGE = new Equation(
            amounts(SODIUM.amount(56), HYDROGEN.amount(2000), OXYGEN.amount(1000), CHLORINE.amount(56000)),
            amounts(SALT.amount(112), WATER.amount(1000)));

    @Test
    void slotsPreserveTheSolidTotalAndFluidOrder() {
        var route = run(LARGE_REACTOR, "split", 100, 120).stackOutputs(64).circuit(1).inCleanroom();
        var plan = new ReactionCatalog.Plan("split", RULE, CHARGE, route);
        assertEquals(List.of(SALT.amount(64), SALT.amount(48), WATER.amount(1000)), plan.outlets());
        assertEquals(112, plan.batch().outputs().get(SALT));
        assertEquals(64, route.times(2).outputStackLimit());
        var single = new ReactionCatalog.Plan("single", RULE, CHARGE, run(LARGE_REACTOR, "single", 100, 120));
        assertEquals(List.of(SALT.amount(112), WATER.amount(1000)), single.outlets());
    }

    @Test
    void everyStackUsesOneMachineSlot() {
        var route = run(LARGE_REACTOR, "overflow", 100, 120);
        assertThrows(IllegalArgumentException.class, () -> route.stackOutputs(0));
        assertThrows(IllegalArgumentException.class,
                () -> new ReactionCatalog.Plan("overflow", RULE, CHARGE, route.stackOutputs(32)));
        assertThrows(IllegalArgumentException.class, () -> run(DISTILLATION, "tower", 100, 120).stackOutputs(32));
    }
}
