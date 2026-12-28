// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import cc.aoii.chemistry.reaction.ResinColumn;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class RareEarthProcessing {
    private RareEarthProcessing() {}

    public static void register(RecipeBook book) {
        register(book, null);
    }

    private static void engraving(RecipeBook book, Inputs inputs) {
        for (var column : book.catalog().resins()) {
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
        GTRecipeTypeEntry engravingArray();
        TagPrefixEntry nanites();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        ReactionRecipes.industrial(book, Group.RARE_EARTH);
        engraving(book, inputs);
    }
}
