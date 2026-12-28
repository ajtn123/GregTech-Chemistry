// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTION_FURNACE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.ROASTING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Registry-bound workpieces and specialist alloys. Every charge still needs the indicated coil temperature. */
final class PackFurnace {
    private PackFurnace() {}

    static void register(ReactionCatalog.Builder catalog, Keys keys) {
        catalog.formulate("roast/cryotheum", new Formulation("Temper one enderium dust with one Blizz dust.",
                        amounts(keys.item(DUST_BLIZZ).amount(1), keys.dust(ENDERIUM).amount(1)),
                        amounts(keys.item(DUST_CRYOTHEUM).amount(2))),
                ROASTING.heated(REACTION_FURNACE, "dust_cryotheum", 160, 7864320, 8300));
        catalog.formulate("roast/blaze_casing", new Formulation("Coat one high-temperature smelting casing.",
                        amounts(Species.item("gtceu:high_temperature_smelting_casing").amount(1),
                                Species.stream("gtceu:tin", FOIL).amount(32),
                                Species.stream("gtceu:blaze", LIQUID).amount(1440),
                                Species.of("gtceu:gallium_arsenide", LIQUID, 288, "GaAs").amount(576),
                                Species.of("gtceu:vanadium_gallium", LIQUID, 576, "V3Ga").amount(288)),
                        amounts(keys.item(BLAZE_CASING).amount(1))),
                ROASTING.heated(REACTION_FURNACE, "blaze_casing", 900, 1920, 4500));
        catalog.formulate("roast/aerographene", new Formulation("One gel charge gives one porous workpiece.",
                        amounts(salt("dry_graphene_gel", 1, "C").amount(1), HighTemperatureReactions.SUPERCRITICAL_CO2.amount(1000)),
                        amounts(keys.item(AEROGRAPHENE).amount(1))),
                ROASTING.heated(REACTION_FURNACE, "aerographene", 400, 120, 5000));
        var titanium = new Species(keys.id(TITANIUM_50), HOT_INGOT, 1, Map.of("Ti-50", 1), 0);
        var chloride = new Species(keys.id(TITANIUM_50_TETRACHLORIDE), LIQUID, 1000, Map.of("Ti-50", 1, "Cl", 4), 0);
        catalog.add("roast/titanium_50", RULE, balance(of(MAGNESIUM, chloride), of(titanium, MAGNESIUM_CHLORIDE)),
                ROASTING.heated(REACTION_FURNACE, "hot_titanium_50_ingot", 600, 480, 2142));
        catalog.formulate("roast/dragon_strength_casing", new Formulation("Fuse sixteen pairs into one reinforced casing.",
                        amounts(keys.item(EXTREME_STRENGTH_TRITANIUM_CASING).amount(16),
                                keys.item(DRACONIUM_BLOCK_CHARGED).amount(16)),
                        amounts(keys.item(DRAGON_STRENGTH_TRITANIUM_CASING).amount(1))),
                ROASTING.heated(REACTION_FURNACE, "dragon_strength_tritanium_casing", 2000, 7864320, 8000));
        var uranium = new Species("gtceu:uranium_235", DUST, 1, Map.of("U-235", 1), 0);
        catalog.formulate("roast/fissioned_uranium", new Formulation("A tiny neutronium dust activates the uranium.",
                        amounts(uranium.amount(1), Species.of("gtceu:neutronium", TINY_DUST, 9, "Nt").amount(1)),
                        amounts(keys.dust(FISSIONED_URANIUM_235).amount(1))),
                ROASTING.heated(REACTION_FURNACE, "fissioned_uranium_235_dust", 800, 1920, 3860));
        catalog.formulate("roast/infused_obsidian", new Formulation("Infuse one obsidian block with dragonstone.",
                        amounts(keys.item(ENDER_OBSIDIAN).amount(1), keys.item(DRACONIUM_DIRT).amount(1),
                                keys.dust(DRAGONSTONE).amount(4)), amounts(keys.item(INFUSED_OBSIDIAN).amount(1))),
                ROASTING.heated(REACTION_FURNACE, "infused_obsidian", 200, 7864320, 11200));
        catalog.formulate("roast/astrium", new Formulation("Separate calorite fines and Salamander gas from astrium.",
                        amounts(keys.dust(SCORCHING_COSMIC_DUST).amount(8), keys.dust(REARRANGED_COSMIC_DUST).amount(32),
                                keys.dust(HYPERTHERMOPHILIC_ARCHAEON).amount(8), keys.liquid(SANGUINITE).amount(1000),
                                keys.liquid(COSMIC_DUST_DISPERSANT).amount(1000)),
                        amounts(keys.dust(ASTRIUM).amount(40), Species.stream(keys.id(CALORITE), SMALL_DUST).amount(32),
                                Species.stream(keys.id(SALAMANDER), GAS).amount(10000))),
                ROASTING.heated(REACTION_FURNACE, "astrium_dust", 6500, 1024000, 11500));
    }
}
