// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.BulkSeparation.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.WATER;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.EXTRACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Fixed extractor work, including the yield of each individual seed and fish. */
final class Extraction {
    private final ReactionCatalog.Builder catalog;

    Extraction(ReactionCatalog.Builder catalog) {
        this.catalog = catalog;
    }

    void register() {
        oil("wheat_seeds", "wheat_seeds", 10);
        oil("beetroot", "beetroot_seeds", 10);
        oil("melon", "melon_seeds", 3);
        oil("pumpkin", "pumpkin_seeds", 6);
        oil("torchflower", "torchflower_seeds", 8);
        fish("cod", 40);
        fish("salmon", 60);
        fish("tropical_fish", 70);
        fish("pufferfish", 30);

        var glass = QUARTZITE.grade("gtceu:glass", LIQUID, 144);
        var melt = new Equation(amounts(QUARTZITE.amount(1)), amounts(glass.amount(144)));
        catalog.add("extraction/quartzite", RULE, melt.discard(glass, 72),
                run(EXTRACTOR, "quartzite_extraction", 600, 28));
        catalog.recover("extraction/monazite", Recovery.of("Extract gas and retain one small dust of concentrate.",
                        amounts(feed("monazite", DUST).amount(1)), amounts(feed("rare_earth", SMALL_DUST).amount(1),
                                InorganicSpecies.HELIUM.amount(200))),
                run(EXTRACTOR, "monazite_extraction", 64, 64));
        catalog.recover("extraction/wood_dust", Recovery.of("Wood dust may leave a small amount of biomass.",
                        amounts(feed("wood", DUST).amount(1)), amounts(feed("creosote", LIQUID).amount(5)),
                        roll(PLANT_BALL, 1, 225)),
                run(EXTRACTOR, "wood_dust_extraction", 16, 4));
        extract("charcoal_extraction", 128, 4, "charcoal", feed("wood_tar", LIQUID).amount(100));
        extract("snowball_extraction", 32, 4, "snowball", WATER.amount(250));
        extract("snow_block_extraction", 128, 4, "snow_block", WATER.amount(1000));
        unpack("bricks", "brick", 4);
        unpack("clay", "clay_ball", 4);
        unpack("nether_bricks", "nether_brick", 4);
        unpack("bookshelf", "book", 3);
    }

    private void oil(String name, String seeds, int volume) {
        extract("seed_oil_from_" + name, 32, 2, seeds, feed("seed_oil", LIQUID).amount(volume));
    }

    private void fish(String name, int volume) {
        extract("fish_oil_from_" + name, 16, 4, name, feed("fish_oil", LIQUID).amount(volume));
    }

    private void unpack(String block, String item, int count) {
        extract(block + "_extraction", 300, 2, block, minecraft(item).amount(count));
    }

    private void extract(String path, int ticks, int power, String item, Species.Portion product) {
        catalog.recover("extraction/" + path, Recovery.of("Measured recovery from one " + item.replace('_', ' ') + ".",
                        amounts(minecraft(item).amount(1)), amounts(product)),
                run(EXTRACTOR, path, ticks, power));
    }
}
