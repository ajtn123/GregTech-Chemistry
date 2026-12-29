// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.IndustrialSalts.PHOSPHORUS;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.DUST;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** GT8's sterile machine charges. The game tracks each medium and sludge grade separately. */
final class GrowthMediumReactions {
    static final Species BACTERIA = feed("bacteria", LIQUID);
    static final Species SLUDGE = feed("bacterial_sludge", LIQUID);
    static final Species ENRICHED = feed("enriched_bacterial_sludge", LIQUID);
    private static final Species MUTAGEN = feed("mutagen", LIQUID);
    private static final Species MEAT = feed("meat", DUST);
    private static final Species COLLAGEN = feed("collagen", DUST);
    private static final Species AGAR = feed("agar", DUST);

    private GrowthMediumReactions() {}

    static void register(Builder catalog) {
        catalog.formulate("growth/sludge", blend("The two input buckets give one bucket of sludge.",
                        SLUDGE.amount(1000), feed("biomass", LIQUID).amount(1000), BACTERIA.amount(1000)),
                run(REACTOR, "bacterial_sludge", 600, 1920).inRoom(STERILE));
        catalog.recover("growth/mutagen", Recovery.of("Circuit 1 collects one tenth of the enriched sludge.",
                        amounts(ENRICHED.amount(1000)), amounts(MUTAGEN.amount(100))),
                run(DISTILLERY, "mutagen", 100, 7680).circuit(1).inRoom(STERILE));
        gelatin(catalog);
        medium(catalog);
    }

    private static void gelatin(Builder catalog) {
        catalog.formulate("growth/bone_meal", collagen("bone_meal", 1),
                run(REACTOR, "collagen_from_bone_meal", 800, 480).inRoom(STERILE));
        catalog.formulate("growth/bone", collagen("bone", 2),
                run(REACTOR, "collagen_from_bone", 1600, 480).inRoom(STERILE));
        var mixture = feed("gelatin_mixture", LIQUID);
        var gelatin = feed("gelatin", DUST);
        catalog.formulate("growth/gelatin_mixture", blend("Four collagen dusts supply one mixer charge.",
                        mixture.amount(4000), COLLAGEN.amount(4), PHOSPHORIC_ACID.amount(1000), WATER.amount(3000)),
                run(MIXER, "gelatin_mixture", 1600, 480).inRoom(STERILE));
        catalog.recover("growth/gelatin", Recovery.of("Three mixer runs supply two centrifuge charges.",
                        amounts(mixture.amount(6000)), amounts(PHOSPHORUS.amount(1), gelatin.amount(4))),
                run(CENTRIFUGE, "gelatin", 2400, 480).inRoom(STERILE));
        catalog.formulate("growth/agar", blend("Each gelatin dust gives one agar dust.",
                        AGAR.amount(1), gelatin.amount(1), DISTILLED_WATER.amount(1000)),
                run(AUTOCLAVE, "agar", 600, 480).inRoom(STERILE));
    }

    private static Formulation collagen(String item, int count) {
        return new Formulation("A whole bone doubles the charge and yield of a bone meal run.",
                amounts(MEAT.amount(count), Species.item("minecraft:" + item).amount(1), SULFURIC_ACID.amount(500 * count)),
                amounts(COLLAGEN.amount(count), DILUTED_SULFURIC.amount(500 * count)));
    }

    private static void medium(Builder catalog) {
        var raw = feed("raw_growth_medium", LIQUID);
        var sterile = feed("sterilized_growth_medium", LIQUID);
        catalog.formulate("growth/raw", blend("The four powders leave the volume of the medium unchanged.",
                        raw.amount(4000), MEAT.amount(4), SALT.amount(4), CALCIUM.amount(4), AGAR.amount(4),
                        MUTAGEN.amount(4000)),
                run(MIXER, "raw_growth_medium", 1200, 7680).inRoom(STERILE));
        catalog.formulate("growth/sterile", blend("The heater treats 100 mB per charge.",
                        sterile.amount(100), raw.amount(100)),
                run(FLUID_HEATER, "sterile_growth_medium", 20, 7680).circuit(1).inRoom(STERILE));
        var osmiridium = Equation.powder("gtceu:osmiridium", 4,
                amounts(dust("osmium", 1, "Os").amount(1), dust("iridium", 1, "Ir").amount(3)));
        catalog.formulate("growth/stem_cells", new Formulation("A batch of 32 cells leaves half a bucket of sludge.",
                        amounts(osmiridium.amount(1), BACTERIA.amount(500), sterile.amount(500)),
                        amounts(Species.item("gtceu:stem_cells").amount(32), SLUDGE.amount(500))),
                run(REACTOR, "stem_cells", 300, 30720).inRoom(STERILE));
    }
}
