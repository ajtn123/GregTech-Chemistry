// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import cc.aoii.chemistry.recipe.ReactionRecipes;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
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
        BrewingRecipes.init(provider);
        ChemicalBathRecipes.init(provider);
        FuelRecipeChains.init(provider);
        GrowthMediumRecipes.init(provider);
        MixerRecipes.init(provider);
        NuclearRecipes.init(provider);
        ReactorRecipes.init(provider);
        AntidoteRecipes.init(provider);

        commonProcesses(provider);
    }

    private static void commonProcesses(RecipeOutput provider) {
        special(EVAPORATION, FLUID_HEATER_RECIPES, "acetone", 16, VA[LV])
                .circuit(1)
                .feed(DissolvedCalciumAcetate.getFluid(200))
                .yieldFluid(Acetone.getFluid(200))
                .register(provider);

        special(FURNACE_TREATMENT, BLAST_RECIPES, "nickel_zinc_ferrite", 400, VA[MV])
                .feed(dust, FerriteMixture)
                .feed(Oxygen.getFluid(2000))
                .yieldItem(ingot, NickelZincFerrite)
                .kelvin(1500)
                .register(provider);

        special(WORKPIECE, WIREMILL_RECIPES, "string_from_polycaprolactam", 80, 48)
                .feed(ingot, Polycaprolactam)
                .yieldItem(Items.STRING, 32)
                .register(provider);

        special(PYROLYSIS, PYROLYSE_RECIPES, "activated_carbon_from_carbon", 320, 64)
                .circuit(1)
                .feed(dust, Carbon)
                .feed(Nitrogen.getFluid(2000))
                .yieldItem(dust, ActivatedCarbon)
                .register(provider);

        special(PYROLYSIS, PYROLYSE_RECIPES, "activated_carbon_from_charcoal", 640, 64)
                .circuit(1)
                .feed(dust, Charcoal)
                .feed(Nitrogen.getFluid(2000))
                .yieldItem(dust, ActivatedCarbon)
                .register(provider);
    }
}
