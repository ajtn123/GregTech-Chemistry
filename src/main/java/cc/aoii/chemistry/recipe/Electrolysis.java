// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d. See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Function;

import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ELECTROLYZER_RECIPES;

public final class Electrolysis {
    private Electrolysis() {}

    public interface Inputs {
        Item rawAluminum();
        MaterialRegistryEntry triniumCompound();
    }

    public static void register(RecipeBook book) {
        ReactionRecipes.industrial(book, Group.ELECTROLYSIS);
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        specials(book.output(), Group.ELECTROLYSIS, id -> book.recipe(ELECTROLYZER_RECIPES, id), inputs);
    }

    static void base(RecipeOutput output) {
        specials(output, Group.BASE, ELECTROLYZER_RECIPES::recipeBuilder, null);
    }

    private static void specials(RecipeOutput output, Group group, Function<String, GTRecipeBuilder> builder, Inputs inputs) {
        for (var program : CATALOG.specials()) {
            var route = program.route();
            if (route.group() != group) continue;
            var recipe = builder.apply(route.path());
            ReactionRecipes.prepare(recipe, program.reaction(), route);
            var configured = switch (program) {
                case SPHALERITE -> recipe.inputItems(dust, Sphalerite, 2)
                        .outputItems(dust, Zinc).outputItems(dust, Sulfur).chancedOutput(dust, Gallium, 750);
                case BONE_MEAL -> recipe.inputItems(Items.BONE_MEAL, 3).outputItems(dust, Calcium);
                case SAND -> recipe.inputItems(Blocks.SAND.asItem(), 8).outputItems(dust, SiliconDioxide);
                case TRINIUM_COMPOUND -> recipe.inputItems(dust, inputs.triniumCompound(), 14)
                        .outputItems(dust, Trinium, 3).outputItems(dust, Actinium, 3)
                        .outputItems(dust, Selenium, 4).outputItems(dust, Astatine, 4);
                case RAW_ALUMINUM -> recipe.inputItems(dust, Alumina, 10)
                        .inputFluids(SodiumHexafluoroaluminate, 1000).outputItems(inputs.rawAluminum(), 4)
                        .outputItems(dust, SodiumFluoride, 6).outputItems(dust, AluminiumTrifluoride, 4)
                        .outputFluids(Oxygen.getFluid(6000));
            };
            configured.save(output);
        }
    }
}
