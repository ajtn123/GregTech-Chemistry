// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static cc.aoii.chemistry.reaction.GrowthMediumReactions.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.DISTILLED_WATER;
import static cc.aoii.chemistry.reaction.InorganicSpecies.WATER;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.BREWER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.DISTILLERY;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class BreweryReactionsTest {
    private static final Species CHAFF = Species.item("gtceu:bio_chaff");
    private static final Species BIOMASS = feed("biomass", LIQUID);

    @Test
    void eachPlantKeepsItsOwnItemAndTheChaffChargeStaysSeparate() {
        var plants = Set.of("potato", "carrot", "cactus", "sugar_cane", "brown_mushroom", "red_mushroom",
                "beetroot", "kelp", "sea_pickle", "sweet_berries", "crimson_fungus", "warped_fungus",
                "glow_berries", "pitcher_pod", "torchflower_seeds");
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            assertEquals(29, catalog.routes(BREWER).size());
            for (String name : plants) {
                var path = "biomass_from_" + name;
                var plan = catalog.find(BREWER, path);
                assertEquals(run(BREWER, path, 160, 3), plan.route());
                assertEquals(Map.of(Species.item("minecraft:" + name), 1, WATER, 20), plan.batch().inputs());
                assertEquals(Map.of(BIOMASS, 20), plan.batch().outputs());
            }
            var chaff = catalog.find(BREWER, "biomass_from_bio_chaff");
            assertEquals(run(BREWER, "biomass_from_bio_chaff", 128, 4), chaff.route());
            assertEquals(Map.of(CHAFF, 1, WATER, 750), chaff.batch().inputs());
            assertEquals(Map.of(BIOMASS, 750), chaff.batch().outputs());
            assertNull(catalog.find(BREWER, "biomass_from_sapling"));
        }
    }

    @Test
    void lubricantUsesOneDustPerBucketWithNoFreeCatalyst() {
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            for (String stock : List.of("oil", "creosote", "seed_oil")) {
                for (String powder : List.of("talc", "soapstone", "redstone")) {
                    String path = "lubricant_from_" + stock + "_and_" + powder;
                    var plan = catalog.find(BREWER, path);
                    assertEquals(run(BREWER, path, 128, 4), plan.route());
                    assertEquals(Map.of(feed(stock, LIQUID), 1000, feed(powder, DUST), 1), plan.batch().inputs());
                    assertEquals(Map.of(feed("lubricant", LIQUID), 1000), plan.batch().outputs());
                }
            }
        }
    }

    @Test
    void allSterileVariantsKeepThePowderFormAndVolumeOfEachCut() {
        var grades = Map.of("u238", new Species("gtceu:uranium_238", DUST, 1, Map.of("U-238", 1), 0),
                "u235", new Species("gtceu:uranium_235", TINY_DUST, 9, Map.of("U-235", 1), 0),
                "naquadria", new Species("gtceu:naquadria", TINY_DUST, 9, Map.of("Nq-2", 1), 0));
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            var bacteria = catalog.find(BREWER, "bacteria");
            assertEquals(run(BREWER, "bacteria", 300, 480).inRoom(STERILE), bacteria.route());
            assertEquals(Map.of(CHAFF, 4, DISTILLED_WATER, 1000), bacteria.batch().inputs());
            assertEquals(Map.of(BACTERIA, 1000), bacteria.batch().outputs());
            var charge = catalog.find(DISTILLERY, "mutagen").batch().inputs().get(ENRICHED);
            grades.forEach((grade, powder) -> {
                var path = "enriched_bacterial_sludge_from_" + grade;
                var plan = catalog.find(BREWER, path);
                assertEquals(run(BREWER, path, 128, 4).inRoom(STERILE), plan.route());
                assertEquals(Map.of(powder, 1, SLUDGE, 1000), plan.batch().inputs());
                assertEquals(Map.of(ENRICHED, charge * (grade.equals("naquadria") ? 2 : 1)), plan.batch().outputs());
            });
        }
    }

    @Test
    void brewerHasOneItemInputOneTankPerSideAndNoItemOutput() {
        var route = run(BREWER, "too_many", 128, 4);
        var feeds = Map.of(CHAFF, 1, WATER, 100);
        var product = Map.of(BIOMASS, 100);
        var catalog = new ReactionCatalog.Builder();
        assertThrows(IllegalArgumentException.class, () -> catalog.formulate("extra_circuit",
                new Formulation("Extra circuit", feeds, product), route.circuit(1)));
        assertThrows(IllegalArgumentException.class, () -> catalog.formulate("extra_feed",
                new Formulation("Extra feed", Map.of(WATER, 50, DISTILLED_WATER, 50), product), route));
        assertThrows(IllegalArgumentException.class, () -> catalog.formulate("extra_tank",
                new Formulation("Extra tank", feeds, Map.of(BIOMASS, 50, BACTERIA, 50)), route));
        assertThrows(IllegalArgumentException.class, () -> catalog.formulate("item_output",
                new Formulation("Item output", Map.of(BIOMASS, 100), Map.of(CHAFF, 1)), route));
    }
}
