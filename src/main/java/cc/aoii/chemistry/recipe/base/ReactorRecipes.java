// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.GELLED_TOLUENE;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

final class ReactorRecipes {

    public static void init(RecipeOutput provider) {
        CHEMICAL_RECIPES.recipeBuilder("gelled_toluene")
                .inputItems(Items.SUGAR, 9)
                .inputItems(dust, Polyethylene)
                .inputFluids(Toluene.getFluid(1000))
                .outputItems(GELLED_TOLUENE, 20)
                .duration(140).EUt(192).save(provider);

        CHEMICAL_RECIPES.recipeBuilder("glistening_melon_slice")
                .inputItems(Items.MELON_SLICE)
                .inputItems(nugget, Gold, 8)
                .outputItems(Items.GLISTERING_MELON_SLICE)
                .duration(50).EUt(VA[LV]).save(provider);

        CHEMICAL_RECIPES.recipeBuilder("golden_carrot")
                .inputItems(Items.CARROT)
                .inputItems(nugget, Gold, 8)
                .outputItems(Items.GOLDEN_CARROT)
                .duration(50).EUt(VA[LV]).save(provider);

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

        CHEMICAL_RECIPES.recipeBuilder("magma_cream")
                .inputItems(Items.BLAZE_POWDER)
                .inputItems(Items.SLIME_BALL)
                .outputItems(Items.MAGMA_CREAM)
                .duration(50).EUt(VA[LV]).save(provider);

        CHEMICAL_RECIPES.recipeBuilder("tnt_from_toluene")
                .inputItems(GELLED_TOLUENE, 4)
                .inputFluids(SulfuricAcid.getFluid(250))
                .outputItems(Blocks.TNT.asItem())
                .duration(200).EUt(24).save(provider);

        CHEMICAL_RECIPES.recipeBuilder("itnt_from_toluene")
                .inputItems(GELLED_TOLUENE, 4)
                .inputFluids(NitrationMixture.getFluid(200))
                .outputItems(new ItemStack(GTBlocks.INDUSTRIAL_TNT))
                .outputFluids(DilutedSulfuricAcid.getFluid(150))
                .duration(80).EUt(VA[HV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder("radon_from_uranium_238")
                .inputItems(ingot, Plutonium239, 8)
                .inputItems(dust, Uranium238)
                .inputFluids(Air.getFluid(10000))
                .outputItems(dust, Plutonium239, 8)
                .outputFluids(Radon.getFluid(1000))
                .duration(4000).EUt(VA[HV]).save(provider);

        CHEMICAL_RECIPES.recipeBuilder("dynamite")
                .inputItems(Items.PAPER)
                .inputItems(Items.STRING)
                .inputFluids(GlycerylTrinitrate.getFluid(500))
                .outputItems(GTItems.DYNAMITE.get())
                .duration(160).EUt(4).save(provider);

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

        CHEMICAL_RECIPES.recipeBuilder("ghast_tear_separation")
                .inputItems(Items.GHAST_TEAR)
                .inputFluids(Water.getFluid(1000))
                .outputItems(dustTiny, Potassium)
                .outputItems(dustTiny, Lithium)
                .outputFluids(SaltWater.getFluid(1000))
                .duration(400).EUt(VA[LV]).save(provider);
    }
}
