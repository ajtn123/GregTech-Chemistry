// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.OrganicCompounds.Catalase;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CENTRIFUGE_RECIPES;

public final class Centrifugation {
    private Centrifugation() {}

    public static void register(RecipeBook book) {
        ReactionRecipes.industrial(book, Group.CENTRIFUGATION);
    }

    public interface Inputs {
        MaterialRegistryEntry basicFibroblastGrowthFactor();
        MaterialRegistryEntry blood();
        MaterialRegistryEntry bloodCells();
        MaterialRegistryEntry bloodPlasma();
        MaterialRegistryEntry epidermalGrowthFactor();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        book.recipe(CENTRIFUGE_RECIPES, "blood")
                .inputFluids(inputs.blood(), 1000)
                .outputFluids(inputs.bloodCells().getFluid(500))
                .outputFluids(inputs.bloodPlasma().getFluid(500))
                .EUt(480)
                .duration(200)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "blood_plasma")
                .inputFluids(inputs.bloodPlasma(), 1000)
                .outputFluids(Catalase.getFluid(200))
                .outputFluids(inputs.basicFibroblastGrowthFactor().getFluid(200))
                .outputFluids(inputs.epidermalGrowthFactor().getFluid(200))
                .EUt(480)
                .duration(50)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .save(book.output());
    }
}
