// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import net.minecraft.network.chat.Component;

/** Keep the paid recipe, rolls and elapsed ticks in GT's existing save fields while the shell is open. */
public class PaidProcessLogic extends RecipeLogic {
    @Override
    public void onStructureInvalidated() {
        if (isRemote() || !isActive() || lastRecipe == null) {
            super.onStructureInvalidated();
            return;
        }
        totalContinuousRunningTime = 0;
        markLastRecipeDirty();
        updateTickSubscription();
    }

    @Override
    public void handleRecipeWorking() {
        // A replacement port can have a lower rating. Never replay the paid job's modifiers.
        if (getMachine() instanceof WorkableElectricMultiblockMachine host) {
            var energy = host.isGenerator() ? lastRecipe.getOutputEUt() : lastRecipe.getInputEUt();
            if (energy.voltage() > host.getMaxVoltage()) {
                setWaiting(Component.translatable("gtceu.recipe_modifier.insufficient_voltage"));
                return;
            }
            if (host instanceof CoilWorkableElectricMultiblockMachine heated && lastRecipe.data.contains("ebf_temp") &&
                    lastRecipe.data.getIntOr("ebf_temp", 0) > GTRecipeModifiers.blastFurnaceTemperature(heated)) {
                setWaiting(Component.translatable("gtceu.recipe_modifier.coil_temperature_too_low"));
                return;
            }
        }
        super.handleRecipeWorking();
    }

    @Override
    protected boolean requiresOutputSpace(GTRecipe recipe) {
        // Repairs can replace a destination even for a recipe supplied by another mod.
        return true;
    }
}
