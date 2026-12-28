// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import cc.aoii.chemistry.recipe.ReactionRecipes;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.ingot;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class BaseChemistry {

    private BaseChemistry() {}

    public static void init(RecipeOutput provider) {
        ReactionRecipes.base(provider);
        AcidRecipes.init(provider);
        BrewingRecipes.init(provider);
        ChemicalBathRecipes.init(provider);
        DistillationRecipes.init(provider);
        FuelRecipeChains.init(provider);
        GemSlurryRecipes.init(provider);
        GrowthMediumRecipes.init(provider);
        LCRCombined.init(provider);
        MixerRecipes.init(provider);
        NaquadahRecipes.init(provider);
        NuclearRecipes.init(provider);
        PetrochemRecipes.init(provider);
        PlatGroupMetalsRecipes.init(provider);
        PolymerRecipes.init(provider);
        ReactorRecipes.init(provider);
        SeparationRecipes.init(provider);
        AntidoteRecipes.init(provider);
        TitaniumRecipes.init(provider);
        RareEarthRecipes.init(provider);

        commonProcesses(provider);
    }

    private static void commonProcesses(RecipeOutput provider) {
        FLUID_HEATER_RECIPES.recipeBuilder("ethenone")
                .circuitMeta(1)
                .inputFluids(Acetone.getFluid(100))
                .outputFluids(Ethenone.getFluid(100))
                .duration(16).EUt(VA[LV]).save(provider);

        FLUID_HEATER_RECIPES.recipeBuilder("acetone")
                .circuitMeta(1)
                .inputFluids(DissolvedCalciumAcetate.getFluid(200))
                .outputFluids(Acetone.getFluid(200))
                .duration(16).EUt(VA[LV]).save(provider);

        VACUUM_RECIPES.recipeBuilder("ice")
                .inputFluids(Water.getFluid(1000))
                .outputFluids(Ice.getFluid(1000))
                .duration(50).EUt(VA[LV]).save(provider);

        VACUUM_RECIPES.recipeBuilder("liquid_air")
                .inputFluids(Air.getFluid(4000))
                .outputFluids(LiquidAir.getFluid(4000))
                .duration(80).EUt(VA[HV]).save(provider);

        VACUUM_RECIPES.recipeBuilder("liquid_nether_air")
                .inputFluids(NetherAir.getFluid(4000))
                .outputFluids(LiquidNetherAir.getFluid(4000))
                .duration(80).EUt(VA[EV]).save(provider);

        VACUUM_RECIPES.recipeBuilder("liquid_ender_air")
                .inputFluids(EnderAir.getFluid(4000))
                .outputFluids(LiquidEnderAir.getFluid(4000))
                .duration(80).EUt(VA[IV]).save(provider);

        VACUUM_RECIPES.recipeBuilder("liquid_oxygen")
                .inputFluids(Oxygen.getFluid(1000))
                .outputFluids(Oxygen.getFluid(FluidStorageKeys.LIQUID, 1000))
                .duration(240).EUt(VA[EV]).save(provider);

        VACUUM_RECIPES.recipeBuilder("liquid_helium")
                .inputFluids(Helium.getFluid(1000))
                .outputFluids(Helium.getFluid(FluidStorageKeys.LIQUID, 1000))
                .duration(240).EUt(VA[EV]).save(provider);

        BLAST_RECIPES.recipeBuilder("nickel_zinc_ferrite")
                .inputItems(dust, FerriteMixture)
                .inputFluids(Oxygen.getFluid(2000))
                .outputItems(ingot, NickelZincFerrite)
                .blastFurnaceTemp(1500)
                .duration(400).EUt(VA[MV]).save(provider);

        FERMENTING_RECIPES.recipeBuilder("fermented_biomass")
                .inputFluids(Biomass.getFluid(100))
                .outputFluids(FermentedBiomass.getFluid(100))
                .duration(150).EUt(2).save(provider);

        WIREMILL_RECIPES.recipeBuilder("string_from_polycaprolactam")
                .inputItems(ingot, Polycaprolactam)
                .outputItems(Items.STRING, 32)
                .duration(80).EUt(48).save(provider);

        PYROLYSE_RECIPES.recipeBuilder("activated_carbon_from_carbon").circuitMeta(1)
                .inputItems(dust, Carbon)
                .inputFluids(Nitrogen.getFluid(2000))
                .outputItems(dust, ActivatedCarbon)
                .duration(320).EUt(64)
                .save(provider);

        PYROLYSE_RECIPES.recipeBuilder("activated_carbon_from_charcoal").circuitMeta(1)
                .inputItems(dust, Charcoal)
                .inputFluids(Nitrogen.getFluid(2000))
                .outputItems(dust, ActivatedCarbon)
                .duration(640).EUt(64)
                .save(provider);

        // 4 kelp -> 1 iodine
        CHEMICAL_RECIPES.recipeBuilder("iodine")
                .inputItems(Items.DRIED_KELP_BLOCK, 3)
                .inputFluids(Hydrogen.getFluid(2000))
                .inputFluids(HydrogenPeroxide.getFluid(1000))
                .outputItems(dust, Iodine, 1)
                .outputFluids(Water.getFluid(2000))
                .duration(200).EUt(VA[MV])
                .save(provider);
    }
}
