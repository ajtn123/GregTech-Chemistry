// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ProcessBlends.powder;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.AUTOCLAVE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.AUTOCLAVING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Sealed processing. Both impregnation paths retain the pack's tier-four vacuum requirement. */
final class AutoclaveReactions {
    private AutoclaveReactions() {}

    static void register(Builder catalog) {
        catalog.recover("autoclave/graphene_gel", new Recovery(
                        amounts(powder("graphene_gel_suspension").amount(1), ACETONE.amount(1000)),
                        Map.of(salt("dry_graphene_gel", 1, "C"), 1), List.of(),
                        "Drying one gel charge spends the entire solvent bath.", Map.of(ACETONE, 1000)),
                AUTOCLAVING.run(AUTOCLAVE, "dry_graphene_gel_dust", 260, 480));
    }

    static void pack(Builder catalog, Keys keys) {
        var alcohol = reagent("absolute_ethanol", "C2H6O");
        catalog.recover("autoclave/petri_dish", new Recovery(
                        amounts(Species.item("gtceu:petri_dish").amount(1), alcohol.amount(100)),
                        Map.of(keys.item(STERILIZED_PETRI_DISH), 1), List.of(),
                        "Sterilizing the washed dish spends the alcohol.", Map.of(alcohol, 100)),
                AUTOCLAVING.run(AUTOCLAVE, "sterilized_petri_dish", 25, 7680).inRoom(STERILE));
        catalog.formulate("autoclave/hassium_seed", blend("A tiny dust yields one seed crystal.",
                        keys.item(HASSIUM_SEED_CRYSTAL).amount(1), Species.of("gtceu:hassium", TINY_DUST, 9, "Hs").amount(1),
                        NITROGEN.amount(10000)),
                AUTOCLAVING.run(AUTOCLAVE, "hassium_seed_crystal", 200, 31457280).inCleanroom());
        var salt = ROCK_SALT.grade(ROCK_SALT.id(), TINY_DUST, 18);
        var caustic = SolutionReactions.CAUSTIC;
        catalog.recover("autoclave/etched_nanotube", new Recovery(
                        amounts(powder("carbon_nanotubes").amount(1), salt.amount(1), caustic.amount(1000)),
                        Map.of(keys.dust(ETCHED_CARBON_NANOTUBE), 1), List.of(),
                        "One nanotube dust is etched. The wash and salt are spent.", Map.of(salt, 1, caustic, 1000)),
                AUTOCLAVING.run(AUTOCLAVE, "etched_carbon_nanotube_dust", 1222, 1222).inCleanroom());

        impregnate(catalog, keys, BASIC_MFPC, "impregnated_alkane_filled_mfpc_dust", 1600);
        impregnate(catalog, keys, RECYCLE_BASIC_MFPC, "impregnated_alkane_filled_recycled_mfpc_dust", 160);
    }

    private static void impregnate(Builder catalog, Keys keys, PackReagent feed, String path, int ticks) {
        var liquid = NITROGEN.grade("gregtech_chemistry:liquid_nitrogen", LIQUID, 1000);
        var cetane = CETANE.grade(CETANE.id(), SMALL_DUST, 4);
        catalog.formulate("autoclave/" + path, new Formulation(
                        "A small dust of cetane loads one powder. Both buckets of nitrogen leave as gas.",
                        amounts(keys.dust(feed).amount(1), cetane.amount(1), liquid.amount(2000)),
                        amounts(keys.dust(IMPREGNATED_ALKANE_FILLED_MFPC).amount(1), NITROGEN.amount(2000))),
                AUTOCLAVING.run(AUTOCLAVE, path, ticks, 9000));
    }
}
