// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.ROASTING;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Measured mineral yields. A dust or a gem stays a separate feed even when both recover the same nuggets. */
final class OreRoasting {
    private static final Species ASH = Species.stream("gtceu:ash", DUST);
    private static final Species SILICA = dust("silicon_dioxide", 3, "SiO2");
    private static final Species CUPRIC_OXIDE = dust("cupric_oxide", 2, "CuO");
    private static final Species ANTIMONY_OXIDE = dust("antimony_trioxide", 5, "Sb2O3");
    private static final Species ALUMINATE = IndustrialSalts.salt("sodium_aluminate", 4, "NaAlO2");
    private static final Species ALUMINIUM = Species.of("gtceu:aluminium", NUGGET, 9, "Al");

    private OreRoasting() {}

    static void register(ReactionCatalog.Builder catalog) {
        simple(catalog, "stibnite", ANTIMONY_OXIDE, 1500);
        simple(catalog, "sphalerite", dust("zincite", 2, "ZnO"), 1000);
        simple(catalog, "pyrite", dust("hematite", 5, "Fe2O3"), 2000);
        simple(catalog, "pentlandite", dust("garnierite", 2, "NiO"), 1000);
        roast(catalog, "tetrahedrite", ore("tetrahedrite"),
                amounts(CUPRIC_OXIDE.amount(1), ANTIMONY_OXIDE.grade(ANTIMONY_OXIDE.id(), TINY_DUST, 45).amount(3),
                        SULFUR_DIOXIDE.amount(2000)));
        roast(catalog, "cobaltite", ore("cobaltite"), amounts(dust("cobalt_oxide", 2, "CoO").amount(1),
                dust("arsenic_trioxide", 5, "As2O3").amount(1), SULFUR_DIOXIDE.amount(1000)));
        roast(catalog, "galena", ore("galena"), amounts(dust("massicot", 2, "PbO").amount(1),
                Species.of("gtceu:silver", NUGGET, 9, "Ag").amount(6), SULFUR_DIOXIDE.amount(1000)));
        roast(catalog, "chalcopyrite", amounts(mineral("chalcopyrite", DUST).amount(1), SILICA.amount(1),
                        OXYGEN.amount(3000)),
                amounts(CUPRIC_OXIDE.amount(1), dust("ferrosilite", 5, "FeSiO3").amount(1), SULFUR_DIOXIDE.amount(2000)));
        catalog.recover("roast/silica", Recovery.of("Smelting-grade silica leaves occasional ash.",
                        amounts(SILICA.amount(3), CARBON.amount(2)),
                        amounts(SILICON.grade(SILICON.id(), HOT_INGOT, 1).amount(1), CARBON_MONOXIDE.amount(2000)),
                        roll(ASH, 1, 1111)),
                ROASTING.heated(REACTION_FURNACE, "blast_silicon_dioxide", 240, 120, 2273));
        alumina(catalog);
    }

    private static Species mineral(String name, Species.Form form) {
        return Species.stream("gtceu:" + name, form);
    }

    private static Map<Species, Integer> ore(String name) {
        return amounts(mineral(name, DUST).amount(1), OXYGEN.amount(3000));
    }

    private static void simple(ReactionCatalog.Builder catalog, String name, Species oxide, int gas) {
        roast(catalog, name, ore(name), amounts(oxide.amount(1), SULFUR_DIOXIDE.amount(gas)), roll(ASH, 1, 1111));
    }

    private static void roast(ReactionCatalog.Builder catalog, String name, Map<Species, Integer> charge,
                              Map<Species, Integer> products, Recovery.Roll... rolls) {
        catalog.recover("roast/" + name, Recovery.of("The sulfide grade determines the oxide and gas yields.",
                        charge, products, rolls),
                ROASTING.heated(REACTION_FURNACE, name + "_metallurgy", 120, 120, 1200));
    }

    private static void alumina(ReactionCatalog.Builder catalog) {
        for (var stone : of("ruby", "green_sapphire", "sapphire")) {
            var ash = stone.equals("sapphire") ? new Recovery.Roll[0] : new Recovery.Roll[] { roll(ASH, 1, 1111) };
            for (var form : of(DUST, GEM)) {
                var path = "aluminium_from_" + stone + (form == GEM ? "_gem" : "_dust");
                catalog.recover("roast/" + path, Recovery.of("Three nuggets from the selected corundum grade.",
                                amounts(mineral(stone, form).amount(1)), amounts(ALUMINIUM.amount(3)), ash),
                        ROASTING.heated(REACTION_FURNACE, path, form == GEM ? 320 : 400, 100, 1200));
            }
            if (stone.equals("ruby")) continue;
            var path = stone.replace("_", "") + "_sodium_aluminate_dust";
            catalog.recover("roast/" + path, Recovery.of("Five mineral dusts supply one alumina equivalent.",
                            amounts(mineral(stone, DUST).amount(5), SODIUM_HYDROXIDE.amount(6)),
                            amounts(ALUMINATE.amount(8), WATER.amount(1000))),
                    CHEMICAL_REACTIONS.run(REACTOR, path, 100, 120).contact(650));
        }
        catalog.recover("roast/bauxite", Recovery.of("The bauxite charge leaves water in the tailings.",
                        amounts(mineral("bauxite", DUST).amount(5), SODIUM_HYDROXIDE.amount(6)), amounts(ALUMINATE.amount(8))),
                ROASTING.heated(REACTION_FURNACE, "sodium_aluminate", 120, 120, 700));
    }
}
