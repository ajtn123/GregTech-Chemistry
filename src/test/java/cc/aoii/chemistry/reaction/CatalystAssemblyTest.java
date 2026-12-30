// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class CatalystAssemblyTest {
    @Test
    void oneBaseAndSixteenDustsPerGradeWithMassScaledTime() {
        var named = Reactions.standalone();
        var catalyst = Species.of("gtceu:silver", CATALYST, 1, "Ag");
        var installed = CatalystAssembly.load(named, Map.of("gtceu:silver", 107));
        var plan = installed.find(ASSEMBLER, "silver_catalyst");
        var base = Species.item("gregtech_chemistry:catalyst_base");
        assertEquals(Map.of(base, 1, named.grade("gtceu:silver", DUST), 16), plan.batch().inputs());
        assertEquals(Map.of(catalyst, 1), plan.batch().outputs());
        assertEquals(new OperatingWindow.Cost(428, 120), plan.route().cost());
        assertEquals(ReactionCatalog.Room.CLEAN, plan.route().conditions().room());
        assertEquals(Map.of(base, 1), installed.find(ASSEMBLER, "catalyst_base").batch().outputs());
        assertEquals(576, installed.find(ARC_FURNACE, "titaniumdioxide_nanotube").batch().inputs()
                .get(InorganicSpecies.OXYGEN));
        assertNull(named.find(ASSEMBLER, "silver_catalyst"));
        assertThrows(IllegalArgumentException.class, () -> CatalystAssembly.load(named, Map.of("test:x", 0)));
        assertThrows(ArithmeticException.class, () -> CatalystAssembly.load(named, Map.of("test:x", Integer.MAX_VALUE)));
    }
}
