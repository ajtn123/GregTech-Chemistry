// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

final class ReactorRecipes {

    public static void init(RecipeOutput provider) {
        special(WORKPIECE, CHEMICAL_RECIPES, "golden_apple", 50, VA[LV])
                .feed(Items.APPLE)
                .feed(ingot, Gold, 8)
                .yieldItem(Items.GOLDEN_APPLE)
                .materialInfo()
                .register(provider);

        special(WORKPIECE, CHEMICAL_RECIPES, "notch_apple", 50, VA[LV])
                .feed(Items.APPLE)
                .feed(block, Gold, 8)
                .yieldItem(Items.ENCHANTED_GOLDEN_APPLE)
                .materialInfo()
                .register(provider);

        special(IRRADIATION, LARGE_CHEMICAL_RECIPES, "radon_from_uranium_238", 4000, VA[HV])
                .feed(ingot, Plutonium239, 8)
                .feed(dust, Uranium238)
                .feed(Air.getFluid(10000))
                .yieldItem(dust, Plutonium239, 8)
                .yieldFluid(Radon.getFluid(1000))
                .register(provider);

        for (DyeColor color : DyeColor.values()) {
            special(DYEING, CHEMICAL_RECIPES, "chemical_dye_" + color.getName(), 600, 24)
                    .feed(color.getTag())
                    .feed(dust, Salt, 2)
                    .feed(SulfuricAcid.getFluid(250))
                    .yieldFluid(DYE_MATERIALS.get(color).getFluid(288))
                    .register(provider);
        }

        special(WORKPIECE, CHEMICAL_RECIPES, "blaze_powder", 200, VA[HV])
                .feed(dust, Carbon)
                .feed(dust, Sulfur)
                .yieldItem(dust, Blaze)
                .register(provider);
    }
}
