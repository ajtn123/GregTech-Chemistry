// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.material.ChemicalMaterials;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Fermentation {
    private Fermentation() {}

    public static void register(RecipeBook book) {
        book.recipe(FERMENTING_RECIPES, "poisonous_potato")
                .inputItems(Blocks.POTATOES.asItem())
                .outputItems(Items.POISONOUS_POTATO.asItem())
                .EUt(30)
                .duration(400)
                .save(book.output());
        book.recipe(FERMENTING_RECIPES, "rotten_flesh")
                .inputItems(TagPrefix.dust, GTMaterials.Meat)
                .outputItems(Items.ROTTEN_FLESH.asItem())
                .EUt(30)
                .duration(400)
                .save(book.output());
        book.recipe(FERMENTING_RECIPES, "nutrient_distillation")
                .inputItems(GTItems.DOUGH.get())
                .inputFluids(GTMaterials.FermentedBiomass, 1000)
                .outputFluids(new FluidStack(ChemicalMaterials.NUTRIENT_DISTILLATION.getFluid(), 1000))
                .EUt(30)
                .duration(400)
                .save(book.output());
        book.recipe(FERMENTING_RECIPES, "fermented_biomass")
                .circuitMeta(1)
                .inputFluids(Biomass, 100)
                .outputFluids(FermentedBiomass.getFluid(100))
                .duration(150).EUt(2).save(book.output());
    }

    public interface Inputs {
        Item essence();
        Item redAlgae();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        book.recipe(FERMENTING_RECIPES, "cloud_seed_concentrated")
                .inputItems(inputs.essence())
                .inputFluids(new FluidStack(ChemicalMaterials.CLOUD_SEED.getFluid(), 1000))
                .outputFluids(new FluidStack(ChemicalMaterials.CLOUD_SEED_CONCENTRATED.getFluid(), 1000))
                .EUt(480)
                .duration(400)
                .save(book.output());
        book.recipe(FERMENTING_RECIPES, "hootch")
                .inputItems(inputs.redAlgae(), 4)
                .inputFluids(GTMaterials.Biomass, 1000)
                .outputFluids(new FluidStack(ChemicalMaterials.HOOTCH.getFluid(), 1000))
                .EUt(120)
                .duration(400)
                .save(book.output());
    }
}
