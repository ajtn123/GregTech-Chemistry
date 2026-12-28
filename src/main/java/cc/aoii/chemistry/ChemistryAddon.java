// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry;

import cc.aoii.chemistry.integration.stellaris.StellarisIntegration;
import cc.aoii.chemistry.recipe.StandaloneProcessing;
import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.ChemistryProvider;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.data.recipe.serialized.chemistry.*;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.fml.ModList;

import java.util.function.Consumer;

@GTAddon(Chemistry.ID)
public final class ChemistryAddon implements ChemistryProvider {
    /** Reuse GT’s native builders in their established order. The pack can replace individual routes later. */
    @Override
    public void addChemicalRecipes(RecipeOutput output) {
        AcidRecipes.init(output);
        BrewingRecipes.init(output);
        ChemicalBathRecipes.init(output);
        DistillationRecipes.init(output);
        FuelRecipeChains.init(output);
        GemSlurryRecipes.init(output);
        GrowthMediumRecipes.init(output);
        LCRCombined.init(output);
        MixerRecipes.init(output);
        NaquadahRecipes.init(output);
        NuclearRecipes.init(output);
        PetrochemRecipes.init(output);
        PlatGroupMetalsRecipes.init(output);
        PolymerRecipes.init(output);
        ReactorRecipes.init(output);
        SeparationRecipes.init(output);
        AntidoteRecipes.init(output);
        TitaniumRecipes.init(output);
        RareEarthRecipes.init(output);
        ChemistryRecipes.commonProcesses(output);
    }

    @Override
    public void addRecipes(RecipeOutput output) {
        // Core calls each group at its original point in the progression recipe pass.
        if (!ModList.get().isLoaded("gtoceum_core")) StandaloneProcessing.recipes(output);
    }

    @Override
    public void removeRecipes(Consumer<Identifier> consumer) {
        if (ModList.get().isLoaded("stellaris")) StellarisIntegration.removeRecipes(consumer);
    }

    @Override
    public GTRegistrate getRegistrate() {
        return GTRegistrate.create(Chemistry.ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);
    }
}
