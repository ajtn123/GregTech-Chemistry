// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Dissolution {
    private Dissolution() {}

    public static void register(RecipeBook book) {
        var DISSOLUTION_TREATMENT_RECIPES = book.machine(ChemicalProcess.DISSOLUTION_TREATMENT);
        if (DISSOLUTION_TREATMENT_RECIPES != null) {
            book.recipe(DISSOLUTION_TREATMENT_RECIPES, "rare_earth_hydroxides")
                    .inputItems(TagPrefix.dust, GTMaterials.RareEarth, 10)
                    .inputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 30)
                    .inputFluids(GTMaterials.PhosphoricAcid, 1000)
                    .inputFluids(GTMaterials.Water, 9000)
                    .outputFluids(RareEarthHydroxides.getFluid(10000))
                    .EUt(480)
                    .duration(800)
                    .save(book.output());
            book.recipe(DISSOLUTION_TREATMENT_RECIPES, "rhenium_sulfuric_solution")
                    .inputFluids(MolybdenumFlue, 30000)
                    .inputFluids(GTMaterials.Water, 2500)
                    .outputFluids(RheniumSulfuricSolution.getFluid(30000))
                    .EUt(1920)
                    .duration(3000)
                    .save(book.output());
            book.recipe(DISSOLUTION_TREATMENT_RECIPES, "actinium_radium_hydroxide_solution")
                    .inputFluids(ActiniumRadiumHydroxideSolution, 10000)
                    .inputFluids(GTMaterials.NitricAcid, 120000)
                    .outputFluids(ActiniumRadiumNitrateSolution.getFluid(130000))
                    .EUt(3840)
                    .duration(2900)
                    .save(book.output());
        }
    }

    public interface Inputs {
        MaterialRegistryEntry bedrockSmoke();
        MaterialRegistryEntry bedrockSootSolution();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        var DISSOLUTION_TREATMENT_RECIPES = book.machine(ChemicalProcess.DISSOLUTION_TREATMENT);
        if (DISSOLUTION_TREATMENT_RECIPES != null) {
            book.recipe(DISSOLUTION_TREATMENT_RECIPES, "bedrock_soot_solution")
                    .inputItems(TagPrefix.dust, GTMaterials.Naquadah, 10)
                    .inputFluids(inputs.bedrockSmoke(), 10000)
                    .inputFluids(GTMaterials.DistilledWater, 10000)
                    .outputFluids(inputs.bedrockSootSolution().getFluid(10000))
                    .EUt(7680)
                    .duration(4000)
                    .save(book.output());
        }
    }
}
