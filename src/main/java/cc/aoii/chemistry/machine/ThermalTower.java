// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.DistillationTowerMachine;
import net.minecraft.network.chat.Component;

/** Two separate heat contacts drive a distillation column without EU. */
public class ThermalTower extends DistillationTowerMachine {
    public interface Contact {
        int temperature();
    }

    private Contact condenser;
    private Contact reboiler;

    public ThermalTower(BlockEntityCreationInfo info) {
        super(info);
        getRecipeLogic().setKeepPaidOnRepair(true);
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        condenser = reboiler = null;
        if (!isFormed()) return;
        // The same contact can be replenished without restarting a paid distillation run.
        getRecipeLogic().setRegressWhenWaiting(false);
        int high = Integer.MIN_VALUE;
        int low = Integer.MAX_VALUE;
        for (var part : getParts()) {
            if (!(part instanceof Contact contact)) continue;
            int y = part.getBlockPos().getY();
            if (y > high) {
                high = y;
                condenser = contact;
            }
            if (y < low) {
                low = y;
                reboiler = contact;
            }
        }
    }

    @Override
    public void invalidateStructure(String name) {
        condenser = reboiler = null;
        super.invalidateStructure(name);
    }

    @Override
    public void onPartUnload() {
        condenser = reboiler = null;
        super.onPartUnload();
    }

    private boolean connected() {
        return condenser != null && reboiler != null && condenser != reboiler;
    }

    public ModifierFunction thermalModifier() {
        if (!connected() || !Refinery.canDistill(condenser.temperature(), reboiler.temperature()))
            return ModifierFunction.cancel(new Baths().getTooltips());
        return Refinery.distill(condenser.temperature(), reboiler.temperature(),
                getRecipeLogic().getTotalContinuousRunningTime());
    }

    /** GT checks conditions before advancing each tick. A drained bath pauses the paid run. */
    static final class Baths extends RecipeCondition<Baths> {
        Baths() {}
        Baths(boolean reversed) { super(reversed); }

        @Override public RecipeConditionType<Baths> getType() { return ProcessMachines.THERMAL_BATHS.value(); }
        @Override public Baths createTemplate() { return new Baths(); }

        @Override
        public Component getTooltips() {
            return Component.translatable("gregtech_chemistry.thermal_tower.baths");
        }

        @Override
        protected boolean testCondition(GTRecipe recipe, RecipeLogic logic) {
            return logic.getMachine() instanceof ThermalTower tower && tower.connected() &&
                    Refinery.canDistill(tower.condenser.temperature(), tower.reboiler.temperature());
        }
    }
}
