// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.material.ChemicalMaterials;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.fluids.FluidStack;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.FERMENTING_RECIPES;

public final class Fermentation {
    private Fermentation() {}

    public static void register(RecipeBook book) {
        ReactionRecipes.industrial(book, Group.FERMENTATION);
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
