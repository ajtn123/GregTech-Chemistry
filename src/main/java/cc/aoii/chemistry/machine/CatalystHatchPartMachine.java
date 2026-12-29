// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.item.ChemicalForms;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.item.TagPrefixItem;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.BitSet;
import java.util.List;

/** An input bus with a 2×2 or 6×6 tray. Parallel copies of one input share a single catalyst. */
public final class CatalystHatchPartMachine extends ItemBusPartMachine {
    public CatalystHatchPartMachine(BlockEntityCreationInfo info, int tier) {
        super(info, tier == GTValues.MV ? GTValues.LV : GTValues.IV, IO.IN,
                new CatalystHandler(tier == GTValues.MV ? 4 : 36));
        circuitSlot.setEnabled(false);
    }

    public static boolean isCatalystItem(Item item) {
        return item instanceof TagPrefixItem form && form.tagPrefix == ChemicalForms.CATALYST.value();
    }

    public static boolean isCatalyst(ItemStack stack) {
        return !stack.isEmpty() && isCatalystItem(stack.getItem());
    }

    @Override
    protected boolean matchesFilter(ItemStack stack) {
        return super.matchesFilter(stack) && isCatalyst(stack);
    }

    @Override
    public boolean supportsDistinct() {
        return false;
    }

    public static final class CatalystHandler extends NotifiableItemStackHandler
            implements ItemRecipeCapability.ISharedToolInput {
        public CatalystHandler(int capacity) {
            super(capacity, IO.IN);
        }

        @Override
        public boolean sharesTool(SizedIngredient input) {
            return recipeHandlingActive && findTool(input, null) >= 0;
        }

        private int findTool(SizedIngredient input, @Nullable BitSet reserved) {
            for (int i = 0; i < getSlots(); i++) {
                if (reserved != null && reserved.get(i)) continue;
                var tool = getStackInSlot(i);
                if (isCatalyst(tool) && input.ingredient().test(tool)) return i;
            }
            return -1;
        }

        @Override
        public List<SizedIngredient> handleRecipeInner(IO io, @Nullable GTRecipe recipe, List<SizedIngredient> inputs,
                                                       boolean simulate) {
            if (io != IO.IN || !recipeHandlingActive || inputs.isEmpty()) return inputs;
            BitSet reserved = new BitSet(getSlots());
            inputs.removeIf(input -> {
                int slot = findTool(input, reserved);
                if (slot < 0) return false;
                reserved.set(slot);
                if (!simulate) setStackInSlot(slot, ConsumableWear.apply(getStackInSlot(slot), 1));
                return true;
            });
            return inputs;
        }
    }
}
