// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.material.ChemicalMaterials;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.fluids.FluidStack;

import static cc.aoii.chemistry.material.IndustrialGases.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Heating {
    private Heating() {}

    public static void register(RecipeBook book) {
        book.recipe(FLUID_HEATER_RECIPES, "supercritical_carbon_dioxide")
                .inputFluids(GTMaterials.CarbonDioxide, 1000)
                .outputFluids(SupercriticalCarbonDioxide.getFluid(1000))
                .EUt(480)
                .duration(40000)
                .save(book.output());
        book.recipe(FLUID_HEATER_RECIPES, "azafullerene")
                .notConsumable(TagPrefix.dustTiny, GTMaterials.Rhenium, 36)
                .inputFluids(AminatedFullerene, 100)
                .outputFluids(Azafullerene.getFluid(100))
                .EUt(480)
                .duration(120)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(FLUID_HEATER_RECIPES, "biohmediumsterilized")
                .inputFluids(BiomediumRaw, 100)
                .outputFluids(BiohmediumSterilized.getFluid(100))
                .EUt(480)
                .duration(400)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .save(book.output());
        book.recipe(FLUID_HEATER_RECIPES, "heater_germanium_tetrachloride_solution")
                .inputFluids(GermaniumTetrachlorideSolution, 1000)
                .outputFluids(GermaniumTetrachlorideSolution.getFluid(FluidStorageKeys.GAS, 1000))
                .EUt(30)
                .duration(20)
                .save(book.output());
        book.recipe(FLUID_HEATER_RECIPES, "fire_water")
                .inputItems(TagPrefix.dustTiny, GTMaterials.Blaze)
                .inputFluids(new FluidStack(ChemicalMaterials.HOOTCH.getFluid(), 1000))
                .outputFluids(new FluidStack(ChemicalMaterials.FIRE_WATER.getFluid(), 1000))
                .EUt(120)
                .duration(40)
                .save(book.output());
    }

    public interface Inputs {
        MaterialRegistryEntry bedrockGas();
        MaterialRegistryEntry cleanBedrockSolution();
        Item goldAlgae();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        book.recipe(FLUID_HEATER_RECIPES, "bedrock_gas")
                .inputFluids(inputs.cleanBedrockSolution(), 1000)
                .outputFluids(inputs.bedrockGas().getFluid(1000))
                .EUt(7864320)
                .duration(200)
                .save(book.output());
        book.recipe(FLUID_HEATER_RECIPES, "cloud_seed")
                .inputItems(inputs.goldAlgae(), 4)
                .inputFluids(CoolantLiquid, 1000)
                .outputFluids(new FluidStack(ChemicalMaterials.CLOUD_SEED.getFluid(), 1000))
                .EUt(30)
                .duration(300)
                .save(book.output());
    }
}
