// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.TOLUENE;
import static cc.aoii.chemistry.reaction.OrganicSpecies.feed;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static cc.aoii.chemistry.reaction.Species.item;

/** Fixed GT8 item charges. The apple recipes still register recycling data in the native loader. */
final class ReactorItems {
    private ReactorItems() {}

    static void register(ReactionCatalog.Builder catalog) {
        var gold = Species.of("gtceu:gold", NUGGET, 9, "Au").amount(8);
        catalog.formulate("item/glistening_melon_slice", blend("The melon coating uses eight nuggets.",
                        item("minecraft:glistering_melon_slice").amount(1), item("minecraft:melon_slice").amount(1), gold),
                run(REACTOR, "glistening_melon_slice", 50, 30));
        catalog.formulate("item/golden_carrot", blend("The carrot takes the same coating as a melon slice.",
                        item("minecraft:golden_carrot").amount(1), item("minecraft:carrot").amount(1), gold),
                run(REACTOR, "golden_carrot", 50, 30));
        catalog.formulate("item/magma_cream", blend("One pair of vanilla ingredients yields one magma cream.",
                        item("minecraft:magma_cream").amount(1), item("minecraft:blaze_powder").amount(1),
                        item("minecraft:slime_ball").amount(1)),
                run(REACTOR, "magma_cream", 50, 30));
        catalog.recover("item/ghast_tear", Recovery.of("A ghast tear returns two tiny dusts in salt water.",
                        amounts(item("minecraft:ghast_tear").amount(1), WATER.amount(1000)),
                        amounts(Species.of("gtceu:potassium", TINY_DUST, 9, "K").amount(1),
                                Species.of("gtceu:lithium", TINY_DUST, 9, "Li").amount(1), SALT_WATER.amount(1000))),
                run(REACTOR, "ghast_tear_separation", 400, 30));
        explosives(catalog);
    }

    private static void explosives(ReactionCatalog.Builder catalog) {
        var gel = item("gtceu:gelled_toluene");
        catalog.formulate("item/gelled_toluene", blend("One batch supplies five four-item charges.",
                        gel.amount(20), item("minecraft:sugar").amount(9), feed("polyethylene", DUST).amount(1),
                        TOLUENE.amount(1000)),
                run(REACTOR, "gelled_toluene", 140, 192));
        catalog.formulate("item/tnt", blend("The vanilla block has no fluid return.",
                        item("minecraft:tnt").amount(1), gel.amount(4), SULFURIC_ACID.amount(250)),
                run(REACTOR, "tnt_from_toluene", 200, 24));
        catalog.formulate("item/industrial_tnt", new Formulation("The industrial block returns dilute acid.",
                        amounts(gel.amount(4), NITRATION_MIXTURE.amount(200)),
                        amounts(item("gtceu:industrial_tnt").amount(1), DILUTED_SULFURIC.amount(150))),
                run(REACTOR, "itnt_from_toluene", 80, 480));
        catalog.formulate("item/dynamite", blend("One wrapped item takes half a bucket.",
                        item("gtceu:dynamite").amount(1), item("minecraft:paper").amount(1),
                        item("minecraft:string").amount(1), liquid("glyceryl_trinitrate", "C3H5N3O9").amount(500)),
                run(REACTOR, "dynamite", 160, 4));
    }
}
