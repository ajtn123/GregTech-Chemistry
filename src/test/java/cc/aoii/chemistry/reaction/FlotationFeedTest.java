// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static cc.aoii.chemistry.reaction.FlotationFeed.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class FlotationFeedTest {
    @Test void exactlyOnePreparedFeedAndOneMatchingDryerPerGrade() {
        var line = CATALOG.plans().stream().filter(p -> p.route().equipment() == FLOTATION_CELL).toList();
        assertEquals(13, line.size());
        var dryers = CATALOG.plans().stream().filter(p -> p.route().equipment() == VACUUM_DRYER).toList();
        for (var plan : line) {
            String path = plan.route().path();
            assertNull(Reactions.standalone().find(FLOTATION_CELL, path));
            var feed = plan.batch().inputs();
            assertEquals(3, feed.size());
            var substance = path.equals("metal_compound_particle_front")
                    ? Species.stream(PackFixture.id(PackReagent.METAL_COMPOUND_PARTICLES), DUST)
                    : Species.stream("gtceu:" + path.substring(0, path.length() - "_front".length()), MILLED);
            assertEquals(64, feed.get(substance));
            assertTrue(feed.get(TURPENTINE) > 0);
            assertNotEquals(feed.containsKey(SODIUM), feed.containsKey(POTASSIUM));
            var salt = feed.containsKey(SODIUM) ? SODIUM : POTASSIUM;
            assertEquals(path.equals("enriched_naquadah_front") ? 64 : 32, feed.get(salt));
            assertEquals(12, CATALOG.find(REACTOR, salt.path() + "_dust").batch().outputs().get(salt));
            var product = Species.stream("gregtech_chemistry:" + path, LIQUID);
            assertEquals(Map.of(product, 1000), plan.batch().outputs());
            assertEquals(1, dryers.stream().filter(d -> d.batch().inputs().equals(Map.of(product, 4000))).count());
        }
        var enriched = CATALOG.find(FLOTATION_CELL, "enriched_naquadah_front");
        assertEquals(280000, enriched.batch().inputs().get(TURPENTINE));
        assertEquals(491520, enriched.route().cost().euPerTick());
        assertEquals(2400, enriched.route().cost().ticks());
    }

    @Test void optionalTreatmentsReuseTheFeedAndCannotChangeTheOriginalRecipe() {
        var modified = Reactions.withPackMaterials(PackFixture::id, (builder, feed) ->
                feed.recover(builder, "_test", COLLECTOR.amount(500), GLYCOL.amount(2000), 1500));
        assertEquals(13, modified.plans().size() - CATALOG.plans().size());
        var original = CATALOG.find(FLOTATION_CELL, "pyrope_front");
        assertEquals(original, modified.find(FLOTATION_CELL, "pyrope_front"));
        assertNull(CATALOG.find(FLOTATION_CELL, "pyrope_front_test"));
        var extra = modified.find(FLOTATION_CELL, "pyrope_front_test");
        assertEquals(original.route().cost(), extra.route().cost());
        assertEquals(Map.of(Species.stream("gtceu:pyrope", MILLED), 64, COLLECTOR, 500, GLYCOL, 2000), extra.batch().inputs());
        assertEquals(Map.of(froth("pyrope"), 1500), extra.batch().outputs());
        assertThrows(IllegalArgumentException.class, () -> Reactions.withPackMaterials(PackFixture::id,
                (builder, feed) -> feed.recover(builder, "", SODIUM.amount(1), GLYCOL.amount(1), 10)));
        assertThrows(IllegalArgumentException.class, () -> Reactions.withPackMaterials(PackFixture::id,
                (builder, feed) -> feed.recover(builder, "_wrong", SODIUM.amount(1), POTASSIUM.amount(1), 10)));
    }
}
