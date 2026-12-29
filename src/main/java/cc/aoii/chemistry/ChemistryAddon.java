// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry;

import cc.aoii.chemistry.integration.stellaris.StellarisIntegration;
import cc.aoii.chemistry.machine.LargeReactorMachine;
import cc.aoii.chemistry.machine.ReactorLogic;
import cc.aoii.chemistry.recipe.MaterialTreatments;
import cc.aoii.chemistry.recipe.ReactorCrafts;
import cc.aoii.chemistry.recipe.StandaloneProcessing;
import cc.aoii.chemistry.recipe.base.BaseChemistry;
import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.MaterialChemistry;
import com.gregtechceu.gtceu.api.addon.ChemistryProvider;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.fml.ModList;

import java.util.function.Consumer;

@GTAddon(Chemistry.ID)
public final class ChemistryAddon implements ChemistryProvider {
    @Override
    public RecipeLogic createReactorLogic() {
        return new ReactorLogic();
    }

    @Override
    public LargeReactorMachine createLargeReactor(BlockEntityCreationInfo info) {
        return new LargeReactorMachine(info);
    }

    @Override
    public IBlockPattern largeReactorPattern(MultiblockMachineDefinition definition) {
        return LargeReactorMachine.pattern(definition);
    }

    /** Run the addon’s base catalog in the native pass, before the pack adds progression recipes. */
    @Override
    public void addChemicalRecipes(RecipeOutput output) {
        BaseChemistry.init(output);
    }

    @Override
    public MaterialChemistry materialChemistry(RecipeOutput output) {
        return new MaterialTreatments(output);
    }

    @Override
    public void addReactorCrafts(RecipeOutput output, Consumer<RecipeOutput> nativeCrafts) {
        ReactorCrafts.tiered(output);
        ReactorCrafts.large(output);
    }

    @Override
    public void addGeneratorFuels(RecipeOutput output, Consumer<RecipeOutput> nativeFuels) {
        // Core accounts for its own generator replacements in its reload-scoped recipe output.
        if (ModList.get().isLoaded("gtoceum_core")) nativeFuels.accept(output);
        else StandaloneProcessing.generatorFuels(output, nativeFuels);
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
