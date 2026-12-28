// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.IndustrialGases.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class GasCompression {
    private GasCompression() {}

    public static void register(RecipeBook book) {
        var GAS_COMPRESSOR_RECIPES = book.machine(ChemicalProcess.GAS_COMPRESSOR);
        if (GAS_COMPRESSOR_RECIPES != null) {
            book.recipe(GAS_COMPRESSOR_RECIPES, "high_pressure_nitrogen")
                    .inputFluids(GTMaterials.Nitrogen, 1000)
                    .outputFluids(HighPressureNitrogen.getFluid(1000))
                    .EUt(30)
                    .duration(600)
                    .save(book.output());
            book.recipe(GAS_COMPRESSOR_RECIPES, "high_pressure_hydrogen")
                    .inputFluids(GTMaterials.Hydrogen, 1000)
                    .outputFluids(HighPressureHydrogen.getFluid(1000))
                    .EUt(480)
                    .duration(400)
                    .save(book.output());
            book.recipe(GAS_COMPRESSOR_RECIPES, "high_pressure_helium")
                    .inputFluids(GTMaterials.Helium, 1000)
                    .outputFluids(HighPressureHelium.getFluid(1000))
                    .EUt(222)
                    .duration(600)
                    .save(book.output());
            book.recipe(GAS_COMPRESSOR_RECIPES, "high_pressure_neon")
                    .inputFluids(GTMaterials.Neon, 1000)
                    .outputFluids(HighPressureNeon.getFluid(1000))
                    .EUt(222)
                    .duration(600)
                    .save(book.output());
            book.recipe(GAS_COMPRESSOR_RECIPES, "high_pressure_argon")
                    .inputFluids(GTMaterials.Argon, 1000)
                    .outputFluids(HighPressureArgon.getFluid(1000))
                    .EUt(222)
                    .duration(600)
                    .save(book.output());
            book.recipe(GAS_COMPRESSOR_RECIPES, "high_pressure_krypton")
                    .inputFluids(GTMaterials.Krypton, 1000)
                    .outputFluids(HighPressureKrypton.getFluid(1000))
                    .EUt(222)
                    .duration(600)
                    .save(book.output());
            book.recipe(GAS_COMPRESSOR_RECIPES, "high_pressure_oxygen")
                    .inputFluids(GTMaterials.Oxygen, 1000)
                    .outputFluids(HighPressureOxygen.getFluid(1000))
                    .EUt(120)
                    .duration(400)
                    .save(book.output());
            book.recipe(GAS_COMPRESSOR_RECIPES, "high_pressure_steam")
                    .inputFluids(GTMaterials.Steam, 120000)
                    .outputFluids(HighPressureSteam.getFluid(30000))
                    .EUt(120)
                    .duration(1000)
                    .save(book.output());
        }
    }
}
