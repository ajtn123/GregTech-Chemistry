// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;

import java.util.List;

/** One downstream input view of a physical output. No second inventory, transfer tick or extra listener. */
final class ChamberBuffer<T> implements IRecipeHandler<T> {
    private interface Withdrawal<T> {
        List<T> consume(GTRecipe recipe, List<T> ingredients, boolean simulate);
    }

    private final WorkableMultiblockMachine machine;
    private final MultiblockPartMachine port;
    private final NotifiableRecipeHandlerTrait<T> inventory;
    private final Withdrawal<T> withdrawal;

    private ChamberBuffer(WorkableMultiblockMachine machine, MultiblockPartMachine port,
                          NotifiableRecipeHandlerTrait<T> inventory, Withdrawal<T> withdrawal) {
        this.machine = machine;
        this.port = port;
        this.inventory = inventory;
        this.withdrawal = withdrawal;
    }

    static ChamberBuffer<?> from(WorkableMultiblockMachine machine, MultiblockPartMachine part, RecipeHandlerList list) {
        // A network, virtual stock or the same storage enlisted through another list is never a buffer.
        if (part == null || list.getHandlerIO() != IO.OUT) return null;
        if (part.getClass() == FluidHatchPartMachine.class) {
            var tank = ((FluidHatchPartMachine) part).tank;
            if (tank.handlerIO == IO.OUT && list.getCapability(tank.getCapability()).contains(tank)) {
                return new ChamberBuffer<>(machine, part, tank, tank::consumeOutput);
            }
        } else if (part.getClass() == ItemBusPartMachine.class) {
            var items = ((ItemBusPartMachine) part).getInventory();
            if (items.handlerIO == IO.OUT && list.getCapability(items.getCapability()).contains(items)) {
                return new ChamberBuffer<>(machine, part, items, items::consumeOutput);
            }
        }
        return null;
    }

    boolean available() {
        return !port.isRemoved() && inventory.isRecipeHandlingActive() && port.isExclusiveTo(machine);
    }

    @Override public RecipeCapability<T> getCapability() { return inventory.getCapability(); }
    @Override public int getSize() { return inventory.getSize(); }
    @Override public List<Object> getContents() { return available() ? inventory.getContents() : List.of(); }
    @Override public double getTotalContentAmount() { return available() ? inventory.getTotalContentAmount() : 0; }

    @Override
    public List<T> handleRecipeInner(IO io, GTRecipe recipe, List<T> left, boolean simulate) {
        return io == IO.IN && available() ? withdrawal.consume(recipe, left, simulate) : left;
    }
}
