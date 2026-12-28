// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import cc.aoii.chemistry.reaction.Reactions;
import cc.aoii.chemistry.reaction.ResinColumn;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import static cc.aoii.chemistry.material.IndustrialMixtures.NaquadahContainRareEarth;
import static cc.aoii.chemistry.material.RareEarths.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class RareEarthProcessing {
    private RareEarthProcessing() {}

    public static void register(RecipeBook book) {
        register(book, null);
    }

    private static void engraving(RecipeBook book, Inputs inputs) {
        for (var column : Reactions.CATALOG.resins()) {
            String path = column.engravingPath();
            if (inputs == null) {
                engrave(book.recipe(LARGE_CHEMICAL_RECIPES, path).inputItems(dust, Carbon), column)
                        .save(book.output());
            } else {
                engrave(book.recipe(LASER_ENGRAVER_RECIPES, path).inputItems(inputs.nanites(), Carbon), column)
                        .addData("special", true).save(book.output());
                engrave(book.recipe(inputs.engravingArray(), path).inputItems(inputs.nanites(), Carbon), column)
                        .save(book.output());
            }
        }
    }

    private static GTRecipeBuilder engrave(GTRecipeBuilder recipe, ResinColumn column) {
        recipe.notConsumable(lens, NetherStar, 1);
        ReactionRecipes.inputs(recipe, column.engravingFeeds());
        ReactionRecipes.outputs(recipe, java.util.Map.of(column.fresh(), 1000));
        return recipe.duration(ResinColumn.ENGRAVING.ticks()).EUt(ResinColumn.ENGRAVING.euPerTick());
    }

    public interface Inputs {
        MaterialRegistryEntry adamantineCompounds();
        GTRecipeTypeEntry engravingArray();
        MaterialRegistryEntry fluorite();
        TagPrefixEntry nanites();
        MaterialRegistryEntry rareEarthMetal();
        MaterialRegistryEntry zircon();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        ReactionRecipes.industrial(book, Group.RARE_EARTH);
        engraving(book, inputs);
        if (inputs == null) return;
        book.recipe(CENTRIFUGE_RECIPES, "red_zircon_powder4")
                .inputItems(dust, RedZirconPowder, 4)
                .outputItems(dust, inputs.zircon(), 3)
                .outputItems(dust, RedGranite, 2)
                .duration(320)
                .EUt(90)
                .save(book.output());
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "samarium_terbium_mixture_powder63")
                    .inputItems(dust, FluorinatedSamariumConcentratePowder, 4)
                    .inputItems(dust, Calcium, 4)
                    .outputItems(dust, Holmium, 1)
                    .outputItems(dust, SamariumTerbiumMixturePowder, 4)
                    .outputItems(dust, inputs.fluorite(), 12)
                    .duration(200)
                    .EUt(1920)
                    .blastFurnaceTemp(1200)
                    .save(book.output());
        }
        var RARE_EARTH_CENTRIFUGAL_RECIPES = book.machine(ChemicalProcess.RARE_EARTH_CENTRIFUGAL);
        if (RARE_EARTH_CENTRIFUGAL_RECIPES != null) {
            book.recipe(RARE_EARTH_CENTRIFUGAL_RECIPES, "adamantine_compounds_dust")
                    .inputItems(TagPrefix.dust, NaquadahContainRareEarth)
                    .chancedOutput(TagPrefix.dust, inputs.adamantineCompounds(), 5000)
                    .outputItems(TagPrefix.dust, GTMaterials.EnrichedNaquadahSulfate, 6)
                    .outputItems(TagPrefix.dust, GTMaterials.NaquadriaSulfate, 6)
                    .EUt(7864320)
                    .duration(200)
                    .save(book.output());
            book.recipe(RARE_EARTH_CENTRIFUGAL_RECIPES, "rare_earth_centrifugal")
                    .inputItems(TagPrefix.dust, inputs.rareEarthMetal())
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Lanthanum)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Cerium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Neodymium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Promethium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Samarium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Europium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Praseodymium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Gadolinium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Terbium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Dysprosium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Holmium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Erbium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Thulium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Ytterbium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Scandium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Lutetium)
                    .outputItems(TagPrefix.dustSmall, GTMaterials.Yttrium)
                    .EUt(491520)
                    .duration(200)
                    .save(book.output());
        }
    }
}
