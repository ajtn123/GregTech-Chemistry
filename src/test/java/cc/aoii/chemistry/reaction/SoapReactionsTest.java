// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.GLYCEROL;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static org.junit.jupiter.api.Assertions.*;

class SoapReactionsTest {
    private static final Species SOAP = Species.stream("gregtech_chemistry:soap", LIQUID);

    @Test
    void eitherOilRunsInTheOrdinaryReactor() {
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            for (var path : List.of("soap_1", "soap_2", "deglycerated_soap")) {
                var plan = catalog.find(REACTOR, path);
                assertEquals(CHEMICAL_REACTIONS.run(REACTOR, path, 160, 2000), plan.route());
                assertEquals(CATALOG.find(REACTOR, path), plan);
                assertNull(catalog.find(LARGE_REACTOR, path));
            }
        }
        Map.of("soap_1", "fish_oil", "soap_2", "seed_oil").forEach((path, oil) -> {
            var batch = CATALOG.find(REACTOR, path).batch();
            assertEquals(Map.of(SODIUM_HYDROXIDE, 3, STEAM, 2000, feed(oil, LIQUID), 100), batch.inputs());
            assertEquals(Map.of(SOAP, 1000), batch.outputs());
        });
    }

    @Test
    void fiveSplitsSupplyFourDehydrationsWithOneSaltDustConsumedOverall() {
        var split = CATALOG.find(REACTOR, "deglycerated_soap").batch();
        var residue = Species.stream("gregtech_chemistry:deglycerated_soap", LIQUID);
        assertEquals(Map.of(SALT, 1, SOAP, 1000), split.inputs());
        assertEquals(List.of(residue, GLYCEROL), List.copyOf(split.outputs().keySet()));
        assertEquals(1000, 5 * split.outputs().get(GLYCEROL));
        var dryer = CATALOG.find(DEHYDRATOR, "stearic_acid").batch();
        assertEquals(Map.of(residue, 1000), dryer.inputs());
        assertEquals(4 * dryer.inputs().get(residue), 5 * split.outputs().get(residue));
        assertEquals(3200, 4 * dryer.outputs().get(reagent("stearic_acid", "C18H36O2")));
        assertEquals(1, 5 * split.inputs().get(SALT) - 4 * dryer.outputs().get(SALT));
    }
}
