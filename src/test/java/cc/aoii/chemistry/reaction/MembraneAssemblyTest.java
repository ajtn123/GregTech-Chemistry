// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ASSEMBLER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MEMBRANE_ASSEMBLY;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class MembraneAssemblyTest {
    @Test
    void everyGradeHasOneConsumedCatalystAndOneMatchingMembrane() {
        var shared = Reactions.standalone().group(MEMBRANE_ASSEMBLY).stream()
                .filter(p -> p.reaction().startsWith("membrane/assembly/")).toList();
        var pack = PackFixture.CATALOG.group(MEMBRANE_ASSEMBLY).stream()
                .filter(p -> p.reaction().startsWith("membrane/assembly/")).toList();
        assertEquals(8, shared.size());
        assertEquals(20, pack.size());
        assertTrue(pack.containsAll(shared));
        for (var plan : pack) {
            assertEquals(ASSEMBLER, plan.route().equipment());
            assertEquals(new OperatingWindow.Cost(600, 8168), plan.route().cost());
            assertTrue(plan.catalysts().isEmpty());
            var output = plan.batch().outputs().keySet().iterator().next();
            assertEquals(ION_MEMBRANE, output.form());
            assertEquals(Map.of(output, 1), plan.batch().outputs());
            assertEquals(output.path() + "_ion_membrane", plan.route().path());
            var feed = plan.batch().inputs();
            var cast = output.path().equals("polyimide");
            assertEquals(cast ? List.of(CATALYST, ITEM, LIQUID) : List.of(FOIL, CATALYST, ITEM, LIQUID),
                    feed.keySet().stream().map(Species::form).toList());
            assertEquals(cast ? List.of(1, 1, 576) : List.of(16, 1, 1, 144), List.copyOf(feed.values()));
            if (!cast) assertEquals(output.id(), feed.keySet().iterator().next().id());
            if (shared.contains(plan)) assertTrue(feed.containsKey(Species.item("minecraft:sponge")));
        }
    }
}
