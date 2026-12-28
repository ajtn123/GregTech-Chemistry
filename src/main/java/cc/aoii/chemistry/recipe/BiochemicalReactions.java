// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class BiochemicalReactions {
    private BiochemicalReactions() {}

    public static void register(RecipeBook book) {
        reactions(book);
    }

    private static void reactions(RecipeBook book) {
        var BIOCHEMICAL_REACTION_RECIPES = book.machine(ChemicalProcess.BIOCHEMICAL_REACTION);
        if (BIOCHEMICAL_REACTION_RECIPES != null) {
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "rawgrowthmedium")
                    .inputItems(dust, Glutamine, 20)
                    .inputFluids(BiomediumRaw, 1000)
                    .inputFluids(GTMaterials.Mutagen, 1000)
                    .inputFluids(GTMaterials.Biomass, 100000)
                    .outputFluids(GTMaterials.RawGrowthMedium.getFluid(100000))
                    .EUt(8388608)
                    .duration(20)
                    .save(book.output());
        }
    }

    public interface Inputs {
        MaterialRegistryEntry b27Supplement();
        MaterialRegistryEntry basicFibroblastGrowthFactor();
        MaterialRegistryEntry bifidobacteriumBreve();
        MaterialRegistryEntry brevibacteriumFlavium();
        MaterialRegistryEntry cupriavidusNecator();
        MaterialRegistryEntry epidermalGrowthFactor();
        MaterialRegistryEntry eschericiaColi();
        MaterialRegistryEntry unknowWater();
        MaterialRegistryEntry yeast();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        var BIOCHEMICAL_REACTION_RECIPES = book.machine(ChemicalProcess.BIOCHEMICAL_REACTION);
        if (BIOCHEMICAL_REACTION_RECIPES != null) {
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "succinic_acid_dust")
                    .inputItems(dust, GTMaterials.Sugar, 24)
                    .inputItems(dust, inputs.eschericiaColi())
                    .outputItems(dust, SuccinicAcid, 14)
                    .EUt(480)
                    .duration(200)
                    .save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "succinic_anhydride")
                    .inputItems(dust, Succinimide, 12)
                    .inputItems(dust, inputs.brevibacteriumFlavium())
                    .outputItems(dust, SuccinicAnhydride, 11)
                    .outputFluids(GTMaterials.Ammonia.getFluid(1000))
                    .EUt(7680)
                    .duration(50)
                    .save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "linoleic_acid")
                    .inputItems(dust, inputs.yeast(), 6)
                    .inputFluids(GTMaterials.Biomass, 1000)
                    .outputFluids(LinoleicAcid.getFluid(1000))
                    .EUt(480)
                    .duration(200)
                    .save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "chitosan")
                    .inputItems(dust, inputs.bifidobacteriumBreve(), 8)
                    .inputFluids(Chitin, 1000)
                    .outputFluids(Chitosan.getFluid(1000))
                    .EUt(1920)
                    .duration(100)
                    .save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "biotin")
                    .inputItems(dust, inputs.cupriavidusNecator(), 2)
                    .inputItems(dust, GTMaterials.Sugar, 2)
                    .inputFluids(GTMaterials.Hydrogen, 1000)
                    .inputFluids(GTMaterials.Nitrogen, 1000)
                    .outputFluids(Biotin.getFluid(1000))
                    .EUt(7680)
                    .duration(40)
                    .save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "clear_ammonia_solution")
                    .inputItems(dust, inputs.brevibacteriumFlavium(), 4)
                    .inputItems(dust, GTMaterials.Sugar, 4)
                    .outputItems(dust, Glutamine, 40)
                    .inputFluids(ClearAmmoniaSolution, 1000)
                    .EUt(7680)
                    .duration(500)
                    .save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "raw_growth_medium")
                    .inputItems(dust, Glutamine, 20)
                    .inputFluids(inputs.basicFibroblastGrowthFactor(), 1000)
                    .inputFluids(AmmoniumNitrateSolution, 1000)
                    .inputFluids(inputs.b27Supplement(), 1000)
                    .inputFluids(inputs.epidermalGrowthFactor(), 1000)
                    .outputFluids(GTMaterials.RawGrowthMedium.getFluid(4000))
                    .EUt(480)
                    .duration(500)
                    .save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "unknownnutrientagar")
                    .inputItems(dust, GTMaterials.Salt, 16)
                    .inputItems(dust, GTMaterials.Meat, 16)
                    .inputItems(dust, GTMaterials.Agar, 16)
                    .inputFluids(inputs.unknowWater(), 4000)
                    .inputFluids(GTMaterials.PhthalicAcid, 4000)
                    .outputFluids(UnknownNutrientAgar.getFluid(8000))
                    .EUt(1920)
                    .duration(400)
                    .save(book.output());
            book.recipe(BIOCHEMICAL_REACTION_RECIPES, "alpha_lipoic_acid")
                    .inputItems(dust, inputs.brevibacteriumFlavium(), 8)
                    .inputItems(dust, GTMaterials.Sulfur, 4)
                    .inputFluids(GTMaterials.Biomass, 1000)
                    .outputFluids(LipoicAcid.getFluid(1000))
                    .cleanroom(CleanroomType.STERILE_CLEANROOM)
                    .EUt(1920)
                    .duration(200)
                    .save(book.output());
        }
    }
}
