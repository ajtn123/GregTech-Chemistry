// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.DISSOLUTION_TREATMENT;
import static cc.aoii.chemistry.reaction.RareEarthReactions.solution;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class LeachingTest {
    @Test
    void everyLeachingProgramMetersExactlyTwoFluidsAndAtMostTwoSolidInputs() {
        assertEquals(9, CATALOG.routes(DISSOLUTION).size());
        assertEquals(7, Reactions.standalone().routes(DISSOLUTION).size());
        for (var plan : CATALOG.routes(DISSOLUTION)) {
            var inputs = plan.batch().inputs();
            assertEquals(2, inputs.keySet().stream().filter(s -> !s.form().solid()).count());
            assertTrue(inputs.size() <= 4);
            assertTrue(plan.route().coil().kelvin() == 0 && !plan.batch().outputs().isEmpty());
        }
        for (var plan : CATALOG.routes(DIGESTION)) assertTrue(plan.route().coil().kelvin() > 0);
        var batch = CATALOG.find(DISSOLUTION, "rhenium_sulfuric_solution").batch();
        var gas = Species.stream("gregtech_chemistry:molybdenum_flue", GAS);
        assertEquals(Map.of(gas, 30000, WATER, 2500), batch.inputs());
        assertEquals(Map.of(solution("rhenium_sulfuric_solution"), 30000), batch.outputs());
        assertThrows(IllegalArgumentException.class, () -> new ReactionCatalog.Builder().recover("overflow",
                Recovery.of("excess fluid", Map.of(gas, 30000, WATER, 2500, STEAM, 1), batch.outputs()),
                DISSOLUTION_TREATMENT.run(DISSOLUTION, "test", 1, 1)));
    }

    @Test
    void dissolutionFeedsTheDownstreamCentrifugesWithoutInventingAnotherReagent() {
        var nitrate = CATALOG.find(DISSOLUTION, "actinium_radium_hydroxide_solution").batch();
        var centrifuge = CATALOG.find(CENTRIFUGE, "actinium_radium_nitrate_solution").batch();
        var salt = solution("actinium_radium_nitrate_solution");
        assertEquals(10 * centrifuge.inputs().get(salt), nitrate.outputs().get(salt));
        var soot = CATALOG.find(DISSOLUTION, "bedrock_soot_solution").batch();
        var product = soot.outputs().keySet().iterator().next();
        assertEquals(5 * CATALOG.find(CENTRIFUGE, "clean_bedrock_solution").batch().inputs().get(product),
                soot.outputs().get(product));
        assertNull(Reactions.standalone().find(DISSOLUTION, "bedrock_soot_solution"));
        assertNull(Reactions.standalone().find(DISSOLUTION, "cosmic_dust_dispersant"));
        var cosmic = CATALOG.find(DISSOLUTION, "cosmic_dust_dispersant");
        assertEquals(45000, cosmic.route().cost().ticks());
        assertEquals(12280, cosmic.route().cost().euPerTick());
        assertEquals(576, cosmic.batch().inputs().get(Species.of(PackFixture.id(PackReagent.AMPROSIUM), LIQUID, 144, "Ap")));
    }
}
