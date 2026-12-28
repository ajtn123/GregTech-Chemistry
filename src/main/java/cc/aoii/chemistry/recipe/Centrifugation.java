// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;

import static cc.aoii.chemistry.material.Atmospheres.*;
import static cc.aoii.chemistry.material.Brines.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.RareEarths.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Centrifugation {
    private Centrifugation() {}

    public static void register(RecipeBook book) {
        reactions(book);
        book.recipe(CENTRIFUGE_RECIPES, "superheavyradox")
                .inputFluids(SuperHeavyRadox, 1000)
                .outputFluids(HeavyRadox.getFluid(2000))
                .EUt(1966080)
                .duration(200)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "iodine_dust")
                .inputFluids(IodineContainingSlurry, 1000)
                .outputItems(dust, GTMaterials.Iodine)
                .outputItems(dust, GTMaterials.RockSalt, 2)
                .EUt(120)
                .duration(200)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "actinium_radium_nitrate_solution")
                .notConsumable(dust, TrifluoroaceticPhosphateEster)
                .inputFluids(ActiniumRadiumNitrateSolution, 13000)
                .outputItems(dust, ActiniumNitrate, 26)
                .outputItems(dust, RadiumNitrate, 27)
                .chancedOutput(dust, GTMaterials.Francium, 4, 2500)
                .chancedOutput(dust, GTMaterials.Thorium, 2500)
                .chancedOutput(dust, GTMaterials.Protactinium, 2, 2500)
                .chancedOutput(dust, GTMaterials.Radium, 2500)
                .outputFluids(GTMaterials.Water.getFluid(13000))
                .EUt(480)
                .duration(160)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "uranium_sulfate_waste_solution")
                .inputFluids(UraniumSulfateWasteSolution, 1000)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Lead)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Barium)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Strontium)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Radium)
                .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(1000))
                .EUt(480)
                .duration(500)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "rare_earth_chlorides")
                .notConsumable(GTItems.ITEM_MAGNET_HV.asItem())
                .inputFluids(RareEarthChlorides, 2000)
                .outputFluids(LaNdOxidesSolution.getFluid(250))
                .outputFluids(SmGdOxidesSolution.getFluid(250))
                .outputFluids(TbHoOxidesSolution.getFluid(250))
                .outputFluids(ErLuOxidesSolution.getFluid(250))
                .outputFluids(GTMaterials.HydrochloricAcid.getFluid(1000))
                .EUt(480)
                .duration(200)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "heavily_fluorinated_trinium_solution")
                .inputFluids(HeavilyFluorinatedTriniumSolution, 8000)
                .outputItems(dust, TriniumTetrafluoride, 60)
                .outputFluids(GTMaterials.Fluorine.getFluid(16000))
                .outputFluids(Perfluorobenzene.getFluid(2000))
                .EUt(30720)
                .duration(350)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "water_gas")
                .inputFluids(WaterGas, 1000)
                .outputFluids(GTMaterials.Hydrogen.getFluid(900))
                .outputFluids(GTMaterials.CarbonMonoxide.getFluid(800))
                .outputFluids(GTMaterials.CoalGas.getFluid(10))
                .EUt(7)
                .duration(380)
                .save(book.output());
    }

    private static void reactions(RecipeBook book) {
        book.recipe(CENTRIFUGE_RECIPES, "jupiter_air")
                .inputFluids(JupiterAir.getFluid(FluidStorageKeys.GAS, 10000))
                .outputFluids(GTMaterials.CarbonDioxide.getFluid(100))
                .outputFluids(GTMaterials.Water.getFluid(100))
                .outputFluids(GTMaterials.Methane.getFluid(3400))
                .outputFluids(GTMaterials.Ammonia.getFluid(16000))
                .outputFluids(GTMaterials.Hydrogen.getFluid(5000))
                .outputFluids(GTMaterials.Helium.getFluid(100))
                .EUt(1920)
                .duration(100)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "glacial_air")
                .inputFluids(GlacioAir.getFluid(FluidStorageKeys.GAS, 10000))
                .outputFluids(GTMaterials.CarbonDioxide.getFluid(500))
                .outputItems(dust, GTMaterials.Ice, 1)
                .outputFluids(GTMaterials.Argon.getFluid(400))
                .outputFluids(GTMaterials.Oxygen.getFluid(2000))
                .outputFluids(GTMaterials.Nitrogen.getFluid(7000))
                .EUt(1920)
                .duration(100)
                .save(book.output());
    }

    public interface Inputs {
        MaterialRegistryEntry aerogelPorousParticles();
        MaterialRegistryEntry basicFibroblastGrowthFactor();
        MaterialRegistryEntry bedrockSootSolution();
        MaterialRegistryEntry blood();
        MaterialRegistryEntry bloodCells();
        MaterialRegistryEntry bloodPlasma();
        MaterialRegistryEntry cleanBedrockSolution();
        MaterialRegistryEntry epidermalGrowthFactor();
        MaterialRegistryEntry inertResidues();
        MaterialRegistryEntry invalidationCascadeMFPC();
        MaterialRegistryEntry nanoScaleSiliconCarbide();
        MaterialRegistryEntry recycleBasicMFPC();
        Item separationElectromagnet();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        book.recipe(CENTRIFUGE_RECIPES, "clean_bedrock_solution")
                .inputFluids(inputs.bedrockSootSolution(), 2000)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Naquadah)
                .outputItems(TagPrefix.dustTiny, GTMaterials.NaquadahEnriched)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Naquadria)
                .outputFluids(inputs.cleanBedrockSolution().getFluid(1000))
                .EUt(491520)
                .duration(200)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "inert_residues_dust")
                .notConsumable(inputs.separationElectromagnet())
                .inputItems(dust, MetalResidue, 10)
                .inputFluids(GTMaterials.DistilledWater, 10000)
                .outputItems(dust, inputs.inertResidues())
                .outputFluids(OxidizedResidualSolution.getFluid(10000))
                .EUt(491520)
                .duration(200)
                .save(book.output());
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
        book.recipe(CENTRIFUGE_RECIPES, "recycle_basic_mfpc_dust")
                .inputItems(dust, inputs.invalidationCascadeMFPC())
                .outputItems(dust, inputs.recycleBasicMFPC())
                .EUt(1200)
                .duration(1200)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "small_apatite_dust")
                .inputItems(dust, inputs.aerogelPorousParticles(), 16)
                .outputItems(TagPrefix.dustSmall, GTMaterials.Apatite, 4)
                .outputItems(dust, SilicaAluminaGel)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Phosphorus, 8)
                .outputItems(TagPrefix.dustTiny, inputs.nanoScaleSiliconCarbide(), 8)
                .EUt(360)
                .duration(360)
                .save(book.output());
    }
}
