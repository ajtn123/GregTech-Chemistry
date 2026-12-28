// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.DistillationTowerMachine;

/** Two separate heat contacts drive a distillation column without EU. */
public class ThermalTower extends DistillationTowerMachine {
    public interface Contact {
        int temperature();
    }

    private Contact condenser;
    private Contact reboiler;

    public ThermalTower(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        condenser = reboiler = null;
        if (!isFormed()) return;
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
        if (!connected()) return ModifierFunction.NULL;
        return Refinery.distill(condenser.temperature(), reboiler.temperature(),
                getRecipeLogic().getTotalContinuousRunningTime());
    }

    @Override
    public boolean onWorking() {
        return connected() && Refinery.canDistill(condenser.temperature(), reboiler.temperature()) && super.onWorking();
    }
}
