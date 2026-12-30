// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.GrowthMediumReactions.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.DISTILLED_WATER;
import static cc.aoii.chemistry.reaction.InorganicSpecies.WATER;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.BREWER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;

/** Brewery charges with fixed grades. Tagged saplings use a separate special declaration. */
final class BreweryReactions {
    private static final Species BIOMASS = feed("biomass", LIQUID);
    private static final Species CHAFF = Species.item("gtceu:bio_chaff");

    private BreweryReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        for (String name : List.of("potato", "carrot", "cactus", "sugar_cane", "brown_mushroom", "red_mushroom",
                "beetroot", "kelp", "sea_pickle", "sweet_berries", "crimson_fungus", "warped_fungus",
                "glow_berries", "pitcher_pod", "torchflower_seeds")) {
            catalog.formulate("brewery/" + name, blend("Each plant item supplies the same small biomass charge.",
                            BIOMASS.amount(20), Species.item("minecraft:" + name).amount(1), WATER.amount(20)),
                    run(BREWER, "biomass_from_" + name, 160, 3));
        }
        catalog.formulate("brewery/bio_chaff", blend("Bio chaff uses the larger, faster biomass charge.",
                        BIOMASS.amount(750), CHAFF.amount(1), WATER.amount(750)),
                run(BREWER, "biomass_from_bio_chaff", 128, 4));
        for (String stock : List.of("oil", "creosote", "seed_oil")) {
            for (String additive : List.of("talc", "soapstone", "redstone")) {
                String path = "lubricant_from_" + stock + "_and_" + additive;
                catalog.formulate("brewery/" + path,
                        blend("The powdered additive is consumed at one dust per bucket of base oil.",
                                feed("lubricant", LIQUID).amount(1000), feed(additive, DUST).amount(1),
                                feed(stock, LIQUID).amount(1000)),
                        run(BREWER, path, 128, 4));
            }
        }
        sterile(catalog);
    }

    private static void sterile(ReactionCatalog.Builder catalog) {
        catalog.formulate("brewery/bacteria", blend("The four-item charge uses distilled water.",
                        BACTERIA.amount(1000), CHAFF.amount(4), DISTILLED_WATER.amount(1000)),
                run(BREWER, "bacteria", 300, 480).inRoom(STERILE));
        var uranium = new Species("gtceu:uranium_238", DUST, 1, Map.of("U-238", 1), 0);
        var enriched = new Species("gtceu:uranium_235", TINY_DUST, 9, Map.of("U-235", 1), 0);
        var naquadria = new Species("gtceu:naquadria", TINY_DUST, 9, Map.of("Nq-2", 1), 0);
        catalog.formulate("brewery/u238", enrich(uranium, 1000),
                run(BREWER, "enriched_bacterial_sludge_from_u238", 128, 4).inRoom(STERILE));
        catalog.formulate("brewery/u235", enrich(enriched, 1000),
                run(BREWER, "enriched_bacterial_sludge_from_u235", 128, 4).inRoom(STERILE));
        catalog.formulate("brewery/naquadria", enrich(naquadria, 2000),
                run(BREWER, "enriched_bacterial_sludge_from_naquadria", 128, 4).inRoom(STERILE));
    }

    private static Formulation enrich(Species powder, int amount) {
        return blend("Only the tiny naquadria dust doubles the output volume.",
                ENRICHED.amount(amount), powder.amount(1), SLUDGE.amount(1000));
    }
}
