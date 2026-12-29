// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

final class ReactorRecipes {

    public static void init(RecipeOutput provider) {
        CHEMICAL_RECIPES.recipeBuilder("golden_apple")
                .inputItems(Items.APPLE)
                .inputItems(ingot, Gold, 8)
                .outputItems(Items.GOLDEN_APPLE)
                .duration(50).EUt(VA[LV])
                .addMaterialInfo(true).save(provider);

        CHEMICAL_RECIPES.recipeBuilder("notch_apple")
                .inputItems(Items.APPLE)
                .inputItems(block, Gold, 8)
                .outputItems(Items.ENCHANTED_GOLDEN_APPLE)
                .duration(50).EUt(VA[LV])
                .addMaterialInfo(true).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder("radon_from_uranium_238")
                .inputItems(ingot, Plutonium239, 8)
                .inputItems(dust, Uranium238)
                .inputFluids(Air.getFluid(10000))
                .outputItems(dust, Plutonium239, 8)
                .outputFluids(Radon.getFluid(1000))
                .duration(4000).EUt(VA[HV]).save(provider);

        for (DyeColor color : DyeColor.values()) {
            CHEMICAL_RECIPES.recipeBuilder("chemical_dye_" + color.getName())
                    .inputItems(color.getTag())
                    .inputItems(dust, Salt, 2)
                    .inputFluids(SulfuricAcid.getFluid(250))
                    .outputFluids(DYE_MATERIALS.get(color).getFluid(288))
                    .duration(600).EUt(24).save(provider);
        }

        CHEMICAL_RECIPES.recipeBuilder("blaze_powder")
                .inputItems(dust, Carbon)
                .inputItems(dust, Sulfur)
                .outputItems(dust, Blaze)
                .duration(200).EUt(VA[HV]).save(provider);
    }
}
